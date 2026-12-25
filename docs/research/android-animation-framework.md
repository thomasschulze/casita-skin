# Android's animation framework: Casita should stay on its own clock and take the frame's time from Android

Research notes, December 2026. The question: should Casita switch from its own plain-Java animation to Android's
animation framework, and would that fit how Kiosk Satellite (KS) loads and hosts plugins? "Switch" can mean several
things, so six options are answered one by one. The last section, [Implications for Casita](#implications-for-casita),
ranks what is worth taking.

**Status.** The code builds item 1 of the implications: the full look is marked opaque if its backdrop is when it
comes up, and shown again only when the backdrop turns see-through, not when it turns opaque again. Item 3 is written
down in ADR 0032. Item 2, drawing at the frame's time, was dropped by the owner: Casita runs smoothly on their kiosk, so
nobody would see the gain. It is the first thing to try if Casita ever judders on another device. What the note says of
Casita's own code was read on 3.6.1, before item 1 was built.

Springs and flings, and AndroidX `dynamicanimation` as a source of them, are in
[physics-based-animation.md](physics-based-animation.md) [P]. This note adds only how that library would load inside KS.

## How this was researched, and how far to trust it

- **KS was read as source**, in a full clone: tag `2026.12.27` (commit `d1457dc`, the latest release), compared with
  `2026.11.14` (commit `caf7478`), which is Casita's `minAppVersion`. "Same in both" below means that comparison. KS
  pins Flutter 3.44.6 in both, so Flutter's embedding was read at that tag.
- **The released APKs were opened**, arm64, both versions. A script read the class and method tables of their DEX files
  and compared them with what each library's classes refer to. Nothing from them was run.
- **Android was read** at `android-7.0.0_r1` (API 24) and `android-15.0.0_r1`, and in the SDK's sources for API 37.
- **"Computed here"** marks the results of those scripts and small sums. **"Inferred"** marks a conclusion from source
  that no one has seen on a screen. Nothing was tried on a device, and no code in this repository was changed.
- **Not opened:** two guessed file names in AOSP's Settings app (404); a third was the right one [17]. No source refused
  access. The plugin page on kiosksatellite.com only points to the SDK repository, which was read instead.

## The short answer

**No, do not switch.** Keep the pose in plain Java (option f), and let Android give the time of each frame (a small part
of option e).

1. **KS would allow the platform's animators.** They are part of Android, so a plugin can call them, and KS's guide says
   views, animations and canvas drawing work [4].
2. **They would stop the house where animations are off.** With Android's animator scale at 0, an endless `ValueAnimator` ends on
   its first frame [11]. KS's source notes that kiosk setup guides "often turn off" an animation scale [7], and KS had to
   undo the same standstill in its own Weather Mood [8]. Casita's clock does not see the scale.
3. **Bundled AndroidX or Compose would break.** KS's classes win over the plugin's copy, and KS ships them shrunk. The
   start of a `dynamicanimation` animation would call a constructor that the released KS does not contain.
4. **There is no speed to win.** Casita redraws its shape in every frame. Property and layer animation save work only
   when the drawing stays the same [13].
5. **The real gain is elsewhere:** KS 2026.12.27 lets an opaque voice skin take the dashboard out of the frame [5].
   Casita does so since item 1 was built.

| | (a) Property animators | (b) View properties, layers | (c) Animated vectors | (d) AndroidX, Compose, Lottie | (e) Hybrid: Android gives the frame time | (f) As it is |
| --- | --- | --- | --- | --- | --- | --- |
| API level (Casita: 24) | 11, `TimeAnimator` 16 | 12; own `RenderNode` 29 | 21; RenderThread from 25 | library's own | `Choreographer` 16 | yes |
| Loads in KS | yes | yes | needs compiled resources, which a package cannot hold | clashes with KS's shrunk copies unless renamed | yes | yes |
| Animator scale 0 | ends at once | ends at once | not tested | [P] for springs | no effect | no effect |
| Moves in KS's texture | yes | yes | from API 25 probably frozen (inferred) | as the library draws | yes | yes |
| Teardown needed | cancel each animator | cancel | stop | library's own | remove one callback | none |
| Preview, 44 tests (in 3.6.1), images | lost for what moves over | lost | lost | lost | kept | kept |
| Bend, bow, roof dip, voice | a setter for each; state as today | not possible | not possible | redraw by hand | kept | kept |
| Verdict | no | no | no | no | **yes, the clock only** | **yes** |

## 1. How KS loads a plugin

**One class loader per session, with the app as its parent.** KS creates
`DexClassLoader(plugin.jar, …, KioskPlugin::class.java.classLoader)` and makes the entry class through it [1]. Same in
both versions. A class loader "will usually delegate the search for the class or resource to its parent class loader
before attempting to find the class or resource itself" [10], and Android 7's `loadClass` does that. So:

- `android.*` comes from the device, and `me.jxl.kiosk.plugins.*` from KS, which keeps those classes whole [3].
- If KS contains a class of the same name as one in `plugin.jar`, **KS's copy is used and the plugin's is never
  loaded**. Classes KS lacks come from the plugin. A library can so end up half from one, half from the other.

**KS's copies are incomplete.** Its rules keep the class names (`-dontobfuscate`), but "Shrinking stays (unused code is
still dropped)" [3]. In the released APKs (computed here):

