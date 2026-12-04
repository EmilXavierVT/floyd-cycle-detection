package floyd;

import java.util.List;

public final class Stations {
    public record Station(String title, Room head, List<Room> rooms) {
        public Station {
            rooms = List.copyOf(rooms);
        }

        public String label(Room room) {
            if (room == null) return "∅";
            long sameNames = rooms.stream().filter(r -> r.name().equals(room.name())).count();
            return sameNames > 1 ? room.name() + "#" + (rooms.indexOf(room) + 1) : room.name();
        }
    }

    private Stations() { }

    /** F er med i stationen, men kan ikke nås fra A, når E peger på C. */
    public static Station example(boolean cycle) {
        Room a = new Room("A");
        Room b = new Room("B");
        Room c = new Room("C");
        Room d = new Room("D");
        Room e = new Room("E");
        Room f = new Room("F");
        a.setNext(b);
        b.setNext(c);
        c.setNext(d);
        d.setNext(e);
        e.setNext(cycle ? c : f);
        return new Station(cycle ? "Opgave 1 · E → C" : "Opgave 3 · E → F", a,
                List.of(a, b, c, d, e, f));
    }

    /** Bygger inputtet uden et ekstra array med alle noder. -1 betyder ingen ring. */
    public static Room build(int size, int cycleStart) {
        if (size < 0 || cycleStart < -1 || cycleStart >= size) {
            throw new IllegalArgumentException("Kræver size >= 0 og -1 <= cycleStart < size");
        }
        Room head = null;
        Room previous = null;
        Room entry = null;
        for (int i = 0; i < size; i++) {
            Room room = new Room(Integer.toString(i));
            if (head == null) head = room;
            if (previous != null) previous.setNext(room);
            if (i == cycleStart) entry = room;
            previous = room;
        }
        if (previous != null) previous.setNext(entry);
        return head;
    }
}
