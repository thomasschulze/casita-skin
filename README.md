# Häuschen – Voice-Skin für Kiosk Satellite

Ein Plugin für [Kiosk Satellite](https://github.com/jxlarrea/kiosk-satellite), das den Sprachassistenten als
animiertes Häuschen zeigt. Es sieht aus wie das Häuschen („Casita“) der ESP32-S3-Box und zeigt wie der eingebaute Skin
**Nur Stimme** (*Voice Only*) keinen Text, nur die Figur: im Vollbild so groß, wie der Bildschirm erlaubt, angedockt
als kleine Karte am unteren Rand.

Das Häuschen bewegt beim Sprechen den Mund zur Antwort und macht zu jedem Schritt eine passende Geste. Dazu bringt
das Plugin einen [Bildschirmschoner](#bildschirmschoner) mit, in dem das Häuschen unter Sternen schläft.

![Häuschen beim Sprechen](assets/voice-skin.webp)

## Was das Häuschen macht

| Zustand von Voice Satellite | Häuschen |
| --- | --- |
| Aufwachen (Wake Word) | hüpft hoch: duckt sich, streckt sich im Sprung, landet gestaucht |
| Zuhören (`listening`) | große Augen, Lächeln, neigt ein „Ohr“ zur Seite; Schallwellen links und rechts und das ganze Häuschen pulsieren mit deiner Stimme |
| Nachdenken (`processing`) | schaut nach oben rechts, macht „hmm“, wiegt sich langsam; drei Denkblasen steigen nacheinander aus dem Dach |
| Sprechen (`responding`) | der Mund öffnet sich mit jeder Silbe der Antwort und wechselt zwischen breit und rund; nickt bei Betonungen, wiegt sich und federt mit |
| Ruhig, Overlay sichtbar (`idle`, z. B. Vorschau oder nachklingende Antwort) | atmet, lächelt, lässt die Augen wandern |
| Voice Satellite ist aus (z. B. Vorschau bei ausgeschaltetem Voice Satellite) | schläft: grau, Augen zu („-  -“), sanftes Lächeln, tiefe Atemzüge, „z“ steigen auf |

In allen wachen Zuständen blinzelt es alle 2,5 bis 6 Sekunden. Zustandswechsel werden weich überblendet.

Der Mund folgt dem Pegel, den Kiosk Satellite auch für seinen reaktiven Balken liefert (`voice.level`, etwa 30-mal
pro Sekunde), mit schnellem Öffnen und etwas weicherem Schließen. Ist **Reaktiver Aktivitätsbalken** ausgeschaltet,
liefert Kiosk Satellite keinen Pegel; dann spricht das Häuschen mit künstlichen Silben weiter.

## Bildschirmschoner

**Schlafendes Häuschen** zeigt das Häuschen nachts: Es schläft grau unter funkelnden Sternen und einer Mondsichel,
atmet tief, und „z“ steigen auf. Alle 40 bis 90 Sekunden döst es für ein paar Sekunden: Es öffnet die Augen einen
Spalt, wird wieder etwas farbig, schaut sich um und schläft weiter. Dabei schwebt es langsam über den ganzen Bildschirm,
und der Himmel zieht in zehn Minuten einmal vorbei, damit sich nichts ins Display einbrennt.

![Schlafendes Häuschen](docs/screensaver.webp)

Ausgewählt wird er unter **Bildschirmschoner > Bildschirmschoner-Modus** als **Schlafendes Häuschen (Häuschen)**,
auch in einem Zeitplan-Eintrag. Wann er startet, wie hell er ist und wodurch er endet, bestimmt wie immer Kiosk
Satellite; Widgets und At a Glance liegen wie gewohnt darüber. Er folgt den Einstellungen **Farbe des Häuschens**
(die Farbe kommt beim Dösen durch) und **Gesten** (aus atmet und wiegt es sich nicht, schwebt aber weiter, weil das das
Display schont). Der Himmel ist immer dunkel, unabhängig vom Theme.

Der Bildschirmschoner braucht eine Version von Kiosk Satellite mit nativen Bildschirmschonern. Ältere Versionen bieten
ihn nicht an und vermerken das im Log des Plugins; der Voice-Skin funktioniert dort trotzdem.

## Einstellungen

Unter **Einstellungen > Plugin Manager > Häuschen**:

| Einstellung | Bedeutung |
| --- | --- |
| Farbe des Häuschens | Standard ist das Blau der S3-Box (`#18BCF2`). Schlafend wird es grau. |
| Gesten | Hüpfen, Neigen, Wiegen, Nicken und Atmen. Aus bewegen sich nur Augen, Mund, Denkblasen und Schallwellen. |

Beide gelten für den Voice-Skin und den Bildschirmschoner.

Das Häuschen folgt außerdem **Voice Satellite > Darstellung**: *Theme* (Auto, Hell, Dunkel), *Hintergrund*
(Deckkraft des Vollbild-Hintergrunds, Skin-Standard ist deckend wie bei Nur Stimme), *Overlay-Modus* (Vollbild oder
angedockt) und *Reaktiver Aktivitätsbalken*. *Textgröße* spielt keine Rolle, weil der Skin keinen Text zeigt.

Ausgewählt wird der Skin unter **Voice Satellite > Darstellung > Skin für Assistent 1** (oder 2): Häuschen steht dort
nach den eingebauten Skins. **Vorschau** zeigt ihn fünf Sekunden lang.

## Datenschutz

Das Plugin liest nur den Zustand von Voice Satellite, den Sprachpegel und die Darstellungseinstellungen. Es bekommt
weder Audio noch Text (es verlangt `voice.text` gar nicht), sendet nichts und braucht kein Netz. Für den
Bildschirmschoner verlangt es nur `screensaver`: Es zeichnet ihn, mehr nicht.

## Installation

### Als ZIP (zum Testen)

1. Bauen (siehe unten) oder die ZIP aus einem Release laden.
2. In Kiosk Satellite **Einstellungen > Plugin Manager** öffnen und **Plugins aktivieren** einschalten.
3. **Entwicklerwerkzeuge > Aus ZIP installieren** wählen, `dist/haeuschen-voice-skin-<version>.zip` auswählen, dem
   Code vertrauen und das Plugin einschalten.

### Aus GitHub

Kiosk Satellite installiert Plugins aus einem eigenen, öffentlichen GitHub-Repository, das genau ein Plugin enthält,
mit einem Release, das der mitgelieferte Workflow `.github/workflows/build.yml` gebaut hat. Dafür diesen Ordner als
Wurzel eines eigenen Repositorys veröffentlichen, ein Release (z. B. `v1.0.0`) anlegen und dann in Kiosk Satellite
**Plugin hinzufügen** mit der Repository-URL wählen. Mehr dazu in der
[Plugin-Dokumentation](https://github.com/jxlarrea/kiosk-satellite-plugins/blob/main/docs/creating-plugins.md).

Benötigt Kiosk Satellite 2026.11.14 oder neuer und Android 7.0 (API 24) oder neuer.

## Bauen und testen

Python 3, JDK 17 oder neuer und ein Android SDK mit Plattform und Build-Tools (`ANDROID_HOME` setzen):

```sh
python3 tools/test.py
python3 tools/build.py --android-platform 35
```

`tools/render_preview.py` zeichnet das Häuschen ohne Gerät mit Java2D: einen Kontaktbogen aller Zustände und ein GIF
einer ganzen Sprachrunde nach `dist/preview/`, dazu das Vorschaubild `assets/voice-skin.webp` und das Icon
`assets/icon.png`. Für den Bildschirmschoner kommen ein Standbild, ein GIF des ersten Dösens (`dist/preview/screensaver.gif`)
und das Bild `docs/screensaver.webp` für diese Seite dazu; es liegt nicht unter `assets/`, damit es nicht ins Paket
wandert (braucht Pillow).

## Aufbau

| Paket | Aufgabe |
| --- | --- |
| `animation` | reines Java, ohne Android: Zustände, Gesten je Zustand, Blinzeln, Hüpfer, Nicken, Pegelhülle, künstliche Silben; ergibt je Bild eine `Pose`. Für den Bildschirmschoner `NapAnimator`: Schlafen und Dösen im Wechsel, das Schweben; ergibt je Bild einen `NapFrame` |
| `render` | zeichnet eine `Pose` über die Schnittstelle `Painter`, unabhängig von der Zeichenbibliothek; `NightScene` zeichnet den Bildschirmschoner mit Sternenhimmel |
| `skin` | folgt Voice Satellite über das Plugin-SDK, hält den aktuellen Zustand und zeigt oder versteckt das Overlay; `SkinSettings` hält die Einstellungen des Plugins für Voice-Skin und Bildschirmschoner |
| `screensaver` | ohne Android: bietet den Bildschirmschoner Kiosk Satellite an, auch auf älteren Versionen ohne Absturz, und reicht mit `NapFrameSource` die Einstellungen an seine Animation weiter |
| `android` | `Painter` auf einem Android-`Canvas`, die Views und die beiden Overlay-Looks, die View des Bildschirmschoners |

`HaeuschenPlugin` setzt die Teile nur zusammen. Die Tests unter `tests/` laufen ohne Gerät.

## Herkunft und Lizenz

Der Stil des Häuschens ist dem Casita der ESPHome-Firmware
[wake-word-voice-assistants](https://github.com/esphome/wake-word-voice-assistants) für die ESP32-S3-Box nachempfunden
(Apache-2.0). Die Figur wird vollständig im Code gezeichnet, es werden keine Bilder daraus verwendet. Dieses Plugin
steht in keiner Verbindung zu Home Assistant, ESPHome, Espressif oder Kiosk Satellite.

Das Plugin, das SDK unter `sdk/` und die Werkzeuge unter `tools/` (aus der
[Plugin-Vorlage](https://github.com/jxlarrea/kiosk-satellite-plugins)) stehen unter der [Apache-2.0](LICENSE).