| | 2026.11.14 | 2026.12.27 |
| --- | --- | --- |
| `androidx.dynamicanimation`, `androidx.compose`, Lottie | none | none |
| Classes in `androidx.core` | 194 | 178 |
| Methods left in `ViewCompat` | 11 | 11 |
| Classes in `kotlin.collections` | 33 | 31 |

The numbers move between releases, so a plugin that works on one KS could fail on the next.

**What a package may hold** [2], same in both versions for the points here: the manifest, `LICENSE`, `plugin.jar`,
files under `assets/`, and native libraries with the `native` capability. Anything else is refused, so there is no
`res/`, no `resources.arsc` and no manifest of the plugin's own. `plugin.jar` "must contain only DEX files". ZIP,
expanded files and DEX are limited to 4 MB each. The local 3.5.1 package holds 195 kB of DEX in a 113 kB ZIP (computed
here), so size is no problem today.

**Rules beyond the code.** The guide says external dependencies "need their own build integration and license review"
[4]. A listing needs public source with a licence, a release built by GitHub Actions, a `minAppVersion` that names a
published release and an ID that stays; a maintainer reads the code [4]. None of it forbids or asks for an animation
technique. The claims that matter here hold: in CLAUDE.md no Android resources and 1000 and 400 characters for the
descriptions, in `docs/releasing.md` no files attached by hand.

## 2. How KS hosts the view

**Context and theme.** KS wraps the context it gets from Flutter in Android's own `Theme_DeviceDefault` (light or dark),
with the kiosk's UI scale in the density [6]. `getResources()` is KS's, so a plugin's resource number would find nothing
or, worse, something of KS's.

**Threads.** `create`, `onThemeChanged` and `onDestroy` run on the main thread, and so does drawing. `start`, `configure`
and `onEvent` run on the plugin's worker [4], which KS waits for at most 3 seconds [1]. The worker has no `Looper`
(inferred from its plain executor), and `ValueAnimator.start` throws without one [11]. Each animator started by a voice
event would have to be posted to the main thread first. `LiveSkinState`'s volatile fields avoid that today.

**The view is drawn into a texture.** Both the overlay and the screensaver are Flutter `AndroidView`s [6]. Flutter's
`PlatformViewWrapper` catches every invalidation below it and redraws the subtree on the main thread into a surface of
its own [9]. Two things follow:

- An animator that runs on the main thread works. It costs the same frame as `postInvalidateOnAnimation()`: one redraw
  into the texture, one composition by Flutter.
- An animation that Android runs on its RenderThread does not go through that path. From API 25 an
  `AnimatedVectorDrawable` registers its animator with the *window's* renderer [12], while the texture gets exactly one
  frame for each redraw of the wrapper [9][12]. It should therefore stand still in the texture until something else
  redraws. **Inferred; it needs a device.**

**A slow GPU can freeze on any animation here.** On Android 10 and later the texture is an `ImageReader` drained on the
main thread, "which a slow GPU can fill while the plugin animates, freezing the app" [6]. The report came from a Lenovo
Smart Clock 2, after a 220 ms `ViewPropertyAnimator` in a full-screen overlay [8]. KS answered with a hidden setting,
`render.hybrid_plugin_overlays`. It covers overlays. The native screensaver has no such way out in either version [6].

**The end of a view.**

