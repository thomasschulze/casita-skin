# The moon's phase: Home Assistant can name it, but the device's clock tells it better

Research notes, 21 December 2026. The question: can the moon phase be read from Home Assistant (HA), so that the
screensaver's moon shows the real one? How, how reliably, what would Casita need, and what is the alternative?

**Status:** built from the device's clock, as recommended below; [ADR 0013](../adr/0013-the-moon-shows-its-phase.md) has the
decisions. A thin crescent stays at new moon, a switch gives the hemisphere, and the light does not follow the phase.
Section 3 describes Casita before that.

## How this was researched, and how far to trust it

- **HA was read as source** at `2026.12.3` (commit `88cf139`, the latest release), with its `astral` 2.2 library. The
  translations come from the released wheel, since the repository does not hold them.
- **Kiosk Satellite (KS) was read as source** at `2026.11.14` (commit `caf7478`), Casita's `minAppVersion`, and at
  `2026.12.28` (commit `90ec6e8`), the latest release. "In both" means those two.
- **Casita was read** at commit `87d0434`. The classes in `render/` were being split up meanwhile (`e6cffbd`).
- **"Computed here"** marks results of scripts written for this note. They compare formulas with the phase times of the
  US Naval Observatory (USNO) [7] and the illuminated fraction from JPL Horizons [9]. HA's rule was rewritten from its
  source for this, not run.
- **"Inferred"** marks conclusions from source. Nothing was tried on a device or on a running HA.

## The short answer

- **Yes, it can be read.** HA's `moon` integration has one sensor with eight named phases. KS passes any `sensor.*`
  state to a plugin with `host.read`, which Casita has. `EntityFeed` could follow it with one more setting.
- **But it is coarse and not there by default.** The user has to add the integration and then pick the entity. It gives
  no illuminated fraction, holds each crescent and gibbous phase for 5 to 8 days, and now and then skips a quarter, a
  full or a new moon. Nothing else in HA core has more.
- **The clock alone is better.** A sum of six sines gives the illuminated fraction to 0.3 percentage points, with no
  entity, no setting and no network. KS's own Celestial screensaver also computes its moon on the device.
- **What HA alone could add is the hemisphere,** from the latitude of `zone.home`. It decides which side is lit.

## 1. What Home Assistant offers

### The `moon` integration

| Question | Answer |
| --- | --- |
| Set up by default? | No. The user adds it, once, with no options [1]. `default_config` pulls in `sun`, not `moon` [2] |
| Entity | one `sensor`, device class `enum` [1] |
| States | `new_moon`, `waxing_crescent`, `first_quarter`, `waxing_gibbous`, `full_moon`, `waning_gibbous`, `last_quarter`, `waning_crescent` [1] |
| Attributes | none of its own, only the usual ones such as `options` and `friendly_name`: no fraction, no age [1] |
| Updates | polled every 30 s, but the phase depends on the date alone, so it changes at local midnight at the earliest [1][2] |
| Date and time | the date in HA's time zone, taken by `astral` at 0:00 UTC of that date [1][3] |
| Algorithm | `astral.moon.phase`: the moon's angle from the sun with four periodic terms, rounded to a whole degree, on a scale of 0 to 28; HA cuts that into eight names [1][3] |
| Unknown or unavailable | the sensor never reports either itself: it computes before it is added. Inferred: `unavailable` only while the integration is not loaded, and no entity at all without it |

HA's own documentation says the same: the sensor changes at most once a day and reports neither the percentage of
illumination nor how the moon looks from the user's hemisphere [4].

**The entity ID is not fixed.** It is formed from the device's and the entity's name in HA's language, when the entity
is first registered [2]. Up to 2026.11 the device was always "Moon"; since 2026.12.0 its name is translated too [1].
So a new English system gets `sensor.moon_phase`, a German one `sensor.mond_phase` and a Spanish one `sensor.luna_fase`
(inferred from the rules and the translations). Older German systems have `sensor.moon_phase`; ones from
mid-2022 may still have `sensor.moon`. A taken ID gets a suffix such as `_2`, and the user can rename it. A default like `sun.sun`
would therefore often miss.

**How good is it?** Computed here for 2025 to 2027:

