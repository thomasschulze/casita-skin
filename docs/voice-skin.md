# The voice skin

What Casita does while you talk to the voice assistant, with every number. The [README](../README.md) has the short version.

Like the built-in **Voice Only** skin it shows no text, only the figure: as large as the screen allows in full screen, or
as a small card at the bottom edge when docked.

## What Casita does in each state

| Voice Satellite state | Casita |
| --- | --- |
| Wake word | hops up in 450 ms: crouches, stretches in the jump, lands squashed and holds it for about 40 ms, so the landing reads as an impact |
| Listening (`listening`) | big eyes, a smile, curls an "ear" toward the speaker, its body bending 10° along its spine and leaning 3°; sound waves left and right and Casita as a whole pulse with your voice. When the assistant asks you something back (say "Shall I tell you more about it?"), it visibly perks up the moment Voice Satellite listens again: a small hop, the "ear" twitches to the side and swings back a little past where it was before it settles, the eyes grow briefly, and the sound waves are there at once. Only then does the microphone pick up your answer |
| Thinking (`processing`) | looks up to the right, goes "hmm", sways slowly, its top bending up to 6° from side to side; three thought bubbles rise from the roof one after another: flat round discs in Casita's color, as on the ESP32-S3-Box, each larger than the last |
| Speaking (`responding`) | the mouth opens with every syllable of the answer and switches between wide and round; nods on stresses, its top bending 3° into the nod, sways and bounces along. It starts as soon as the voice level shows the answer is audible, even while Kiosk Satellite still reports `processing` |
| Calm, overlay visible (`idle`, e.g. preview or an answer still fading out) | breathes about every 3.5 seconds, smiles, bends up to 2.5° from side to side over about 15.5 seconds, lets its eyes wander: they rest on one spot for 0.6 to 3 seconds, then dart to the next, now and then back to nearly straight ahead. A dart is timed at 30 ms for a small step, up to 80 ms from one side to the other, and about half the large darts come with a blink. About four times a minute, when they rest far out to one side for at least 1.8 seconds, the body leans up to 1.5° the same way, about 0.15 seconds behind them |
| Voice Satellite is off (e.g. preview with Voice Satellite turned off) | sleeps: gray, eyes closed ("-  -"), a gentle smile, its top drooping 6° to the left, deep breaths, and three "z" of three strokes each in its gray, that pop up one after another, small to large, each leaning its own way, and sway up to the right as they grow and fade, one every second |

In these states no breath and no sway is quite like the last, awake or asleep: each takes up to 14 % more or less time and goes up to 20 % less far.

In every awake state it blinks every 2.5 to 6 seconds, about one blink in seven twice in a row; like a real eyelid, it shuts in 55 ms and opens in 105 ms. With the blinks that come with its darts while calm, that makes about 12 to 20 blinks a minute, as people at rest blink. State changes blend smoothly and overlap: the eyes lead (90 % of the way in about 0.1 s), the face follows (0.13 s), then the body (0.2 s), and the sleepy gray settles last (0.4 s). The lean, the bend and the sideways slide gather speed out of the old pose and slow into the new one, without swinging past it.

## How the body moves

Casita bends like a drawn character: its body curves along its spine, the line from the middle of its floor up to its
roof's tip, by up to 20° at the tip, while its floor stays planted and its area stays the same. The eyes, the mouth, the
sound waves, the tear and the drop of sweat ride the curve, upright on the body where they sit, and the eyes stay round.
When it squashes by more than 3 %, its walls bulge out, each by up to 3 % of the house's width at its middle, and it is
drawn that much lower, so a squash still keeps its area. With **Gestures** off the voice skin stands straight.

When the house leans, bends or slides fast, its top is left behind, as in a soft body: the body bends back against the
motion by up to about 4°, the lower half later than the upper, so on the way back it stands in a slight S, swings just past its
pose once and is exactly in it again within 0.4 s. Gliding aside for a result panel and back on a landscape screen it
trails by at most about 1.4°. What moves the roof's tip slower than half the house's width a second, such as its breath, its
sway and its nod, leaves the body as it is. The tip of the roof dips by up to 3 % of the house's width for a moment when
the roof stops sharply on its way down, as after the wake-up hop or as it arrives in the lower half of a portrait screen,
and settles back in about 150 ms; the eaves, walls and face do not move with the dip, but the thought bubbles do. With
**Gestures** off the body neither trails nor dips.