| Moment | What KS does | Animator running | Casita today |
| --- | --- | --- | --- |
| Hidden or replaced | plays the exit with the view alive, then detaches it and calls `onDestroy` [4][6] | must be cancelled in `onDestroy` | stops by itself: no frame is asked for once detached |
| Plugin stopped | withdraws the overlays, then calls `stop()` on the worker [1] | a leftover animator keeps view and plugin alive | nothing left running |
| Activity restarts, UI scale changes | builds a new view [4] | progress is lost unless kept outside | state lives in the animators, outside the view |
| Screen off | "KS does not pause the view" [4] | must be paused | the screensaver asks for no frame while its window is hidden |
| Exception while drawing | the app ends; KS switches the plugin off first [1][4] | the same in a listener | the same in `onDraw` |

An endless animator that is never cancelled is a leak: the thread's `AnimationHandler` holds a strong reference to it
for as long as it runs [11], and through its listener the view, the Activity and the plugin's class loader.

## 3. What Android's animators do

**One pulse.** `ValueAnimator`, `ObjectAnimator`, `AnimatorSet`, `TimeAnimator` and `ViewPropertyAnimator` run on the
thread's `AnimationHandler`, which asks the `Choreographer` for a callback each frame [11]. `postInvalidateOnAnimation()`
uses the same `Choreographer`. No option here draws more often or more evenly than Casita does.

**The scale is the trap.** Android multiplies every duration by a global animator scale. At 0 the code reads "0 duration
animator, ignore the repeat count and skip to the end", in API 24 as in API 35 [11]. An endless sway shows one frame and
ends. At 2 it runs at half speed, against an act that is timed by the clock. The scale changes in three ways:

| Way | Effect on the animator scale |
| --- | --- |
| Developer options | the user's value, 0 included |
| Accessibility, *Remove animations* | sets the window, transition and animator scales to 0 [17] |
| Battery saver | 0 on Android 7, unless the maker allows animations; on Android 15 only if the saver's policy disables them, which is off by default [17] |

KS meets this in the field. Its own source calls the transition scale one "which kiosk setup guides often turn off"
[7]. A release made Weather Mood keep moving when animations are off, and a later one added the old behaviour as a
switch, off by default [8]. The same setups usually zero all three scales together (inferred from [17]).

A plugin cannot fix this cleanly. The per-animator override and the global setter are hidden API [11], and the global one
would change KS's own animators too. `TimeAnimator` is the exception: its step reads the raw time, so the scale does not
touch it, and it never ends on its own [11].

**Android 13 and later pause endless animators** once no window of the process is visible [11]. Older versions
do not, so Casita would still need its own check.

**What drawing costs.** A hardware-accelerated view records its drawing in a display list. Changing `alpha`, `rotation`
or `translationX` reuses that list, and a hardware layer reuses the pixels. `invalidate()` records again [13]. Casita
cannot use the cheap path for the house: bend, wall bow, roof dip, mouth and eyes change the drawing itself. What could
be cheap is the whole figure's lean, slide and squash, which are canvas calls already.

## 4. Where Casita stands

- In 3.6.1 `animation/` was 72 files and about 4,500 lines without Android, and `android/` 7 files and 452 lines
  (computed here). `render/` draws through `Painter`. Both views read `SystemClock.uptimeMillis()` in `onDraw`, ask the
  frame source for that moment, draw, and ask for the next frame.
- **ADR 0001** makes each gesture and act a function of the clock. That gives exact pictures, the preview's comparison
  and tests that can sample any moment. An `Animator` is the opposite: a start event, hidden progress, and a value that
  exists only while frames arrive.
- **The preview** compiles `animation/` and `render/` with a desktop JDK and no Android on the classpath. One
  `android.animation` import there and it no longer compiles; the lint refuses the import before that.
- **The tests** run on a JVM against the platform's stubs. `ValueAnimator.ofFloat` there throws
  `RuntimeException: Stub!` (tried here). Motion in animators could be tested only on a device or with Robolectric, which
  is a new dependency.
- **Live inputs.** The voice level arrives about 30 times a second [4], and a phase can change at any moment.
  `PoseSmoother` and `LevelEnvelope` follow a moving target. An animator has fixed ends and needs a cancel and restart
  for each change; [P] §1 covers why that jolts.
- **The build** runs `javac` and `d8` over `src/`. It resolves no dependencies, compiles no resources, and `d8` does not
  rename packages.

## 5. The options

