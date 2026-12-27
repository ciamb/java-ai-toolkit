package io.github.ciamb.toolkit;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.DynamicTest.dynamicTest;

class SkillSourcesTest {
    private static final Path SKILLS = Path.of("skills").toAbsolutePath().normalize();
    private static final List<String> REQUIRED_SKILLS = List.of(
            "create-new-api", "create-new-controller", "create-new-repository", "create-new-service");
    private static final Pattern DESCRIPTION = Pattern.compile("description: \\S.*");
    private static final Pattern FENCE = Pattern.compile("^ {0,3}(`{3,}|~{3,})(.*)$");
    private static final Pattern HEADING = Pattern.compile("^ {0,3}#{1,6}\\s+(.+)$");
    private static final Pattern INLINE_LINK = Pattern.compile("\\]\\((?:<([^>]+)>|([^\\s)]+))\\)");
    private static final Pattern URI_SCHEME = Pattern.compile("^[a-zA-Z][a-zA-Z0-9+.-]*:.*");

    @Test
    void requiredSkillsHaveAnInstructionFile() {
        assertAll(REQUIRED_SKILLS.stream().map(name -> () -> {
            Path file = SKILLS.resolve(name).resolve("SKILL.md");
            assertTrue(Files.isRegularFile(file), () -> "Missing " + file);
        }));
    }

    @TestFactory
    Stream<DynamicTest> skillFrontmatter() throws IOException {
        return markdownFiles().stream()
                .filter(file -> file.getFileName().toString().equals("SKILL.md"))
                .map(file -> dynamicTest(SKILLS.relativize(file).toString(), () -> {
                    List<String> lines = Files.readAllLines(file);
                    assertTrue(lines.size() >= 4, "Expected a frontmatter block");
                    assertEquals("---", lines.get(0), "Expected opening frontmatter delimiter");
                    assertEquals("---", lines.get(3), "Expected only two frontmatter fields");

                    List<String> fields = lines.subList(1, 3);
                    String expectedName = "name: " + file.getParent().getFileName();
                    assertTrue(fields.contains(expectedName), () -> "Expected " + expectedName);
                    assertTrue(fields.stream().anyMatch(DESCRIPTION.asMatchPredicate()),
                            "Expected a nonempty description");
                }));
    }

    @TestFactory
    List<DynamicTest> relativeMarkdownLinks() throws IOException {
        List<DynamicTest> tests = new ArrayList<>();
        for (Path file : markdownFiles()) {
            for (String line : markdownOutsideFences(file)) {
                var matcher = INLINE_LINK.matcher(line);
                while (matcher.find()) {
                    String reference = matcher.group(1) != null ? matcher.group(1) : matcher.group(2);
                    if (!reference.startsWith("http://") && !reference.startsWith("https://")) {
                        tests.add(dynamicTest(SKILLS.relativize(file) + " -> " + reference,
                                () -> assertLocalLink(file, reference)));
                    }
                }
            }
        }
        return tests;
    }

    private static void assertLocalLink(Path file, String reference) throws IOException {
        String[] parts = reference.split("#", 2);
        String path = parts[0];
        assertTrue(!path.startsWith("/") && !path.contains("\\") && !URI_SCHEME.matcher(path).matches(),
                "Expected a relative Markdown link");

        Path target = path.isEmpty() ? file : file.getParent().resolve(path).normalize();
        assertTrue(target.startsWith(SKILLS) && Files.isRegularFile(target),
                () -> "Link target must be an existing file under skills: " + target);
        if (parts.length == 2) {
            assertTrue(headingAnchors(target).contains(parts[1]), () -> "Missing heading #" + parts[1]);
        }
    }

    private static Set<String> headingAnchors(Path target) throws IOException {
        Set<String> anchors = new HashSet<>();
        for (String line : markdownOutsideFences(target)) {
            var heading = HEADING.matcher(line);
            if (heading.matches()) {
                String base = heading.group(1).strip().toLowerCase(Locale.ROOT)
                        .replaceAll("[^\\p{L}\\p{N}_ -]", "").replace(' ', '-');
                String anchor = base;
                for (int suffix = 1; !anchors.add(anchor); suffix++) {
                    anchor = base + "-" + suffix;
                }
            }
        }
        return anchors;
    }

    private static List<String> markdownOutsideFences(Path file) throws IOException {
        List<String> lines = new ArrayList<>();
        String openingFence = "";
        for (String line : Files.readAllLines(file)) {
            var fence = FENCE.matcher(line);
            if (fence.matches()) {
                String marker = fence.group(1);
                if (openingFence.isEmpty()) {
                    openingFence = marker;
                } else if (marker.startsWith(openingFence) && fence.group(2).isBlank()) {
                    openingFence = "";
                }
            } else if (openingFence.isEmpty()) {
                lines.add(line);
            }
        }
        return lines;
    }

    private static List<Path> markdownFiles() throws IOException {
        try (Stream<Path> paths = Files.walk(SKILLS)) {
            return paths.filter(Files::isRegularFile)
                    .filter(file -> file.getFileName().toString().endsWith(".md"))
                    .sorted()
                    .collect(Collectors.toList());
        }
    }
}
