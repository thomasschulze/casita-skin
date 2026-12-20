# A gesture's own blinks are laid over after the smoother, through Gesture.blinkOpenness

Large shifts of gaze often come with a blink, so `Glance` closes the eyes on about half its large darts. The blink is
160 ms long; set in the gesture's pose, it would pass through `PoseSmoother`, whose face rate (a time constant of about
60 ms) would swallow it and close the eyes only halfway. So `Gesture` has a second method, `blinkOpenness(Moment)`,
which `CasitaAnimator` multiplies into the eyes after the smoother, next to the `Blinker`. It stays a function of the
moment (see 0001), so `Glance` decides from the clock alone which dart blinks. Because the gesture belongs to a phase,
`GestureBlink` in the animator plays what it asks for: a blink starts only when the gesture asks for it while its phase
lasts, and runs to its end through a change of phase, so the eyes neither snap open on waking nor drop half shut on
calming down in the middle of one.

## Considered options

- **Let the `Blinker` watch the darts.** Rejected: the `Blinker` is stateful and random, the darts are clock-driven and
  live in a gesture shared by every animator; coupling them would need the gesture to report events.
- **A faster face rate.** Rejected: it would make every change of the eyes' openness and size snap.
