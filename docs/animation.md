# How Casita moves

Casita is a house drawn in code. It moves with a lean, a bend along its spine, a squash or stretch that bows its walls,
a size, a turn about its upright axis, an offset, its eyes and its mouth, all set per frame in a `Pose`. This page says
how the classic principles of character animation map onto those few controls, where each lives in
`src/io/github/thomasschulze/casita/animation/`, and which test holds it in place. The sources, with how far each could be
checked, are in [research/animation-principles.md](research/animation-principles.md) and
[research/bending-body.md](research/bending-body.md); the decisions with their trade-offs are in [adr/](adr/).

## The layers of a frame

1. **Gesture** (one per `Phase`): the pose the house moves toward, read off the clock (ADR 0001).
2. **`PoseSmoother`**: eases from the last frame's pose toward it. The eyes lead, the face follows, the body follows the
   face, the sleepy grey settles last (overlapping action). The gaze is eased only across a change of phase, so its darts
   keep their own timing (ADR 0017). The lean, the bend and the sideways slide ride a critically
   damped spring, so they ease out of the old pose as well as into the new (ADR 0002).
3. **Blinks**, the `Blinker`'s and the gesture's own, which `GestureBlink` plays to their end across a change of phase
   (ADR 0005), then the **hop** and the **perk-up**, and the speaking **nod**, its gaze before the blinks and its body
   before the hop: all laid over the eased pose, so none of them lingers and each shows as it is timed (ADR 0017).
4. In the screensaver, the **act** shapes the pose after that, then the **weather** makes it flinch at
   lightning or, as far as the act lets it, follow the snowflakes with its eyes (`WeatherOverlay`, ADR 0015), then it bops to
   music (`MusicBop`).
5. The animator adds the follow-through last (`FollowThrough`), driven by the finished pose: the **body trail** (`BodyTrail`), two springs
   that bend the body back against fast motion (ADR 0020), and the **roof dip** (`RoofDip`), a spring that dips the
   roof's tip on a hard stop.
6. The renderer draws the pose: it puts the roof's tip where the dip has it, bends the outline along the spine, bows the
   walls by the squash, turns it as a solid house before it bends (`SolidHouse`, ADR 0033), and carries the face and the accents on the body along the bend (ADR 0006, ADR 0007).

## Principle by principle