**(a) Property animators for the motion: no.** They load, and API 24 has them all. They freeze at scale 0, need the main
thread and a cancel at every end of a view, and lose ADR 0001, the preview and the tests. The gain would be interpolators
Casita has as `Easing`. XML animators are out in any case: Android's inflater "only works with an XmlPullParser returned
from a compiled resource" [12].

**(b) View properties and layers: no.** One view would become a tree: a house, eyes, a sky, props. The shape still
changes each frame, so the house's list is recorded again and a layer would add a copy. The scale applies as in (a). A
sky in a view of its own, redrawn less often, is the one idea left, and only if a trace shows that the sky is the cost.

**(c) Animated vectors: no.** They are built from XML with compiled attributes [12], which the package cannot carry as
resources. Loading a separate resource file from `assets/` is public API only from 30 (not tried). In KS's texture they
would probably stand still. And they are fixed clips: they could not follow the voice, the settings' color or the soft
light.

**(d) AndroidX, Compose, Lottie: no.** What the released KS 2026.12.27 lacks, for each library (computed here):

| Library | Size | Called on a class KS has, but shrunk away there |
| --- | --- | --- |
| `dynamicanimation` 1.1.0 | 40 kB | 5 methods, among them `SimpleArrayMap()`, which its `AnimationHandler` calls when an animation starts |
| `lottie` 6.7.1 | 434 kB | 4 methods, among them `TraceCompat.beginSection` |
| Compose `animation-core` 1.13.1 | 440 kB | 7 methods, among them `Intrinsics.checkNotNull` of Kotlin |
| Compose `ui` 1.13.1 | 4.2 MB, its classes 7.3 MB unpacked | 173 methods |

Each is a `NoSuchMethodError` waiting, also if the plugin brings the missing library itself, since KS's copy goes first.
On 2026.11.14 the first three lack 5, 4 and 9 methods. The way round is to rename the packages while building (with R8
or a similar tool), which means dependency resolution, a shrinker and licence texts in a build that has none of them.
Compose would also have to be shrunk hard to stay under KS's 4 MB of DEX. [P] also finds `dynamicanimation` unsuited for
its own reasons.

**(e) A hybrid: yes, for the clock.** Android drives frames already, through `postInvalidateOnAnimation()`. What is
missing is Android's *time* for the frame; see item 2 below. Single parts played by Android, such as a fade, gain
nothing: KS already plays the overlay's enter and exit.

**(f) As it is: yes.** It is the only option besides (e) that keeps the preview, the tests, ADR 0001, the voice and the
independence from the animator scale.

## 6. What would change the answer

- A trace from a real kiosk in which computing the pose, not drawing or KS's composition, takes a large part of the
  frame. Then move the work, for example the sky, before thinking of animators.
- KS hosting plugin views in the window by default, *and* Casita gaining a large part that only moves, turns or fades.
  Option (b) would then pay for that part.
- KS promising plugins an unshrunk library, or loading the plugin's classes first. Then (d) loses its main obstacle,
  though not the lost preview.
- A wish that Casita *should* stand still when Android's animations are off. That is a setting to read, not a reason to
  use animators. KS made it an opt-in for its own screensaver [8].

## Implications for Casita

Nothing in `animation/` or `render/` changes. Ranked, all in `android/` and the session that shows the overlay:

1. **Mark the full-screen look as opaque, with `OverlaySpec.opaque(true)`.**
   - **Why.** Without it KS keeps the dashboard in the frame under the skin and draws its whole screen "through a slower
     Android path" [5]. Casita's backdrop is opaque by default. For KS's built-in skins the same step took an Echo Show 8
     from one late frame in six to none, with the overlay's CPU cost down by two thirds [8]. KS did not measure the gain
     for plugins [5].
   - **Change.** Take `OverlaySpec.java` from KS 2026.12.27 into `sdk/`; the copy in 3.6.1 matched KS up to 2026.12.26
     (computed here). In `CasitaOverlayLooks.spec`, set it for the full look when `backdropOpacity()` is 1, and catch
     `LinkageError` for older hosts, so `minAppVersion` can stay. When `voice.appearance` crosses that line during a turn,
     show the overlay again with `enter(NONE)`, as the guide asks [5].
   - **Test.** Full at opacity 1 is opaque; at 0.9 and docked it is not; a change during a turn shows the overlay once
     more. On a device: late frames over a Home Assistant page, before and after.
