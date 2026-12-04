package floyd;

import java.lang.management.ManagementFactory;
import java.util.Arrays;
import java.util.Locale;
import java.util.function.BooleanSupplier;

/** En lille sammenlignende måling; ikke en erstatning for en JMH-mikrobenchmark. */
public final class Benchmark {
    private static volatile boolean blackhole;

    private record Sample(long nanos, long allocatedBytes) { }

    private Benchmark() { }

    public static void run(int size, int entry, int warmups, int runs) {
        if (size <= 0 || entry < 0 || entry >= size || warmups < 0 || runs < 1) {
            throw new IllegalArgumentException("Kræver en ikke-tom cyklisk rute, warmups >= 0 og runs >= 1");
        }
        Room head = Stations.build(size, entry);
        BooleanSupplier floyd = () -> Floyd.hasCycle(head);
        BooleanSupplier logbook = () -> Logbook.hasCycle(head);
        com.sun.management.ThreadMXBean allocations = allocationMeter();

        for (int i = 0; i < warmups; i++) {
            measure(floyd, allocations);
            measure(logbook, allocations);
        }
        Sample[] floydSamples = new Sample[runs];
        Sample[] logbookSamples = new Sample[runs];
        for (int i = 0; i < runs; i++) {
            // Skift rækkefølge for at mindske fordelen ved altid at komme først.
            if (i % 2 == 0) {
                floydSamples[i] = measure(floyd, allocations);
                logbookSamples[i] = measure(logbook, allocations);
            } else {
                logbookSamples[i] = measure(logbook, allocations);
                floydSamples[i] = measure(floyd, allocations);
            }
        }

        System.out.println("# Benchmark: Floyd og HashSet\n");
        System.out.printf("- Rum: %d; ringindgang: %d; ringlængde: %d.%n", size, entry, size - entry);
        System.out.printf("- Opvarmning: %d kørsler pr. metode; målinger: %d pr. metode.%n", warmups, runs);
        System.out.printf("- Java: %s (%s).%n", System.getProperty("java.version"), System.getProperty("java.vendor"));
        System.out.printf("- System: %s %s, %s.%n", System.getProperty("os.name"),
                System.getProperty("os.version"), System.getProperty("os.arch"));
        System.out.printf(Locale.ROOT, "- Maksimal Java-heap: %.0f MiB.%n%n",
                Runtime.getRuntime().maxMemory() / 1048576.0);
        System.out.println("| Metode | Median tid (ms) | Median allokeret (MiB) | Tid | Ekstra plads |");
        System.out.println("| --- | ---: | ---: | --- | --- |");
        printRow("Floyd", floydSamples, "O(1)");
        printRow("HashSet", logbookSamples, "O(n)");
        System.out.println("\nBegge metoder svarer kun på, om der er en ring. Opbygningen af inputtet er uden for målingen.");
        System.out.println("Allokering måles på den aktuelle tråd med ThreadMXBean. Det er oprettede heap-bytes, ikke maksimal levende heap eller hele processens hukommelse.");
        System.out.println("Floyd gemmer ingen trin i denne måling. HashSet er lokal og oprettes på ny i hver kørsel. HashSet-tiden er forventet O(n).");
        System.out.println("Tiderne afhænger af blandt andet JVM-opvarmning, GC og maskinen. Kør igen ved behov; forholdet er ikke en generel garanti.");
    }

    private static Sample measure(BooleanSupplier detector, com.sun.management.ThreadMXBean meter) {
        long thread = Thread.currentThread().getId();
        long beforeBytes = meter == null ? -1 : meter.getThreadAllocatedBytes(thread);
        long start = System.nanoTime();
        boolean found = detector.getAsBoolean();
        long elapsed = System.nanoTime() - start;
        long bytes = meter == null ? -1 : meter.getThreadAllocatedBytes(thread) - beforeBytes;
        blackhole = found;
        if (!found) throw new IllegalStateException("Benchmark-ruten skal have en ring");
        return new Sample(elapsed, bytes);
    }

    private static com.sun.management.ThreadMXBean allocationMeter() {
        var bean = ManagementFactory.getThreadMXBean();
        if (bean instanceof com.sun.management.ThreadMXBean meter
                && meter.isThreadAllocatedMemorySupported()) {
            if (!meter.isThreadAllocatedMemoryEnabled()) meter.setThreadAllocatedMemoryEnabled(true);
            return meter;
        }
        return null;
    }

    private static void printRow(String name, Sample[] samples, String space) {
        double millis = median(Arrays.stream(samples).mapToLong(Sample::nanos).toArray()) / 1_000_000.0;
        long bytes = median(Arrays.stream(samples).mapToLong(Sample::allocatedBytes).toArray());
        String memory = bytes < 0 ? "ikke understøttet" : String.format(Locale.ROOT, "%.3f", bytes / 1048576.0);
        System.out.printf(Locale.ROOT, "| %s | %.3f | %s | O(n) | %s |%n", name, millis, memory, space);
    }

    private static long median(long[] values) {
        Arrays.sort(values);
        int middle = values.length / 2;
        return values.length % 2 == 1 ? values[middle] : values[middle - 1] + (values[middle] - values[middle - 1]) / 2;
    }
}