| Principle | In Casita | Guarded by |
| --- | --- | --- |
| Squash and stretch, keeping the volume | `Pose.Builder.squashOrStretch`; every act and the flinch at lightning use it (ADR 0003); a smaller house is `size`, a spin is `turn`, both apart from the squash (ADR 0016). As it pops off for a board trick the house stretches 5 % over the first 240 ms of the leap, tallest half way through (`SkateRide`). A squash past 3 % bows each wall out up to 0.03 house widths at its middle, and the house is drawn that much lower to keep its area (ADR 0007). The props give too: the board up to 6 % flatter where the house lands on it, a Moonwalk shoe up to 6 % as its heel comes down, each about where it stands (ADR 0025) | `HopTest.keepsItsAreaThroughout`, `ActAreaTest`, `BoardTakeOffTest`, `WeatherOverlayTest.flinchesKeepTheArea`, `WallBulgeTest`, `HouseShapeTest.aBentOrBowedHouseKeepsItsAreaAndItsFloor`, `PropSquashTest`, `SkateboardTest.itGivesWhereItLands`, `LegsTest.theShoeGivesWhereItSteps` |
| A curved line of action | `Pose.bend`, up to 20° at the tip: the house curves along its spine, its floor planted and its area kept exactly. Listening curls 10° toward the speaker, thinking sways 6°, sleeping droops 6°, idle sways 2.5° over about 15.5 s; the wow, yawn and sneeze arch and curl (ADR 0006). `Pose.counterBend` moves the curve between the halves, for an S: rolling on the board the floor stays flat while the body leans in, and as it sways in the dances the hips lead the top by a quarter of a sway (ADR 0021) | `BentAxisTest`, `HouseShapeTest`, `SCurveTest`, `CasitaAnimatorTest.theBodyBendsWithEachGesture`, `CasitaRendererTest.theFaceRidesTheBend` |
| Anticipation | `Hop`'s crouch, `Nod`'s lift before the dip, `SneezeAct`'s 1.5 s breath before a 120 ms snap, `WowAct`'s forward dip, `FlipAct`'s and the board tricks' crouch held until take-off | `HopTest.springsFromTheCrouchStraightIntoTheStretch`, `FlipActTest.staysCrouchedUntilItTakesOff`, `BoardTakeOffTest`, `CasitaAnimatorTest.speakingNodsOnEmphasis` |
| Timing and holds for impact | `Hop` and `FlipAct` hold the deepest landing squash about 40 ms before letting go | `HopTest.holdsTheLandingSquashForAFewFrames`, `FlipActTest.holdsTheLandingSquash` |
| Slow in and slow out | `Easing.smooth` and `Easing.keyed` in the acts; the spring in `PoseSmoother`; every jump flies on a parabola, `Easing.arc`, slowest at the top and at full speed as it leaves and lands, and so does Pixelguy in his flick-flack and somersault, at a steady speed across while his frames turn steadily, braking from his run and in his leap to the eave with an ease-out and speeding up as he drops (`PixelguyRoute`); a hiccup is a jolt, not a jump, and keeps the eased `bump`; the moonwalk eases into and out of each glide over 0.4 beats, and its sliding foot glides softly from one footprint to the next while the planted one stands still (`MoonwalkStep`) | `EasingTest.keyedEasesFromKeyToKey`, `JumpTest`, `PoseSmootherTest.theLeanEasesOutOfItsOldPoseAndIntoTheNew`, `MoonwalkStepTest` |
| Arcs | the sneeze throws the house forward and, 110 ms later, down, so its way bows by a fifth of its length | `SneezeActTest` |
| Eyes lead, the body follows | calm, a look past 60 % of the reach to one side that rests there for at least 1.8 s draws a lean of up to 1.5° after it, about four times a minute, about 150 ms behind the eyes, but not while an act plays (`Glance.farX`, ADR 0019); in the Pixelguy act the eyes follow him, up too as he flies, and the body bends up to 8° toward him 150 ms behind them, after him as he leaves, and as he climbs the house up to 6° | `CasitaAnimatorTest.theBodyLeansAfterAFarLook`, `ShowAnimatorTest.pixelguyRunsInTumblesStrollsBackWavesAndJogsOff`, `ShowAnimatorTest.theHouseIsAstonishedByTheClimber`, `ShowAnimatorTest.anActTakesNoLeanFromTheIdleGaze`, `GlanceTest.onlyAFarLookThatRestsCountsAsFar` |
| Follow-through: overshoot and settle | `Easing.backOut` (10 % past at 58 % of the way) on the wow's eyes, the perk-up's swing back and Zak Casita's disguise, which pops on a tenth past its size and, run backward, swells before it pops off; `Easing.settle` for the shake after a sneeze, a yawn, the wow and Zak Casita's pop, and for the wobble from the touchdown on after the somersault and the board tricks (ADR 0004); the body bending back against fast motion by up to about 4°, its lower half later than its upper, so it passes through an S and past its pose once, still within 0.4 s (ADR 0020); the roof's dip on a hard stop; the idea's bulb swells 10 % past its size as it lights and settles (`IdeaBulb`); each sleeping "z" pops up a quarter past its size and settles as it grows | `EasingTest`, `LandingWobbleTest`, `WowActTest`, `ShowAnimatorTest.zakCasitaPopsOnADisguiseWagglesItsBrowsAndPopsItOff`, `PerkUpTest`, `BodyTrailTest`, `RoofDipTest`, `IdeaTest.theBulbWarmsUpAndDimsBeforeItFades`, `SnoreTest` |
| Overlapping action | `PoseSmoother`'s staggered rates: eyes 90 % in about 0.09 s, face 0.13 s, body 0.19 s, grey 0.36 s; the moonwalk's heels swap at once over 0.4 beats around the beat, one rising as the other comes down | `PoseSmootherTest.theEyesLeadTheBodyFollowsAndTheGreySettlesLast`, `MoonwalkStepTest.theHeelsSwapAroundTheBeat` |
| Solid drawing | in every spin, the dance party's and the moonwalk's, the house is 0.6 house widths deep, between 0.6 and 1.1 wide on its way round before the dance party's 4 % stretch slims it or the moonwalk draws it smaller, with a front the face stays on, a blank back, a wall and a roof slope, each in a tone of its own by the way it faces, its hips swinging round over the feet (ADR 0033); the props stand in the house's light (ADR 0024) and the parts of the board, the shoes, the bulb and the steam are painted as a cloud's lobe is, one soft outline, one blend from lit to shade and one soft gleam toward the light (ADR 0025): the board is one projection seen 18° from above through its whole roll, its wheels turning by the way it rolls; a shoe bends at its ball as its heel comes up, its sole staying black and its instep without a notch, and blends through its toe-on view in a spin; the legs are black trousers shaded across, a little wider at the hem than at the hip, the hem square across the shin above a white sock shaded softly across that widens down to fill the shoe's opening, its corners moving with the shoe, with a thin pale grey stripe down the outer seam that moves out from the middle toward the edge as the shoes turn toe on, trousers, socks and shoes taking only the light's brightness, not its hue, so they stay black, grey and white by moonlight and at sunset (ADR 0029), the knee curving as far as the shoes are turned; Ponder's thought bubbles gather and fade into the bulb's round glass where it lights up, so nothing jumps; the steam is a soft cloud billow; the "z", the thought bubbles and the music notes are flat, in Casita's color, the hearts plain red (ADR 0026); the board shows its plies, trucks, bolts and the wheels' faces, nuts and treads, the near and far wheels changing over without a jump in a kickflip (ADR 0026); Zak Casita's disguise is pixel art in cells of the body, shaded as pixel Casita is, five tones toward the light, a dark edge and a dither, its lenses mirroring a landscape over the eyes, its tones holding still until the house leans 7.5°, and it grows from the nose as one thing, riding the bend (ADR 0028); Pixelguy is pixel art authored from shapes on a skeleton with a hand-pixeled head, hood and waving hand, his shading drawn into his frames and only tinted by the scene's light, upright on the house's floor line, 0.33 house widths tall, moving a cell at a time and rising by whole rows, mirrored about his hip when he faces left, his gaits' frames following the distance so his feet never slide, seated on the roof's tip facing us, his head turning aside through a view halfway, and on the roof carried by it as the house breathes, bends and squashes, still upright (ADR 0030) | `SolidHouseTest`, `ShowAnimatorTest.theDancePartySpinsOnceRoundAsASolidHouse`, `ShowAnimatorTest.theMoonwalkSpinsTheWayItsShoesSwing`, `SkateboardTest`, `LegsTest`, `IdeaTest`, `DisguiseTest`, `PixelguyTest`, `PixelguyClimbTest`, `SnoreTest`, `CasitaRendererTest.theHeartsAreSolidRedMostOfTheirWay`, `CasitaRendererTest.theNotesAreFlatInTheHousesColor` |
| Staging and silhouette | each act's key pose changes the outline enough to read filled in black at the docked card's size: a lean or bend of at least 5°, a squash or stretch of 8 % or a shift of 0.05 house widths. The body leans 3° and bends 7° after the shooting star, 10° at the roof's tip, about 0.15 s behind the eyes, and droops 8° when sad; the somersault turns near the top of its jump, up to 16 % smaller while it is turned, and lands upright, inside the figure's room; only the roof of the house stretching off the board rises past that room, by up to 0.025 of the 0.116 house widths of padding (ADR 0026) | `SilhouetteTest`, `ShowAnimatorTest.theBodyBendsAfterTheShootingStar`, `CasitaRendererTest.actsThatLeaveTheFloorStayInsideTheFigure` (somersault, board tricks, moonwalk and Zak Casita), `theTakeOffIsNotCutOffOnAnyScreen`, `bendingActsStayWhereTheyFit`, `gesturesBendOnlyWhereTheyFit` |
| Eyes: saccades | `Glance` rests 0.6 to 3 s, then darts in 30 ms for a small step, up to 80 ms from one side to the other, and shows just so (ADR 0017) | `GlanceTest.restsThenDarts`, `GlanceTest.dartsTakeLongerTheFurtherTheyGo`, `CasitaAnimatorTest.theDartsShowExactlyAsTheyAreSet`, `CasitaAnimatorTest.theGazeNeverJumpsAtAChangeOfPhase` |
| Eyes: blinks | `Blinker` shuts in 55 ms and opens in 105 ms every 2.5 to 6 s; `Glance` adds a blink to about half its large darts, for 12 to 20 a minute in all. Mini Casita bats its lashes slower, shut within 150 to 300 ms and open within 250, and holds them shut in between; its three flutters are blinks at the usual speed, one every 290 ms; the lashes hang on the lid (ADR 0022) | `BlinkerTest`, `ShowAnimatorTest.miniCasitaBatsItsLashesAndLooksBack`, `CasitaRendererTest.theLashesTurnWithTheirLid`, `GlanceTest.blinksWithAboutHalfTheLargeDarts`, `CasitaAnimatorTest.blinksAtANaturalRateAndWithLargeDarts`, `CasitaAnimatorTest.aDartBlinkPlaysToItsEndAndStartsOnlyWithItsDart` |
| The moving hold | breath, sway and the wandering eyes keep every gesture alive at rest; each breath and sway is a `Loop`, whose rounds last up to 14 % more or less and go up to 20 % less far, so none repeats exactly (ADR 0018) | `LoopTest`, `CasitaAnimatorTest.breathesSmoothlyAfterWeeks` |
| Exaggeration | the wow's eyes grow by half, the perk-up's by 15 %, and at Pixelguy's somersault Casita's eyes by 15 % as its brows shoot up past their height, and by 18 % as he grabs its eave; the sneeze shakes itself off | `ShowAnimatorTest` |