2. **Draw at the frame's time, not at the moment `onDraw` runs.**
   - **Why.** Android's documentation, at API 24 as today, says the frame time "should be used instead of"
     `uptimeMillis()` for drawing, because it "helps to reduce inter-frame jitter" [14]. Today a frame
     whose drawing starts 8 ms later than the last one's shows a pose 8 ms further on: at one house width a second, 0.8 %
     of a width out of step (computed here). How visible that is needs a device.
   - **Change.** One small class in `android/`, say `FrameClock`: a `Choreographer.FrameCallback` (API 16) that keeps
     `frameTimeNanos / 1_000_000`, invalidates the view, and asks for the next frame while the view is attached and its
     window is visible. That time is on the `uptimeMillis()` base [14], so nothing below changes. A draw without a
     callback, such as the first, uses the last time or `uptimeMillis()`, never an earlier one, as the animators need
     frames in order. Both views share it, which also gives `CasitaSkinView` the visibility check it lacks.
   - **Not** `AnimationUtils.currentAnimationTimeMillis()`. It looks like the one-line answer, but on 7.0 it is plain
     `uptimeMillis()`, and Android's reference now warns against it for animation progress [15].
   - **Test.** Put the choice of time into a plain method: it never goes back, and two draws in one frame get one time.
3. **Write down that Casita ignores Android's animation scale**, in an ADR, with KS's experience [8] as the reason.
   Otherwise the next reader sees a missing accessibility feature. If users ask for it, add a setting, off by default.
4. **Leave alone:** hardware layers, animators for single parts, `AnimatedVectorDrawable`, any bundled runtime.

**Risks seen in the Android layer of 3.6.1.** None is a certain bug.

- **The dashboard stays in the frame** under the opaque full look, which item 1 has ended since. This was the one
  with a measured precedent.
- **The freeze on slow GPUs** [6][8] fits Casita's pattern, a full-screen view redrawn without a pause, better than the
  overlay that first showed it. For the voice skin, `render.hybrid_plugin_overlays` helps. For the screensaver nothing
  does, and KS would have to add it. No report names Casita; this is a reading of the source.
- **`CasitaSkinView` checks only that it is attached**, while `ShowScreensaverView` also checks its window. It is
  probably harmless: Android draws no hidden window, so `onDraw` does not run and the loop rests (inferred). Item 2 makes
  the two alike.

**Still open, for a device:** the gain of item 1 in late frames, and of item 2 if it is ever built; whether an
`AnimatedVectorDrawable` stands still in KS's texture; whether a full-screen Casita can trigger the freeze on an Android
10 device with a weak GPU.

## Sources

Types: **primary (full text)** = the owner's whole file or page, read; **primary** = the owner's text or code, the parts
used read; **computed** = read by a script; **internal** = this repository. All read in December 2026. KS is cited at tag
`2026.12.27` (commit `d1457dc670230aa78602c9ee1e1534a21672db1e`), the SDK repository at commit `5ae5f2c`.

