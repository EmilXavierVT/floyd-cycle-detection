# Autopiloten der kører i ring

Programmet bygger stationen som en enkeltkædet liste. Hvert `Room`-objekt er en node med et navn og en `next`-reference. Floyd følger kun den rute, der kan nås fra `head`.

## 1. Kører autopiloten i ring?

Forbindelserne er `A → B → C → D → E → C`. F peger på `null` og er ikke nåelig fra A.

Begge markører starter i A. Den langsomme flytter ét rum pr. iteration, og den hurtige flytter to. Sammenligningen sker **efter flytningen**, fordi de to referencer allerede er ens ved start. Den oprindelige lighed beviser derfor ikke, at der er en ring.

| Iteration | Langsom | Hurtig |
| --- | --- | --- |
| Start | A | A |
| 1 | B | C |
| 2 | C | E |
| 3 | D | D |

Markørerne mødes i **D**, så ruten har en ring. De sammenlignes med `==`, som her afgør, om de peger på det samme nodeobjekt.

De fire billeder viser samme forløb i Java-visualiseringen:

- [Start: A og A](screenshots/01-detektion-trin-0.png)
- [Iteration 1: B og C](screenshots/02-detektion-trin-1.png)
- [Iteration 2: C og E](screenshots/03-detektion-trin-2.png)
- [Iteration 3: D og D](screenshots/04-detektion-trin-3.png)

![Mødet i D og de foregående iterationer](screenshots/04-detektion-trin-3.png)

## 2. Hvor starter ringen, og hvor lang er den?

Den ene markør flyttes tilbage til A, mens den anden bliver i D. Nu flytter begge ét rum ad gangen.

| Iteration | Fra start | Fra mødet |
| --- | --- | --- |
| Start | A | D |
| 1 | B | E |
| 2 | C | C |

De mødes i **C**, som er ringens indgang. Fra A til C er der to forbindelser, så **halelængden er 2**.

For at tælle ringens længde starter tælleren ved mødestedet D og følger forbindelserne, indtil den er tilbage ved D:

| Antal trin | Tæller |
| --- | --- |
| 0 | D |
| 1 | E |
| 2 | C |
| 3 | D |

En hel omgang kræver tre trin, så **ringlængden er 3**. Tælleren flyttes mindst én gang, før der sammenlignes. Dermed får en selvcyklus længden 1 og ikke 0.

[Indgangen i C](screenshots/05-indgang-c.png) og [den færdige længdetælling](screenshots/06-ringlaengde-3.png) er også gemt som billeder.

### Hvorfor finder nulstillingen indgangen?

Lad halelængden være μ og ringlængden λ. Når markørerne mødes, har den langsomme taget s trin og den hurtige 2s. Forskellen s er et helt antal omgange i ringen, altså et multiplum af λ.

Mødestedet ligger derfor `(s − μ) mod λ` trin fra indgangen. Hvis en markør fra mødestedet flyttes μ trin, ender den ved indgangen, fordi `s mod λ = 0`. En markør fra A når også indgangen efter μ trin. Derfor mødes de dér, når de flyttes med samme hastighed.

## 3. Når der er en udgang

Når E forbindes til F, bliver ruten `A → B → C → D → E → F → null`.

| Iteration | Langsom | Hurtig |
| --- | --- | --- |
| Start | A | A |
| 1 | B | C |
| 2 | C | E |
| 3 | D | null |

Der er ingen ring. Løkken kontrollerer `fast != null && fast.next() != null`, før den hurtige markør flyttes to trin. Det forhindrer, at programmet forsøger at læse `next` på `null`.

[Billedet med udgangen](screenshots/07-uden-ring.png) viser den afsluttede søgning. Resten af grænsetilfældene køres i konsoldemoen og er dækket af automatiske tests:

| Tilfælde | Resultat og forklaring |
| --- | --- |
| `head == null` | Ingen ring. Løkken starter ikke. |
| Ét rum peger på sig selv | Begge kommer tilbage til samme rum efter første flytning. Ringlængde 1 og halelængde 0. |
| To rum hedder begge X og ender i `null` | Ingen ring. Ens navne gør ikke objekterne til samme node. |
| Seks rum uden ring | Den hurtige ender ved `null` efter tre iterationer. |
| Fem rum uden ring | Den hurtige ender på sidste node efter to iterationer. Dens `next` er `null`, så løkken stopper. |

