# The body bends along an arc-length spine; its features ride rigid frames on it

A drawn character's line of action curves through its whole body, but Casita could only lean, a straight line of
action. A `bend` channel in `Pose` now curves the house along its spine, the line from the middle of its floor up to its
roof's tip ([research/bending-body.md](../research/bending-body.md), item 1). The spine bends with constant curvature,
by `bend` degrees at the tip, at most `Pose.MAX_BEND` (20°). Every point keeps its distance from the spine, measured
across it, and the spine keeps its length. So the floor stays where it is, and the area stays exactly as it was
however far the house bends. The map's Jacobian is 1 − κx, and the house is the same on both sides of its spine, so
what one side gains the other loses. `BentAxis` holds the map, in `render/`: the bend is a matter of drawing, and
`animation/` only says how far.

The outline is bent by mapping each of its segments to a quadratic with the same ends whose middle lands on the mapped
middle. `HouseShape` puts the bend on steps of 0.25°, about 0.002 house widths at the tip, and keeps the last 256 shapes
drawn in a bounded LRU along with the roof drag's and the walls' bow (ADR 0007), so Android's path cache and the rim's
crescents still meet each shape again. At no bend, drag or bow it returns the resting outline itself, so a house
standing straight draws exactly as before.

The face and the accents that sit on the body do not bend. Each eye, the mouth, the sound waves at the walls, the tear
and the drop of sweat is drawn in a rigid frame at its own anchor (`BodyFrame.enterAt`). That frame is carried to where
the spine takes the anchor and turned as far as the body turns there. So the eyes stay round and the smile stays an
arc, and they sit on the curve. The legs' hips go through the same map, by `BodyFrame.sceneX` and `sceneY`. What hangs
on the roof moves with the bent tip, without turning.

## Consequences

- The gestures and acts split their old leans into a smaller tilt and a bend. Listening: −3° tilt and −10° bend.
  Thinking: a 6° bend sway with 1° of tilt. Speaking: a 4° bend on the nod. Sleeping: −6° bend. Dozing: a 4° bend
  sway. Wow: a −12° bend on the gasp. Yawn: −8° bend. Sneeze: −9° bend breathing in and 14° in the snap. Idle adds a
  2.5° bend sway over 15.5 s.
- The bend rides the lean's spring in `PoseSmoother` (ADR 0002).
- The shading's ends come from the bent outline whenever the house bends, measured once a frame. The light's direction
  in the body ignores the bend: the bend turns the top of the house, not the bulk of it.
- `CasitaRendererTest.bendingActsStayWhereTheyFit` and `gesturesBendOnlyWhereTheyFit` check that a bent frame stays in
  the figure's room wherever the same frame does standing straight.

## Considered options

- **A curvature profile (`bendShape`), so the lower body can bend more than the top.** Left for later. One constant
  curvature already gives the C the gestures need. An S belongs to a follow-through spring that drives the bend, which
  is not built yet.
- **A cap of 30°.** Rejected for 20°. That covers the largest sum the acts reach over a gesture, and it keeps the eyes
  well inside the outline.
- **Bending the face with the body, by mapping its shapes.** Rejected: a bent eye stops reading as an eye, and every
  circle, arc and round rectangle would turn into a path to cache. Characters drawn this way keep their features rigid
  and move them with the body.
- **Turning what hangs on the roof with the tip.** Rejected for now. The bubbles, glints, steam and bulb sit above the
  roof and read as floating. Turned, they would swing wide at the edges of the figure's room.
- **A lattice or skinning deformer.** Rejected: both cost more, and neither keeps the area by construction, as the
  spine map does.
