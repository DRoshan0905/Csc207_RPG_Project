package interface_adapter.items;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Tests when an item menu row counts as usable. */
class ItemRowTest {
    @Test
    void usableWhenItWorksOnSomeone() {
        assertTrue(new ItemRow("Potion", "", "x1", false, Set.of(2)).isUsable());
    }

    @Test
    void notUsableWhenItWorksOnNobody() {
        assertFalse(new ItemRow("Potion", "", "x1", false, Set.of()).isUsable());
    }
}
