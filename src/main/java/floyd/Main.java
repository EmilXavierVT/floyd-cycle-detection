package floyd;

import java.awt.GraphicsEnvironment;
import java.nio.file.Path;

public final class Main {
    private Main() { }

    public static void main(String[] args) throws Exception {
        String command = args.length == 0 ? "--demo" : args[0];
        switch (command) {
            case "--demo" -> {
                requireAtMost(args, 1);
                demo();
            }
            case "--gui" -> {
                requireAtMost(args, 1);
                if (GraphicsEnvironment.isHeadless()) {
                    throw new IllegalStateException("GUI kræver et grafisk skrivebord. Brug --demo eller --screenshots her.");
                }
                TraceView.open();
            }
            case "--screenshots" -> {
                requireAtMost(args, 2);
                System.setProperty("java.awt.headless", "true");
                Path directory = Path.of(args.length > 1 ? args[1] : "docs/screenshots");
                TraceView.exportScreenshots(directory);
                System.out.println("Eksporterede syv visninger til " + directory.toAbsolutePath());
            }
            case "--benchmark" -> {
                requireAtMost(args, 5);
                int size = number(args, 1, 1_000_000);
                Benchmark.run(size, number(args, 2, size / 3), number(args, 3, 2), number(args, 4, 7));
            }
            case "--help", "-h" -> help();
            default -> throw new IllegalArgumentException("Ukendt argument: " + command + ". Brug --help.");
        }
    }

    private static void demo() {
        printStation(Stations.example(true));
        printStation(Stations.example(false));
        System.out.println("GRÆNSETILFÆLDE");
        printCase("Tom rute", null);
        Room self = new Room("A");
        self.setNext(self);
        printCase("Ét rum med selvcyklus", self);
        Room first = new Room("X");
        Room second = new Room("X");
        first.setNext(second);
        printCase("To forskellige rum med navnet X", first);
        printCase("Seks rum uden ring (lige)", Stations.build(6, -1));
        printCase("Fem rum uden ring (ulige)", Stations.build(5, -1));
    }

    private static void printStation(Stations.Station station) {
        System.out.println(station.title());
        System.out.println("Rum → næste rum");
        for (Room room : station.rooms()) {
            System.out.println(station.label(room) + " → " + station.label(room.next()));
        }
        Floyd.Phase[] current = {null};
        Floyd.Result result = Floyd.analyze(station.head(), step -> {
            if (current[0] != step.phase()) {
                current[0] = step.phase();
                System.out.println("\n" + step.phase().title());
                System.out.printf("%-10s %-13s %-13s %s%n", "Iteration", step.phase().firstLabel(), step.phase().secondLabel(), "Hændelse");
            }
            String iteration = step.iteration() == 0 ? "Start" : Integer.toString(step.iteration());
            System.out.printf("%-10s %-13s %-13s %s%n", iteration, station.label(step.first()),
                    station.label(step.second()), step.note());
        });
        if (result.hasCycle()) {
            System.out.printf("%nMødested: %s. Indgang: %s. Ringlængde: %d. Halelængde: %d.%n",
                    station.label(result.meeting()), station.label(result.entry()), result.cycleLength(), result.tailLength());
        } else {
            System.out.println("\nIngen ring: den hurtige markør kan ikke tage to skridt mere.");
        }
        System.out.println("HashSet finder ring: " + yesNo(Logbook.hasCycle(station.head())) + "\n");
    }

    private static void printCase(String name, Room head) {
        Floyd.Result result = Floyd.analyze(head);
        System.out.printf("%s: Floyd=%s, HashSet=%s, ringlængde=%d, halelængde=%d.%n", name,
                yesNo(result.hasCycle()), yesNo(Logbook.hasCycle(head)), result.cycleLength(), result.tailLength());
    }

    private static String yesNo(boolean value) { return value ? "ja" : "nej"; }

    private static int number(String[] args, int index, int fallback) {
        return index < args.length ? Integer.parseInt(args[index]) : fallback;
    }

    private static void requireAtMost(String[] args, int count) {
        if (args.length > count) throw new IllegalArgumentException("For mange argumenter. Brug --help.");
    }

    private static void help() {
        System.out.println("""
                java -jar target/floyd-cycle-detection.jar [kommando]

                  --demo                         Vis begge stationer og grænsetilfældene (standard)
                  --gui                          Åbn den interaktive Java-visualisering
                  --screenshots [mappe]           Eksportér syv billeder (standard: docs/screenshots)
                  --benchmark [rum indgang opvarmning målinger]
                                                 Standard: 1000000 333333 2 7
                  --help                         Vis denne vejledning
                """);
    }
}
