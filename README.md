# Casita – Voice-Skin für Kiosk Satellite

*English: [README.en.md](README.en.md)*

Ein Plugin für [Kiosk Satellite](https://github.com/jxlarrea/kiosk-satellite), das den Sprachassistenten als
animiertes Haus namens Casita zeigt. Es sieht aus wie das Häuschen der ESP32-S3-Box, dem es auch seinen Namen
verdankt, und zeigt wie der eingebaute Skin
**Nur Stimme** (*Voice Only*) keinen Text, nur die Figur: im Vollbild so groß, wie der Bildschirm erlaubt, angedockt
als kleine Karte am unteren Rand.

Casita bewegt beim Sprechen den Mund zur Antwort und macht zu jedem Schritt eine passende Geste. Dazu bringt
das Plugin einen [Bildschirmschoner](#bildschirmschoner) mit, in dem Casita tagsüber unter der Sonne und nachts
unter Sternen schwebt, zwischendurch kleine Auftritte hat und auf Wunsch das [Wetter](#wetter) zeigt und mitfühlt.

![Casita beim Sprechen](assets/voice-skin.webp)

## Was Casita macht

| Zustand von Voice Satellite | Casita |
| --- | --- |
| Aufwachen (Wake Word) | hüpft hoch: duckt sich, streckt sich im Sprung, landet gestaucht |
| Zuhören (`listening`) | große Augen, Lächeln, neigt ein „Ohr“ zur Seite; Schallwellen links und rechts und Casita als Ganzes pulsieren mit deiner Stimme. Bei einer Rückfrage des Assistenten (etwa „Soll ich dir mehr dazu erzählen?“) horcht es sichtbar auf, sobald Voice Satellite wieder zuhört: ein kleiner Hüpfer, das „Ohr“ zuckt zur Seite, die Augen werden kurz größer, und die Schallwellen sind sofort da. Erst dann hört das Mikrofon deine Antwort |
| Nachdenken (`processing`) | schaut nach oben rechts, macht „hmm“, wiegt sich langsam; drei Denkblasen steigen nacheinander aus dem Dach |
| Sprechen (`responding`) | der Mund öffnet sich mit jeder Silbe der Antwort und wechselt zwischen breit und rund; nickt bei Betonungen, wiegt sich und federt mit. Beginnt, sobald die Antwort am Pegel zu hören ist, auch wenn Kiosk Satellite noch `processing` meldet |
| Ruhig, Overlay sichtbar (`idle`, z. B. Vorschau oder nachklingende Antwort) | atmet, lächelt, lässt die Augen wandern |
| Voice Satellite ist aus (z. B. Vorschau bei ausgeschaltetem Voice Satellite) | schläft: grau, Augen zu („-  -“), sanftes Lächeln, tiefe Atemzüge, „z“ steigen auf |

In allen wachen Zuständen blinzelt es alle 2,5 bis 6 Sekunden. Zustandswechsel werden weich überblendet.

Der Mund folgt dem Pegel, den Kiosk Satellite auch für seinen reaktiven Balken liefert (`voice.level`, etwa 30-mal
pro Sekunde), mit schnellem Öffnen und etwas weicherem Schließen. Ist **Reaktiver Aktivitätsbalken** ausgeschaltet,
liefert Kiosk Satellite keinen Pegel; dann spricht Casita mit künstlichen Silben weiter und wechselt erst mit
`responding` vom Nachdenken zum Sprechen.

### Platz für Ergebnisse

Mit den [Voice Satellite LLM Tools](https://github.com/jxlarrea/voice-satellite-card-llm-tools) zeigt Kiosk Satellite
im Vollbild auch über Casita ein Ergebnis: Bilder, Videos, die Wettervorhersage, einen Aktien- oder Kryptokurs,
das Bild zu einem Wikipedia-Artikel oder ein Vorschaubild aus der Websuche. Damit das Ergebnis Casita nicht
verdeckt, gleitet Casita zur Seite und wird kleiner: im Querformat nach links neben das Ergebnis, im Hochformat in die
untere Hälfte. Casita bleibt dort, solange Kiosk Satellite das Ergebnis zeigt, also auch durch Folgefragen hindurch, und
kehrt zurück, wenn das Overlay verschwindet oder eine neue Unterhaltung beginnt, etwa mit dem Wake Word: Dann
nimmt Kiosk Satellite das Ergebnis weg. Angedockt zeigt Kiosk Satellite kein Ergebnis; die Karte bleibt, wie sie ist.

Die Ergebnisse selbst bekommt ein Plugin nicht. Casita erkennt sie an den Werkzeugen, die der Assistent aufruft
(`search_images`, `search_videos`, `get_weather_forecast`, `get_financial_data`, `search_wikipedia`, `search_web`),
und braucht dafür unter **Voice Satellite > Unterhaltung** den Schalter **Werkzeugnutzung anzeigen** (Standard an).
Schlägt ein Werkzeug fehl, rückt Casita trotzdem zur Seite, obwohl kein Ergebnis erscheint. Ebenso bei der
Websuche, wenn keiner ihrer Treffer ein Vorschaubild hat: Kiosk Satellite zeigt dann kein Bild.

## Bildschirmschoner

Die **Casita-Show** zeigt Casita genauso groß und so, wie der Voice-Skin es im Vollbild zeigt, in seiner
Farbe schwebend wie dort: tagsüber vor einem hellblauen [Taghimmel](#tag-und-nacht) mit der Sonne, nachts vor
einem dunklen Nachthimmel mit funkelnden Sternen und einer Mondsichel. Sonne und Mond sind gleich groß und stehen an
derselben Stelle oben rechts, gleich weit vom oberen wie vom rechten Rand. Zwischen den
Auftritten schwebt es ruhig wie im Voice-Skin: Es atmet, lächelt, blinzelt und lässt die Augen wandern. Nach jeder
Pause kommt ein zufälliger Auftritt, nie zweimal derselbe hintereinander, solange mehr als einer zur Wahl steht:

| Auftritt | Was passiert |
| --- | --- |
| Plaudern | hüpft wie beim Wake Word, hört mit Schallwellen zu, denkt mit Denkblasen nach und plaudert mit nickendem Mund, wie eine Sprachrunde im Voice-Skin |
| Nickerchen | schläft grau mit „z“ ein, döst kurz mit halb offenen Augen und wacht mit einem Hüpfer auf |
| Niesen | lehnt sich zurück und holt Luft, „hatschi“ nach vorn mit zugekniffenen Augen, schüttelt sich |
| Tanzen | wippt und wiegt sich im Takt, Augen glücklich zu, Musiknoten steigen auf |
| Gähnen | streckt sich lang mit großem, rundem Mund und geschlossenen Augen, schüttelt die Müdigkeit ab |
| Salto | geht in die Knie, springt einen Salto um seine Mitte und landet gestaucht |
| Zwinkern | schaut dich an, zwinkert mit einem Auge und schickt Herzchen |
| Sternschnuppe | eine Sternschnuppe zieht über den Himmel, Casita schaut ihr mit großen Augen nach und wünscht sich mit geschlossenen Augen etwas |
| Schluckauf | hüpft ein paar Mal plötzlich hoch, mit großen Augen und kleinem „o“ |
| Staunen | „Wow!“: zuckt mit einem kleinen Hüpfer zurück, reckt sich, macht riesige Augen und einen runden Mund, um das Dach funkeln goldene Sternchen, dann lächelt es glücklich |
| Grübeln | denkt ganz angestrengt nach: schaut mit „hmm“ nach oben, kneift die Augen zusammen, wiegt sich schwer, presst sich zusammen, ein Schweißtropfen läuft die Wand hinunter, Dampf steigt aus dem Dach, die Denkblasen wippen doppelt so schnell, bis eine Glühbirne über dem Dach aufleuchtet: „Aha!“ mit großen Augen, Grinsen und Hüpfer |
| Kickflip | springt auf ein Skateboard, das unter ihm auftaucht, rollt fröhlich nach rechts und zurück, geht in die Knie und springt: Das Brett dreht sich unter ihm einmal um sich selbst, Casita schaut ihm mit großen Augen zu, landet gestaucht darauf und strahlt mit goldenen Sternchen; dann hüpft es ab, und das Brett rollt davon |
| Ollie | springt auf ein Skateboard, rollt fröhlich nach links und zurück, geht in die Knie und schlägt das Brett hinten an: Brett und Haus kippen mit der Nase nach oben und springen zusammen hoch in die Luft, das Brett wie an ihm festgeklebt, oben richtet es sich wieder gerade aus; Casita landet gestaucht, zwinkert mit einem Grinsen, hüpft ab, und das Brett rollt nach links davon |

![Casita-Show beim Zwinkern](docs/screensaver.webp)

Gegen Einbrennen wiegt sich Casita als Ganzes sehr langsam ein Stück nach links und rechts, und die Sterne ziehen in
zehn Minuten einmal vorbei. Sonne und Mond bleiben an ihrem Platz, wiegen sich aber kaum merklich und bewegen sich
zu zufälligen Zeiten, alle 12 bis 48 Sekunden, im Schnitt alle 30, für 4 Sekunden deutlicher: Die Sonne dreht ihre
Strahlen ein Stück hin und her, streckt sie und lässt ihren Schein anschwellen; die Mondsichel wiegt sich hin und
her und wird etwas größer. Wer mehr Schutz will, schaltet in Kiosk Satellite zusätzlich
die Pixelverschiebung des Bildschirmschoners ein.

Ausgewählt wird er unter **Bildschirmschoner > Bildschirmschoner-Modus** als **Casita-Show (Casita)**,
auch in einem Zeitplan-Eintrag. Wann er startet, wie hell er ist und wodurch er endet, bestimmt wie immer Kiosk
Satellite; Widgets und At a Glance liegen wie gewohnt darüber. Ob Tag- oder Nachthimmel, richtet sich nach der
Tageszeit, nicht nach dem Theme.

### Nachtruhe

Nachts schläft Casita meistens: grau, mit geschlossenen Augen und „z“, die aufsteigen. Ab und zu schaut es sich
mitten in der Pause verschlafen mit halb offenen Augen um und schläft wieder ein. Die Pausen sind viermal so lang
(mindestens eine Minute), und es kommen nur die leisen Auftritte **Gähnen** und **Sternschnuppe** (die nur am
Nachthimmel); für sie wacht es dösend auf, spielt sie und schläft wieder ein. Alle anderen Auftritte warten auf den
Morgen. Bricht die Nacht an, döst Casita langsam ein; morgens wacht es mit einem Hüpfer auf. Ein laufender
Auftritt spielt noch zu Ende: abends döst es schon zu seinem Schluss ein, morgens hüpft es erst danach. Das Wetter
bleibt am Himmel wie immer; im Schlaf zeigt Casita seine Stimmung nur leise: im Regen ein trauriger Mund, aber
keine Tränen, keine Freudenhüpfer, und bei Blitzen zuckt es nur kurz.

Die Nacht richtet sich nach der Uhr und der Zeitzone des Geräts: Standard ist von 22 bis 7 Uhr, auch über Mitternacht
hinweg. Sind Beginn und Ende gleich oder ist **Nachtruhe** aus, ist Casita rund um die Uhr wach.

Der Bildschirmschoner braucht eine Version von Kiosk Satellite mit nativen Bildschirmschonern. Ältere Versionen bieten
ihn nicht an und vermerken das im Log des Plugins; der Voice-Skin funktioniert dort trotzdem.

### Tag und Nacht

Steht die Sonne über dem Horizont, zeigt der Bildschirmschoner den Taghimmel, sonst den Nachthimmel, bei jedem
Wetter. Das sagt ihm die **Sonnen-Entität** aus Home Assistant, Standard `sun.sun`, die Home Assistant von sich aus
anlegt (`above_horizon` oder `below_horizon`). Ist sie leer, nicht erreichbar oder ohne Zustand, nimmt er das Wetter,
sofern es die Tageszeit verrät (`sunny` nur tags, `clear-night` nur nachts), und sonst die Uhr des Geräts: Tag von 7
bis 19 Uhr. Die Sternschnuppe kommt nur am Nachthimmel. Mit der [Nachtruhe](#nachtruhe) hat das nichts zu tun: Sie
bestimmt, wann Casita schläft, nicht, wie der Himmel aussieht.

### Wetter

Wer in den Einstellungen eine **Wetter-Entität** aus Home Assistant wählt (etwa `weather.forecast_home`), bekommt das
aktuelle Wetter in den Himmel des Bildschirmschoners, und Casita fühlt mit. Ohne Entität, solange Home Assistant
nicht erreichbar ist oder die Entität keinen Zustand hat, bleibt es beim Tag- oder Nachthimmel ohne Wetter. Jedes
Wetter kommt am Tag- wie am Nachthimmel:

| Wetter in Home Assistant | Himmel | Casita |
| --- | --- | --- |
| `sunny` | klarer Himmel: tags hellblau mit Sonne | fröhlich |
| `snowy` | Schneeflocken tanzen herab, ein paar helle Wolken | fröhlich, schaut den Flocken nach |
| `rainy`, `pouring` | dunkle Wolken und Regen, bei `pouring` dichter und kräftiger | traurig |
| `lightning`, `lightning-rainy` | Gewitter: viele Wolken, Regen, Blitze erhellen den Himmel | traurig, zuckt bei jedem Blitz zusammen |
| `hail` | Hagelkörner prasseln schnell herab | traurig |
| `snowy-rainy` | Regen und Schnee gemischt | traurig |
| `partlycloudy`, `cloudy` | ziehende Wolken, bei `cloudy` mehr und dunklere | wie immer |
| `fog` | Nebelschwaden ziehen über den unteren Himmel | wie immer |
| `windy`, `windy-variant` | Windlinien wehen über den Himmel, Wolken ziehen schnell | wie immer |
| `clear-night` | klarer Himmel: nachts mit Sternen und Mond | wie immer |

Bei dichten Wolken, Nebel, Regen, Hagel und Schnee scheinen Sonne, Sterne und Mond nur schwach durch, und der Taghimmel
wird grau; bei leichter Bewölkung (`partlycloudy`) nur wenig, bei Wind gar nicht.
Tags sind die Wolken weiß bis grau und Regen, Hagel und Wind dunkler, damit sie sich vom hellen Himmel abheben. So zeigt sich die Stimmung:

| Stimmung | Wie |
| --- | --- |
| traurig | ein trauriger Bogen statt des Lächelns, kleinere, müde Augen, die nach unten schauen, Casita sackt etwas zusammen, und alle 8 bis 15 Sekunden kullert eine Träne die Wand hinunter |
| fröhlich | ein breites, offenes Grinsen, vor Freude zugekniffene Augen („^ ^“) und zwischen den Auftritten alle paar Sekunden ein kleiner Freudenhüpfer |

Die Stimmung blendet weich über, wenn das Wetter wechselt. Die Auftritte spielen bei jedem Wetter weiter; mitten im
Auftritt bestimmt er, wohin die Augen schauen, und Tränen fließen erst danach wieder.

## Einstellungen

Unter **Einstellungen > Plugin Manager > Casita**:

| Einstellung | Bedeutung |
| --- | --- |
| Farbe von Casita | Standard ist das Blau der S3-Box (`#18BCF2`). Schlafend wird es grau. Gilt für Voice-Skin und Bildschirmschoner. |
| Gesten | Nur im Voice-Skin: Hüpfen, Neigen, Wiegen, Nicken und Atmen. Aus bewegen sich nur Augen, Mund, Denkblasen, Schallwellen und „z“. |

In der Gruppe **Bildschirmschoner**:

| Einstellung | Bedeutung |
| --- | --- |
| Pause zwischen den Auftritten | 5 bis 120 Sekunden, Standard 15. Jede Pause ist zufällig bis zu 30 % kürzer oder länger. |
| Nachtruhe | Standard an. Nachts schläft Casita meistens und wacht nur selten kurz auf (siehe [Nachtruhe](#nachtruhe)). |
| Nachtruhe ab, Nachtruhe bis | volle Stunden von 0 bis 23 Uhr nach der Uhr des Geräts, Standard 22 und 7 Uhr. Die Nacht darf über Mitternacht gehen; gleiche Stunden heißen keine Nachtruhe. |
| Plaudern, Nickerchen, Niesen, Tanzen, Gähnen, Salto, Zwinkern, Sternschnuppe, Schluckauf, Staunen, Grübeln, Kickflip, Ollie | je ein Schalter, alle an. Der Bildschirmschoner wählt zufällig unter denen, die an sind; sind alle aus, steht Casita nur ruhig da. Änderungen gelten sofort, ein laufender Auftritt spielt noch zu Ende. |
| Wetter-Entität | optional, Standard leer. Eine `weather`-Entität aus Home Assistant, deren Wetter der Bildschirmschoner zeigt (siehe [Wetter](#wetter)). Die Auswahl zeigt nur Wetter-Entitäten (ältere Kiosk-Satellite-Versionen zeigen alle; andere als `weather.*` werden ignoriert). |
| Sonnen-Entität | Standard `sun.sun`. Eine `sun`-Entität aus Home Assistant, nach der der Bildschirmschoner Tag- und Nachthimmel wählt (siehe [Tag und Nacht](#tag-und-nacht)). Leer: nach dem Wetter und der Uhr des Geräts. |

Casita folgt außerdem **Voice Satellite > Darstellung**: *Theme* (Auto, Hell, Dunkel), *Hintergrund*
(Deckkraft des Vollbild-Hintergrunds, Skin-Standard ist deckend wie bei Nur Stimme), *Overlay-Modus* (Vollbild oder
angedockt) und *Reaktiver Aktivitätsbalken*. *Textgröße* spielt keine Rolle, weil der Skin keinen Text zeigt.

Ausgewählt wird der Skin unter **Voice Satellite > Darstellung > Skin für Assistent 1** (oder 2): Casita steht dort
nach den eingebauten Skins. **Vorschau** zeigt ihn fünf Sekunden lang.

## Datenschutz

Das Plugin liest mit `host.read` nur den Zustand von Voice Satellite, den Sprachpegel und die Darstellungseinstellungen;
mit `voice.skin` und `overlay` zeichnet es den Voice-Skin. Es bekommt kein Audio. Für
[Platz für Ergebnisse](#platz-für-ergebnisse) verlangt es `voice.text`: Damit schickt Kiosk Satellite ihm auch, was
gesagt und geantwortet wurde, soweit **Voice Satellite > Unterhaltung** diese Zeilen zeigt. Das Plugin schaut davon nur
auf die Namen der aufgerufenen Werkzeuge; Befehl und Antwort liest es nicht, behält nichts und schreibt nichts in den
Log. Es sendet nichts und braucht kein Netz. Für den Bildschirmschoner verlangt es `screensaver`: Es zeichnet ihn, mehr
nicht. Ebenfalls mit `host.read` liest es über Kiosk Satellites Verbindung zu Home Assistant den Zustand genau der
gewählten Sonnen-Entität (etwa `above_horizon`) und, falls gewählt, der Wetter-Entität (etwa `rainy`), sonst nichts aus
Home Assistant; es ruft keine Dienste auf und schreibt keine Wetterdaten in den Log.

## Installation

### Community Plugins (empfohlen)

Casita steht in den [Community Plugins](https://kiosksatellite.com/plugins/). Der Knopf öffnet es in deinem Kiosk
Satellite zum Installieren:

[![Install in Kiosk Satellite](https://kiosksatellite.com/img/badges/plugin-add.svg)](https://kiosksatellite.com/redirect/plugin/?repository=thomasschulze/casita-skin)

Oder in Kiosk Satellite unter **Einstellungen > Plugin Manager > Plugins durchsuchen** (*Browse plugins*) nach `Casita` suchen.

### Manuell

1. In Kiosk Satellite **Einstellungen > Plugin Manager** öffnen und **Plugins aktivieren** einschalten.
2. **Plugin hinzufügen** wählen, `https://github.com/thomasschulze/casita-skin` einfügen und **Vorschau** (*Preview*) wählen.
3. Das Plugin prüfen, **Vertrauen und installieren** (*Trust and install*) wählen und es einschalten.

Danach unter **Voice Satellite > Darstellung > Skin für Assistent 1** (oder 2) den Skin **Casita** wählen und unter
**Bildschirmschoner > Bildschirmschoner-Modus** die **Casita-Show (Casita)**. Kiosk Satellite aktualisiert Plugins
nicht von selbst: Für eine neue Version das Repository noch einmal in der Vorschau öffnen und das neue Release
installieren; die Einstellungen bleiben dabei erhalten.

### Als ZIP (zum Testen)

Unter **Plugin Manager > Entwicklerwerkzeuge > Aus ZIP installieren** lässt sich eine selbst gebaute ZIP
(`dist/casita-voice-skin-<version>.zip`, siehe unten) direkt installieren. Ein aus GitHub installiertes Casita kann
sie nicht ersetzen; das muss vorher deinstalliert werden, wobei seine Einstellungen verloren gehen.

### Umstieg von Nabu Casa oder Häuschen

Bis Version 1.3.1 hieß das Plugin **Häuschen** (ID `haeuschen-voice-skin`), von 2.0.0 bis 2.5.0 **Nabu Casa** (ID
`nabu-casa-voice-skin`). Seit 3.0.0 heißt es **Casita** und hat die ID `casita-voice-skin`; Kiosk Satellite sieht es
deshalb als neues Plugin. Das alte Plugin entfernen, das neue installieren, Skin und Bildschirmschoner neu auswählen
und geänderte [Einstellungen](#einstellungen) neu setzen.

Benötigt Kiosk Satellite 2026.11.14 oder neuer und Android 7.0 (API 24) oder neuer.

## Bauen und testen

Python 3, JDK 17 oder neuer und ein Android SDK mit Plattform und Build-Tools (`ANDROID_HOME` setzen):

```sh
python3 tools/test.py
python3 tools/build.py --android-platform 35
```

`tools/render_preview.py` zeichnet Casita ohne Gerät mit Java2D: einen Kontaktbogen aller Zustände und ein GIF
einer ganzen Sprachrunde nach `dist/preview/`, dazu das Vorschaubild `assets/voice-skin.webp` und das Icon
`assets/icon.png`. Für den Bildschirmschoner kommen ein Kontaktbogen aller Auftritte mit einer letzten Reihe für die
Nachtruhe (`dist/preview/screensaver-acts.png`), einer aller Wetter mit der Stimmung von Casita
(`dist/preview/screensaver-weather.png`), einer von Sonne und Mond in Bewegung im Quer- und Hochformat
(`dist/preview/screensaver-sky.png`), ein GIF mehrerer Auftritte mit gekürzten Pausen (`dist/preview/screensaver.gif`),
ein GIF nur vom Ollie (`dist/preview/new-acts.gif`) und das Bild `docs/screensaver.webp` für diese Seite dazu; es liegt nicht unter `assets/`, damit es nicht ins Paket
wandert (braucht Pillow).

## Aufbau

| Paket | Aufgabe |
| --- | --- |
| `animation` | reines Java, ohne Android: Zustände, Gesten je Zustand, Blinzeln, Hüpfer, Aufhorchen bei einer Rückfrage (`PerkUp`), Nicken, Pegelhülle, künstliche Silben; ergibt je Bild eine `Pose`, deren schwebende Beigaben (Denkblasen, „z“, Noten, Herzchen, Träne, Sternchen, Dampf, Schweiß, Glühbirne) je ein `Accent` sind und das Skateboard ein `Skateboard`. Für den Bildschirmschoner die Auftritte (`Trick` mit dem Schlüssel ihres Schalters, je eine `Act`), `ShowSchedule` für Pausen und Zufall, `MoodOverlay` für die Stimmung je `Weather`, `Daylight` für Tag oder Nacht, `Lightning` für die Blitze, `SkyBodyMotion` für die Bewegung von Sonne und Mond und `ShowAnimator`, der je Bild einen `ShowFrame` ergibt und nachts mit `NightRest` die Nachtruhe spielt (Programm aus `ShowProgram.forNightRest`); `StepAside` lässt den Voice-Skin weich zur Seite gleiten und zurück |
| `render` | zeichnet eine `Pose` über die Schnittstelle `Painter`, unabhängig von der Zeichenbibliothek, mit Herzchen, Noten, Sternchen, Dampf, Schweiß und Glühbirne für den Bildschirmschoner, `SkateboardRenderer` zeichnet das Brett von der Seite, auch mitten im Kickflip oder schräg im Ollie; `ShowScene` zeichnet ihn mit Tag- (`DaySky`) oder Sternenhimmel, Sonne (`Sun`) oder Mond (`Moon`) an ihrem gemeinsamen Platz (`SkyBodyPlace`) und Sternschnuppe, `WeatherLook` sagt in einer Tabelle, wie jedes Wetter tags und nachts aussieht, `WeatherTint` gibt seine Farben, und `WeatherLayers` zeichnet es (`Clouds`, `FogBands`, `Precipitation`, `WindStreaks`, `LightningBolt`); `FigureFit` setzt Casita in einen Rahmen, `PanelClearance` kennt den Platz neben dem Ergebnis von Kiosk Satellite |
| `skin` | folgt Voice Satellite über das Plugin-SDK, hält den aktuellen Zustand und zeigt oder versteckt das Overlay; `SpeechOnset` erkennt am Pegel, wann die Antwort zu hören ist; `ResultPanelForecast` sagt an den Werkzeugen einer Runde voraus, ob Kiosk Satellite ein Ergebnis zeigt; `SkinSettings` hält Farbe und Gesten, die Farbe gilt auch für den Bildschirmschoner |
| `screensaver` | ohne Android: bietet den Bildschirmschoner Kiosk Satellite an, auch auf älteren Versionen ohne Absturz; `ShowSettings` liest seine Einstellungen, `NightHours` hält die Stunden der Nachtruhe, `DeviceClock` liest die Uhrzeit des Geräts, `WeatherFeed` und `SunFeed` folgen der gewählten Wetter- und Sonnen-Entität (beide über `EntityFeed`), `DaylightSource` entscheidet zwischen Tag und Nacht, `ShowFrameSource` reicht alles an seine Animation weiter |
| `android` | `Painter` auf einem Android-`Canvas`, die Views und die beiden Overlay-Looks, die View des Bildschirmschoners |

`CasitaPlugin` setzt die Teile nur zusammen. Die Tests unter `tests/` laufen ohne Gerät.

## Herkunft und Lizenz

Name und Stil von Casita sind dem Häuschen „Casita“ der ESPHome-Firmware
[wake-word-voice-assistants](https://github.com/esphome/wake-word-voice-assistants) für die ESP32-S3-Box nachempfunden
(Apache-2.0). Die Figur wird vollständig im Code gezeichnet, es werden keine Bilder daraus verwendet. Dieses Plugin
steht in keiner Verbindung zur Firma Nabu Casa, zu Home Assistant, ESPHome, Espressif oder Kiosk Satellite.

Das Plugin, das SDK unter `sdk/` und die Werkzeuge unter `tools/` (aus der
[Plugin-Vorlage](https://github.com/jxlarrea/kiosk-satellite-plugins)) stehen unter der [Apache-2.0](LICENSE).