- The four main phases last one day, rarely two; the four in between last 5 to 8 days and make up 87 % of all days.
- While HA says `waxing_gibbous`, the moon is really anywhere from 51 to 100 % lit; `waxing_crescent` covers 0 to 49 %.
- Of 148 main phases HA never names 8, because the moon can pass a one-day slot between two midnights. Examples are the
  new moon of 19 March 2026 and the full moon of 20 February 2027.
- In UTC+1 the name comes on the right local date for 132 of 148, in UTC−8 for 100 of 148, else mostly a day off.
- Eight fixed shapes drawn from these names miss the real fraction by up to 36 percentage points, 13 on average (RMS).

### Anything else in HA core?

No. A search of all of `homeassistant/` for moon, lunar, waxing, waning and gibbous finds only this integration, night
lights, names of weather conditions and unrelated words. The `sun` entity has the sun's times, elevation, azimuth and whether it rises
[2]; weather entities have no moon attribute [2]. The `moon` integration also has triggers and
conditions, but they come from the same coarse value [1].

Custom integrations may offer more, but none was examined here, and each would add an installation for the user.

## 2. What Kiosk Satellite lets a plugin read

The same in both versions, except where noted:

- **Any entity.** `host.subscribe("ha.entity.<id>")` takes any valid ID of any domain with `host.read`, up to 16 per
  plugin [5]. Casita follows three.
- **Payload.** `entityId`, `status`, `state`, `attributes`, `lastChanged`, `lastUpdated` and `time`. A first state comes
  on subscribing, then every change. A state over 30,000 bytes becomes `too_large` [5].
- **Without the entity** `status` is `missing`; it can also be `unknown`, `unavailable`, `connecting`, `disconnected` or
  `not_configured`. `subscribe` itself does not fail for an entity that does not exist [5].
- **Picker.** A setting of type `entity` with `"domains": ["sensor"]` lists every sensor, since a plugin's setting cannot
  filter by device class or integration. Before 2026.12.10 KS ignores `domains` and lists every entity [6].
- **Finding the sensor by itself** would need the `ha` capability and HA's entity registry [6]. That is a new permission
  for a decoration.
- **Latitude.** No KS command returns it to a plugin [5]. But HA sets up `zone.home` by itself, with `latitude` and
  `longitude` as attributes [2], and `host.read` covers it. KS's Celestial screensaver reads the same entity [6].

## 3. What Casita has

**Fits as it is**

- `EntityFeed`, `EntityChoice` and `EntityState` would follow a `sensor.*` entity unchanged.
- `Surroundings` already holds the wall clock in milliseconds UTC, all that a computed phase needs.
- `ShowFrameSource` already carries the sun and the weather into each `ShowFrame`; a phase would go the same way.

**Would have to change**

- **`Moon` draws one fixed shape:** the disc minus a second circle, in four static layers. The bright layer is 28 % of
  the disc wide and 36 % of its area, and its horns reach around 223° of the edge (computed here). That is a drawn
  crescent, not a phase, and two circles cannot make a gibbous moon.
- **Its lit side is fixed** at 156°, to the lower left toward the house (`LIT_DEGREES`). `MoonTest` holds that.
- **The maria** sit on the lit crescent, on its right before the turn. A fuller moon needs them placed for the whole
  disc, and hidden on the dark part.
- **Texts:** README, manifest (if a setting is added) and the previews show or describe a crescent. The glossary has no
  term for the phase, and `animation/Phase` is already the voice turn's.

**Does not depend on the shape:** `SkyLight`, `HourLight`, `CloudLight`, `MoonOnCeiling`, `StarField` and
`SkyBodyPlace` use only the moon's place, size and color. They light a night the same under any phase.

**Decisions it touches**

- **ADR 0012** makes the moon a cream *crescent* on the user's wish: when faint "never … a beige disc". A full moon is a
  cream disc, so the rule needs rewording, and a faint full moon a look. The ADR's budget is 420 painter calls with 409
  used in the worst frame; the moon takes 10 today, so a phase should not take many more.
- **ADR 0010** has one light by the hour for the screensaver and the voice skin. A light that follows the phase would
  change the voice skin too, or split that rule.
- **ADR 0001** wants the same moment to draw the same picture. That holds if the phase reaches `Moon` through the
  `ShowFrame`, as the sun does, and is not read from a clock while drawing.

## 4. Computing the phase on the device

