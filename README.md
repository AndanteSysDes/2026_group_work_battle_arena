# Battle Arena

Ett gruppprojekt i kursen Java objektorienterad programmering på Nackademin.

Battle Arena är ett textbaserat stridsspel för konsolen. Du väljer en karaktär och slåss mot datorn. När striden är slut sparas resultatet på en server, och du kan titta på tidigare matcher i spelhistoriken.

## Karaktärer

| Karaktär | Max HP | Vanlig attack | Specialförmåga |
|----------|--------|---------------|----------------|
| Warrior  | 120    | 5–15 skada    | **Defence**: halverar skadan från nästa attack mot dig |
| Mage     | 90     | 3–13 skada    | **Heal**: ger dig 15 HP tillbaka (aldrig mer än max HP) |
| Ranger   | 105    | 7–17 skada    | **Precise shot**: gör 12–20 skada |

## Så spelar man

1. Välj **1** i huvudmenyn för att starta ett spel.
2. Skriv ditt namn och välj karaktär. Datorn får en slumpad karaktär.
3. Spelet slumpar vem som börjar i varje runda.
4. När det är din tur väljer du **1** för vanlig attack eller **2** för specialförmåga. Specialförmågan går bara att använda en gång per strid.
5. Den som först når 0 HP har förlorat.
6. Resultatet visas och skickas till servern för att sparas.
   Välj **2** i huvudmenyn för att se spelhistoriken, eller **0** för att avsluta.

## Starta programmet

Du behöver Java 25 och Maven.

1. Bygg projektet:
```
mvn compile
```

2. Starta **servern** först. Den lyssnar på port 8080:
```
java -cp target/classes server.Server
```

3. Starta **spelet** i en annan terminal:
```
java -cp target/classes Main
```

Du kan också köra `Server` och `Main` direkt från din utvecklingsmiljö (IDE). Om servern inte är igång går spelet att spela, men resultatet kan inte sparas och historiken kan inte visas.

## Projektets struktur

```
src/main/java
├── Main.java                  Menyn och programmets start
├── model/                     Karaktärerna
│   ├── Fighter.java           Gemensam grundklass (HP, attack, ta skada)
│   ├── Warrior, Mage, Ranger  De tre karaktärerna
│   ├── FighterType.java       Fasta värden för varje karaktär
│   ├── ActionType.java        Vanlig attack och specialförmågor
│   └── SpecialAbility.java    Gränssnitt för specialförmågor
├── game/                      Spelets logik
│   ├── Game.java              Sätter upp, startar och avslutar ett spel
│   ├── BattleService.java     Själva striden, runda för runda
│   ├── Player, HumanPlayer, AutoPlayer
│   ├── BattleResult.java      Håller resultatet av en match
│   └── BattleResultConverter  Gör om resultat till text och tillbaka
├── client/Client.java         Pratar med servern
└── server/                    Servern
    ├── Server.java            Tar emot anslutningar
    ├── ClientHandler.java     Hanterar en klient i en egen tråd
    └── FileIO.java            Sparar och läser resultat i filen save.txt
 
src/test/java                  JUnit-tester
```

## Hur Client och Server pratar

Klienten och servern skickar textrader till varandra över en socket (port 8080). Klienten öppnar en ny anslutning för varje förfrågan, och servern stänger den när den har svarat.

- **SAVE**: klienten skickar en enda rad med kommandot och resultatet, åtskilda av `#`, till exempel `SAVE#Anna,Warrior,Mage,Anna,7`. Resultatet består av namn, din karaktär, datorns karaktär, vinnare och antal rundor. Servern kontrollerar datan, sparar den och svarar om det gick bra.
- **LOAD**: klienten skickar `LOAD`. Servern svarar med alla sparade resultat på en rad, där varje resultat avslutas med `:`.
  Servern använder en trådpool med 10 trådar, så flera klienter kan vara anslutna samtidigt. Resultaten sparas i filen `save.txt`, som inte ingår i Git. `FileIO` är trådsäker (`synchronized`), så två klienter kan inte skriva i filen på samma gång.

## Tester

Kör alla tester med:

```
mvn test
```

Testerna täcker bland annat:

- karaktärernas HP och attackintervall, och att HP aldrig går under 0
- Warriors Defence (gäller bara en attack) och Mages Heal (aldrig mer än max HP)
- `Player`, `AutoPlayer`, `BattleService` och `Game`
- att resultat kan omvandlas till text och tillbaka (`BattleResultConverter`)
- `Client` och `FileIO`

## Krav

- Java 25
- Maven

## Kom igång

Öppna en terminal i projektmappen och bygg projektet:

```bash
mvn package
```

Starta servern i en terminal:

```bash
java -cp target/classes server.Server
```

Starta spelet i en annan terminal:

```bash
java -cp target/classes Main
```

Servern behöver vara igång för att spara matcher och visa spelhistoriken. Resultaten sparas i filen `save.txt`.
