# GAG – Godzilla & King Ghidorah (2019) für Minecraft 1.21.11 (Fabric)

Riesiger Godzilla im Stil von *Godzilla: King of the Monsters* (2019): ca. 70 Blöcke hoch,
detailliertes Modell mit Rückenplatten, Zähnen und Krallen, Gebrüll, Atemstrahl und mehr.

## Bauen
1. JDK 21 installieren.
2. Im Projektordner: `./gradlew build` (Windows: `gradlew.bat build`)
3. Die Mod liegt danach in `build/libs/gag-1.0.0.jar` (nicht die `-sources.jar`).
4. Mit **Fabric Loader 0.20.1+** und **Fabric API 0.141.6+1.21.11** in den `mods`-Ordner.
Zum Testen direkt: `./gradlew runClient`

## Befehle
| Befehl | Wirkung |
|---|---|
| `/godzilla spawn` | Godzilla 80 Blöcke vor dir, mit Warnung + Alarm |
| `/godzilla arrive` | Godzilla steigt in ~90-150 Blöcken Entfernung aus dem Meer (Warnung + Alarm) |
| `/godzilla alert` | Nur die Warnung "WARNING TO ALL CITIZENS – GODZILLA HAS ARRIVED" |
| `/godzilla ability <roar\|atomic_breath\|tail_whip\|claw\|bite\|stomp>` | Nächster Godzilla setzt die Fähigkeit sofort ein |
| `/godzilla destruction <true\|false>` | Blockzerstörung an/aus |
| `/godzilla random <true\|false>` | Zufälliges Auftauchen aus dem Meer an/aus (ca. alle 25 Min.) |
| `/godzilla remove` | Alle Godzillas entfernen |
| `/summon gag:godzilla` | Normales Spawnen (ohne Alarm) |
| `/minusone spawn` | **Godzilla Minus One** (2023) 110 Blöcke vor dir, mit Warnung + Alarm |
| `/minusone nuke` | Minus One greift dich sofort mit dem Nuklear-Strahl an (Atomexplosion, Vorsicht!) |
| `/minusone reborn` | Direkt die wiedergeborene Form (Minus One 2026) |
| `/minusone revive` | Der nächste tote Minus One steht sofort auf (statt nach 2 Minuten) |
| `/minusone remove` | Alle Godzilla Minus One entfernen |
| `/summon gag:godzilla_minus_one` | Normales Spawnen (ohne Alarm) |
| `/godzilla ability nuclear_breath` | Nächster Godzilla (jeder Typ) feuert den Nuklear-Strahl |
| `/ghidorah spawn` | King Ghidorah 90 Blöcke vor dir, hoch in der Luft (mit Warnung + Alarm) |
| `/ghidorah fight` | **Godzilla gegen King Ghidorah**: beide erscheinen und kämpfen sofort |
| `/ghidorah ability <screech\|gravity_beam\|wing_blast\|bite\|tail_whip>` | Nächster Ghidorah setzt die Fähigkeit sofort ein |
| `/ghidorah remove` | Alle King Ghidorahs entfernen |
| `/summon gag:king_ghidorah` | Normales Spawnen (ohne Alarm) |

Hinweis: Die Befehle sind nicht auf OPs beschränkt. Für Server bitte selbst absichern.

## Fähigkeiten
- **Atomstrahl**: Rückenplatten leuchten blau, Aufladen, dann blauer Strahl mit Einschlag-Explosionen
- **Gebrüll** mit Schockwelle, **Schwanzschlag** (Drehung), **Krallenhieb**, **Biss**, **Stampfer**
- Schritte mit Bodenerschütterung, zertrampelt Mobs, zerstört Blöcke beim Laufen
- Watet durch Wasser, taucht aus dem Meer auf

