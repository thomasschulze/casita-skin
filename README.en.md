# Casita – voice skin for Kiosk Satellite

*Deutsch: [README.md](README.md). The German README is the full reference; this page is a summary.*

A plugin for [Kiosk Satellite](https://github.com/jxlarrea/kiosk-satellite) that shows the voice assistant as an
animated little house called Casita, in the style of the house on the ESP32-S3-Box. Like the built-in **Voice Only**
skin it shows no text, only the figure: as large as the screen allows in full screen, or as a small card when docked.
It comes with a screensaver, the **Casita-Show**, where the house floats under the sun by day and under the stars by
night, performs little acts, shows your weather and feels it.

![Casita speaking](assets/voice-skin.webp)

## Voice skin

| Voice Satellite | Casita |
| --- | --- |
| Wake word | hops up: crouches, stretches in the jump, lands squashed |
| Listening | big eyes, a smile, tilts an "ear"; sound waves pulse with your voice. When the assistant asks you something back, it visibly perks up the moment Voice Satellite listens again, so you see when to answer |
| Processing | looks up to the side, sways slowly, three thought bubbles rise from the roof |
| Responding | the mouth opens with every syllable of the answer, nods on stresses |
| Idle | breathes, smiles, lets its eyes wander |
| Voice Satellite off | sleeps: grey, eyes closed, rising "z" |

It blinks in every awake state, and every change blends smoothly. When Kiosk Satellite shows a result in full screen
(images, videos, weather forecast, stock or crypto prices, Wikipedia, web search, with the
[Voice Satellite LLM Tools](https://github.com/jxlarrea/voice-satellite-card-llm-tools)), Casita slides aside and
shrinks so the result does not cover it. This needs **Voice Satellite > Conversation > Show tool usage** (on by
default).

## Screensaver

![Casita-Show, winking](docs/screensaver.webp)

Choose **Casita-Show (Casita)** under **Screensaver > Screensaver mode**. After each pause Casita performs a random act,
never the same one twice in a row as long as more than one is switched on (the shooting star only in the night sky): chat, nap, sneeze, dance, yawn, somersault, wink, shooting star, hiccups, wow,
ponder, kickflip and ollie. Each one has its own switch.

- **Day and night:** the sky follows Home Assistant's `sun.sun`, or the weather, or else the device clock.
- **Weather:** pick a `weather` entity and the sky shows sun, clouds, fog, wind, rain, thunderstorms, hail or snow.
  Casita is sad in the rain and happy with sun and snow.
- **Night rest:** at night (22:00 to 7:00 by default) Casita mostly sleeps and wakes only briefly to yawn or watch a
  shooting star. In the morning it wakes up with a hop.
- **Burn-in:** the house sways very slowly and the stars drift; Kiosk Satellite's pixel shift can be added on top.

## Settings

Under **Settings > Plugin Manager > Casita**: the house colour (default: the S3-Box blue `#18BCF2`), whether the voice
skin uses gestures, and in the **Screensaver** group the pause between acts, night rest and its hours, one switch per
act, the weather entity and the sun entity. The setting texts in the app are in German.

## Privacy

Casita reads only Voice Satellite's state, the voice level and the appearance settings. It gets no audio. Of the
conversation lines (`voice.text`) it only looks at the names of the tools the assistant calls, to know when a result
will appear; it keeps nothing and logs nothing. From Home Assistant it reads the state of exactly the chosen sun and
weather entities and calls no services. It sends nothing and needs no network.

## Installation

### Community Plugins (recommended)

Casita is listed in [Community Plugins](https://kiosksatellite.com/plugins/). The button opens it in your Kiosk
Satellite for installation:

[![Install in Kiosk Satellite](https://kiosksatellite.com/img/badges/plugin-add.svg)](https://kiosksatellite.com/redirect/plugin/?repository=thomasschulze/casita-skin)

Or search for `Casita` in **Settings > Plugin Manager > Browse plugins** in Kiosk Satellite.

### Manual

1. Open **Settings > Plugin Manager** in Kiosk Satellite and turn on **Enable Plugins**.
2. Choose **Add plugin**, paste `https://github.com/thomasschulze/casita-skin` and choose **Preview**.
3. Review the plugin, choose **Trust and install** and turn it on.

Then choose **Casita** under **Voice Satellite > Appearance > Skin for assistant 1** (or 2) and **Casita-Show
(Casita)** as the screensaver mode. Needs Kiosk Satellite 2026.11.14 or newer and Android 7.0 (API 24) or newer.

From 2.0.0 to 2.5.0 the plugin was called **Nabu Casa** (ID `nabu-casa-voice-skin`), before that **Häuschen** (ID
`haeuschen-voice-skin`). Kiosk Satellite treats Casita as a new plugin: remove the old one, install Casita, choose the
skin and screensaver again and re-enter any settings you had changed.

## Origin and licence

Casita's name and style follow the house "Casita" of the ESPHome firmware
[wake-word-voice-assistants](https://github.com/esphome/wake-word-voice-assistants) for the ESP32-S3-Box (Apache-2.0).
The figure is drawn entirely in code; no images from it are used. This plugin is not affiliated with Nabu Casa,
Home Assistant, ESPHome, Espressif or Kiosk Satellite. Licensed under [Apache-2.0](LICENSE).
