# Casita – voice skin and screensaver for Kiosk Satellite

A plugin for [Kiosk Satellite](https://github.com/jxlarrea/kiosk-satellite) that shows the voice assistant as an
animated house called Casita, after the house on the ESP32-S3-Box. It also brings a screensaver in which Casita floats
under a sky that follows the sun.

![Casita listening, thinking, answering and falling asleep](docs/casita.webp)

## What Casita does

**As a voice skin**, Casita hops up at the wake word, listens with big eyes, thinks with thought bubbles, moves its
mouth with the answer and sleeps while Voice Satellite is off. It shows no text, fills the screen or sits in a small card at
the bottom edge, and moves aside when Kiosk Satellite shows a result such as images or the weather forecast.
More in [The voice skin](docs/voice-skin.md).

**As a screensaver**, Casita breathes, looks around and now and then performs a little act, such as a nap, a sneeze or a
kickflip. During its night rest, by default from 22:00 to 7:00, it mostly sleeps.
More in [The screensaver](docs/screensaver.md).

- **Sky:** dawn, day, sunset and night follow Home Assistant's sun, and the moon shows its real phase
  ([day and night](docs/sky.md#day-and-night)).
- **Weather:** pick a weather entity, and it rains, snows or storms in the sky, and Casita reacts
  ([weather](docs/sky.md#weather)).
- **Music:** pick a media player, and Casita dances while it plays ([music](docs/screensaver.md#music)).

![Casita kickflipping in the snow](docs/kickflip-in-snow.webp) ![Pixelguy visiting Casita at sunset](docs/pixelguy-at-sunset.webp)

![Casita's dance party in a thunderstorm](docs/dance-party-in-storm.webp) ![Casita wishing on a shooting star](docs/shooting-star.webp)

## Installation

Needs Kiosk Satellite 2026.11.14 or newer and Android 7.0 (API 24) or newer. The screensaver also needs a version of
Kiosk Satellite with native screensavers.

### Community Plugins (recommended)

Casita is listed in [Community Plugins](https://kiosksatellite.com/plugins/). Use the button below to open it in your Kiosk Satellite and install it.

[![Install in Kiosk Satellite](https://kiosksatellite.com/img/badges/plugin-add.svg)](https://kiosksatellite.com/redirect/plugin/?repository=thomasschulze/casita-skin)

Or search for `Casita` in Kiosk Satellite under **Settings > Plugin Manager > Browse plugins**.

### Manual

1. Open **Settings > Plugin Manager** in Kiosk Satellite and turn on **Enable Plugins**.
2. Choose **Add plugin**, paste `https://github.com/thomasschulze/casita-skin` and choose **Preview**.
3. Review the plugin, choose **Trust and install** and turn it on.

To install a ZIP you built yourself, see [Install a ZIP](docs/development.md#install-a-zip).

### Turn it on

Choose the skin **Casita** under **Voice Satellite > Appearance > Skin for assistant 1** (or 2) and the
screensaver **Casita** under **Screensaver > Screensaver mode**.

Kiosk Satellite does not update plugins on its own: for a new version, open the repository in the preview again and
install the new release; your settings are kept.

## Settings

Under **Settings > Plugin Manager > Casita** you choose Casita's color, its gestures and its light, which acts it performs
and how often, the hours of its night rest, and the Home Assistant entities for the sun, the weather and the music.
[All settings and their defaults](docs/settings.md)

## Privacy

Casita gets no audio, sends nothing and needs no network. It reads Voice Satellite's state, voice level and appearance
settings, and from Home Assistant only the sun, weather and music entities named in its settings. Kiosk Satellite also
hands it the text of a conversation; it looks only at which tools the assistant called and whether the text is an
announcement, and keeps nothing.
[What it reads, and why](docs/privacy.md)

## Development

[Build, test and structure](docs/development.md) covers the tools and the code. [How Casita moves](docs/animation.md) covers the
animation, and [docs/adr/](docs/adr/) the design decisions.

## Origin and license

Casita's name and style follow the house "Casita" of the ESPHome firmware
[wake-word-voice-assistants](https://github.com/esphome/wake-word-voice-assistants) for the ESP32-S3-Box
(Apache-2.0). The figure is drawn entirely in code; no images from it are used. This plugin is not affiliated with
Home Assistant, ESPHome, Espressif or Kiosk Satellite.

The plugin, the SDK under `sdk/` and the tools under `tools/` (from the
[plugin template](https://github.com/jxlarrea/kiosk-satellite-plugins)) are licensed under [Apache-2.0](LICENSE).
