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

/**
 * Verifica che il JAR prodotto da Maven contenga gli stessi file della directory
 * sorgente {@code skills/}, con percorsi e contenuti identici.
 * Maven Failsafe esegue il test dopo il packaging durante {@code mvn verify}
 * e passa il percorso dell'artefatto nella proprietà di sistema {@code skills.jar}.
 */
class SkillJarIT {

    /**
     * Legge il percorso del JAR da {@code skills.jar} e raccoglie ricorsivamente
     * tutti i file regolari sotto {@code skills/}. Confronta la lista ordinata dei
     * percorsi sorgente, convertiti in nomi di entry, con quella delle entry del
     * JAR sotto {@code skills/}, escludendo le directory. L'uguaglianza delle liste
     * rileva sia file mancanti sia file aggiuntivi.
     *
     * <p>Una volta verificati i nomi, confronta byte per byte ogni file sorgente
     * con la relativa entry. {@code assertAll} raggruppa le verifiche sui contenuti
     * per segnalare insieme le eventuali differenze.</p>
     *
     * @throws IOException se la scansione delle sorgenti o la lettura del JAR
     *                     o dei file fallisce
     */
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

    /**
     * Converte il percorso sorgente nel nome della corrispondente entry del JAR,
     * usando {@code /} anche se il percorso sul disco usa separatori Windows.
     *
     * @param source percorso relativo alla radice del progetto, incluso {@code skills/}
     * @return nome dell'entry con separatori {@code /}
     */
    private static String entryName(Path source) {
        return source.toString().replace('\\', '/');
    }
}
