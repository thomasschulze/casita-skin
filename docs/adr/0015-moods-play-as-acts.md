# The weather's moods play as acts, not all the time

With a weather entity, Casita was sad for as long as it rained, stormed, hailed or sleeted, and happy for as long as it
was sunny or snowed. `MoodOverlay` laid the mood over every frame: the face over pauses and other acts, hops of joy and
tears over the pauses, a frown even over its sleep. Such weather lasts for hours, so the same face did too, and a mood
that is always there says nothing. The user asked for Casita to be happy or sad only sometimes, shown like the other acts.

Two acts now show the moods: `HappyAct` (6.5 s) and `SadAct` (7 s), with the look the moods had. Each has its own switch,
on by default. An act names its `Mood`, and `ShowSchedule` picks it only while the weather brings that mood
(`Act.suits`), next to the conditions for the night sky and for music.

What stays laid over everything is what answers a moment in the sky: `WeatherOverlay` makes the house flinch at each flash
of lightning, in pauses and acts alike, and asleep only stir.

## Consequences

- In every weather but a storm, a pausing or sleeping Casita has exactly the pose it has without weather;
  `WeatherOverlayTest.onlyAStormTouchesAPause` holds that. The soft light on it still follows the sky.
- In a storm Casita flinches out of its normal smile, so its eyes look wider at the flash than when they started from the
  sad ones.
- With every act on, 14 can come up by day, so with the default pause a mood comes roughly every 5 minutes. A user who
  wants it more often switches other acts off.
- Without a weather entity neither act ever plays, though both switches are on. Their descriptions say so. If they are the
  only acts on, Casita only pauses until the weather fits.
- Neither plays during the night rest or, with a dance on, while music plays.
- An act under way plays to its end when the weather changes, as with every other change of the show.
- An act is stateless (ADR 0001) and does not know the weather. So the happy act only says how far its eyes may follow the
  snowflakes (`Choreography.flakeGazeAt`), and `WeatherOverlay`, which eases as the weather changes, moves them. Snow that starts or
  stops in the middle of the act therefore never makes the eyes jump.
- Both acts fade over their last 1.2 s, the time the house takes to doze off, so a night rest that begins during one looks
  right.
- Tears no longer come at irregular moments, so the salt for them is gone.
- `ActStage` plays an act in the first weather it suits, so the tests and the preview show both.
- The user has tested it on a device.

## Considered options

- **Keep the moods all the time.** Rejected: the same face for hours.
- **Fade the permanent mood in and out now and then during pauses.** Rejected: a second schedule beside the acts', without
  a switch of its own, and it would run into the acts.
- **One act that shows whichever mood the weather brings.** Rejected: the user wanted a switch for each.
- **Play both acts in any weather.** Rejected: sadness in the sun would no longer say anything about the weather.
- **Make the flinch an act as well.** Rejected: it has to come with the flash.
