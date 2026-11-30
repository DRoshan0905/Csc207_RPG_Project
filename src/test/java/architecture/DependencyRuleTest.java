package architecture;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Clean Architecture dependency rule: inner layers must not depend on outer ones.
 * entity may not import use_case or anything outside it, and use_case may not
 * import interface_adapter, view, data_access or app.
 */
class DependencyRuleTest {

    private static final Path SRC = Paths.get("src", "main", "java");

    @Test
    void entitiesOnlyDependOnEntities() throws IOException {
        List<String> bad = violations("entity",
                "use_case", "interface_adapter", "view", "data_access", "app");
        assertTrue(bad.isEmpty(), "entity imports an outer layer: " + bad);
    }

    @Test
    void useCasesDoNotDependOnOuterLayers() throws IOException {
        List<String> bad = violations("use_case",
                "interface_adapter", "view", "data_access", "app");
        assertTrue(bad.isEmpty(), "use_case imports an outer layer: " + bad);
    }

    private static List<String> violations(String layer, String... forbidden)
            throws IOException {
        List<String> found = new ArrayList<>();
        try (Stream<Path> files = Files.walk(SRC.resolve(layer))) {
            for (Path file : (Iterable<Path>) files.filter(f -> f.toString().endsWith(".java"))::iterator) {
                for (String line : Files.readAllLines(file)) {
                    for (String outer : forbidden) {
                        if (line.trim().startsWith("import " + outer + ".")) {
                            found.add(SRC.relativize(file) + ": " + line.trim());
                        }
                    }
                }
            }
        }
        return found;
    }
}