**Formula.** The moon's elongation *e* (0° new, 90° first quarter, 180° full, 270° last quarter) from the time *T* in
Julian centuries since J2000, after Meeus, *Astronomical Algorithms*, chapter 48. It was read in the Go library that
implements the book [8], not in the book:

```text
T  = (millis / 86400000 + 2440587.5 − 2451545) / 36525
D  = 297.8501921 + 445267.1114034 T     M = 357.5291092 + 35999.0502909 T     M' = 134.9633964 + 477198.8675055 T
e  = D + 6.289 sin M' − 2.100 sin M + 1.274 sin(2D − M') + 0.658 sin 2D + 0.214 sin 2M' + 0.110 sin D
lit fraction = (1 − cos e) / 2          waxing while e < 180°
```

**Accuracy, computed here:**

| Method | Main phases against USNO, 246 in 2000, 2025–2027 and 2050 | Lit fraction against JPL Horizons, every 3 h in 2026–2027 |
| --- | --- | --- |
| the formula above | at most 0.84 h off | at most 0.3 percentage points off |
| mean age, days since a new moon modulo 29.53 | at most 18.7 h off | at most 7.7 points off |
| HA's eight names as eight shapes | names 8 of 148 not at all | at most 36 points off |

The scripts also kept the tiny *T*² terms. A Java version without them, compiled with `--release 8`, gave 86.7 % for
21 December 2026, 0:00 UTC; Horizons says 86.6 %. At the two USNO full moons tried it gave 179.8° and 179.9°.

**Compatibility.** It needs only `Math` and a `long`, so no import at all, and it runs on API 24. Android's bundled ICU
has a moon calculator, but it is hidden from apps [10] and `src/` could not import it.

**Its weak spot is the clock.** Android's wall clock can be set wrong by the user or the network [10]. The time zone
does not matter. A day's error changes the lit fraction by at most 12 points (computed here). A wrong clock would
already upset the night rest and the sun's place.

**KS does the same.** Its Celestial screensaver computes the moon's position and lit fraction from the time, and names
the phase by the mean age [6]. None of that is open to plugins. Weather Mood draws a photographed moon and no phase that
was found [6].

**Against reading HA:** the clock wins on accuracy, on setup (none), on working without HA, and on privacy (nothing more
is read). HA's only advantages are that its clock may be the better one, and that the sky would agree with a moon card
on the user's dashboard on the days HA is a day off.

## 5. Drawing it

**The terminator.** The lit fraction *k* is both the lit share of the disc's area and the lit share of the diameter that
points to the sun [7]. The shape is half the disc on the lit side plus or minus half an ellipse. The ellipse is as tall
as the disc and |1 − 2*k*| = |cos *e*| times as wide. It is cut away below half and added above. KS's moon glyph is drawn
this way [6]. The horns then always lie at opposite ends of a diameter, unlike today's.

**Which side is lit.** Computed here from Horizons' positions for 2026, for hours with the sun at least 6° down and the
moon up:

| Seen from | Waxing | Waning |
| --- | --- | --- |
| 52.5° north | right side, always | left side, always |
| 33.9° south | left side, always | right side, in 99.5 % |
| the equator | either; it lies on its side | either |

- Casita's crescent, lit on the lower left, reads as waning in the north and as waxing in the south.
- The exact tilt turns through the night and needs latitude, longitude and the moon's position. Left or right needs only
  the hemisphere.
- Three sources for the hemisphere: a switch in the settings; `zone.home`, which is precise but reads the home's
  coordinates, so the README's Privacy section would change; or north assumed.
- The `sun` entity could tell it too: outside the tropics the noon sun stands at an azimuth near 180° in the north and
  near 0° in the south (inferred, not tested).

**New moon.** It rises and sets with the sun and cannot be seen [7]. The moon is less than 2 % lit for about 31 nights a
year, two or three each month, and less than 5 % lit for about 51 (computed here). But it is also where the night's
light on Casita and the clouds comes from. The options:

1. **A thinnest crescent.** Never draw less than, say, 4 % lit. The light keeps its source and the sky never looks
   broken, but the new moon is never quite shown.
2. **Earthshine only.** The dark disc stays, with its faint halo, and the light stays as it is: honest about the phase,
   not about the light.
