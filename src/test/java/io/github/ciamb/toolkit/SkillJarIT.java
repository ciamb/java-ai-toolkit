package io.github.ciamb.toolkit;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class SkillJarIT {

    @Test
    void jarContainsExactlyTheSkillSources() throws IOException {
        String artifact = System.getProperty("skills.jar");
        assertNotNull(artifact, "Set skills.jar to the packaged artifact or run mvn verify");

        List<Path> sources;

        try (Stream<Path> paths = Files.walk(Path.of("skills"))) {
            sources = paths
                    .filter(Files::isRegularFile)
                    .collect(Collectors.toList());
        }

        try (JarFile jar = new JarFile(artifact)) {
            List<String> expectedEntries = sources.stream()
                    .map(SkillJarIT::entryName)
                    .sorted()
                    .collect(Collectors.toList());

            List<String> actualEntries = jar.stream()
                    .filter(entry -> !entry.isDirectory())
                    .map(JarEntry::getName)
                    .filter(name -> name.startsWith("skills/"))
                    .sorted()
                    .collect(Collectors.toList());

            assertEquals(expectedEntries, actualEntries, "Packaged skill files");

            assertAll(sources.stream()
                    .map(source -> () -> {
                        String name = entryName(source);

                        try (var input = jar.getInputStream(jar.getJarEntry(name))) {
                            assertArrayEquals(Files.readAllBytes(source), input.readAllBytes(), name);
                        }
                    }));
        }
    }

    private static String entryName(Path source) {
        return source.toString().replace('\\', '/');
    }
}
