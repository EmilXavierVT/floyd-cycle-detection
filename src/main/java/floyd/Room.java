package floyd;

import java.util.Objects;

/** En node med én fast forbindelse. To rum med samme navn er stadig forskellige noder. */
public final class Room {
    private final String name;
    private Room next;

    public Room(String name) {
        this.name = Objects.requireNonNull(name);
    }

    public String name() {
        return name;
    }

    public Room next() {
        return next;
    }

    public void setNext(Room next) {
        this.next = next;
    }

    // Object.equals og hashCode bevares, så HashSet sammenligner nodeidentitet.
}