Uden ring returnerer analysen `meeting = null`, `entry = null`, `cycleLength = 0` og `tailLength = -1`. Her betyder −1, at halelængden til en ring ikke er defineret. En halelængde på 0 bruges, når en ring starter direkte ved `head`.

## 4. Logbog eller to markører?

Logbogsversionen besøger ét rum ad gangen og forsøger at lægge referencen i en `HashSet`. Hvis `add` returnerer `false`, er netop det nodeobjekt besøgt tidligere, og der er en ring. `Room` beholder `Object`-klassens identitetsbaserede `equals` og `hashCode`, så to rum med samme navn kan ligge i sættet samtidig. Sættet oprettes på ny ved hver søgning.

Benchmarken bygger 1.000.000 rum og forbinder det sidste rum til rum nummer 333.333, talt fra 0. Halelængden er derfor 333.333, og ringlængden er 666.667.

Begge metoder undersøger det samme spørgsmål: **Er der en ring?** Floyds efterfølgende beregning af indgang og længder indgår ikke. Inputtet er bygget inden tidtagningen, og ingen af metoderne gemmer visualiseringstrin under målingen.

Målingen er kørt på Java 17.0.16 med 512 MiB maksimal heap, to opvarmningskørsler og syv målinger pr. metode. Rækkefølgen skifter mellem målingerne. Resultaterne er medianer:

| Metode | Tid | Allokeret under søgningen | Tidskompleksitet | Ekstra plads |
| --- | ---: | ---: | --- | --- |
| Floyd | 5,032 ms | 0,000 MiB | O(n) | O(1) |
| HashSet | 81,122 ms | 46,519 MiB | Forventet O(n) | O(n) |

[Det gemte benchmarkoutput](../results/benchmark.md) angiver miljø og målebetingelser. Det kan gentages med:

```sh
java -Xms256m -Xmx512m -jar target/floyd-cycle-detection.jar --benchmark
```

`ThreadMXBean` måler heap-bytes, som den aktuelle tråd allokerer under et metodekald. Tallene er derfor ikke en måling af maksimal levende heap eller hele Java-processens hukommelse. Stationens noder og navne er fælles input og tælles ikke med her.

Floyd bruger et fast antal referencer og tællere, uanset hvor lang ruten er. Logbogen kan derimod skulle gemme alle n nodehenvisninger, inden en gentagelse findes. Det forklarer forskellen i ekstra plads. Den fulde Floyd-analyse er også O(n) i tid og O(1) i ekstra plads: de tre faser kræver tilsammen O(μ + λ) trin for en cyklisk rute.

I denne kørsel var Floyd hurtigst. Det er en konkret måling, ikke en garanti for alle maskiner og input. JVM-opvarmning, garbage collection og hash-tabellens omkostninger påvirker tiderne. Programmet er en enkel sammenlignende benchmark, ikke en JMH-mikrobenchmark.

Når visualiseringen samler alle trin i en liste, bruger selve trinlisten plads proportionalt med antal trin. Det er adskilt fra Floyds O(1)-analyse og er slået fra i benchmarken.

## 5. Hvad hvis B har to døre?

Floyd forudsætter, at hvert rum har **højst én bestemt efterfølger**. Så er der én fast sekvens at følge, og begge markører bevæger sig gennem den samme sekvens.

Hvis B både kan føre til C og F, har vi en forgrenet graf. `next` er ikke længere tilstrækkelig til at beskrive begge forbindelser, og markørerne kan vælge forskellige ruter. Et møde eller manglende møde langs én valgt rute afgør ikke, om andre forgreninger indeholder en ring. Floyd kan derfor ikke anvendes direkte til at undersøge hele den forgrenede station. En løsning skal i stedet undersøge forgreningerne som en graf; den er ikke implementeret her.

## Kørsel og aflevering

[README](../README.md) indeholder bygge- og kørevejledningen. Repoet indeholder Java-programmet, konsoldemoens output, den interaktive Swing-visning, syv eksporterede billeder, benchmarkresultatet og tests.

Opgavens kilde er [AvanceretProgrammeringE26](https://codeberg.org/signekongsgaard/AvanceretProgrammeringE26/src/branch/main/portfolio_exercises/algorithms/floydCycleDetection.md), og en kopi findes i [opgave.md](opgave.md).