## The sky behind it

The screensaver's sky is painted by the same rules, in `src/io/github/thomasschulze/casita/render/`, so the scene never
moves or lights against the house (ADR 0012).

| Principle | In the sky | Guarded by |
| --- | --- | --- |
| Depth by air | the far of three cloud depths takes 46 % of the sky's own color at its height, the middle 20 %, the near none (`CloudLight.AIR`); far clouds are smaller too | `CloudsTest.farCloudsAreSmallerPalerAndSlower`, `CloudBankTest.itMeltsIntoTheHorizon` |
| Parallax | the nearer, the faster: clouds come round in 620, 400 and 260 s by depth, each further one up to 6 % slower, stars in 1500, 1000 and 700 s, the bank's rows each at their own pace | `CloudsTest.farCloudsAreSmallerPalerAndSlower`, `StarFieldTest.theNearerTheFaster`, `CloudBankTest.theNearRowsDriftFaster`, `OvercastTest.theCloudsBeforeTheCeilingAreLowerLargerAndFaster` |
| Slow in and slow out, no jumps | everything is read off the clock and wraps off the screen; the sky's colors blend down the screen along `Easing.smooth` from stop to stop; stars come and go while too faint to see; the moon's phase moves on in steps too small to see (ADR 0013) | `CloudBankTest.itNeverJumps`, `HailTest.nothingJumps`, `MoonTest.neverJumpsThroughAWholeMonth`, `MoonTest.noMoonComesOutSuddenlyAtDusk`, `CloudsTest.cloudsComeRoundOffTheScreen`, `StarFieldTest.starsComeAndGoUnseen` |
| One key light | `CloudLight` lights every cloud, the bank, the deck and the hail from where the sun or the moon stands: warm on the lit side, bluer and darker in shade, never grey | `CloudsTest.theSunAndTheMoonLightTheCloudsFromWhereTheyStand`, `CloudsTest.theShadedSideIsBluerAndDarkerNeverGrey`, `OvercastTest.theLowSunWarmsTheCeilingsUnderside`, `HailTest.theyTakeTheLightOfTheirSky`, `HailTest.eachStoneCatchesTheLightOnItsLitSideAndTumbles` |
| Glow, not outline | the sun, the moon's halo and the stars bloom without a rim; a veiled sun is a warm glow with no edge; a faint moon stays cream in every phase; light gathers inside a cloud's crown, with no thin strip along its edge, which would flicker as it drifts (ADR 0014) | `CloudsTest.lightGathersInTheNearCrownsNotOnTheirEdge`, `SunTest.bloomsWithoutARim`, `SunTest.behindCloudsItIsAWarmGlowWithoutAnEdge`, `MoonTest.nothingWithAnEdgeLeavesTheDisc`, `MoonTest.aFaintMoonStaysCream`, `MoonTest.aFaintFullMoonFadesLess` |
| Staging | the clouds leave the horizon to the bank and the roof clear; an overcast ceiling closes the top, deeper on a portrait screen, so no bare band opens above the roof | `CloudsTest.cloudsLeaveTheHorizonToTheBank`, `OvercastTest.theCeilingClosesTheTopAboveTheRoof`, `OvercastTest.noEmptyBandAboveTheRoof` |
| Economy | a frame's sky and weather make at most 420 painter calls at any moment; the clouds, the bank and the fog at most 150 and twice the screen in cover; no blur, layers or blend modes | `SkyBudgetTest` |

