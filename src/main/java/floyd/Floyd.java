package floyd;

import java.util.function.Consumer;

public final class Floyd {
    public enum Phase {
        DETECTION("1 · Find et møde", "Langsom", "Hurtig"),
        ENTRY("2 · Find ringens indgang", "Fra start", "Fra mødet"),
        LENGTH("3 · Mål ringens længde", "Mødested", "Tæller");

        private final String title;
        private final String firstLabel;
        private final String secondLabel;

        Phase(String title, String firstLabel, String secondLabel) {
            this.title = title;
            this.firstLabel = firstLabel;
            this.secondLabel = secondLabel;
        }

        public String title() { return title; }
        public String firstLabel() { return firstLabel; }
        public String secondLabel() { return secondLabel; }
    }

    public record Step(Phase phase, int iteration, Room first, Room second, String note) { }

    /** Uden ring: meeting og entry er null, cycleLength er 0, tailLength er -1. */
    public record Result(Room meeting, Room entry, int cycleLength, int tailLength) {
        public boolean hasCycle() { return meeting != null; }
    }

    private Floyd() { }

    public static boolean hasCycle(Room head) {
        return findMeeting(head, null) != null;
    }

    /** Analysen alene bruger O(1) ekstra plads. */
    public static Result analyze(Room head) {
        return analyze(head, null);
    }

    /** En modtager kan vise trinene. Opsamling af trinene kræver ekstra plads. */
    public static Result analyze(Room head, Consumer<Step> observer) {
        Room meeting = findMeeting(head, observer);
        if (meeting == null) {
            return new Result(null, null, 0, -1);
        }

        Room fromHead = head;
        Room fromMeeting = meeting;
        int tailLength = 0;
        emit(observer, Phase.ENTRY, 0, fromHead, fromMeeting,
                fromHead == fromMeeting ? "Indgangen er fundet" : "Første markør sættes tilbage til start");
        while (fromHead != fromMeeting) {
            fromHead = fromHead.next();
            fromMeeting = fromMeeting.next();
            tailLength++;
            emit(observer, Phase.ENTRY, tailLength, fromHead, fromMeeting,
                    fromHead == fromMeeting ? "Indgangen er fundet" : "Begge flytter ét rum");
        }

        Room counter = meeting;
        int cycleLength = 0;
        emit(observer, Phase.LENGTH, 0, meeting, counter, "Tælleren starter ved mødestedet");
        do {
            counter = counter.next();
            cycleLength++;
            emit(observer, Phase.LENGTH, cycleLength, meeting, counter,
                    counter == meeting ? "Tilbage ved mødestedet" : "Tælleren flytter ét rum");
        } while (counter != meeting);

        return new Result(meeting, fromHead, cycleLength, tailLength);
    }

    private static Room findMeeting(Room head, Consumer<Step> observer) {
        Room slow = head;
        Room fast = head;
        int iteration = 0;
        emit(observer, Phase.DETECTION, 0, slow, fast, "Start: lighed her er ikke et bevis på en ring");

        while (fast != null && fast.next() != null) {
            slow = slow.next();
            fast = fast.next().next();
            iteration++;
            // Sammenlign efter flytningen og efter nodeidentitet, ikke navn.
            emit(observer, Phase.DETECTION, iteration, slow, fast,
                    slow == fast ? "Markørerne mødes" : "Langsom flytter ét rum, hurtig to");
            if (slow == fast) {
                return slow;
            }
        }
        return null;
    }

    private static void emit(Consumer<Step> observer, Phase phase, int iteration,
                             Room first, Room second, String note) {
        if (observer != null) {
            observer.accept(new Step(phase, iteration, first, second, note));
        }
    }
}
