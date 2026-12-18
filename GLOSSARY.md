# Casita

An animated house drawn in code that serves Kiosk Satellite as a voice skin and, between conversations, as a
screensaver that plays a show.

## The show

**Show**:
What the screensaver plays: the house **resting**, now and then playing an **act**, in the **show mode** of the moment.
_Avoid_: animation, loop

**Act**:
One short performance of the house, such as a yawn, a flip or the moonwalk, that starts and ends with the house at
rest. Each act can be switched on or off in the settings.
_Avoid_: trick, gesture

**Rest**:
The time between two **acts**, when the house floats calmly, breathing and looking about. Its length varies at random
around the **program**'s rest length.
_Avoid_: pause, idle

**Cue**:
What the **show** plays at one moment: a **rest** or an **act**, how far into it and how long it lasts, and whether
the house is awake, **dozes**, sleeps or **peeks**.
_Avoid_: state, frame

**Program**:
The **acts** switched on in the settings, together with the usual length of a **rest**.
_Avoid_: playlist, repertoire

**Night rest**:
The hours, by the device's clock, in which the house mostly sleeps through its **rests** and wakes only for the quiet
**acts**.
_Avoid_: rest (on its own), sleep mode, night mode

**Show mode**:
The kind of **show** that plays: the usual show, the dances while music plays, or the **night rest**. It decides which
**acts** may play and how long the **rests** last.
_Avoid_: state, phase

**Doze**:
The short spell between sleeping and being awake, when the house falls asleep or wakes up: as the **night rest**
begins or ends, and as it wakes for an **act** during the **night rest** and dozes off after it.
_Avoid_: drowse, nap (Nap is an **act**)

**Peek**:
A short **doze** around halfway through a long **rest** during the **night rest**, when the sleeping house looks
about.

**Morning hop**:
The hop with which the house wakes once the **night rest** has ended and its **doze** is over.

## The look

**Soft light**:
The light the house is lit by: where it comes from, its color and how strong it is. In the voice skin it is a warm
white from the top right; in the screensaver it comes from the sun or the moon and takes on the sky's colors. It shows
as the **rim** and the **shading**; the house's own color stays as it is. It can be switched off in the settings.
_Avoid_: rim light (for the whole effect), lighting

**Rim**:
The thin band of **soft light** along the edge of the house that faces the light, widest where the edge faces it
squarely and gone where the edge turns away.
_Avoid_: highlight, outline

**Shading**:
The house's color growing a little lighter toward the **soft light** and a little darker away from it, across the
whole body.
_Avoid_: body gradient, shadow

**Roof drag**:
The roof's tip lagging a little behind the house when it leans or slides fast, and dipping for a moment when the roof
stops sharply on its way down, as the house lands or a squash ends, then settling back to its exact resting shape. The eaves, walls and face never move with it.
_Avoid_: squash, wobble, jiggle