3. **No moon, starlight.** Fainter light from no clear side. The most truthful, but it reopens ADR 0010 and the light's
   direction, and a user may take it for a fault.

**Truth has a limit here anyway.** Casita's moon stands in the same corner all night. From 52.5° north the real one is up
in only half of the dark hours (computed here). A real phase would be a true shape in an invented place.

**Brightness by phase.** By the magnitude formula KS uses [6], a half moon gives about 9 % of a full moon's light
(computed here). Taken literally, most nights would be nearly black. Leaving the light constant avoids that.

## Implications for Casita

1. **Compute the phase from the clock; do not read the sensor.** A small plain class in `screensaver/` next to
   `SolarCurve`, a value such as `MoonPhase` in `animation/`, carried by `ShowFrame` to `Moon`. The trade-off: the shape
   may differ from HA's moon card for a day, and it trusts the device's clock.
2. **Draw the terminator as a half ellipse** and make a new outline only when the phase has moved visibly, about every
   degree or two hours, as `SunStep` does for the sky's colors.
3. **Leave the light alone.** Color, strength and direction by night stay as in ADR 0010 and 0012.
4. **Record it in an ADR** that amends 0012's crescent, and test the formula against a few of USNO's phase times.

**For the user to decide:** whether a real phase should replace the crescent they asked for; how a new moon looks (1 to 3
above); where the hemisphere comes from; and whether the moon may turn its lit side away from the house, which about half
of the month requires.

## Not verified

- Nothing was seen on a device: neither a gibbous moon in this style nor its painter calls.
- The localized entity IDs were derived from source, not seen on a running HA.
- Meeus's book was not read, only code that cites it. The accuracy above rests on the comparison with USNO and JPL, not
  on a claim of the book.

## Sources

