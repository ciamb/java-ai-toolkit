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

/**
 * Verifica la struttura dei sorgenti sotto {@code skills/} durante la fase
 * {@code test} di Maven. Controlla la presenza delle istruzioni per le skill
 * obbligatorie, il frontmatter dei file {@code SKILL.md} e le destinazioni dei
 * link Markdown inline locali.
 */
class SkillSourcesTest {
    private static final Path SKILLS = Path.of("skills").toAbsolutePath().normalize();

    // Aggiungere ogni nuova skill che viene creata
    private static final List<String> REQUIRED_SKILLS = List.of(
            "create-new-api",
            "create-new-controller",
            "create-new-repository",
            "create-new-service"
    );

    // Pattern matching
    private static final Pattern DESCRIPTION = Pattern.compile("description: \\S.*");
    private static final Pattern FENCE = Pattern.compile("^ {0,3}(`{3,}|~{3,})(.*)$");
    private static final Pattern HEADING = Pattern.compile("^ {0,3}#{1,6}\\s+(.+)$");
    private static final Pattern INLINE_LINK = Pattern.compile("\\]\\((?:<([^>]+)>|([^\\s)]+))\\)");
    private static final Pattern URI_SCHEME = Pattern.compile("^[a-zA-Z][a-zA-Z0-9+.-]*:.*");

    /**
     * Cerca un file regolare {@code SKILL.md} nella cartella di ciascuna skill
     * elencata in {@code REQUIRED_SKILLS}. Esegue i controlli in un unico
     * {@code assertAll} per segnalare insieme tutti i file mancanti.
     */
    @Test
    void requiredSkillsHaveAnInstructionFile() {
        assertAll(REQUIRED_SKILLS.stream()
                .map(name -> () -> {
                    Path file = SKILLS.resolve(name).resolve("SKILL.md");
                    assertTrue(Files.isRegularFile(file), () -> "Missing " + file);
                }));
    }

    /**
     * Crea un test dinamico per ogni {@code SKILL.md} trovato ricorsivamente.
     * Il test legge il file e verifica che la prima e la quarta riga siano
     * delimitatori {@code ---}. Le due righe intermedie devono contenere
     * {@code name} uguale al nome della cartella padre e {@code description}
     * non vuota. I due campi possono comparire in entrambi gli ordini.
     *
     * @return stream di test dinamici identificati dal percorso relativo a {@code skills/}
     * @throws IOException se la scansione dei file Markdown fallisce
     */
    @TestFactory
    Stream<DynamicTest> skillFrontmatter() throws IOException {
        return markdownFiles().stream()
                .filter(file -> file.getFileName().toString().equals("SKILL.md"))
                .map(file -> dynamicTest(
                        SKILLS.relativize(file).toString(),
                        () -> {
                            // Verifica dei delimitatori
                            List<String> lines = Files.readAllLines(file);
                            assertTrue(lines.size() >= 4, "Expected a frontmatter block");
                            assertEquals("---", lines.get(0),
                                    "Expected opening frontmatter delimiter");
                            assertEquals("---", lines.get(3), "Expected only two frontmatter fields");

                            // Verifica di name e description
                            List<String> fields = lines.subList(1, 3);
                            String expectedName = "name: " + file.getParent().getFileName();
                            assertTrue(fields.contains(expectedName), () -> "Expected " + expectedName);
                            assertTrue(fields.stream().anyMatch(DESCRIPTION.asMatchPredicate()),
                                    "Expected a nonempty description");
                        }));
    }

    /**
     * Cerca nei file Markdown, fuori dai blocchi delimitati di codice, le
     * destinazioni inline riconosciute dall'espressione regolare {@code INLINE_LINK}.
     * Ignora i riferimenti con prefisso {@code http://} o {@code https://} e crea
     * per ciascun altro riferimento un test dinamico che verifica file e frammento.
     *
     * @return test dinamici identificati dal percorso del documento e dal riferimento
     * @throws IOException se la scansione o la lettura dei documenti sorgente fallisce
     */
    @TestFactory
    List<DynamicTest> relativeMarkdownLinks() throws IOException {
        List<DynamicTest> tests = new ArrayList<>();

        for (Path file : markdownFiles()) {
            for (String line : markdownOutsideFences(file)) {
                var matcher = INLINE_LINK.matcher(line);
                while (matcher.find()) {
                    String reference = matcher.group(1) != null
                            ? matcher.group(1)
                            : matcher.group(2);

                    if (!reference.startsWith("http://") && !reference.startsWith("https://")) {
                        tests.add(
                                dynamicTest(
                                        SKILLS.relativize(file) + " -> " + reference,
                                        () -> assertLocalLink(file, reference)));
                    }
                }
            }
        }

        return tests;
    }

