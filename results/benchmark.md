# Benchmark: Floyd og HashSet

- Rum: 1000000; ringindgang: 333333; ringlængde: 666667.
- Opvarmning: 2 kørsler pr. metode; målinger: 7 pr. metode.
- Java: 17.0.16 (Amazon.com Inc.).
- System: Mac OS X 27.0.1, aarch64.
- Maksimal Java-heap: 512 MiB.

| Metode | Median tid (ms) | Median allokeret (MiB) | Tid | Ekstra plads |
| --- | ---: | ---: | --- | --- |
| Floyd | 5.032 | 0.000 | O(n) | O(1) |
| HashSet | 81.122 | 46.519 | O(n) | O(n) |

Begge metoder svarer kun på, om der er en ring. Opbygningen af inputtet er uden for målingen.
Allokering måles på den aktuelle tråd med ThreadMXBean. Det er oprettede heap-bytes, ikke maksimal levende heap eller hele processens hukommelse.
Floyd gemmer ingen trin i denne måling. HashSet er lokal og oprettes på ny i hver kørsel. HashSet-tiden er forventet O(n).
Tiderne afhænger af blandt andet JVM-opvarmning, GC og maskinen. Kør igen ved behov; forholdet er ikke en generel garanti.