## Soft light

With **Soft light** on, the default, a light falls on Casita from the top right, as if the sun or the moon stood there,
and tints and shades the whole body, as light does a painted surface: the tint and the shading are the light, with
no rim over them. The shading leans, bends and squashes with the house, so the light keeps coming from the same
place. Casita's color takes 80 % of the light's hue, taken relative to the light's own brightness, so the light's
color moves the hue and leaves the brightness; no color channel drops below 60 % of what it was for it, so a warm or
cool light leans the color and never replaces it. The sound waves, the "z", the thought bubbles and the music notes,
drawn in Casita's color, take the same tint, and are flat and not shaded, but for a low sun's slight gold (below). Then the color grows lighter toward the light and darker away
from it: about 7 % toward white at the top right, and at the bottom left 35 % toward the color the cool light filling
the shade gives it, the blue `#9DB4E0` in the voice skin by day, then about 7 % toward a deep shadow, `#14161B`, so it works for
any color, the sleeping grey and a blue in a blue sky too. The off-white face keeps
its color. Pixelguy, in the screensaver, takes the light's tint and is
lighter on his side toward it and dimmer on the other, about 5 % each way on a clear day and 3 % by night; at the wheel of his
sports car he only takes the tint, but for a low sun. The screensaver's props, the skateboard, the light
bulb's cap and the disguise, take the light's tint too and are shaded from its side; the legs' trousers, socks and shoes take only its
brightness, not its hue, so they stay black, grey and white by moonlight and, but for that slight gold, at sunset; the bulb's glass keeps its
white and is only shaded from the light's side; the shoes' black soles and the grey rims keep their color so they show
on the night sky, the steam is painted nearly white in any light, a slight cream toward a low sun, and the bulb's glow is a light of its own. Off,
Casita is flat and untinted; its props, pixel Casita and the solid house in the spins of the dance party and the moonwalk
keep their form, lit from the top right.