    /**
     * Separa il percorso dall'eventuale frammento al primo {@code #}. Rifiuta
     * percorsi che iniziano con {@code /}, contengono barre rovesciate o
     * specificano uno schema URI. Un percorso vuoto punta al documento corrente.
     * Altrimenti risolve il percorso rispetto alla cartella del documento e lo
     * normalizza. Verifica che il risultato sia un file regolare sotto
     * {@code skills/} e, se presente, che il frammento corrisponda a un'ancora.
     *
     * @param file      documento Markdown che contiene il riferimento
     * @param reference destinazione del link, eventualmente con frammento
     * @throws IOException se la lettura del file di destinazione fallisce
     */
    private static void assertLocalLink(Path file, String reference) throws IOException {
        String[] parts = reference.split("#", 2);
        String path = parts[0];
        assertTrue(!path.startsWith("/") && !path.contains("\\") && !URI_SCHEME.matcher(path).matches(),
                "Expected a relative Markdown link");

        Path target = path.isEmpty()
                ? file
                : file.getParent().resolve(path).normalize();

        assertTrue(target.startsWith(SKILLS) && Files.isRegularFile(target),
                () -> "Link target must be an existing file under skills: " + target);

        if (parts.length == 2) {
            assertTrue(headingAnchors(target).contains(parts[1]), () -> "Missing heading #" + parts[1]);
        }
    }

    /**
     * Ricava le ancore dalle intestazioni introdotte da uno a sei caratteri
     * {@code #} fuori dai blocchi delimitati di codice. Toglie gli spazi ai
     * bordi del testo, lo converte in minuscolo con {@link Locale#ROOT},
     * conserva lettere e numeri Unicode, spazi, trattini e trattini bassi,
     * quindi sostituisce ogni spazio con un trattino. In caso di collisione,
     * prova i suffissi {@code -1}, {@code -2} e successivi fino a trovare
     * un'ancora libera.
     *
     * @param target file di cui leggere le intestazioni
     * @return insieme delle ancore ottenute dalle intestazioni riconosciute
     * @throws IOException se la lettura del file fallisce
     */
    private static Set<String> headingAnchors(Path target) throws IOException {
        Set<String> anchors = new HashSet<>();

        for (String line : markdownOutsideFences(target)) {
            var heading = HEADING.matcher(line);
            if (heading.matches()) {
                String base = heading.group(1)
                        .strip()
                        .toLowerCase(Locale.ROOT)
                        .replaceAll("[^\\p{L}\\p{N}_ -]", "")
                        .replace(' ', '-');

                String anchor = base;

                for (int suffix = 1; !anchors.add(anchor); suffix++) {
                    anchor = base + "-" + suffix;
                }
            }
        }

        return anchors;
    }

    /**
     * Carica le righe del file e restituisce solo quelle esterne ai
     * blocchi di codice delimitati da almeno tre backtick o tilde. Tiene
     * traccia del delimitatore di apertura e chiude il blocco quando trova
     * lo stesso carattere ripetuto almeno altrettante volte, senza testo
     * dopo il delimitatore. Esclude anche le righe dei delimitatori.
     *
     * @param file documento da leggere
     * @return righe esterne ai blocchi di codice, nell'ordine del documento
     * @throws IOException se la lettura del file fallisce
     */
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

    /**
     * Percorre ricorsivamente {@code skills/}, seleziona i file regolari il cui
     * nome termina con {@code .md} e li ordina per percorso. Chiude lo stream
     * della scansione dopo aver raccolto i risultati.
     *
     * @return percorsi assoluti dei file Markdown, in ordine naturale
     * @throws IOException se l'apertura della scansione fallisce
     */
    private static List<Path> markdownFiles() throws IOException {
        try (Stream<Path> paths = Files.walk(SKILLS)) {
            return paths.filter(Files::isRegularFile)
                    .filter(file -> file.getFileName().toString().endsWith(".md"))
                    .sorted()
                    .collect(Collectors.toList());
        }
    }
}
