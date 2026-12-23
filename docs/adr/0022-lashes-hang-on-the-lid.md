# Lashes hang on the lid and grow only in an act

An act that bats its lashes needs lashes, and Casita's face has none. Drawn on their own, they would come loose from the
eye as it shuts: the eye is an oval while open and turns into a line below 25 % openness.

`Pose.lashes` says how far they have grown, 0 to 1, and is 0 except in an act that grows them. `FaceRenderer` draws three
straight strokes per eye, in the eyes' color, on the outer half of the upper lid. Where each grows and points follows from
that eye's openness alone: up on an open eye, about level half way, fanned out below a shut one.

## Consequences

- With no lashes grown they make no painter call, so the voice skin and every other act draw no trace of them.
- The lashes glide through the change from oval to line, and a wink takes only its own eye's lashes down. They sit where
  the eye sits, so they ride the bend with it.
- They are 12 % of the eye's height thick, three times as thick as those in the films that inspired them
  ([research note](../research/minnie-mouse-gestures.md)). Thinner ones would be under a pixel on a small card.
- The user has tested it on a device.

## Considered options

- **An `Accent`.** Rejected: an accent has a loop and floats around the house. Lashes have neither and follow the lid.
- **Lashes on Casita's everyday face.** Rejected: they would change every picture and the character with it.
- **The open eye's roots kept on the shut line.** Tried: the lashes clumped at its outer end and looked like little paws.
- **Curved, tapering strokes.** Rejected: the curve would not show at the size of a card.
