# The body bends along an arc-length spine; its features ride rigid frames on it

A drawn character's line of action curves through its whole body, but Casita could only lean, a straight line of
action. A `bend` channel in `Pose` curves the house along its spine, the line from the middle of its floor up to its
roof's tip ([research/bending-body.md](../research/bending-body.md), item 1). The spine bends with constant curvature
(uneven only while there is a counter bend, ADR 0020),
by `bend` degrees at the tip, at most `Pose.MAX_BEND` (20°). Every point keeps its distance from the spine, measured
across it, and the spine keeps its length. So the floor stays where it is, and the area stays exactly as it was
however far the house bends. The map's Jacobian is 1 − κx, and the house is the same on both sides of its spine, so
what one side gains the other loses. `BentAxis` holds the map, in `render/`: the bend is a matter of drawing, and
`animation/` only says how far.

The outline is bent by mapping each of its segments to a quadratic with the same ends whose middle lands on the mapped
middle. `HouseShape` puts the bend on steps of 0.25°, about 0.002 house widths at the tip, and keeps the last 1024 shapes
drawn in a bounded LRU, keyed by the bend, the counter bend, the roof's dip and the walls' bow (ADR 0007), so Android's
path cache and the shading's ends meet each shape again. At no bend, counter bend, dip or bow it returns the resting
outline itself, so a house standing straight makes no new shape.

The face and the accents that sit on the body do not bend. Each eye, the mouth, the sound waves at the walls, the tear
and the drop of sweat is drawn in a rigid frame at its own anchor (`BodyFrame.enterAt`). That frame is carried to where
the spine takes the anchor and turned as far as the body turns there. So the eyes stay round and the smile stays an
arc, and they sit on the curve. A house turned
as a solid thing turns first and bends after, its face's anchors too (`BodyFrame.enterOnFront`, ADR 0033), as the bend is
meant on the screen. The legs' hips go through the same map, by `BodyFrame.sceneX` and `sceneY`. What hangs
on the roof, the thought bubbles, steam, glints and bulb, rides the bend the same way, each piece at its own place,
then moves with the roof's dip. The map keeps every point on its own side of the outline, so a bubble that hangs just
off the roof at rest still hangs just off it at any bend.

## Consequences

- The gestures and acts lean with a small tilt and a larger bend. Listening: −3° tilt and −10° bend. Thinking: a 6°
  bend sway with 1° of tilt. Speaking: a 2.9° bend on the nod. Sleeping: −6° bend. Dozing: a 4° bend sway. Wow: a −12° bend on the gasp. Yawn: −8° bend. Sneeze: −9° bend breathing in and 14° in the snap. Ponder: an
  8° bend sway over 3.6 s with 2° of tilt, which replaces the thinking gesture's sway. Idle adds a 2.5° bend sway over
  about 15.5 s, each round uneven (ADR 0018).
- Follow-through feeds on the bend as on the lean: a fast bend carries the tip sideways by (1 − cos θ) / θ of its height,
  and the whole body trails that motion (ADR 0020).
- The bend has a spring of its own in `PoseSmoother`, with the lean's constants, so the two arrive together (ADR 0002).
- The shading's ends come from the bent outline whenever the house bends, measured once a frame. The light's direction
  in the body ignores the bend: the bend turns the top of the house, not the bulk of it.
- `CasitaRendererTest.everyActStaysInsideTheFigure` checks that the house stays in the figure's room through every act,
  bent or straight, but for the roof as it stretches (ADR 0026), and `gesturesBendOnlyWhereTheyFit` that a gesture's bent
  frame stays there wherever the same frame does standing straight.

## Considered options

- **A curvature profile (`bendShape`), a share of the bend for the lower body.** Not taken: one constant curvature
  gives the C the gestures need, and the S is `Pose.counterBend`, an angle of its own rather than a share of the bend,
  so there can be an S without a bend (ADR 0020).
- **A cap of 30°.** Rejected for 20°. That covers the largest sum the acts reach over a gesture, and it keeps the eyes
  well inside the outline.
- **Bending the face with the body, by mapping its shapes.** Rejected: a bent eye stops reading as an eye, and every
  circle, arc and round rectangle would turn into a path to cache. Characters drawn this way keep their features rigid
  and move them with the body.
- **Moving what hangs on the roof with the bent tip, turned or not.** Rejected: the roof under the smallest thought
  bubble moves and turns less than the tip, so the bubble sank into the roof at a 6° bend one way, or at a 20° bend the
  other way when turned with the tip. `CasitaRendererTest.theThoughtsStayClearOfTheBentRoof` holds that they do
  not.
- **A lattice or skinning deformer.** Rejected: both cost more, and neither keeps the area by construction, as the
  spine map does.