## Godzilla Minus One
- Eigenes Modell: massiger, brutaler Körper, vernarbte Haut (Keloide), spitze gestufte Rückenplatten, großes Gebiss
- **Nuklear-Atemstrahl**: Die Rückenplatten klappen nacheinander vom Schwanz zum Kopf nach hinten und springen
  wieder auf, die Platten glühen, dann feuert er einen dicken blauweißen Strahl **auf den Boden** (er zielt auf
  die Füße des Ziels). Etwa eine Sekunde nach Feuerbeginn zündet am Bodentreffer die **Atomexplosion**:
  Feuerball, Pilzwolke, Druckwelle, ein Krater mit Radius ca. 55 Blöcken und eine Druckwelle, die im Umkreis
  von 100 Blöcken **alles über Bodenhöhe wegfegt** (Bäume, Häuser, Hügel). Tödlicher Schaden im Umkreis von
  140 Blöcken. Danach lädt er lange nach (ca. 20 Sekunden).
- Der Krater verschwindet mit `/godzilla destruction false` (dann bleiben nur Schaden und Effekte).
- Sonst gleiche Fähigkeiten wie Godzilla (Gebrüll, Schwanz, Krallen, Biss, Stampfer), kämpft auch gegen Ghidorah.
- **Tod und Wiedergeburt**: Stirbt er, kippt er um und der Körper bleibt liegen. Blaue Strahlen schießen aus dem
  Körper, Rauch steigt aus dem Kopf, die Haut glüht blau. Die Strahlen werden über 2 Minuten länger und dicker,
  zuletzt schlagen Blitze ein. Dann steht er als **Minus One 2026** wieder auf: größer (Skalierung 12), mehr
  Leben (1800) und Schaden, dazu das detailreichere Aussehen (Bronze-Schuppen, Kopfspitze, Schulterdornen,
  dornige Rückenplatten, Halsplatten, lange Krallen). Das passiert nach jedem Tod wieder.
- Zum Testen: `/kill @e[type=gag:godzilla_minus_one]` und dann `/minusone revive`.

## King Ghidorah
- Fliegt (Flügelschlag, Kreisen um das Ziel, Sturzflug), drei Köpfe auf langen Hälsen, zwei Schwänze
- **Gravitationsstrahlen**: alle drei Köpfe feuern goldene Blitze mit Einschlägen und echten Blitz-Effekten
- **Flügelstoß** (Druckwelle), **Biss** (drei Köpfe nacheinander), **Schwanzschlag**, **Kreischen**
- Godzilla und Ghidorah greifen einander automatisch an. Ist Godzilla in der Welt, erscheint
  Ghidorah ab und zu von selbst am Himmel und der Kampf beginnt (`/godzilla random false` schaltet das aus).
- Beide Kaiju werden nicht von Rückstoß bewegt, Godzillas Atemstrahl trifft auch fliegende Ziele.

## Strahl-Effekte
Atomstrahl und Blitze bestehen aus echten, leuchtenden Block-Displays (`fx/`-Paket): Godzilla hat einen
dicken blauweißen Strahl mit Kern und eine Energiekugel im Maul, Ghidorah feuert drei zackige goldene
Blitze, die ständig neu flackern. Die Größe richtet sich nach `SCALE`. Die Effekte benutzen die
Befehle `summon`/`data merge` (Tag `gag_fx`); bleibt nach einem Absturz ein Effekt übrig:
`/kill @e[tag=gag_fx]`.

## Anpassen
- Größe: `Godzilla.SCALE` / `KingGhidorah.SCALE` (max. 16)
- Lebenspunkte/Tempo: `createAttributes()` in derselben Datei
- Sounds: eigene `.ogg` (Mono!) in `assets/gag/sounds/godzilla/` mit gleichem Namen ersetzen.
  Die mitgelieferten Sounds sind selbst synthetisiert (Platzhalter).
- Texturen: `assets/gag/textures/entity/godzilla.png` (normal) und `godzilla_charged.png` (Strahl)
- `tools/` enthält die Skripte, die Modell, Texturen und Sounds erzeugt haben.