In the voice skin, full screen and docked, this light follows the time of day, by the same sun as the screensaver's
sky (see [Day and night](sky.md#day-and-night)), while the backdrop and the card stay as they are:

| Sun's elevation | Light on Casita |
| --- | --- |
| 15° and above | the plain warm white of the day, at full brightness; the default blue keeps its brightness within 3 % and only warms a little |
| 15° to 0° | warmer and warmer toward sunset or sunrise; from 6° down also dimmer; a golden sheen grows on the top right, nearly full by 3° |
| 0° to −6° | at its warmest at the horizon, then cooling slowly: from orange to ember in the evening, from peach to rose in the morning; the sheen full down to −2°, then fading |
| −6° to −12° | the glow and the sheen fade into the night |
| −12° and below | a pale, cool moonlight, two thirds as strong, that shades about 5 % each way instead of 7 %; Casita at 72 % of its own color's brightness |

With no sky around to show the sunset, the light takes more of the low sky's color than in the screensaver: at the
horizon and down to −6° it goes half of the rest of the way to it. The low sky's color is taken just above the
horizon, 92 % of the way down the sky, where its gold meets the ember, rose or orange band over it. A red or yellow
Casita glows in it. A blue one, with hardly any red to light up, would only turn teal, so the low sun lays a soft
golden sheen on the side facing the light instead: strongest at the top right of the roof and fading along a wide
curve, flat at the top and flatter still where it starts, so it shows strongly on about a fifth of the house and
rises out of the blue with no line, gone by the middle. Its color is the low sky's lifted halfway to a light
honey, `#FFE08A`, then three tenths of the way to a warm white, `#FFF8F0`, a pale gold, through a pale rose, so the blue
under it turns lilac on the way rather than green. While the sun is below the horizon, at dusk and at dawn, the gold is
lifted ever less toward the white, not at all by −6°, so the afterglow lays a warmer gold and the blue under it stays
warm. Where the gold and the blue cancel, the top right passes through a pale, greyish light: by evening at about 5° to
6° and at about −7°, by morning, under the softer sheen, from about 5° down to −6°. A fainter sheen,
as it comes and goes, keeps closer to the top right. It grows from 15° down, is nearly full by 3°, full down to −2°
and gone by −12°; a rising sun's is at most 85 % as strong and its color peach rather than honey. It lies at most 80 %
over the color, in the same fill as the shading, under the face, and it leans, bends and squashes with the house.
A color takes as much of it as it has little red: the default blue all of it, a navy nine tenths, a green 70 to 90 %, a violet
about half (a blue violet such as `#7A4FD0`; a pink violet, whose red is its brightest channel, as little as a red), and a
red, orange, yellow or the sleeping grey 15 %, only a touch brighter at the top. Under the sheen such a
color also takes that much less of the light's hue, so the default blue stays blue under the gold rather than turning
teal (`#15A3D2` at sunset instead of `#1A989A`).

While the sheen shows, what is drawn around Casita takes a slight gold of the same color, seen only on a second look:
the thought bubbles, and in the screensaver the hearts, the skateboard, the legs, the bulb's cap, the steam, the
disguise, Pixelguy with his skateboard, his parachute, his sports car and its smoke, on their side toward the light, gone
three quarters of the way across, on Pixelguy a little sooner; of his rope only the strip of light on it takes any. The car
and its smoke also turn about 7 % lighter toward the sun and as much dimmer away from it, the parachute
about 6 % lighter and 5 % dimmer. The sound waves and the "z", and in the
screensaver the music notes, the tear, the drop of sweat and the sparkles, are too small for sides and take about two
thirds of it all over. At its fullest it mixes a color 17 % toward the gold, a blue about a quarter toward a rosier one;
the darker a thing, the less it takes, so black trousers stay black. The face, the bulb's glass, the landscape in the
disguise's lenses and pixel Casita take none.

The color of the clear sky's top gradually replaces the cool blue in
the shade from 6° down. Clouds and lightning do not count here; the weather only tells day from night where the sun
entity does not. The light keeps coming from the top right. When Casita appears, the light is at once that of the
hour; should the sun jump while it shows, as when Home Assistant's first state arrives, the light glides there within
a few seconds.

## Speaking with the voice level

The mouth follows the voice level that Kiosk Satellite also sends for its reactive bar (`voice.level`, about 30 times
a second), opening quickly and closing a little more softly. If **Reactive activity bar** is turned off, Kiosk
Satellite sends no level; Casita then keeps speaking with artificial syllables and switches from thinking to speaking only
with `responding`.

## Room for results

With the [Voice Satellite LLM Tools](https://github.com/jxlarrea/voice-satellite-card-llm-tools), Kiosk Satellite also
shows a result over Casita in full screen: images, videos, the weather forecast, a stock or crypto price, the picture
of a Wikipedia article or a thumbnail from a web search. So that the result does not cover Casita, Casita slides aside
and shrinks: in landscape to the left of the result, in portrait into the lower half. Casita stays there as long as
Kiosk Satellite shows the result, including during follow-up questions, and comes back when the overlay disappears or a new
conversation begins, for instance with the wake word: Kiosk Satellite then removes the result. When docked, Kiosk
Satellite shows no result; the card stays as it is. Switching between docked and full screen while the result is
still shown keeps Casita aside.

A plugin does not receive the results themselves. Casita recognizes them by the tools the assistant calls
(`search_images`, `search_videos`, `get_weather_forecast`, `get_financial_data`, `search_wikipedia`, `search_web`),
and for that needs the switch **Show tool usage** under **Voice Satellite > Conversation** (on by default). If a tool
fails, Casita still moves aside although no result appears. The same goes for a web search where none of the hits
has a thumbnail: Kiosk Satellite then shows no picture.
