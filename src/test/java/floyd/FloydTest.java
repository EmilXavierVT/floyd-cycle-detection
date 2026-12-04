package floyd;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FloydTest {
    @Test
    void findsMeetingEntryAndLengthsForAssignmentStation() {
        Stations.Station station = Stations.example(true);

        Floyd.Result result = Floyd.analyze(station.head());

        assertTrue(result.hasCycle());
        assertSame(station.rooms().get(3), result.meeting());
        assertSame(station.rooms().get(2), result.entry());
        assertEquals(3, result.cycleLength());
        assertEquals(2, result.tailLength());
        assertTrue(Floyd.hasCycle(station.head()));
        assertTrue(Logbook.hasCycle(station.head()));
    }

    @Test
    void showsTheActualPointerPositionsInAllThreePhases() {
        Stations.Station station = Stations.example(true);
        List<Floyd.Step> steps = new ArrayList<>();

        Floyd.analyze(station.head(), steps::add);

        assertEquals(List.of("A/A", "B/C", "C/E", "D/D"), positions(steps, Floyd.Phase.DETECTION));
        assertEquals(List.of("A/D", "B/E", "C/C"), positions(steps, Floyd.Phase.ENTRY));
        assertEquals(List.of("D/D", "D/E", "D/C", "D/D"), positions(steps, Floyd.Phase.LENGTH));
    }

    @Test
    void changingEToFRemovesTheCycleAndReachesNull() {
        Stations.Station station = Stations.example(true);
        station.rooms().get(4).setNext(station.rooms().get(5));
        List<Floyd.Step> steps = new ArrayList<>();

        Floyd.Result result = Floyd.analyze(station.head(), steps::add);

        assertNoCycle(result);
        assertFalse(Logbook.hasCycle(station.head()));
        assertEquals(List.of("A/A", "B/C", "C/E", "D/∅"), positions(steps, Floyd.Phase.DETECTION));
        assertTrue(steps.stream().allMatch(step -> step.phase() == Floyd.Phase.DETECTION));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2, 5, 6})
    void handlesEmptySingleOddAndEvenAcyclicRoutes(int size) {
        Room head = Stations.build(size, -1);

        assertFalse(Floyd.hasCycle(head));
        assertFalse(Logbook.hasCycle(head));
        assertNoCycle(Floyd.analyze(head));
    }

    @Test
    void oneRoomPointingToItselfHasLengthOneAndNoTail() {
        Room room = new Room("A");
        room.setNext(room);

        Floyd.Result result = Floyd.analyze(room);

        assertSame(room, result.meeting());
        assertSame(room, result.entry());
        assertEquals(1, result.cycleLength());
        assertEquals(0, result.tailLength());
        assertTrue(Logbook.hasCycle(room));
    }

    @Test
    void equalNamesDoNotMeanEqualNodes() {
        Room first = new Room("X");
        Room second = new Room("X");
        first.setNext(second);

        assertNotSame(first, second);
        assertFalse(Floyd.hasCycle(first));
        assertFalse(Logbook.hasCycle(first));
        assertNoCycle(Floyd.analyze(first));

        second.setNext(second);
        Floyd.Result result = Floyd.analyze(first);
        assertSame(second, result.entry());
        assertEquals(1, result.cycleLength());
        assertEquals(1, result.tailLength());
    }

    @ParameterizedTest
    @CsvSource({"2, 0", "2, 1", "3, 2", "17, 0", "17, 8", "17, 16", "101, 37"})
    void findsCyclesWithDifferentTailAndRingLengths(int size, int entryIndex) {
        Room head = Stations.build(size, entryIndex);
        Room expectedEntry = head;
        for (int i = 0; i < entryIndex; i++) expectedEntry = expectedEntry.next();

        Floyd.Result result = Floyd.analyze(head);

        assertSame(expectedEntry, result.entry());
        assertEquals(size - entryIndex, result.cycleLength());
        assertEquals(entryIndex, result.tailLength());
        assertTrue(Floyd.hasCycle(head));
        assertTrue(Logbook.hasCycle(head));
    }

    @Test
    void repeatedLogbookSearchesDoNotShareVisitedRooms() {
        Room head = Stations.build(6, -1);

        assertFalse(Logbook.hasCycle(head));
        assertFalse(Logbook.hasCycle(head));
        assertFalse(Logbook.hasCycle(null));
    }

    @Test
    void detectorsDoNotChangeTheStation() {
        Stations.Station station = Stations.example(true);
        List<Room> originalLinks = station.rooms().stream().map(Room::next).toList();

        Floyd.analyze(station.head());
        Logbook.hasCycle(station.head());

        for (int i = 0; i < station.rooms().size(); i++) {
            assertSame(originalLinks.get(i), station.rooms().get(i).next());
        }
    }

    @ParameterizedTest
    @CsvSource({"-1, -1", "0, 0", "4, -2", "4, 4"})
    void rejectsInvalidStationSizesAndEntryIndexes(int size, int entryIndex) {
        assertThrows(IllegalArgumentException.class, () -> Stations.build(size, entryIndex));
    }

    private List<String> positions(List<Floyd.Step> steps, Floyd.Phase phase) {
        return steps.stream().filter(step -> step.phase() == phase)
                .map(step -> name(step.first()) + "/" + name(step.second())).toList();
    }

    private String name(Room room) {
        return room == null ? "∅" : room.name();
    }

    private void assertNoCycle(Floyd.Result result) {
        assertFalse(result.hasCycle());
        assertNull(result.meeting());
        assertNull(result.entry());
        assertEquals(0, result.cycleLength());
        assertEquals(-1, result.tailLength());
    }
}
