# When the act needs something new to draw

A new accent or prop is a feature of its own. Agree on it with the user, then build it before the act and commit it
as `CLAUDE.md` says under "Workflow".

**A prop** (something the house stands on or holds) gets its own value class. The skateboard is the model:
`animation/Skateboard.java` (with a `NONE` value), its field, getter and builder method in `animation/Pose.java`,
`render/SkateboardRenderer.java` called from `render/CasitaRenderer.java`, its colours in `render/CasitaStyle.java`, lit
and shaded through `render/PropLight.java` (ADR 0024), and its own test class, `tests/.../render/SkateboardTest.java`.

**An accent** (something floating, like hearts or the bulb) is an `Accent` field in `animation/Pose.java`, drawn in
`render/AccentRenderer.java`, or, if it needs more than a few fills, in a class of its own called from
`render/CasitaRenderer.java`, as Ponder's `SteamPlume`, `ThoughtBubbles` and `IdeaBulb` are. The tests find it by themselves through `PoseTest.accentsOf` once it has a public getter
and a builder setter taking an `Accent`: they check it draws something, stays inside the figure's room, and as an act's
accent is hidden as the act starts and ends. Only an accent the house's own phases show (as `ListeningGesture` shows the
sound waves) also goes into `ShowAnimatorTest.PHASE_ACCENTS`, and a test fails until it is there.

Before the act is built on a new drawing or new sprites, render them, look at them and fix what you see, then show them
to the owner as the `preview` skill's "Show the owner" says: the turn ends there. In a subagent, report the paths to the
main session instead.

Done when the suite passes with the new drawing and the owner has agreed to it. Then return to the act steps in [SKILL.md](SKILL.md).
