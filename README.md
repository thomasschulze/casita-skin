# Casita – voice skin and screensaver for Kiosk Satellite

A plugin for [Kiosk Satellite](https://github.com/jxlarrea/kiosk-satellite) that shows the voice assistant as an
animated house called Casita. It looks like the house on the ESP32-S3-Box, which also gave it its name, and like the
built-in **Voice Only** skin it shows no text, only the figure: as large as the screen allows in full screen, or as a
small card at the bottom edge when docked.

Casita moves its mouth with the answer and makes a fitting gesture at every step. The plugin also brings
a [screensaver](#screensaver) where Casita floats in a sky that follows the sun through the day, from the stars of
the night through dawn, sunrise, noon and sunset to dusk, performs little acts now and then and, if you like, shows the [weather](#weather) and reacts to it, and
[dances](#music) while your music plays.

![Casita listening, thinking, answering and falling asleep](docs/casita.gif)

## What Casita does

| Voice Satellite state | Casita |
| --- | --- |
| Wake word | hops up in 450 ms: crouches, stretches in the jump, lands squashed and holds it for about 40 ms, so the landing reads as an impact |
| Listening (`listening`) | big eyes, a smile, curls an "ear" toward the speaker, its body bending 10° along its spine and leaning 3°; sound waves left and right and Casita as a whole pulse with your voice. When the assistant asks you something back (say "Shall I tell you more about it?"), it visibly perks up the moment Voice Satellite listens again: a small hop, the "ear" twitches to the side and swings back a little past where it was before it settles, the eyes grow briefly, and the sound waves are there at once. Only then does the microphone pick up your answer |
| Thinking (`processing`) | looks up to the right, goes "hmm", sways slowly, its top bending up to 6° from side to side; three thought bubbles rise from the roof one after another |
| Speaking (`responding`) | the mouth opens with every syllable of the answer and switches between wide and round; nods on stresses, its top bending 3° into the nod, sways and bounces along. It starts as soon as the voice level shows the answer is audible, even while Kiosk Satellite still reports `processing` |
| Calm, overlay visible (`idle`, e.g. preview or an answer still fading out) | breathes about every 3.5 seconds, smiles, bends up to 2.5° from side to side over about 15.5 seconds, lets its eyes wander: they rest on one spot for 0.6 to 3 seconds, then dart to the next, now and then back to nearly straight ahead. A dart is timed at 30 ms for a small step, up to 80 ms from one side to the other, and about half the large darts come with a blink. About four times a minute, when they rest far out to one side for at least 1.8 seconds, the body leans up to 1.5° the same way, about 0.15 seconds behind them |
| Voice Satellite is off (e.g. preview with Voice Satellite turned off) | sleeps: gray, eyes closed ("-  -"), a gentle smile, its top drooping 6° to the left, deep breaths, rising "z" |

In these states no breath and no sway is quite like the last, awake or asleep: each takes up to 14 % more or less time and goes up to 20 % less far.

In every awake state it blinks every 2.5 to 6 seconds, about one blink in seven twice in a row; like a real eyelid, it shuts in 55 ms and opens in 105 ms. With the blinks that come with its darts while calm, that makes about 12 to 20 blinks a minute, as people at rest blink. State changes blend smoothly and overlap: the eyes lead (90 % of the way in about 0.1 s), the face follows (0.13 s), then the body (0.2 s), and the sleepy gray settles last (0.4 s). The lean, the bend and the sideways slide gather speed out of the old pose and slow into the new one, without swinging past it.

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

With **Soft light** on, the default, a light falls on Casita from the top right, as if the sun or the moon stood there,
and tints and shades the whole body, as light does a painted surface: the tint and the shading are the light, with
no rim over them. The shading leans, bends and squashes with the house, so the light keeps coming from the same
place. Casita's color takes 80 % of the light's hue, taken relative to the light's own brightness, so the light's
color moves the hue and leaves the brightness; no color channel drops below 60 % of what it was for it, so a warm or
cool light leans the color and never replaces it. The legs take the same tint, and so do the sound waves, thought
bubbles and "z" drawn in Casita's color. Then the color grows lighter toward the light and darker away
from it: about 7 % toward white at the top right, and at the bottom left 35 % toward the color the cool light filling
the shade gives it, the blue `#9DB4E0` in the voice skin by day, then about 7 % toward the dark of the legs, so it works for
any color, the sleeping grey and a blue in a blue sky too. The off-white face keeps
its color, as do the socks, the shoes and the accents with colors of their own, such as the music notes, black with a thin grey rim; off, Casita is flat and untinted.

In the voice skin, full screen and docked, this light follows the time of day, by the same sun as the screensaver's
sky (see [Day and night](#day-and-night)), while the backdrop and the card stay as they are:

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
curve, flat at the top and flatter still where it starts, so it shows strongly on about a quarter of the house and
rises out of the blue with no line, gone a little past the middle. Its color is the low sky's lifted halfway to a light
honey, `#FFE08A`, then a fifth of the way to a warm white, `#FFF8F0`, a pale gold, through a pale rose, so the blue
under it turns lilac on the way and never grey or green. A fainter sheen,
as it comes and goes, keeps closer to the top right. It grows from 15° down, is nearly full by 3°, full down to −2°
and gone by −12°; a rising sun's is at most 85 % as strong and its color peach rather than honey. It lies at most 85 %
over the color, in the same fill as the shading, under the face, and it leans, bends and squashes with the house.
A color takes as much of it as it has little red: the default blue all of it, a navy nine tenths, a green 70 to 90 %, a violet
about half (a blue violet such as `#7A4FD0`; a pink violet, whose red is its brightest channel, as little as a red), and a
red, orange, yellow or the sleeping grey 15 %, only a touch brighter at the top. Under the sheen such a
color also takes that much less of the light's hue, so the default blue stays blue under the gold rather than turning
teal (`#15A3D2` at sunset instead of `#1A989A`). The color of the clear sky's top gradually replaces the cool blue in
the shade from 6° down. Clouds and lightning do not count here; the weather only tells day from night where the sun
entity does not. The light keeps coming from the top right. When Casita appears, the light is at once that of the
hour; should the sun jump while it shows, as when Home Assistant's first state arrives, the light glides there within
a few seconds.

The mouth follows the voice level that Kiosk Satellite also sends for its reactive bar (`voice.level`, about 30 times
a second), opening quickly and closing a little more softly. If **Reactive activity bar** is turned off, Kiosk
Satellite sends no level; Casita then keeps speaking with artificial syllables and switches from thinking to speaking only
with `responding`.

### Room for results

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

## Screensaver

The **Casita** screensaver shows the house at the same size and in the same way as the voice skin in full screen, floating in
its color as it does there, in front of a sky that follows the sun (see [Day and night](#day-and-night)): by day blue
with the sun, by night a deep blue with twinkling stars and a cream moon in its real phase, and in between the colors of dawn,
sunrise, sunset and dusk. The whole sky is drawn in code as if painted by the same hand as Casita: soft, rounded shapes
in one light, deeper and paler with distance, and nothing that moves without easing in and out. Sun and moon are the same size; the moon and the high sun stand at the same spot in the top right, as
far from the top edge as from the right one, and a lower sun stands straight below it, down to the bottom edge. Between acts it floats calmly as in the voice skin: it
breathes, smiles, blinks and lets its eyes wander. After each pause, a random act follows, never the same one twice in
a row as long as there is more than one to choose from. The **Dance party** plays only while [music](#music) plays,
**Happy** and **Sad** only in [weather](#weather) that fits them:

| Act | What happens |
| --- | --- |
| Chat | hops as for the wake word, listens with sound waves, thinks with thought bubbles and chats with a nodding mouth, like a voice turn in the voice skin |
| Nap | falls asleep gray with "z", dozes briefly with half-open eyes and wakes up with a hop |
| Sneeze | arches back 9° and draws a breath, sneezes forward with an "achoo!", its top whipping 14° ahead, eyes squeezed shut, shakes itself off |
| Dance | bobs and sways to the beat, hips first, eyes happily closed, music notes rise |
| Yawn | stretches long, arching 8° to the left, with a big, round mouth and closed eyes, shakes off the tiredness |
| Somersault | crouches and holds it, springs off stretched tall, rises, turns a somersault around its middle, drawn up to 16 % smaller while it is turned, and lands upright and squashed, holding it for about 40 ms; the touchdown sets it wobbling by up to 3° for 0.65 seconds |
| Wink | looks at you, winks with one eye and sends little hearts |
| Shooting star | a shooting star crosses the sky, Casita follows it with big eyes, its body bending after it, and makes a wish with its eyes closed |
| Hiccups | hops up suddenly a few times, with big eyes and a small "o" |
| Wow | "Wow!": dips forward for an instant with narrowed eyes, then jerks back with a small hop, its top whipping back 12°, stretches up, makes huge eyes that pop a little past their size and settle, and a round mouth, golden sparkles twinkle around the roof, then it smiles happily |
| Ponder | thinks really hard: looks up with "hmm", squints, sways heavily, scrunches up, a drop of sweat runs down the wall, steam rises from the roof, the thought bubbles bob twice as fast, until a light bulb lights up above the roof: "Aha!" with big eyes, a grin and a hop |
| Kickflip | jumps onto a skateboard that appears beneath it, rolls happily to the right, across to the left and back to the middle, leaning into it in an S with its floor flat on the board, crouches and does a kickflip: the board spins a full turn beneath it, Casita watches it with big eyes, lands squashed on it, which sets it wobbling by up to 3° for 0.6 seconds, and beams with golden sparkles; then it hops off and the board rolls away |
| Ollie | jumps onto a skateboard, rolls happily to the left, across to the right and back to the middle in the same S, crouches and pops an ollie: board and house tip nose up, its top bending back toward upright, and jump high into the air together, the board as if glued to it, and level out again at the top; Casita lands squashed, wobbles as after the kickflip, winks with a grin, hops off, and the board rolls away to the left |
| Dance party | only while music plays: 16 seconds of eight different moves, two seconds each at 120 beats a minute, while music notes rise: a step touch to both sides, a low twist of its middle with a round "ooh", a spin about its own axis until it is only a sliver, a moonwalk on little legs, gliding backwards to the left, spinning on its toes and gliding back, two jumps with big eyes, rocking out with a squash on every beat, a slow lean far to the right and left, and as the finale a crouch and a high leap with golden sparkles, landing in a pose with a wink and a grin |
| Moonwalk | grows little legs in white socks and black shoes and stands up on them, the house a little smaller, and moonwalks to the beat while music notes rise: facing right, it glides backwards to the left, one shoe planted on its toe while the other slides flat past it, the two swapping on every beat (120 a minute); it spins round on its toes, glides all the way across to the right facing left, spins again and glides back to the middle, where it rises onto the tips of both shoes with eyes shut and a round "ooh", then settles back down as the legs tuck away; 9.5 seconds, and a dance, so it also plays while music plays |
| Happy | only in sun or snow: a wide, open grin, eyes squeezed shut with joy ("^ ^") and two happy hops; in snow its eyes follow the flakes; 6.5 seconds |
| Sad | only in rain, thunderstorms, hail or sleet: a sad arc instead of the smile, smaller, tired eyes looking down, Casita sags and droops to one side, and a tear rolls down the wall; 7 seconds |

![Casita moonwalking in the screensaver](docs/screensaver.gif)

In the screensaver the body trails every fast lean, bend and slide of the acts in the same way, the sneeze's whip and the
dance's sway included, but not a turn of more than 300° a second, as in the flip, and the roof's tip dips when the roof
stops sharply on its way down. What hangs on the roof goes with the dip and bends with the roof under it: the steam, the light bulb, the thought
bubbles and the glints of amazement; the music notes and hearts
stay put, and the drop of sweat stays on the wall, riding only the body's bend. It needs no setting.

Against burn-in, the whole of Casita sways very slowly a little to the left and right, the stars drift to the left,
the nearer the faster, coming round every 12 to 25 minutes, and clouds, the far cloud bank and fog drift too. Sun and moon stay in place, the sun apart from its slow climb and descent, but sway barely noticeably, and at random times, every 12 to 48 seconds
and every 30 on average, they move more visibly for 4 seconds: the sun turns its rays a little back and forth, stretches them and lets
its glow swell; the moon rocks back and forth and grows a little. For more protection, also turn on the
screensaver's pixel shift in Kiosk Satellite.

Select **Casita** under **Screensaver > Screensaver mode**, also in a schedule entry. As always,
Kiosk Satellite decides when it starts, how bright it is and what ends it; widgets and At a Glance sit on top
of it as usual. Whether the sky is day or night depends on the time of day, not on the theme.

### Night rest

During night rest Casita mostly sleeps: gray, with closed eyes and rising "z". Now and then, in the middle of a pause,
it looks around sleepily with half-open eyes and falls asleep again. The pauses are four times as long (at least one
minute on average), and only the quiet acts **Yawn** and **Shooting star** (the latter only in the night sky) play; for
them it wakes up drowsily, plays them and falls asleep again. All other acts wait for the morning, and Casita sleeps
through [music](#music) too. When night rest begins, Casita slowly dozes off; in the morning it wakes up with a hop. An
act in progress still plays to the end: in the evening it starts to doze off over the act's last 1.2 seconds, in the morning it hops only
once the act is over. The weather stays in the sky as always, but Casita sleeps the same in all of it; only at lightning
does it twitch briefly.

Night rest follows the device's clock and time zone: by default from 22:00 to 7:00, spanning midnight. If start and end
are the same or **Night rest** is off, Casita is awake around the clock.

The screensaver needs a version of Kiosk Satellite with native screensavers. Older versions do not offer it and note
that in the plugin's log; the voice skin works there all the same.

### Day and night

The screensaver's sky follows the sun's **elevation**, its height above the horizon in degrees, in any weather:

| Elevation | Sky | Sun, moon and stars |
| --- | --- | --- |
| −18° and below | deep night: deep indigo into a blue-violet at the horizon, dim enough to sleep by | stars and the cream moon in its phase |
| −12° | nautical twilight: deep blue, the first rose of the morning or the last plum of the evening low down | stars and moon in full |
| −6° | dawn: violet into rose and peach; dusk: plum under an ember afterglow | stars at half strength, the moon's lit part at 71 %, a full moon's at 91 % |
| 0° | sunrise in coral and gold; sunset in violet, magenta, ember and gold | the orange sun half above the bottom edge |
| 6° | golden hour: nearly the day's blue, a fresh peach low down by morning, honey by evening | the sun turning yellow, yellow from 10° |
| 12° to 30° | day: a clean cerulean into a pale turquoise and cream | the sun climbing to its spot top right, which it reaches at 30°, or at noon on a day whose noon is lower |
| 50° and above | high noon: a deeper, crisper blue | the sun at its spot |

Each sky blends five colors from the top down to the horizon, set at 0, 34, 62, 84 and 100 % of the way, so the hue
turns on the way down and the richest color lies in a band above the horizon; where blue meets the glow it passes
through violet and rose, by day through turquoise and cream, never through grey. Mornings are cooler and pinker than
evenings. Between the steps the colors blend smoothly, so the sky lightens through the morning and darkens through the
evening. A low sun spreads its light along the horizon from 14° down, strongest from 4° to −2°; once it has set, a
belt of rose or ember light stays until −14°. A far bank of clouds always lies low on the horizon behind the house, in
three rows that drift and breathe, 10 % of the screen's height in clear weather and about 13 % under `pouring` or a storm, no higher on a portrait screen than on a square one; the
sun rises out of it and sets into it, and a low sun shines through it from behind.

The sun is a disc with a hot core, a tight corona, a wide bloom and twelve soft rays of uneven length. The moon is
cream, with up to five faint grey-beige maria, a cool earthshine on its dark part and a faint cream halo. The stars
lie in three depths, the far ones tiny and gathered along a milky band, the near ones few and bright, some of them now
and then sparkling; they thin out and dim toward the horizon and fade around the moon. Stars and moon appear once the sun is 2° below the horizon and shine in full from 10° below; the sun has
sunk below the bottom edge of the screen, its rays included, by about −4° on a landscape screen and sooner on a
portrait one. The sun climbs straight up from the bottom edge, quickly at first and
then more slowly, as the sine of its share of the way to 30°. Where the day's solar noon stands lower than that, as in
a German winter with a noon of about 15°, the way ends at that noon instead (but not below 5°), so the winter sun
too climbs to its spot by noon rather than staying near the bottom edge all day; below the horizon it sinks as on any
other day. The shooting star comes only once the stars are out, while the
sun is 6° or more below the horizon and they shine at half strength or more. This has nothing to do with
[night rest](#night-rest): that decides when Casita sleeps, not what the sky looks like.

The moon shows its real phase, worked out from the device's clock to within about an hour, in steps of about half an
hour. As seen from the north, a waxing moon is lit on the lower right and a waning one on the lower left; with
**Southern Hemisphere** on it is the other way round, with the maria upside down. Around new moon, when the real moon
cannot be seen, a thin crescent of 4 % of the disc stays, and the light turns through straight down from one side to the
other. A full moon is cream all over and shows all five maria. The phase changes only how the moon looks: its place in the
top right and its light on Casita and the clouds are the same every night.

With **Soft light** on, this sky also tints and shades Casita, from where the light really is: from the sun by
day and from the moon by night, blended through twilight, so from the top right while they stand in their corner and
from the lower right while a low sun sinks toward the bottom edge, more steeply on a portrait screen. By day it is a
warm white; below 15° it warms toward the color of the low sky, most at the horizon, so Casita turns warmer at sunrise
and sunset. The low sun also lays the voice skin's golden sheen (see [What Casita does](#what-casita-does)) on the side
facing it, by the same hours and strength, but from where the sun really stands: on the lower right as it sets, along
the floor on a portrait screen, turning with the sun and the house as it leans, jumps and flips. While the sheen glows
the light keeps to the sun; it turns to the moon only as the sheen fades through dusk, mostly while the sun sinks from
about −7° to −11°. Light clouds leave about 70 % of the sheen, dense clouds, fog, rain, snow and storms none; a flash
of lightning is white, not gold. By night it is a pale, cool moonlight, about two thirds as strong. Dense clouds, fog, rain, sleet, hail and
snow make it greyer and fainter, to about 60 % of its strength and to about half in a downpour or a storm; light clouds
dim it only a little, wind not at all. A flash of lightning makes it bright white for the length of the flash. The
shading follows the light's strength: 8 % each way on a clear day, about 5 % by night or under dense clouds (about 3 %
with both), about 4 % in a downpour or a storm, and never more than 8 %, not even in a flash. The tint follows the
scene's brightness too: a clear night lets 60 % of the day's light reach Casita's color, dense clouds about 88 % and a
downpour or a storm about 86 % (light clouds about 96 %), both together the product, and a flash of lightning brings it
back to full. However dark the scene, Casita keeps at least 72 % of its own color's brightness, so a red house stays
red under the moon, only darker and cooler. The side away from the light leans 35 % toward the color the top of
the sky gives it, and not at all in a flash.

The screensaver learns where the sun stands from the Home Assistant **Sun entity**, `sun.sun` by default, which Home
Assistant creates by itself. It reads the entity's state (`above_horizon` or `below_horizon`) and its attributes: the
`elevation`, whether it is `rising`, and the times of the next dawn, sunrise, solar noon, sunset, dusk and solar
midnight (`next_dawn`, `next_rising`, `next_noon`, `next_setting`, `next_dusk`, `next_midnight`). These are the same
values the sensors `sensor.sun_next_dawn` to `sensor.sun_next_midnight`, `sensor.sun_solar_elevation` and
`binary_sensor.sun_solar_rising` show, so they need not be enabled or chosen. From solar noon (or midnight), sunrise
and dawn (or sunset and dusk) the screensaver works out the sun's course through the day, so the sun rises and sets
smoothly between Home Assistant's updates, minutes apart; the elevation Home Assistant last reported corrects that
course. If the reported elevation strays more than 5° from the course, the screensaver uses that elevation alone
and keeps only the day's noon from the times. With only the state, the sky is the plain day sky (the sun at 30°) or the deep night (−30°).
Without the times the noon is unknown, and the sun's way always ends at 30°.

If the sun entity is empty, unreachable or has no state, the screensaver goes by the weather as far as that gives away
the time of day (`sunny` only by day, `clear-night` only by night), and otherwise by the device's clock: day from 7:00
to 19:00, again with the plain day sky or the deep night. When the sun jumps, as when Home Assistant's first state
arrives, it glides to its new place within a few seconds (two thirds of the way in one second); when the screensaver
starts, it stands there at once. The same sun lights Casita in the voice skin.

### Weather

If you pick a Home Assistant **Weather entity** in the settings (say `weather.forecast_home`), the current weather
appears in the screensaver's sky, and Casita reacts to it. Without an entity, while Home Assistant is unreachable or the
entity has no state or one not listed here (such as `exceptional`), the day or night sky stays without weather. Every
weather appears in both the day and the night sky:

| Weather in Home Assistant | Sky | Casita |
| --- | --- | --- |
| `sunny` | clear sky: blue with the sun by day | now and then happy |
| `snowy` | an overcast sky, pale and soft; fine snow dust far off, round flakes swaying down each on its own path, and a few large near ones, some of them six-armed crystals turning slowly | now and then happy, watching the flakes |
| `rainy`, `pouring` | an overcast sky, lower and darker with `pouring`; rain in three depths: a pale veil of fine rain far off, tapering drops, and a few long, soft ones before the house; `pouring` falls faster in longer drops and comes in broad sheets that sweep across | now and then sad |
| `lightning`, `lightning-rainy` | thunderstorm: a teal and indigo sky, thunderheads towering into a dark ceiling, rain driven at a slant, and a branching bolt of a shape of its own each time, whose cold light lights the sky, the clouds and Casita | now and then sad, flinches at every flash |
| `hail` | an overcast sky, cold; round, glassy hailstones with a bright spot on their lit side drop fast and nearly straight, many small pale ones far off, a few large ones before the house | now and then sad |
| `snowy-rainy` | sleet: an overcast sky, cold; thin rain with heavy, wet flakes that drop in it rather than drift, many small ones far off | now and then sad |
| `partlycloudy` | a few rounded clouds drifting at three depths, lit by the sun or the moon | as always |
| `cloudy` | an overcast sky, calm and soft: a layered ceiling high up, with larger, lower clouds drifting before it | as always |
| `fog` | deep, soft banks of fog rolling across the lower sky, thickening toward the bottom; the sun or moon glows in them | as always |
| `windy`, `windy-variant` | ribbons of air blow in from the left, some curling over on the way, leaves and petals tumble across, clouds drift four times as fast | as always |
| `clear-night` | clear sky: stars and moon by night | as always |

The overcast sky is a ceiling of cloud hanging from the top edge, 17 % (snow) to 20 % (`pouring`, storm) of the
screen's shorter side deep, in three rows that drift to the right at their own pace and breathe, its ragged lower edge
catching the light, a little brighter sky glowing through where the near row hangs shallow. It is brighter and warmer
where the sun stands behind it, warmed underneath by a low sun at sunset and faintly lit by the moon at night. Below
it three larger clouds (four when `pouring`; in a storm two thunderheads and two heavy clouds) hang lower, darker and
faster. On a portrait screen the ceiling hangs deeper and the clouds spread lower; more than a quarter taller than wide, two
more join them, so the overcast reaches down to the roof. The sky under it brightens toward the horizon,
blue-grey with a little warmth low down, a storm's teal and indigo above a pale rose-grey light far off.

Clouds come in three depths: the farther, the smaller, paler and slower (a far one takes about twelve minutes to come round,
a near one four to five), each floating up and down a little while its billows swell and settle. All of them, the
cloud bank, the fog and the hail share one light: their side toward the sun or the moon takes its color, the side
away from it a bluer, violet shade, and the sky's own color lies over the far ones. A cloud that drifts before the sun
takes its warm light and never cuts it into a crescent.

Light clouds (`partlycloudy`) leave 80 % of the light of the sun, the stars and the moon; dense clouds, fog, rain,
hail, sleet and snow about a third (35 %), and `pouring` and storms a fifth; wind none of it. The day sky turns toward
the overcast one by as much. Behind dense clouds the sun loses its rays and its edge and keeps its warmth: a bright, soft
core in a wide glow, which melts into a warm patch the thicker they are. The moon behind them, as in twilight, fades its dark part
first and its lit part last, a full moon's the least (it keeps 83 % where a crescent keeps 59 %), so it stays cream in
every phase. Through twilight the weather's colors turn gradually from the day's to the
night's, from 6° above the horizon down to 12° below it, the same way the overcast sky darkens; far hail and
sleet fade into the night, to a quarter of their day strength.

Casita shows its mood only now and then, in one of two acts that come up at random like the others, but only in fitting
weather:

| Mood | Act | How |
| --- | --- | --- |
| happy | **Happy**, 6.5 seconds | comes over 0.8 seconds and fades over the last 1.2: a wide, open grin, eyes squeezed shut with joy ("^ ^"), and a hop after 1.2 and after 3.8 seconds; in snow the eyes look up and follow the flakes from side to side |
| sad | **Sad**, 7 seconds | comes over 1 second and fades over the last 1.2: a sad arc instead of the smile, smaller, tired eyes looking down, Casita sags 4 % and its roof droops 8° to the left, and one tear rolls down the wall from 2 to 4.6 seconds |

With every act on and the default pause of 15 seconds, a mood comes roughly every 5 minutes by day. Neither act plays
during [night rest](#night-rest), or while [music](#music) plays and a dance is switched on. An act in progress plays to
the end when the weather changes.

In pauses, in all other acts and asleep, Casita's face and movements are the same in any weather; only the soft light on
it follows the sky (see [Day and night](#day-and-night)). The one exception is a storm: Casita flinches at every flash, also
in the middle of an act, squashing by up to 8 % with eyes up to 45 % bigger for 0.7 seconds. Asleep it only twitches.

### Music

If you pick a Home Assistant **Music player** in the settings (a `media_player` entity, say
`media_player.living_room`), Casita dances while it plays: as long as its state is `playing`, the screensaver plays only
the three dances, **Dance party**, **Dance** and **Moonwalk**, taking turns, and the pauses between them are a quarter as long as
usual, but at least 2 seconds on average (with the default 15 seconds, 3.75 seconds, again randomly up to 30% shorter
or longer).
In those pauses Casita bops to the beat: it rocks 3 degrees to either side and bounces at 120 beats a minute. When the
music starts during a pause, the pause starts over at the short length, so with the default pause the dancing begins
within 5 seconds; the bop
fades in and out over about a second. When the music stops (`paused`, `idle`, `off` or anything else), the act in
progress still plays to the end, then the usual acts and pauses return, and the dance party waits for the next song.

If all three dances are switched off, music changes nothing. Without a music player, while Home Assistant is unreachable or
the entity has no state, the dance party never plays. During [night rest](#night-rest), Casita sleeps through the music.

## Settings

Under **Settings > Plugin Manager > Casita**:

| Setting | Meaning |
| --- | --- |
| Casita's color | Default is the ESP32-S3-Box blue (`#18BCF2`). Casita turns gray while asleep. Applies to the voice skin and the screensaver. |
| Gestures | Voice skin only: hopping, tilting, bending, swaying, nodding, breathing and the body trailing fast moves. When off, only eyes, mouth, thought bubbles, sound waves and "z" move. |
| Soft light | On by default: Casita's color tinted by the light and the body shaded a little lighter toward it and darker away from it, from the top right in the voice skin, from the sun or moon in the screensaver. In both it follows the time of day: a warm white by day, warmer at sunrise and sunset with a soft golden sheen on the side facing the low sun, darker and cooler by night, never below 72 % of its brightness (see [Day and night](#day-and-night)); clouds and lightning change it only in the screensaver. When off, Casita is flat, as before 3.5.0. Applies to the voice skin and the screensaver. |

In the **Screensaver** group:

| Setting | Meaning |
| --- | --- |
| Pause between acts | 5 to 120 seconds, default 15. Each pause is randomly up to 30% shorter or longer. |
| Night rest | On by default. During night rest Casita mostly sleeps and wakes only rarely and briefly (see [Night rest](#night-rest)). |
| Night rest starts at, Night rest ends at | an hour of the day from 0 to 23 on the device's clock, by default 22 (22:00) and 7 (7:00). Night rest may span midnight; equal hours mean no night rest. |
| Chat, Nap, Sneeze, Dance, Yawn, Somersault, Wink, Shooting star, Hiccups, Wow, Ponder, Kickflip, Ollie, Dance party, Moonwalk, Happy, Sad | one switch each, all on. The screensaver picks at random among those that are on and fit the moment: Happy and Sad need a weather entity and fitting weather (see [Weather](#weather)). If all are off or none fits, Casita just stands calmly. Changes apply at once; an act in progress still plays to the end. |
| Weather entity | Optional, empty by default. A Home Assistant `weather` entity whose weather the screensaver shows (see [Weather](#weather)). The picker shows only weather entities (older Kiosk Satellite versions show all; anything other than `weather.*` is ignored). |
| Sun entity | `sun.sun` by default. A Home Assistant `sun` entity whose elevation and times of dawn, sunrise, noon, sunset and dusk set the screensaver's sky and the sun's height, and the soft light on Casita in the voice skin (see [Day and night](#day-and-night)). Empty: day or night by the weather and the device's clock. |
| Southern Hemisphere | Off by default. For homes south of the equator: shows the screensaver's moon the way it looks there: its maria upside down, lit on the lower left while it waxes and on the lower right while it wanes (see [Day and night](#day-and-night)). |
| Music player | Optional, empty by default. A Home Assistant `media_player` entity; while it plays, Casita dances (see [Music](#music)). The picker shows only media players (older Kiosk Satellite versions show all; anything other than `media_player.*` is ignored). |

Casita also follows **Voice Satellite > Appearance**: *Theme* (Auto, Light, Dark), *Background* (opacity of the
full-screen background; the skin's default is opaque, as with Voice Only), *Overlay mode* (full screen or docked) and
*Reactive activity bar*. *Text size* plays no part because the skin shows no text.

In full screen with *Background* at 100 % or the skin's default, Kiosk Satellite 2026.12.27 and newer stop drawing the
dashboard under Casita once it has faded in, which can make the animation smoother on slow tablets. The dashboard stays
loaded and is back as Casita fades out. With a lower *Background*, in the docked look and on older versions, it is drawn
all along. Lowering *Background* while Casita is on screen brings the dashboard back at once; raising it to 100 % again
takes the dashboard away only the next time Casita comes up or switches to full screen.

Select the skin under **Voice Satellite > Appearance > Skin for assistant 1** (or 2): Casita is listed there after the
built-in skins. **Preview** shows it for five seconds.

## Privacy

With `host.read` the plugin reads only Voice Satellite's state, the voice level and the appearance settings; with
`voice.skin` and `overlay` it draws the voice skin. It gets no audio. For [room for results](#room-for-results) it asks
for `voice.text`: with it, Kiosk Satellite also sends it what was said and answered, as far as **Voice Satellite >
Conversation** shows those lines. Of that, the plugin looks only at the names of the tools called and at whether the
text is an announcement; it does not read the command or the answer, keeps nothing and writes nothing to the log. It
sends nothing and needs no network. For the screensaver it asks for `screensaver`: it draws it, nothing more. Also with
`host.read`, through Kiosk Satellite's connection to Home Assistant, it reads the state and attributes of exactly the
chosen sun entity (such as `below_horizon` with its elevation and the times of sunrise and sunset), for the
screensaver's sky and for the light on Casita in the voice skin, and, if chosen, the state of the weather entity (such
as `rainy`) and of the music player (such as `playing`), each with the time of its last update, and nothing else from
Home Assistant; it calls no services and writes nothing it reads from them to the log. The moon's phase comes from the
device's clock alone, and the hemisphere from a switch, so no location is read.

## Installation

### Community Plugins (recommended)

Casita is listed in [Community Plugins](https://kiosksatellite.com/plugins/). Use the button below to open it in your Kiosk Satellite and install it.

[![Install in Kiosk Satellite](https://kiosksatellite.com/img/badges/plugin-add.svg)](https://kiosksatellite.com/redirect/plugin/?repository=thomasschulze/casita-skin)

Or search for `Casita` in Kiosk Satellite under **Settings > Plugin Manager > Browse plugins**.

### Manual

1. Open **Settings > Plugin Manager** in Kiosk Satellite and turn on **Enable Plugins**.
2. Choose **Add plugin**, paste `https://github.com/thomasschulze/casita-skin` and choose **Preview**.
3. Review the plugin, choose **Trust and install** and turn it on.

Then choose the skin **Casita** under **Voice Satellite > Appearance > Skin for assistant 1** (or 2) and the
screensaver **Casita** under **Screensaver > Screensaver mode**. Kiosk Satellite does not update plugins on its own:
for a new version, open the repository in the preview again and install the new release; your settings are kept.

### As a ZIP (for testing)

Under **Plugin Manager > Developer tools > Install from ZIP** you can install a self-built ZIP
(`dist/casita-skin-<version>.zip`, see below) directly. It cannot replace a Casita installed from GitHub; that
one has to be uninstalled first, and its settings are lost.

Needs Kiosk Satellite 2026.11.14 or newer and Android 7.0 (API 24) or newer.

## Build and test

Python 3.10 or newer, JDK 17 or newer and an Android SDK with a platform and build-tools (set `ANDROID_HOME`):

```sh
python3 tools/test.py
python3 tools/build.py --android-platform 35
```

The linters, Checkstyle for Java and Ruff for Python, need JDK 21 or newer; the first run downloads Checkstyle:

```sh
python3 -m pip install -r requirements-lint.txt
python3 tools/lint.py
```

`tools/render_preview.py` draws Casita without a device using Java2D: a contact sheet of all states, one of the voice
skin's light through the day (`dist/preview/voice-light.png`) and a GIF of a whole voice turn to `dist/preview/`, plus the thumbnail `assets/skin.webp` and the icon `assets/icon.png`. For
the screensaver it adds a contact sheet of all acts with a last row for night rest (`dist/preview/screensaver-acts.png`),
a still of the screensaver (`dist/preview/screensaver.png`), one of all weathers, the house resting and at the weather's best
moment: a hop of the happy act, the tear of the sad one, a flinch at lightning or else a dance (`dist/preview/screensaver-weather.png`), one of all weathers at sunset, at dusk and on a portrait screen
(`dist/preview/screensaver-weather-hours.png`), one of the sun and moon in motion in
landscape and portrait (`dist/preview/screensaver-sky.png`), one of the moon's phases from the north, from the south, in
fog and at dusk (`dist/preview/screensaver-moon.png`), one of the sky through the sun's states from night to noon
and back (`dist/preview/screensaver-sun.png`), a GIF of a whole day in ten seconds (`dist/preview/sun-day.gif`), a GIF of several acts with shortened pauses
(`dist/preview/screensaver.gif`), a GIF of the sad act alone (`dist/preview/new-acts.gif`) and the two GIFs on this page, the voice turn
(`docs/casita.gif`) and the moonwalk under the day's sky (`docs/screensaver.gif`); they do not live under `assets/` so
that they stay out of the package (needs Pillow).

## Structure

| Package | Job |
| --- | --- |
| `animation` | plain Java, without Android: states, gestures per state, blinking (`GestureBlink` for the blinks that come with darts of the eyes), hops, perking up at a follow-up question (`PerkUp`), nodding, breaths and sways that never repeat exactly (`Loop`), the wandering eyes (`Glance`), level envelope, artificial syllables, the voice of a pretend answer in the chat act and the GIF above (`PretendVoice`); `CasitaAnimator` yields a `Pose` per frame whose extras (sound waves, thought bubbles, "z", notes, hearts, tear, sparkles, steam, sweat, light bulb) are each an `Accent`, the skateboard a `Skateboard` and the legs it dances on `Legs` with a `Foot` each. For the screensaver the acts (`Trick` with the key of its switch, each an `Act`; the acts switched on and the pause between them a `ShowProgram`), `ShowSchedule` for what plays when (pauses and random acts, which acts the weather, the night sky and the kind of show allow, the usual show, the dances to music or the night rest, and how long its pauses last, the night rest's dozing, peeking and morning hop with `NightRest`, the sun's glide with `SunGlide` and the show's clock), `MusicRole` for whether an act is a dance or needs music, the dance party's moves (`DanceMove`) on the shared beat (`DanceBeat`), the moonwalk's way (`MoonwalkRoute`: glides with `MoonwalkStep`, which says where each foot steps from its hip (`Stride`), spins with `SpinTurn`, a hold and a toe stand, shared by the moonwalk and the dance party) and `MusicBop` for bopping to the music between them, `Mood` for how each `Weather` makes the house feel, which the happy and the sad act wait for, `WeatherOverlay` for the flinch at lightning and the happy act's gaze at the snowflakes, `SunPosition` for the sun's elevation and course and what follows from it (`Daylight` for day or night, the day's light, the starlight and whether the night sky is out for the shooting star), `MoonPhase` for the moon's phase and the hemisphere it is seen from, `Lightning` for the flashes, `SkyBodyMotion` for the motion of sun and moon, `Salt` for the numbers that give everything irregular, from the lightning to the snowflakes, a pattern of its own, and `ShowAnimator`, which yields a `ShowFrame` per frame from the schedule's cue, and `ActStage`, which plays one act on its own for the tests and the preview; `StepAside` lets the voice skin glide smoothly aside and back; `BodyTrail` lets the body trail fast motion on two `Spring`s and `RoofDip` dips the roof's tip on a hard stop, both laid over the finished pose by `FollowThrough` in the voice skin and the screensaver |
| `render` | `CasitaRenderer` draws a `Pose` through the `Painter` interface, independent of the drawing library, in a `HouseLight` when the `CasitaStyle` has a soft light (`LightTint` tints the body's color by the light, `Shading` fills it shaded and lays a low sun's golden `Sheen` in the same fill; `HourLight` is the key light by the sun's elevation, from which `SkyLight` makes the screensaver's light in its sky and weather and `VoiceLight` the voice skin's), the outline with the roof's tip as far down as it dips, its walls bowed by a squash (`WallBulge`) and its body bent along its spine (`BentAxis`), all three in `HouseShape`, with hearts, notes, sparkles, steam, sweat and light bulb for the screensaver; `SkateboardRenderer` draws the board from the side, also mid-kickflip or tilted in the ollie; `LegsRenderer` draws the legs, socks and shoes under the house, a shoe up on its toe with the knee bent, the legs reaching up to their hips in the house's leaning, bending, stretching body (`BodyFrame`, in which the house, its face and its accents are drawn too); `VoiceHouse` draws the voice skin's house in the light of the hour; `ShowScene` draws the screensaver on a `Screen` from its `ShowLayout` (where the house, the sun, the moon and the shooting star sit on the screen, clear of each other) with the sky by the sun's elevation (`SkyGradient`, its color script in `SkyPalette`; `SteppedSky` keeps its colors and the clouds' light while the sun stays within a `SunStep`, a twentieth of a degree), the low sun's light along the horizon (`HorizonGlow`), the stars (`StarField`), the sun (`Sun`, its colors by how low and how veiled it is in `VeiledSun`) on its way up and down and the moon (`Moon`, its lit side, shade and maria by its phase in `MoonShape`), both placed by `SkyBodyPlace`, and the shooting star (`ShootingStar`); `WeatherLook` says in one table how each weather looks by day and by night, `WeatherTint` gives its colors, blended between day and night through twilight, `CloudLight` works out the one light all of it shares (with `SunOnClouds`, the sun's light on clouds before it, and `MoonOnCeiling`, the moon behind a closed sky), and `WeatherLayers` draws it: the clouds (`Clouds` with their shapes in `CloudShape` and `CloudLobe`, the overcast ceiling `CloudDeck`), the far cloud bank (`CloudBank`), fog (`FogBands`), rain (`Rain`, `RainVeil`, `RainSheets`, by its `Rainfall`), snow (`Snow`, `SnowDust`, `SnowCrystal`), sleet's wet flakes (`WetFlakes`), hail (`Hail`), all that falls leaning with the gusts (`LeaningFall`, `Gusts`, fine things far off as a `PatchField`, how many, how fast and how large as a `Swarm`, what the ice and snow share in `IceLight`), wind (`WindRibbons` along a `WindPath`, `Leaves`) and lightning (`LightningBolt`, `BoltShape`); `KeptBlends` keeps the color blends a painter draws with, so a steady frame makes none anew, and `Standpoint` moves the canvas from one thing to the next without saving it for each; `FigureFit` fits Casita into a frame, `PanelClearance` knows the room beside Kiosk Satellite's result |
| `skin` | `VoiceSkinSession` follows Voice Satellite through the plugin SDK, holds the current state and shows or hides the overlay; `SkinFrameSource` hands both looks the same house, its pose, how far it has stepped aside and the sun that lights it, so switching between them keeps it where it is; `SpeechOnset` tells from the level when the answer can be heard; `ResultPanelExpectation` decides in one place from the turn's events whether a result panel is expected; `ResultPanelForecast` predicts from a turn's tools whether Kiosk Satellite will show a result; `SkinSettings` holds color, gestures and soft light, and the color and soft light apply to the screensaver too |
| `screensaver` | without Android: offers the screensaver to Kiosk Satellite, without crashing on older versions; `ShowSettings` reads its settings, `NightHours` holds the night rest hours, `DeviceClock` reads the device's time, `Surroundings` follows the chosen weather entity, sun entity and media player (each named by an `EntityChoice`, which ignores entities of another domain; all through `EntityFeed`, which reads each state as an `EntityState`) and decides where the sun stands, for the screensaver and for the voice skin's light: by the sun entity, else by day or night as the weather or the clock tells, `WeatherConditions` names the weather of each Home Assistant condition, `SunReading` holds what the sun entity says and places the sun at any moment by the day's course (`SolarCurve`, times read by `IsoInstant`), `LunarCurve` works out the moon's phase from the device's clock, `ShowFrameSource` passes everything on to its animation |
| `android` | `Painter` on an Android `Canvas`, the views and the two overlay looks, the screensaver's view |

`CasitaPlugin` only wires the parts together. The tests under `tests/` run without a device.

How the motion follows the craft of animation (squash that keeps the area, a body that bends, anticipation, holds,
overshoot, slow in and slow out, eyes that lead) is in [docs/animation.md](docs/animation.md), with the research behind
it in [docs/research/](docs/research/animation-principles.md) and the decisions in [docs/adr/](docs/adr/).

## Origin and license

Casita's name and style follow the house "Casita" of the ESPHome firmware
[wake-word-voice-assistants](https://github.com/esphome/wake-word-voice-assistants) for the ESP32-S3-Box
(Apache-2.0). The figure is drawn entirely in code; no images from it are used. This plugin is not affiliated with
Home Assistant, ESPHome, Espressif or Kiosk Satellite.

The plugin, the SDK under `sdk/` and the tools under `tools/` (from the
[plugin template](https://github.com/jxlarrea/kiosk-satellite-plugins)) are licensed under [Apache-2.0](LICENSE).
