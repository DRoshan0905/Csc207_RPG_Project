package architecture;

import entity.SpeedTurnOrderPolicy;
import entity.TurnOrderPolicy;
import entity.TurnScheduler;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Checks turn order is a swappable policy and the scheduler has no outer-layer dependencies. */
class TurnArchitectureTest {
    @Test void schedulingPolicyIsAnAbstraction() {
        assertTrue(TurnOrderPolicy.class.isInterface());
        assertTrue(TurnOrderPolicy.class.isAssignableFrom(SpeedTurnOrderPolicy.class));
        assertTrue(Modifier.isFinal(TurnScheduler.class.getModifiers()));
    }

    @Test void turnSchedulerDoesNotDependOnOuterLayers() throws Exception {
        for (Class<?> type : new Class<?>[]{TurnScheduler.class, TurnOrderPolicy.class, SpeedTurnOrderPolicy.class}) {
            for (java.lang.reflect.Field field : type.getDeclaredFields()) {
                String fieldType = field.getType().getName();
                assertFalse(fieldType.matches("^(view|data_access|interface_adapter|app|use_case)\\..*"));
            }
        }
        Path source = Paths.get("src/main/java/entity/TurnScheduler.java");
        String code = Files.readString(source);
        for (String outer : new String[]{"view", "data_access", "interface_adapter", "app", "use_case"}) {
            assertFalse(code.contains("import " + outer + "."));
        }
    }

    @Test void battleDelegatesTurnOrderRatherThanSortingIt() throws Exception {
        String code = Files.readString(Paths.get("src/main/java/entity/Battle.java"));
        assertTrue(code.contains("TurnScheduler"));
        assertFalse(code.contains("turnOrder.sort("));
    }
}
