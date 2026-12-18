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