## Rules for new motion

- **Squash with `squashOrStretch`.** To draw the house smaller multiply its `size`, to turn it about its
  upright axis add to its `turn`, which shows a solid house, best with `SpinTurn`. The walls bow by
  themselves.
- **Curve a big lean.** Give most of it to `bend` and keep a little `tilt`, so the line of action curves and the floor
  stays nearer flat. Add to `pose.bend()` in an act, as with the lean.
- **Lay a fast motion over the eased pose.** In a phase, what must show in its own time goes on after the smoother, as
  `Nod` and `Hop` do (ADR 0017).
- **Let what leaves the floor fly on `Easing.arc`**, and add it to `JumpTest`. `Easing.bump` is for what eases: eyes, mouths,
  a bounce on the spot.
- **Loop a breath or a sway with `Loop`**, not a bare `Easing.wave`, and read it once a frame for everything it moves.
- **Give a big action a wind-up in proportion**, and keep the wind-up through to the release; let it go at the release,
  not before.
- **Hold an impact for two or three frames** (33 to 50 ms) before the recovery.
- **Overshoot where an act arrives at a pose it then holds**, with `Easing.backOut`, never through `mix` or `window`,
  which clamp it. Not in the smoother, not on the glide aside (ADR 0004).
- **Keep it a function of the clock.** State goes into an animator (ADR 0001).
- **Check the figure's room** for anything that turns or leaves the floor; add the act to
  `CasitaRendererTest.actsThatLeaveTheFloorStayInsideTheFigure`.
- **Make the key pose read in silhouette**, and put its moment into `SilhouetteTest.KEY_MOMENTS`; the test fails until it
  is there.
- **Look at it** with `/preview`, and state the new numbers in [voice-skin.md](voice-skin.md) or
  [screensaver.md](screensaver.md).

## Left out on purpose

The bending-body research also ranks smears on fast motion. They were dropped once the body trailed its motion (ADR 0020).