1. Home Assistant core `2026.12.3`,
   [`components/moon`](https://github.com/home-assistant/core/tree/2026.12.3/homeassistant/components/moon):
   `manifest.json`, `config_flow.py`, [`sensor.py`](https://github.com/home-assistant/core/blob/2026.12.3/homeassistant/components/moon/sensor.py),
   [`helpers.py`](https://github.com/home-assistant/core/blob/2026.12.3/homeassistant/components/moon/helpers.py#L35),
   `trigger.py`, `condition.py`. Older versions of `sensor.py`:
   [2022.6.0](https://github.com/home-assistant/core/blob/2022.6.0/homeassistant/components/moon/sensor.py#L79),
   [2026.11.0](https://github.com/home-assistant/core/blob/2026.11.0/homeassistant/components/moon/sensor.py),
   [2026.12.0](https://github.com/home-assistant/core/blob/2026.12.0/homeassistant/components/moon/sensor.py).
   Translations: the [2026.12.3 wheel](https://pypi.org/project/homeassistant/2026.12.3/#files). **Primary.**
2. Home Assistant core `2026.12.3`:
   [`default_config/manifest.json`](https://github.com/home-assistant/core/blob/2026.12.3/homeassistant/components/default_config/manifest.json),
   [`sensor/__init__.py`](https://github.com/home-assistant/core/blob/2026.12.3/homeassistant/components/sensor/__init__.py#L56)
   (the 30 s),
   [`entity_platform.py`](https://github.com/home-assistant/core/blob/2026.12.3/homeassistant/helpers/entity_platform.py#L221)
   and [`entity_registry.py`](https://github.com/home-assistant/core/blob/2026.12.3/homeassistant/helpers/entity_registry.py#L1482)
   (entity IDs),
   [`sun/entity.py`](https://github.com/home-assistant/core/blob/2026.12.3/homeassistant/components/sun/entity.py#L160),
   [`weather/const.py`](https://github.com/home-assistant/core/blob/2026.12.3/homeassistant/components/weather/const.py),
   [`bootstrap.py`](https://github.com/home-assistant/core/blob/2026.12.3/homeassistant/bootstrap.py#L250) and
   [`zone/__init__.py`](https://github.com/home-assistant/core/blob/2026.12.3/homeassistant/components/zone/__init__.py#L636).
   **Primary.**
3. `astral` 2.2, [`moon.py`](https://github.com/sffjunkie/astral/blob/2.2/src/astral/moon.py). **Primary.**
4. Home Assistant documentation,
   [Moon](https://github.com/home-assistant/home-assistant.io/blob/a741ef0cc80e939f071032697e439b48955cce75/source/_integrations/moon.markdown).
   **Primary.**
5. Kiosk Satellite, `PluginHostPolicy.kt` at
   [2026.11.14](https://github.com/jxlarrea/kiosk-satellite/blob/2026.11.14/app/android/app/src/main/kotlin/me/jxl/kiosk_satellite/plugins/PluginHostPolicy.kt#L7)
   and [2026.12.28](https://github.com/jxlarrea/kiosk-satellite/blob/2026.12.28/app/android/app/src/main/kotlin/me/jxl/kiosk_satellite/plugins/PluginHostPolicy.kt#L7);
   `plugin_host_api.dart` at
   [2026.11.14](https://github.com/jxlarrea/kiosk-satellite/blob/2026.11.14/app/lib/managers/plugins/plugin_host_api.dart#L536)
   and [2026.12.28](https://github.com/jxlarrea/kiosk-satellite/blob/2026.12.28/app/lib/managers/plugins/plugin_host_api.dart#L904);
   `plugin_entities.dart` at
   [2026.11.14](https://github.com/jxlarrea/kiosk-satellite/blob/2026.11.14/app/lib/managers/home_assistant/plugin_entities.dart)
   and [2026.12.28](https://github.com/jxlarrea/kiosk-satellite/blob/2026.12.28/app/lib/managers/home_assistant/plugin_entities.dart#L49).
   **Primary.**
6. The plugin SDK's
   [Home Assistant guide](https://github.com/jxlarrea/kiosk-satellite-plugins/blob/87ae68e57fd6fef914b925b5df2e6c3d7b794c5a/docs/home-assistant.md);
   Kiosk Satellite `2026.12.28`:
   [`celestial_astronomy.dart`](https://github.com/jxlarrea/kiosk-satellite/blob/2026.12.28/app/lib/ui/celestial_astronomy.dart#L420),
   [`celestial_controls.dart`](https://github.com/jxlarrea/kiosk-satellite/blob/2026.12.28/app/lib/ui/celestial_controls.dart#L445),
   [`celestial_location.dart`](https://github.com/jxlarrea/kiosk-satellite/blob/2026.12.28/app/lib/managers/screensaver/celestial_location.dart#L135),
   [`weather_mood_renderer.dart`](https://github.com/jxlarrea/kiosk-satellite/blob/2026.12.28/app/lib/ui/weather_mood_renderer.dart#L207).
   **Primary.**
7. USNO: [phase times, e.g. 2026](https://aa.usno.navy.mil/api/moon/phases/year?year=2026),
   [Phases of the Moon and Percent of the Moon Illuminated](https://aa.usno.navy.mil/faq/moon_phases),
   [Fraction of the Moon Illuminated](https://aa.usno.navy.mil/data/MoonFraction) (area and diameter); NASA,
   [Moon Phases](https://science.nasa.gov/moon/moon-phases/) (the new moon). Read 21 December 2026. **Primary.**
8. S. Keys, `meeus` v3 (commit `bfbd9ac`),
   [`moonillum.go`, `PhaseAngle3`](https://github.com/soniakeys/meeus/blob/bfbd9ac2c7f709c94f1dee190c633d24a723f628/v3/moonillum/moonillum.go).
   **Primary for the code, secondary for Meeus.**
9. JPL, [Horizons API](https://ssd.jpl.nasa.gov/api/horizons.api), the moon (301) and the sun (10) from the Earth's
   center: illuminated fraction 2026 and 2027, right ascension and declination 2026. Read 21 December 2026. **Primary.**
10. Android Developers, [`SystemClock`](https://developer.android.com/reference/android/os/SystemClock); AOSP,
    [`CalendarAstronomer.java`](https://android.googlesource.com/platform/external/icu/+/refs/tags/android-7.0.0_r1/android_icu4j/src/main/java/android/icu/impl/CalendarAstronomer.java#46)
    at 7.0. **Primary.**

- Casita itself: `src/`, `tests/`, [ADR 0001](../adr/0001-motion-read-off-the-clock.md),
  [ADR 0010](../adr/0010-voice-skin-lit-by-the-hour.md), [ADR 0012](../adr/0012-a-painted-sky.md). **Internal.**
