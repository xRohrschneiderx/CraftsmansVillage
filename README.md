# Craftsman's Village

Forge-Mod fuer Minecraft 1.7.10 (Forge 10.13.4.1614), optimiert fuer GT New Horizons.
Fuegt den **Marktplatz** hinzu: ein Marktstand, ueber den man mit allen Haendlern im Umkreis handelt.
Der **Grosse Marktstand** (3x3x3) hat zusaetzlich Regale, ein Dach in zwei zufaelligen Farben und ist nach dem
Platzieren leer. Ein Haendler kommt per **Haendlernetz**, Soul Vial (Ender IO) oder goldenem Lasso (Extra Utilities)
ueber den Eingang in die Mitte; nur mit ihm wird dort gehandelt, und die Auslage passt sich ihm an
(Waren je Haendler: `trade/StallGoods.java`). Ein leeres Gefaess im Eingang holt ihn wieder heraus.
Das Haendlernetz ist deaktiviert, sobald Ender IO oder Extra Utilities installiert ist.

- Fruehere Namen: BetterTrading, Better Trading GTNH `bettertradinggtnh`, alte Welten werden automatisch uebernommen)
- Package: `com.bettertrading`
- Version: siehe `modVersion` in `gradle.properties`
- Jar: `build/libs/CraftsmansVillage-<Version>.jar`

## Ordnerstruktur
```
BetterTrading/
├─ docs/                         Modbeschreibung
├─ src/main/java/com/bettertrading/
│  ├─ BetterTrading.java         Hauptklasse (@Mod)
│  ├─ CommonProxy / ClientProxy  Registrierung pro Seite
│  ├─ Config.java                Konfiguration
│  ├─ GuiHandler.java            GUI-IDs
│  ├─ block/                     Marktplatz-Bloecke, Aufbau, Rezepte
│  ├─ client/                    GUI, Design (hell/dunkel), 3D-Modell, Renderer
│  ├─ compat/                    Anbindung an andere Mods (Et Futurum)
│  ├─ container/                 Handelslogik (Container, Handelsslots)
│  ├─ network/                   Pakete Server <-> Client
│  ├─ tile/                      TileEntity des Marktplatzes
│  └─ trade/                     Haendlersuche, Namen von Dorfbewohnern und Doerfern
├─ src/main/resources/
│  ├─ mcmod.info
│  └─ assets/bettertrading/lang/ Sprachdateien (de_DE, en_US)
├─ gradle.properties             Name, ID, Version
└─ build.gradle.kts, settings.gradle.kts, dependencies.gradle, repositories.gradle
```

## Neue Version bauen
1. `modVersion` in `gradle.properties` erhoehen.
2. `.\gradlew spotlessApply build`
3. Fertige Jar: `build/libs/CraftsmansVillage-<Version>.jar`
   (die Dateien `-dev` und `-sources` werden nicht im Spiel gebraucht)

## Voraussetzungen
- JDK 25 (Build); die Mod selbst wird als Java-8-Bytecode kompiliert.
- VS Code mit "Extension Pack for Java" und "Gradle for Java".

## Befehle
- `.\gradlew build` -> Jar in `build/libs/`
- `.\gradlew runClient` -> Testclient starten
- `.\gradlew runServer` -> Testserver starten
- `.\gradlew spotlessApply` -> Code formatieren (der Build prueft das Format)

## Optionale Mods
- **GregTech 5 Unofficial**: LV-Rezepte mit Stahl (Werkbank und Assembler) statt Vanilla-Rezept.
- **Et Futurum Requiem**: Laternen mit Et-Futurum-Textur und -Lichtstaerke.

## Autoren und Lizenz
Von **xRohrschneiderx**. Ideen und Beratung: **DragScorpion**.
Projektseite und Downloads: https://github.com/xRohrschneiderx/CraftsmansVillage

Du darfst die Mod und ihre Grafiken frei nutzen, veraendern und weitergeben. Bedingung: Verweise gut sichtbar auf die
Original-Mod "Craftsman's Village" (auch wenn du nur die Grafiken nutzt) und lege den Lizenztext bei.
Massgeblich ist der Text in [LICENSE](LICENSE); dort stehen auch die Autoren der Mods, die als Inspiration dienten.

NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
