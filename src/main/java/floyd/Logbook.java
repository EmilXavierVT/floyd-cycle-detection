package floyd;

import java.util.HashSet;
import java.util.Set;

public final class Logbook {
    private Logbook() { }

    public static boolean hasCycle(Room head) {
        // En ny logbog pr. søgning: tidligere kørsler må ikke påvirke svaret.
        Set<Room> visited = new HashSet<>();
        for (Room current = head; current != null; current = current.next()) {
            if (!visited.add(current)) {
                return true;
            }
        }
        return false;
    }
}
