package ua.kpi.comsys.collections;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ActionHistoryManagerTest {

    @Test
    void constructorShouldThrowWhenCapacityIsZeroOrNegative() {
        assertThrows(IllegalArgumentException.class, () -> new ActionHistoryManager(0));
        assertThrows(IllegalArgumentException.class, () -> new ActionHistoryManager(-5));
    }

    @Test
    void performActionShouldThrowWhenActionIsNullOrBlank() {
        ActionHistoryManager manager = new ActionHistoryManager(3);

        assertThrows(IllegalArgumentException.class, () -> manager.performAction(null));
        assertThrows(IllegalArgumentException.class, () -> manager.performAction(""));
        assertThrows(IllegalArgumentException.class, () -> manager.performAction("   \t\n  "));
    }

    @Test
    void performActionAndEvictionShouldRespectMaxCapacity() {
        ActionHistoryManager manager = new ActionHistoryManager(3);

        manager.performAction("Action 1");
        manager.performAction("Action 2");
        manager.performAction("Action 3");
        assertEquals(3, manager.getHistorySize());
        assertEquals(List.of("Action 3", "Action 2", "Action 1"), manager.getHistory());

        manager.performAction("Action 4");
        assertEquals(3, manager.getHistorySize());
        assertEquals(List.of("Action 4", "Action 3", "Action 2"), manager.getHistory());
    }

    @Test
    void undoShouldReturnAndRemoveLatestActionOrReturnNullWhenEmpty() {
        ActionHistoryManager manager = new ActionHistoryManager(2);
        assertNull(manager.undo());

        manager.performAction("First");
        manager.performAction("Second");

        assertEquals("Second", manager.undo());
        assertEquals(1, manager.getHistorySize());
        assertEquals("First", manager.undo());
        assertEquals(0, manager.getHistorySize());
        assertNull(manager.undo());
    }

    @Test
    void peekRecentActionShouldNotRemoveElement() {
        ActionHistoryManager manager = new ActionHistoryManager(2);
        assertNull(manager.peekRecentAction());

        manager.performAction("Edit text");
        assertEquals("Edit text", manager.peekRecentAction());
        assertEquals(1, manager.getHistorySize());
    }

    @Test
    void getHistoryShouldReturnUnmodifiableCopyFromNewestToOldest() {
        ActionHistoryManager manager = new ActionHistoryManager(3);
        assertTrue(manager.getHistory().isEmpty());

        manager.performAction("A");
        manager.performAction("B");

        List<String> snapshot = manager.getHistory();
        assertEquals(List.of("B", "A"), snapshot);
        assertThrows(UnsupportedOperationException.class, () -> snapshot.add("C"));
        assertEquals(2, manager.getHistorySize());
    }

    @Test
    void clearShouldRemoveAllActions() {
        ActionHistoryManager manager = new ActionHistoryManager(3);
        manager.performAction("A");
        manager.performAction("B");

        manager.clear();
        assertEquals(0, manager.getHistorySize());
        assertNull(manager.peekRecentAction());
        assertTrue(manager.getHistory().isEmpty());
    }
}