1. KS, [`PluginBridge.kt`](https://github.com/jxlarrea/kiosk-satellite/blob/2026.12.27/app/android/app/src/main/kotlin/me/jxl/kiosk_satellite/plugins/PluginBridge.kt#L1590):
   class loader at line 1590 (1416 in 2026.11.14), 3 s limit at 795, stopping at 1625, crash guard at 1915. **Primary.**
2. KS, [`PluginPackage.kt`](https://github.com/jxlarrea/kiosk-satellite/blob/2026.12.27/app/android/app/src/main/kotlin/me/jxl/kiosk_satellite/plugins/PluginPackage.kt#L86)
   **(primary, full text)** and, for the text limits,
   [`PluginManifest.kt`](https://github.com/jxlarrea/kiosk-satellite/blob/2026.12.27/app/android/app/src/main/kotlin/me/jxl/kiosk_satellite/plugins/PluginManifest.kt#L77)
   **(primary)**.
3. KS, [`proguard-rules.pro`](https://github.com/jxlarrea/kiosk-satellite/blob/2026.12.27/app/android/app/proguard-rules.pro#L37)
   **(primary, full text)**, and the arm64 APKs of
   [2026.12.27](https://github.com/jxlarrea/kiosk-satellite/releases/tag/2026.12.27) and
   [2026.11.14](https://github.com/jxlarrea/kiosk-satellite/releases/tag/2026.11.14) **(computed)**.
4. KS plugin SDK: [creating plugins](https://github.com/jxlarrea/kiosk-satellite-plugins/blob/5ae5f2cd32441eb02e071bb956ffa9bca595bbb4/docs/creating-plugins.md),
   [overlays](https://github.com/jxlarrea/kiosk-satellite-plugins/blob/5ae5f2cd32441eb02e071bb956ffa9bca595bbb4/docs/overlays.md),
   [screensavers](https://github.com/jxlarrea/kiosk-satellite-plugins/blob/5ae5f2cd32441eb02e071bb956ffa9bca595bbb4/docs/screensavers.md),
   [voice skins](https://github.com/jxlarrea/kiosk-satellite-plugins/blob/5ae5f2cd32441eb02e071bb956ffa9bca595bbb4/docs/voice-skins.md#voice-level)
   and the listing rules in the
   [README](https://github.com/jxlarrea/kiosk-satellite-plugins/blob/5ae5f2cd32441eb02e071bb956ffa9bca595bbb4/README.md#submit-your-plugin).
   **Primary.**
5. KS plugin SDK, [An opaque full screen look](https://github.com/jxlarrea/kiosk-satellite-plugins/blob/5ae5f2cd32441eb02e071bb956ffa9bca595bbb4/docs/voice-skins.md#an-opaque-full-screen-look),
   and the commit that added it,
   [`ede25a195`](https://github.com/jxlarrea/kiosk-satellite/commit/ede25a195), whose message says the frame rate gain
   was not measured. **Primary (full text).**
6. KS, [`PluginOverlayViews.kt`](https://github.com/jxlarrea/kiosk-satellite/blob/2026.12.27/app/android/app/src/main/kotlin/me/jxl/kiosk_satellite/plugins/PluginOverlayViews.kt#L78)
   **(primary, full text)**,
   [`plugin_overlay.dart`](https://github.com/jxlarrea/kiosk-satellite/blob/2026.12.27/app/lib/ui/plugin_overlay.dart#L120)
   (the freeze at line 120, `AndroidView` at 480) and
   [`plugin_screensaver.dart`](https://github.com/jxlarrea/kiosk-satellite/blob/2026.12.27/app/lib/ui/plugin_screensaver.dart#L540)
   (always `AndroidView`; line 538 in 2026.11.14) **(primary)**.
7. KS, [`card_picture.dart`](https://github.com/jxlarrea/kiosk-satellite/blob/2026.12.27/app/lib/ui/native_dashboard/card_picture.dart#L26),
   lines 26 to 29. **Primary.** The comment is about the transition scale, one of the three.
8. KS, [`CHANGELOG.md`](https://github.com/jxlarrea/kiosk-satellite/blob/2026.12.27/CHANGELOG.md): Weather Mood and the
   animation scale (lines 1741 and 1718), the Echo Show 8 (line 1225); and
   [issue #1294](https://github.com/jxlarrea/kiosk-satellite/issues/1294), the freeze, whose opening post was read.
   **Primary** for KS's changes; the issue is a user's report.
9. Flutter 3.44.6, [`PlatformViewWrapper.java`](https://github.com/flutter/flutter/blob/3.44.6/engine/src/flutter/shell/platform/android/io/flutter/plugin/platform/PlatformViewWrapper.java#L145)
   **(primary, full text)** and
   [`PlatformViewsController.java`](https://github.com/flutter/flutter/blob/3.44.6/engine/src/flutter/shell/platform/android/io/flutter/plugin/platform/PlatformViewsController.java#L612)
   **(primary)**.
10. Android Developers, [`ClassLoader`](https://developer.android.com/reference/java/lang/ClassLoader), and AOSP,
    [`ClassLoader.java`](https://android.googlesource.com/platform/libcore/+/refs/tags/android-7.0.0_r1/ojluni/src/main/java/java/lang/ClassLoader.java#358)
    at 7.0. **Primary.**
11. AOSP, `ValueAnimator.java` at
    [7.0](https://android.googlesource.com/platform/frameworks/base/+/refs/tags/android-7.0.0_r1/core/java/android/animation/ValueAnimator.java#1243)
    and [15](https://android.googlesource.com/platform/frameworks/base/+/refs/tags/android-15.0.0_r1/core/java/android/animation/ValueAnimator.java#1394),
    [`TimeAnimator.java`](https://android.googlesource.com/platform/frameworks/base/+/refs/tags/android-7.0.0_r1/core/java/android/animation/TimeAnimator.java#40),
    [`AnimationHandler.java`](https://android.googlesource.com/platform/frameworks/base/+/refs/tags/android-15.0.0_r1/core/java/android/animation/AnimationHandler.java#251)
    (the pausing, also found at `android-13.0.0_r1`); Android Developers,
    [`ValueAnimator`](https://developer.android.com/reference/android/animation/ValueAnimator). **Primary.**
12. AOSP at 15:
    [`AnimatedVectorDrawable.java`](https://android.googlesource.com/platform/frameworks/base/+/refs/tags/android-15.0.0_r1/graphics/java/android/graphics/drawable/AnimatedVectorDrawable.java#1600),
    [`ViewAnimationHostBridge.java`](https://android.googlesource.com/platform/frameworks/base/+/refs/tags/android-15.0.0_r1/core/java/android/view/ViewAnimationHostBridge.java#48),
    [`Surface.java`](https://android.googlesource.com/platform/frameworks/base/+/refs/tags/android-15.0.0_r1/core/java/android/view/Surface.java#1199)
    (one `syncAndDraw` per posted canvas),
    [`AnimatorInflater.java`](https://android.googlesource.com/platform/frameworks/base/+/refs/tags/android-15.0.0_r1/core/java/android/animation/AnimatorInflater.java#50).
    **Primary.** The native side was not read.
13. Android Developers, [Hardware acceleration (Views)](https://developer.android.com/topic/performance/views/hardware-accel-views#layers)
    and [Property animation](https://developer.android.com/develop/ui/views/animations/prop-animation). **Primary.**
14. AOSP, `Choreographer.java`, `FrameCallback.doFrame`, at
    [7.0](https://android.googlesource.com/platform/frameworks/base/+/refs/tags/android-7.0.0_r1/core/java/android/view/Choreographer.java#759)
    and [15](https://android.googlesource.com/platform/frameworks/base/+/refs/tags/android-15.0.0_r1/core/java/android/view/Choreographer.java#1094).
    **Primary.**
15. Android Developers, [`AnimationUtils`](https://developer.android.com/reference/android/view/animation/AnimationUtils#currentAnimationTimeMillis()),
    and AOSP, [`AnimationUtils.java`](https://android.googlesource.com/platform/frameworks/base/+/refs/tags/android-7.0.0_r1/core/java/android/view/animation/AnimationUtils.java#60)
    at 7.0. **Primary.** The replacement it names, `getAnimationTimeNanos()`, is marked "API under development".
16. Google's Maven repository, [`dynamicanimation`](https://dl.google.com/dl/android/maven2/androidx/dynamicanimation/dynamicanimation/1.1.0/dynamicanimation-1.1.0.aar)
    1.1.0 and Compose [`animation-core`](https://dl.google.com/dl/android/maven2/androidx/compose/animation/animation-core-android/1.13.1/animation-core-android-1.13.1.aar)
    and [`ui`](https://dl.google.com/dl/android/maven2/androidx/compose/ui/ui-android/1.13.1/ui-android-1.13.1.aar)
    1.13.1; Maven Central, [`lottie`](https://repo1.maven.org/maven2/com/airbnb/android/lottie/6.7.1/lottie-6.7.1.aar)
    6.7.1. **Computed**; the source of option (d)'s table, together with [3].
17. AOSP: `WindowManagerService.java` at
    [7.0](https://android.googlesource.com/platform/frameworks/base/+/refs/tags/android-7.0.0_r1/services/core/java/com/android/server/wm/WindowManagerService.java#5577)
    and [15](https://android.googlesource.com/platform/frameworks/base/+/refs/tags/android-15.0.0_r1/services/core/java/com/android/server/wm/WindowManagerService.java#3691),
    [`BatterySaverPolicy.java`](https://android.googlesource.com/platform/frameworks/base/+/refs/tags/android-15.0.0_r1/services/core/java/com/android/server/power/batterysaver/BatterySaverPolicy.java#147),
    and Settings'
    [`DisableAnimationsPreferenceController.java`](https://android.googlesource.com/platform/packages/apps/Settings/+/refs/tags/android-15.0.0_r1/src/com/android/settings/accessibility/DisableAnimationsPreferenceController.java#51).
    **Primary.**

- [P] [physics-based-animation.md](physics-based-animation.md). **Internal.** Written at the same time as this note.
- Casita itself: [ADR 0001](../adr/0001-motion-read-off-the-clock.md), [animation.md](../animation.md), `src/`,
  `tools/build.py`, `tools/test.py`, `tools/render_preview.py`, `config/checkstyle/`. **Internal.**
