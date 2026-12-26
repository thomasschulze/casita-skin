# Pixelguy's hair swings on springs

The hair of a boy who runs, tumbles and falls has to follow his head, or he looks cut from a card. His frames are
authored (ADR 0030), and so are the eight shapes of his hair: still, blown back, streaming, streaming up, swung forward,
lifted, flying and pressed down. `HairSwing` picks the shape, on foot and at the wheel, from how his head moves; no act
says anything about his hair.

- **Two springs hold where the tip of his hair is,** across and up, on the screen. They pull at 16 rad/s and are damped
  0.36, so the hair swings past its place and back before it rests.
- **Four things move it.** His way drags it back, by 0.018 cells for each cell a second across. As he rises the drag
  takes it down, as he falls faster than 60 cells a second up, there fluttering by 60 % every 0.48 seconds. Each change
  of his head's speed throws it on, by 1.1 of the change across and 0.65 up or down. Its weight pulls it toward the
  floor, so it hangs as he is upside down. Running bobs his head 2.5 cells up and down from its middle at each step and
  jogging 1.5, and a turning body swings the head 22 cells from its middle.
- **The nearest shape shows.** The tip is turned into his head's own axes, turned and mirrored as he is. A shape gives
  way only to one that is 0.6 cells nearer, and only after it has shown for 0.1 seconds, so his hair never flickers.
- **`HairSwing.STRENGTH` is the one number that says how far it swings:** 1, a cartoon's.

## Consequences

- His hair swings through the light on him, not with it: the three bands of `LightBands` stay about his hip (ADR 0030), so a
  strand that swings toward the sun turns up to 10 % lighter in two steps, by day at most 10 levels of a channel, as his hair is dark.
- It streams as he runs and in the car, as far as the window shows it, is blown back as he jogs and skates, swings
  forward as he stops, lifts as he falls, flutters under the parachute, is pressed down as he lands and hangs in his
  handstands and somersaults and as the crash test dummy topples from his head. A new act or a new move gets all that without a line about hair.
- `HairSwing` belongs to `ShowAnimator` (ADR 0001). It steps through the act in ticks of 10 ms, and from the act's start
  when the act changes or the moment lies before the last one, so his hair depends on the act and the moment only: the
  same at any frame rate, and the same in a single picture.
- A move that turns him says how far it has turned him at each moment, `Move.turnAt`, which `PixelguyHeadTest` holds to
  his frames.
- A move whose frames are drawn about another point than those before and after it says how many cells his place steps ahead with
  it, `Move.placedAhead`, 27 as the dummy rocks on his feet, so the step is no jerk to his hair.
  `HairSwingTest.noMoveStartsElsewhere` holds every change of moves on foot to at most 5 cells beside it.
- `HairSwingTest` holds the shapes to their beats, his hair to rest where he rests and as the dummy gets to his feet, each shape
  to 0.1 seconds and the swing to any frame rate and either way he faces.
- The user has not tested it on a device.

## Considered options

- **Hair authored for each act, leg by leg.** Not taken: every change of a route would need its hair timed again, and
  the swing past and back would have to be faked by hand.
- **Hair drawn into each frame of a move.** Not taken: the same run ends in a skid, a leap or beyond the screen, and
  only the way he goes tells them apart.
- **A step too long for one tick taken for no movement.** Not taken: a hidden threshold, which would also swallow the 12 cells
  from the car's middle to its windscreen as the dummy flies out.
- **Strands bent at run time.** Not taken: at two pixels a cell a computed strand breaks into single cells, while a
  pixeled shape keeps its form.
- **A calmer swing,** `STRENGTH` 0.5, which leaves only the smaller shapes. Not taken so far; the user has
  not yet chosen between the two.
