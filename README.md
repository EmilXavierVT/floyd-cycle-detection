# Floyds cyklusdetektion

Portfolioopgaven **Autopiloten der kører i ring**, implementeret i Java 17. Programmet bruger Floyds algoritme til at finde et mødested, ringens indgang, ringens længde og halens længde i en enkeltkædet liste.

For stationen `A → B → C → D → E → C` er mødestedet **D**, indgangen **C**, ringlængden **3** og halelængden **2**. Rum F findes i stationen, men kan ikke nås fra A, før E forbindes til F.

## Byg og kør

Kræver Java 17 eller nyere og Maven.

```sh
mvn clean verify
java -jar target/floyd-cycle-detection.jar
```

Standardkørslen viser alle tre faser i konsollen, stationen med udgang og de krævede grænsetilfælde. [Det gemte konsoloutput](results/demo.txt) viser en fuld kørsel.

I IntelliJ åbnes projektet via `pom.xml`. Kør `floyd.Main`, eventuelt med `--gui` som programargument.

## Følg markørerne

```sh
java -jar target/floyd-cycle-detection.jar --gui
```

Brug **Næste trin** og **Forrige trin** til at følge markørerne gennem de tre faser. Dropdown-menuen skifter mellem `E → C` og `E → F`. Markør 1 er blå, og markør 2 er orange; tallene vises også på selve markørerne.

![Begge markører mødes i D](docs/screenshots/04-detektion-trin-3.png)

[Besvarelsen](docs/besvarelse.md) indeholder forklaringer, iterationstabeller og links til alle syv billeder. Billederne er eksporteret fra den samme Swing-komponent, som vinduet bruger.

```sh
java -jar target/floyd-cycle-detection.jar --screenshots
```

Kommandoen gendanner billederne i `docs/screenshots`. Den kan også køres uden et grafisk skrivebord. En anden mappe kan angives efter `--screenshots`.

## Benchmark

```sh
java -Xms256m -Xmx512m -jar target/floyd-cycle-detection.jar --benchmark
```

Standardindstillingerne er 1.000.000 rum, ringindgang ved indeks 333.333, to opvarmningskørsler og syv målinger pr. metode. Begge metoder måles på det samme input og svarer kun på, om der er en ring. Opbygningen af stationen og visualiseringen indgår ikke i målingen.

[Det gemte resultat](results/benchmark.md) indeholder medianerne og målebetingelserne. Hukommelseskolonnen viser allokerede heap-bytes under søgningen, målt med `ThreadMXBean`, sammen med en separat Big O-vurdering af ekstra plads.

Andre indstillinger kan angives i rækkefølgen **rum, ringindgang, opvarmning, målinger**:

```sh
java -jar target/floyd-cycle-detection.jar --benchmark 100000 25000 3 9
```

## Test og filer

```sh
mvn test
```

Der er 23 algoritmetests og tre Swing-tests af navigation og skift mellem stationerne. Swing-testene kører uden et åbent vindue.

| Fil | Indhold |
| --- | --- |
| [Floyd.java](src/main/java/floyd/Floyd.java) | De tre faser og valgfri registrering af trin |
| [Logbook.java](src/main/java/floyd/Logbook.java) | Cyklusdetektion med en ny `HashSet` pr. kørsel |
| [Room.java](src/main/java/floyd/Room.java) | En node med navn og én `next`-reference |
| [Stations.java](src/main/java/floyd/Stations.java) | Opgavens stationer og opbygning af store lister |
| [Benchmark.java](src/main/java/floyd/Benchmark.java) | Tids- og allokeringsmåling |
| [TraceView.java](src/main/java/floyd/TraceView.java) | Java-vindue og eksport af billeder |
| [docs/besvarelse.md](docs/besvarelse.md) | Besvarelse af opgave 1–5 |

Den [originale opgavebeskrivelse](docs/opgave.md) kommer fra [AvanceretProgrammeringE26 på Codeberg](https://codeberg.org/signekongsgaard/AvanceretProgrammeringE26/src/branch/main/portfolio_exercises/algorithms/floydCycleDetection.md).
