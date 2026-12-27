import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.zip.ZipFile;

public class VerifySkills {
    private static final Set<String> REQUIRED_SKILLS = Set.of(
            "create-new-api", "create-new-controller", "create-new-repository", "create-new-service");
    private static final Pattern FENCE = Pattern.compile("^ {0,3}(`{3,}|~{3,})(.*)$");
    private static final Pattern HEADING = Pattern.compile("^ {0,3}#{1,6}\\s+(.+)$");
    private static final Pattern LINK = Pattern.compile("\\]\\((?:<([^>]+)>|([^\\s)]+))\\)");
    private static final Pattern SCHEME = Pattern.compile("^[a-zA-Z][a-zA-Z0-9+.-]*:.*");

    public static void main(String[] args) throws IOException {
        Path skills = Path.of(args[0]).toAbsolutePath().normalize();
        Path jar = Path.of(args[1]);
        List<String> problems = new ArrayList<>();
        for (String name : REQUIRED_SKILLS) {
            if (!Files.isRegularFile(skills.resolve(name).resolve("SKILL.md"))) {
                problems.add("Missing skills/" + name + "/SKILL.md");
            }
        }

        List<Path> files;
        try (var paths = Files.walk(skills)) {
            files = paths.filter(Files::isRegularFile).sorted().collect(Collectors.toList());
        }
        Map<Path, List<String>> markdown = new HashMap<>();
        for (Path file : files) {
            if (file.getFileName().toString().endsWith(".md")) {
                List<String> lines = Files.readAllLines(file);
                if (file.getFileName().toString().equals("SKILL.md")) {
                    validateFrontmatter(file, lines, problems);
                }
                markdown.put(file, outsideCodeBlocks(lines));
            }
        }
        Map<Path, Set<String>> anchors = new HashMap<>();
        markdown.forEach((file, lines) -> anchors.put(file, headings(lines)));
        markdown.forEach((file, lines) -> validateLinks(skills, file, lines, anchors, problems));
        validateJar(skills, jar, files, problems);
        if (!problems.isEmpty()) {
            problems.stream().sorted().forEach(System.err::println);
            System.exit(1);
        }
        System.out.printf("Verified %d Markdown files and %d packaged skill files%n", markdown.size(), files.size());
    }

    private static void validateFrontmatter(Path file, List<String> lines, List<String> problems) {
        String nameLine = "name: " + file.getParent().getFileName();
        if (lines.size() >= 4 && lines.get(0).equals("---") && lines.get(3).equals("---")) {
            List<String> fields = lines.subList(1, 3);
            if (fields.contains(nameLine) && fields.stream().anyMatch(line -> line.matches("description: \\S.*"))) {
                return;
            }
        }
        problems.add(file + " must start with only a name matching its directory and a nonempty description");
    }

    private static List<String> outsideCodeBlocks(List<String> lines) {
        List<String> prose = new ArrayList<>();
        String openingFence = "";
        for (String line : lines) {
            var fence = FENCE.matcher(line);
            if (fence.matches()) {
                String marker = fence.group(1);
                if (openingFence.isEmpty()) {
                    openingFence = marker;
                } else if (marker.startsWith(openingFence) && fence.group(2).isBlank()) {
                    openingFence = "";
                }
            } else if (openingFence.isEmpty()) {
                prose.add(line);
            }
        }
        return prose;
    }

    private static Set<String> headings(List<String> lines) {
        Set<String> anchors = new HashSet<>();
        for (String line : lines) {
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

    private static void validateLinks(Path skills, Path file, List<String> lines,
                                      Map<Path, Set<String>> anchors, List<String> problems) {
        for (String line : lines) {
            var link = LINK.matcher(line);
            while (link.find()) {
                String reference = link.group(1) != null ? link.group(1) : link.group(2);
                if (reference.startsWith("https://") || reference.startsWith("http://")) {
                    continue;
                }
                String[] parts = reference.split("#", 2);
                if (parts[0].startsWith("/") || parts[0].contains("\\") || SCHEME.matcher(parts[0]).matches()) {
                    problems.add(file + " must use a relative skill link: " + reference);
                    continue;
                }
                Path target = parts[0].isEmpty() ? file : file.getParent().resolve(parts[0]).normalize();
                if (!target.startsWith(skills) || !Files.isRegularFile(target)) {
                    problems.add(file + " has a missing or unpackaged target: " + reference);
                } else if (parts.length == 2 && !anchors.getOrDefault(target, Set.of()).contains(parts[1])) {
                    problems.add(file + " has a missing heading: " + reference);
                }
            }
        }
    }

    private static void validateJar(Path skills, Path jar, List<Path> files, List<String> problems)
            throws IOException {
        try (var archive = new ZipFile(jar.toFile())) {
            Set<String> expected = new HashSet<>();
            for (Path file : files) {
                String path = "skills/" + skills.relativize(file).toString().replace('\\', '/');
                expected.add(path);
                var entry = archive.getEntry(path);
                if (entry == null) {
                    problems.add(jar + " is missing " + path);
                } else {
                    try (var input = archive.getInputStream(entry)) {
                        if (!Arrays.equals(input.readAllBytes(), Files.readAllBytes(file))) {
                            problems.add(jar + " contains different content for " + path);
                        }
                    }
                }
            }
            archive.stream().filter(entry -> !entry.isDirectory()).map(entry -> entry.getName())
                    .filter(path -> path.startsWith("skills/") && !expected.contains(path))
                    .forEach(path -> problems.add(jar + " contains an unexpected skill file: " + path));
        }
    }
}
