package architecture;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Checks targeting stays in its use case and depends on the TargetRule interface. */
class TargetingArchitectureTest {
    @Test void targetingUseCaseDoesNotImportViewOrInfrastructure() throws Exception {
        Path folder = Path.of("src/main/java/use_case/targeting");
        try (Stream<Path> files = Files.walk(Path.of("src/main/java/use_case/targeting"))) {
            for (Path file : files.filter(p -> p.toString().endsWith(".java"))
                    .collect(Collectors.toList())) {

                String source = Files.readString(file);
                assertFalse(source.matches("(?s).*import\\s+(view|data_access|interface_adapter|javax\\.).*"));
            }
        }
    }

    @Test void targetSelectionDependsOnRuleInterfaceNotConcreteAction() throws Exception {
        String source = Files.readString(Path.of("src/main/java/use_case/targeting/TargetSelection.java"));
        assertTrue(source.contains("TargetRule rule"));
        assertFalse(source.contains("CombatController"));
        assertFalse(source.contains("ItemMenuView"));
    }
}
