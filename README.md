# Häuschen – Voice-Skin für Kiosk Satellite

Ein Plugin für [Kiosk Satellite](https://github.com/jxlarrea/kiosk-satellite), das den Sprachassistenten als
animiertes Häuschen zeigt. Es sieht aus wie das Häuschen („Casita“) der ESP32-S3-Box und zeigt wie der eingebaute Skin
**Nur Stimme** (*Voice Only*) keinen Text, nur die Figur: im Vollbild so groß, wie der Bildschirm erlaubt, angedockt
als kleine Karte am unteren Rand.

Das Häuschen bewegt beim Sprechen den Mund zur Antwort und macht zu jedem Schritt eine passende Geste.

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

## Einstellungen

Unter **Einstellungen > Plugin Manager > Häuschen**:

| Einstellung | Bedeutung |
| --- | --- |
| Farbe des Häuschens | Standard ist das Blau der S3-Box (`#18BCF2`). Schlafend wird es grau. |
| Gesten | Hüpfen, Neigen, Wiegen, Nicken und Atmen. Aus bewegen sich nur Augen, Mund, Denkblasen und Schallwellen. |

Das Häuschen folgt außerdem **Voice Satellite > Darstellung**: *Theme* (Auto, Hell, Dunkel), *Hintergrund*
(Deckkraft des Vollbild-Hintergrunds, Skin-Standard ist deckend wie bei Nur Stimme), *Overlay-Modus* (Vollbild oder
angedockt) und *Reaktiver Aktivitätsbalken*. *Textgröße* spielt keine Rolle, weil der Skin keinen Text zeigt.

Ausgewählt wird der Skin unter **Voice Satellite > Darstellung > Skin für Assistent 1** (oder 2): Häuschen steht dort
nach den eingebauten Skins. **Vorschau** zeigt ihn fünf Sekunden lang.

## Datenschutz

Das Plugin liest nur den Zustand von Voice Satellite, den Sprachpegel und die Darstellungseinstellungen. Es bekommt
weder Audio noch Text (es verlangt `voice.text` gar nicht), sendet nichts und braucht kein Netz.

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
`assets/icon.png` (braucht Pillow).

## Aufbau

| Paket | Aufgabe |
| --- | --- |
| `animation` | reines Java, ohne Android: Zustände, Gesten je Zustand, Blinzeln, Hüpfer, Nicken, Pegelhülle, künstliche Silben; ergibt je Bild eine `Pose` |
| `render` | zeichnet eine `Pose` über die Schnittstelle `Painter`, unabhängig von der Zeichenbibliothek |
| `skin` | folgt Voice Satellite über das Plugin-SDK, hält den aktuellen Zustand und zeigt oder versteckt das Overlay |
| `android` | `Painter` auf einem Android-`Canvas`, die View und die beiden Overlay-Looks |

`HaeuschenPlugin` setzt die Teile nur zusammen. Die Tests unter `tests/` laufen ohne Gerät.

## Herkunft und Lizenz

Der Stil des Häuschens ist dem Casita der ESPHome-Firmware
[wake-word-voice-assistants](https://github.com/esphome/wake-word-voice-assistants) für die ESP32-S3-Box nachempfunden
(Apache-2.0). Die Figur wird vollständig im Code gezeichnet, es werden keine Bilder daraus verwendet. Dieses Plugin
steht in keiner Verbindung zu Home Assistant, ESPHome, Espressif oder Kiosk Satellite.

Das Plugin, das SDK unter `sdk/` und die Werkzeuge unter `tools/` (aus der
[Plugin-Vorlage](https://github.com/jxlarrea/kiosk-satellite-plugins)) stehen unter der [Apache-2.0](LICENSE).
