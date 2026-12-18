# A 3D Casita in Java: GLES30 or Filament?

Research note, 2026-12-18. The evidence behind [ADR 0001](0001-solid-look.md), which records what was decided.

> **Kept as written, with one correction after review.** Section 5's last recommendation originally read "Leave
> Filament out while the 4 MB per-package limit and the fatal missing-ABI rule stand". The ADR rejects Filament for
> good: any `native` library makes a missing ABI fatal for the whole plugin, whatever the size limit. The stack row's
> "same GLES30 and Filament Java APIs", which framed the question, is wrong, as the short answer below already says.
> The ADR also lists facts about Casita's own code found while deciding (no polygon fill in `Painter`, the mirror side
> showing the face, the moonwalk spin's 360/180 split).

The question: could Casita become 3D, built from the existing 2D model, using the stack row "Java | Same GLES30 and
Filament Java APIs | Zero extra deps with GLES | Staying aligned with the upstream SDK template"? This note covers what
Kiosk Satellite (KS) allows, what each rendering path costs, how the 2D model could turn into 3D, and where the code
would go.

Every claim below cites a source. Lines marked *Inference* are my own reading or judgement and have no source behind
them.

## Short answer

- **A GLES 3.0 renderer is possible from a plugin, but only in a `TextureView`, not a `GLSurfaceView`.** KS hosts a
  plugin's overlay and screensaver views as Flutter platform views composited from a texture, and its plugin docs say
  `SurfaceView` (which `GLSurfaceView` extends) "falls back to a slower path and [is] not supported". `GLES30`,
  `EGL14` and `TextureView` all ship in `android.jar` at API levels below the plugin's `minAndroidSdk` 24, so the GLES
  path really does need no extra dependencies.
- **Filament doesn't fit KS's package rules as Casita ships today.** Its Java API is a JNI front for
  `libfilament-jni.so`. KS does load native libraries (capability `native`, `native/<ABI>/lib*.so`), but the whole
  package has a 4 MB expanded limit, and one ABI of `libfilament-jni.so` alone takes 2.2 to 3.2 MB. So only one ABI
  fits, and a plugin with `native` fails to start on any device whose ABI it does not carry. That would take the voice
  skin down too. Filament also needs materials compiled by `matc` and a build step that the upstream template's
  `build.py` doesn't have.
- **"Same GLES30 and Filament Java APIs" is not accurate.** Filament has its own engine API (`Engine`, `Material`,
  `Scene` and so on), which uses OpenGL ES 3.0 or Vulkan inside. It is not the `android.opengl.GLES30` API.
- **The way to stay in line with the template and the repo's rules:** plain-Java mesh building next to `render/`
  (testable and previewable), and a small GLES30 renderer on a `TextureView` with its own EGL thread in `android/`. It
  sits beside the `Painter` seam rather than behind it. A third option, a "software 3D" house projected through the
  existing `Painter`, needs no GL at all and is worth prototyping first (see section 5).

## Sources and versions

| Source | Version read |
|---|---|
| This repo, branch `claude/dreamy-franklin-d1gnvr` | working tree, plugin version 3.4.1 |
| KS app, github.com/jxlarrea/kiosk-satellite | `124f507389db334d85675ab0b7bb3b3de67ddea3` (2026-12-18) |
| KS plugin SDK and template, github.com/jxlarrea/kiosk-satellite-plugins | `c5ea04f18d040be5c0bb6b551bc29265871100ac` |
| Filament, github.com/google/filament | `30c80ec479abd3e693c33a5ea095ccc7b0b44ee4` (`VERSION_NAME=1.82.0`, `android/gradle.properties:2`) |
| Filament AAR `com.google.android.filament:filament-android:1.82.0` | from repo1.maven.org, unpacked and measured locally |
| Flutter, github.com/flutter/flutter | `79cd96f3356523b5a7cd4c967aeed45c402b6803` (two files) |
| Android platform 35 (`platform-35_r01.zip` from dl.google.com) | `android.jar`, `data/api-versions.xml`, `android-stubs-src.jar` |
| Android build-tools 35 (`d8`) | used to dex Filament's `classes.jar` for a size measurement |

Short names used below: **KS:** means jxlarrea/kiosk-satellite@124f507, **SDK:** means
jxlarrea/kiosk-satellite-plugins@c5ea04f, **FIL:** means google/filament@30c80ec, **FLT:** means
flutter/flutter@79cd96f. Paths without a prefix are in this repo.

**Not reached:** I didn't open developer.android.com or google.github.io/filament (the Materials guide). I used the
Android stub sources, `api-versions.xml` and Filament's own repository instead. Maven Central returned HTTP 429 for
`filamat-android` and `filament-android-lite`, so I couldn't measure their size. I didn't download `gltfio-android`
either.

## 1. What KS gives a plugin to draw on

### The drawing surface is a View the plugin builds

- Voice skins and screensavers both get their pixels from an `OverlayFactory` whose `create(Context, KsTheme)` returns
  an `android.view.View` the plugin builds (`sdk/src/me/jxl/kiosk/plugins/OverlayFactory.java:13`). Screensavers
  register one with `publishScreensaverView(key, title, factory)` (`sdk/src/me/jxl/kiosk/plugins/PluginHost.java:101-106`).
  Overlays use `showOverlay(key, spec, factory)` (`PluginHost.java:164-165`).
- Casita does exactly this today. Two plain View subclasses draw in `onDraw(Canvas)` and redraw on every frame through
  `postInvalidateOnAnimation()` (`src/io/github/thomasschulze/casita/android/CasitaSkinView.java:48-53`,
  `.../android/ShowScreensaverView.java:31-38`). They are built in `ShowScreensaverFactory.java:28` and
  `CasitaOverlayLooks.java:45`.
- The host wraps that View in a Flutter platform view. KS documents this as follows: "Hosts plugin overlay views as
  Flutter platform views. Dart shows them as texture-composited AndroidViews … With render.hybrid_plugin_overlays on,
  overlays use hybrid composition instead … Native plugin screensavers show through here too"
  (KS: `app/android/app/src/main/kotlin/me/jxl/kiosk_satellite/plugins/PluginOverlayViews.kt:22-31`). The plugin's
  view is added to an `OverlayFrame` (`PluginOverlayViews.kt:114-116`).
  - Overlays use `AndroidView` by default and switch to `initExpensiveAndroidView` (hybrid composition) only when the
    hidden setting is on (KS: `app/lib/ui/plugin_overlay.dart:122-124, 479-509`).
  - The screensaver always uses `AndroidView` (KS: `app/lib/ui/plugin_screensaver.dart:540`).
  - That hidden setting exists because animated overlays could freeze slow GPUs such as the PowerVR in the Lenovo
    Smart Clock 2 (KS: `CHANGELOG.md:1105`).
- Flutter's `AndroidView` uses texture layer hybrid composition (TLHC), and drops it for any `SurfaceView`.
  `initAndroidView` "attempts to use the TLHC implementation when possible … falls back to using Virtual Display"
  (FLT: `packages/flutter/lib/src/services/platform_views.dart:130-134`). The engine lists
  `VIEW_TYPES_REQUIRE_NON_TLHC = {SurfaceView.class}`, and if the embedded view contains one it falls back to Hybrid
  Composition or Virtual Display
  (FLT: `engine/src/flutter/shell/platform/android/io/flutter/plugin/platform/PlatformViewsController.java:68, 225-241`).
  The same comment notes that other views drawing out of band must call `View#invalidate()` to notify Flutter
  (`PlatformViewsController.java:57-67`).
- KS's own docs state the rule plainly: "The view is drawn into a texture that KS composites with the rest of its
  screen. Regular views, layouts, animations and canvas drawing work. SurfaceView, VideoView and other views that
  render outside the view hierarchy fall back to a slower path and are not supported" (SDK: `docs/overlays.md:90`).

### Can a plugin draw with GL?

- **`GLSurfaceView`: no, not supported.** It is a `SurfaceView` (see above).
- **`TextureView` plus your own EGL: probably yes, but test it.** `TextureView` is not a `SurfaceView`, so Flutter
  keeps TLHC. KS's activity is hardware accelerated (KS: `app/android/app/src/main/AndroidManifest.xml:179`).
  - *Inference:* TLHC draws the platform view through a hardware canvas, so a `TextureView` should composite. Neither
    KS nor Flutter documents it, though, and no upstream example uses GL in an overlay. A grep of SDK: `docs`, `src/`
    and `examples/` finds only the card-texture line below.
  - *Inference:* treat this as the main technical risk and prove it on a device in both composition modes, and in the
    screensaver.
- **KS has one explicitly GL-capable surface, but not for skins or screensavers.** Texture dashboard cards get a
  `CardSurface` whose `surface()` is "The surface itself, for a renderer that draws with OpenGL ES"
  (`sdk/src/me/jxl/kiosk/plugins/CardSurface.java:60-64`; SDK: `docs/dashboard-cards.md:762`). That surface comes from
  a Flutter `SurfaceProducer` on a per-plugin render thread, held to a CPU share
  (KS: `.../plugins/PluginCardTextures.kt:19-27, 86-87`). Casita doesn't use dashboard cards, so this only shows that
  KS treats GL as legitimate plugin territory.

### Dex, native libraries and size limits

- **Code loads through `DexClassLoader`, with a library path.** `DexClassLoader(jar.absolutePath,
  optimized.absolutePath, current.nativeDir.absolutePath, KioskPlugin::class.java.classLoader)`
  (KS: `.../plugins/PluginBridge.kt:1589-1592`). The third argument is `librarySearchPath`, "the list of directories
  containing native libraries" (`android-stubs-src.jar`: `dalvik/system/DexClassLoader.java:53-55`).
- **Native libraries are allowed, with the `native` capability.**
  - Package entries must match `native/(arm64-v8a|armeabi-v7a|x86_64)/lib[a-zA-Z0-9_]+\.so`
    (KS: `.../plugins/PluginPackage.kt:24`). At most 12 such files, and only with `native` (`PluginPackage.kt:126`).
  - KS checks the ELF headers and that each library's machine type matches its ABI folder (`PluginPackage.kt:168-175`),
    and checks digests when the plugin is enabled (`PluginBridge.kt:1569-1572`).
  - At session start KS copies the matching ABI folder into a per-session `nativeDir` (`PluginBridge.kt:133, 281-291`).
  - `host.nativeLibraryPath(name)` returns the path to that copy (`PluginBridge.kt:676-680`;
    `sdk/.../PluginHost.java:180-181`). Docs: SDK: `docs/creating-plugins.md:301-306`.
  - `native` is in the accepted capability list (KS: `.../plugins/PluginManifest.kt:62`).
- **A missing ABI is fatal for the whole plugin.** If no `native/<ABI>` folder matches the device, session creation
  throws "Plugin has no native library for this device ABI" (`PluginBridge.kt:282-284`).
- **Every package has a 4 MB budget.** `MAX_BYTES = 4 * 1024 * 1024` (`PluginPackage.kt:12`):
  - the ZIP is at most 4 MB (`PluginPackage.kt:87`)
  - all expanded entries, native libraries included, are at most 4 MB together (`PluginPackage.kt:105-110`)
  - expanded dex is at most 4 MB (`PluginPackage.kt:198`)
  - `plugin.jar` may hold only `classesN.dex` (`PluginPackage.kt:189`)
- Docs: "The complete ZIP, expanded files and expanded DEX content each have a 4 MB limit"
  (SDK: `docs/creating-plugins.md:80`). "plugin.jar … must not contain … Java class files or native libraries …
  External dependencies need their own build integration and license review" (`creating-plugins.md:78`).
- Casita 3.4.1's released ZIP is 99,958 bytes (from the GitHub release API for thomasschulze/casita-skin, tag
  `v3.4.1`). Its assets are 8 KB (`assets/icon.png`, `assets/skin.webp`).

### What "the upstream SDK template" means

- It is Hello World in jxlarrea/kiosk-satellite-plugins, "the Kiosk Satellite plugin SDK, its documentation and Hello
  World, a working starter template" (SDK: `README.md:9`). "Plugins are Java code that runs inside Kiosk Satellite …
  Start from Hello World" (SDK: `README.md:80`).
- Build: Python plus JDK 17 or newer plus an Android SDK. "Install Python 3, JDK 17 or newer and an Android SDK with a
  platform and build-tools" (SDK: `docs/creating-plugins.md:7`). Release builds pass `--android-platform 35`
  (`creating-plugins.md:15`).
  - `tools/build.py` runs `javac --release 8` against the SDK and `android.jar`, then `d8 --min-api <minAndroidSdk>`
    (SDK: `tools/build.py:49, 55-56`). There is no Gradle, no Kotlin and no AAR handling.
  - The template's `build.py` does not package `native/` at all. A grep for `native` in it finds nothing.
- Casita's `tools/build.py` is that template with small changes. A diff shows only the SDK/JDK lookup moved into
  `tools/android_sdk.py`, and the same `javac --release 8` and `d8` lines are at `tools/build.py:49, 55`.
- Upstream examples draw with `View.onDraw(Canvas)` (SDK: `src/example/hello/OverlayDemo.java:373-384`,
  `VoiceSkinDemo.java:369-380`) or `CardSurface.lockCanvas()` (SDK: `examples/live-cards/.../Particles.java:68-79`).

## 2. The GLES30 path

APIs, all in `android.jar`. Levels are from platform-35 `data/api-versions.xml`:

| Class | Since API | Use |
|---|---|---|
| `android.opengl.GLES30` | 18 (`api-versions.xml:45238`) | VAOs (`glBindVertexArray`), instancing, GLSL ES 3.00 shaders |
| `android.opengl.EGL14` | 17 (`:43648`) | `eglCreateContext`, `eglCreateWindowSurface(…, Object, …)` (accepts a `SurfaceTexture`/`Surface`), `eglSwapBuffers` (checked with `javap`) |
| `android.opengl.EGLExt` | 18 (`:43868`) | `EGL_OPENGL_ES3_BIT_KHR`, presentation time |
| `android.view.TextureView` | 14 (`:68401`) | the View KS hosts; `setSurfaceTextureListener`, `setOpaque(false)` (checked with `javap`) |
| `android.graphics.SurfaceTexture` | 11 (`:20220`) | what the EGL window surface wraps |
| `android.view.Choreographer` | 16 (`:66614`) | vsync-paced frames on the GL thread |
| `android.opengl.Matrix` | 1 (`:46592`) | 4x4 matrices (or a plain-Java version, see section 4) |
| `android.opengl.GLSurfaceView` | 3 (`:46518`) | not usable here (it is a `SurfaceView`) |
| `android.opengl.GLES31` / `GLES32` | 21 / 24 | not needed |

- **Fits the plugin's minimum.** The plugin declares `"minAndroidSdk": 24` (`kiosk-satellite-plugin.json:7`) and KS
  itself has `minSdk = maxOf(24, flutter.minSdkVersion)` (KS: `app/android/app/build.gradle.kts:106`). Every class
  above is older than 24.
  - *Inference:* a device can still lack a GLES 3.0 GPU even though the class exists. Check
    `ActivityManager.getDeviceConfigurationInfo().reqGlEsVersion` at runtime and keep the Canvas renderer as the
    fallback.
- **"Zero extra deps" is confirmed.** A probe class calling `GLES30.glGenVertexArrays` and touching `EGL14` compiled
  with `javac --release 8 -cp android.jar` (javac 21, this session). Nothing goes into the package except Casita's own
  dex.
- **Java 8 constraints:**
  - No text blocks, so GLSL sources are concatenated Java strings.
  - Use the `float[]` and `int[]` overloads of `GLES30` and direct `FloatBuffer`s.
  - Lambdas and `java.util.function` already work with `d8 --min-api 24` (Casita uses `Supplier` in
    `ShowScreensaverFactory.java`).
  - *Inference:* compiling with `--release 8` uses the JDK 8 signatures for `java.nio`, so `buffer.flip()` binds to
    `Buffer.flip()`. That avoids the `NoSuchMethodError` that Java 9+ covariant `ByteBuffer.flip()` causes on older
    Android.
- **Threading:**
  - *Inference:* `GLSurfaceView` won't be there to provide a GL thread, so the renderer must run its own thread: a
    `HandlerThread` with a `Choreographer` and an EGL context, started from `onSurfaceTextureAvailable` and torn down
    in `onSurfaceTextureDestroyed` and `OverlayFactory.onDestroy`.
  - The full-screen skin paints a translucent backdrop (`state.appearance().backdropOpacity()`,
    `CasitaSkinView.java:66`). *Inference:* the EGL config therefore needs alpha, with `setOpaque(false)`.
  - The skin overlay can show over the screensaver (`CasitaOverlayLooks.java:15-16`), so two GL contexts may be live
    at once (*inference*).

## 3. The Filament path

- **The Java API is a JNI front for native code.** Filament's static initialiser calls
  `System.loadLibrary("filament-jni")`
  (FIL: `android/filament-android/src/main/java/com/google/android/filament/Filament.java:20-23`). gltfio loads
  `gltfio-jni` (FIL: `android/gltfio-android/.../gltfio/Gltfio.java:28`) and filament-utils loads `filament-utils-jni`
  (FIL: `android/filament-utils-android/.../utils/Utils.kt:29`). The README says to call `Filament.init()` first
  (FIL: `README.md:256`).
- **It is distributed as AARs.** "Android projects can simply declare Filament libraries as Maven dependencies"
  (FIL: `README.md:25-34`). `filament-android-1.82.0.aar` is 5,256,030 bytes and contains:

  | Entry | Bytes |
  |---|---|
  | `classes.jar` | 334,189 |
  | `jni/arm64-v8a/libfilament-jni.so` | 2,873,160 |
  | `jni/armeabi-v7a/libfilament-jni.so` | 2,196,964 |
  | `jni/x86_64/libfilament-jni.so` | 3,164,920 |
  | `jni/x86/libfilament-jni.so` | 3,333,372 |

  The AAR declares `minSdkVersion 21` and `minCompileSdk=37`. Its classes are Java 21 bytecode (class major version
  65). Its only androidx references are `androidx.annotation.*`, and it has no `kotlin/` references (measured
  locally).
- **Materials have to be compiled ahead of time.** "Materials are created from a binary blob generated by the material
  compiler (matc)" (FIL: `android/filament-android/.../Material.java:40`; `Builder.payload(...)` at `:500`). Release
  archives carry the host tools, and you must "always use tools from the same release as the runtime library. This is
  particularly important for matc" (FIL: `README.md:15-19`).
  - The Android sample loads `materials/baked_color.filamat` from assets
    (FIL: `android/samples/sample-hello-triangle/.../MainActivity.kt:167-168`).
  - Compiling at runtime needs `filamat-android`, which the README calls "large but contains a full shader
    compiler/validator/optimizer" (FIL: `README.md:46`).
- **Backends and surfaces:** "OpenGL ES 3.0+ for Android" and "Vulkan 1.0 for Android" (FIL: `README.md:88-90`).
  Filament renders into a `Surface`, `SurfaceTexture`, `TextureView` or `SurfaceView`, and `UiHelper` manages one
  (FIL: `README.md:258-264`). `UiHelper.attachTo(TextureView)` is at FIL: `.../android/UiHelper.java:570`. So Filament
  could use the same `TextureView` route as GLES30.

### Could it work in a dex-only plugin loaded by KS?

- **Java side: yes.** `d8 --release --min-api 24 --lib android-35/android.jar` dexed `classes.jar` without errors,
  giving a 319,860-byte `classes.dex` (117 KB gzipped). That runs to about three times Casita's whole current ZIP.
- **Native side: only one ABI fits.**
  - *Inference:* `System.loadLibrary` resolves through the calling class's loader (`ClassLoader#findLibrary`, linked
    from `java/lang/System.java:832` in the stubs). KS passes `nativeDir` as the `DexClassLoader`'s library path
    (section 1), so a packaged `native/arm64-v8a/libfilament-jni.so` should load without calling `nativeLibraryPath`.
  - Size (fact plus arithmetic): arm64 plus armeabi-v7a is 5,070,124 bytes expanded, more than the 4,194,304-byte
    limit (`PluginPackage.kt:105-110`). arm64 alone is 2.87 MB, which leaves about 1.0 MB for the dex (Casita plus
    Filament), assets and `.filamat` blobs.
  - Consequence: a single-ABI package fails to start on every other ABI (`PluginBridge.kt:282-284`). That would take
    down the voice skin and the screensaver, not only the 3D part.
  - *Inference:* KS devices include 32-bit ARM hardware such as Echo Shows and older Fire tablets (device guides are
    listed in KS: `README.md:139`, but I didn't verify their ABIs). An arm64-only Casita would very likely lock out
    part of the current user base.
- **Build side:**
  - *Inference:* the build would need to unpack the AAR, put its `classes.jar` on javac's and d8's classpath, copy one
    `.so` into `native/arm64-v8a/`, run `matc` from a matching Filament release in CI, and add `native` to the
    manifest. None of that exists in the template's `build.py` (section 1). It diverges from "staying aligned with the
    upstream SDK template".
  - The Community Plugins listing wants "all of its source code" in the repo (SDK: `README.md:23`), and external
    dependencies need "their own build integration and license review" (`creating-plugins.md:78`). Filament is
    Apache-2.0 (FIL: `LICENSE:1-2`). *Inference:* shipping a prebuilt third-party `.so` is likely to draw extra review
    questions.
- **Size verdict:** Filament adds about 3 MB expanded on device, against today's roughly 0.1 MB. GLES30 adds only
  Casita's own renderer code.

## 4. From the 2D house to a 3D one

### How the 2D model is built today

- **Geometry:**
  - The body is one `Outline`, a rounded pentagon in house widths with its origin at the middle. x runs from -0.5 to
    0.5, and y from the roof tip at -0.4875 to the floor at 0.4875
    (`src/io/github/thomasschulze/casita/render/CasitaGeometry.java:7-8, 32-34`).
  - `Outline` is a list of `moveTo`/`lineTo`/`quadTo` steps replayed into a `PathSink` (`render/Outline.java:28-48`).
  - The eyes, mouth and other features are `Painter` primitives at fixed coordinates in that frame (`FaceRenderer`,
    `CasitaGeometry.java:16-20`).
- **Pose** (animation is the single source of truth): `animation/Pose.java` is an immutable frame. It holds a 2D body
  transform (tilt, offsetX/Y, scaleX/Y), face state (eye openness, look, mouth shape), a dozen `Accent`s (sound waves,
  bubbles, z's, notes, hearts and others), `Skateboard` and `Legs` (`Pose.java:17-44`).
- **3D motions are faked in 2D:**
  - A spin is "full width facing you, its mirror side halfway round, and a sliver … while it is edge-on", that is a
    cos of the angle applied as width (`animation/SpinTurn.java:4-21`).
  - The kickflip's board roll is drawn from the side as a projected turn (`render/SkateboardRenderer.java:26`).
- **Body transform:** `BodyFrame.enter()` translates to the floor's middle, rotates by tilt, scales, and moves back
  (`render/BodyFrame.java:32-37`).
- **Draw order:** board, then legs (behind), then body outline, face and accents (`render/CasitaRenderer.java:23-36`).
  In the screensaver: sky, sun and moon, sky weather, `BEHIND_HOUSE` weather, the house, then `IN_FRONT` weather
  (`render/ShowScene.java:38-50`, `render/Layer.java`).
- **Colors:** body color mixes toward grey with sleepiness (`render/CasitaStyle.java:53`), and `WeatherTint` blends day
  and night colors (`render/WeatherTint.java`).
- **Seam:** `Painter` is a 2D canvas interface with save/restore, translate/rotate/scale and fills/strokes
  (`render/Painter.java:9-25`). It is implemented by `CanvasPainter` (`android/`) and `Java2DPainter`
  (`tools/preview/`).

### Ways to derive 3D while still "drawn entirely in code"

All of the following is *inference* (design proposals), anchored to the code above.

- **Extrude the house outline.** Flatten `CasitaGeometry.HOUSE` by tracing it into a new `PathSink` that subdivides
  each `quadTo`. Fan-triangulate the front and back caps (the rounded pentagon stays convex, so a fan from the
  centroid is enough). Join the two rims with a quad strip whose normals come from the 2D edge normals. Depth is a new
  constant, for example 0.6 house widths. A small bevel can reuse the same corner cuts. This keeps the silhouette
  identical to the 2D house when seen head-on.
- **Box, prism and lathe primitives for the parts.** Legs become capsules or lathed cylinders from `LegsRenderer`'s hip
  and foot points. Shoes become rounded boxes. The skateboard becomes an extruded rounded rectangle, and its `roll()`
  becomes a real rotation about its long axis.
- **The face as a decal layer on the front cap, reusing `FaceRenderer` unchanged.** Write a
  `TessellatingPainter implements Painter` (plain Java) that turns `fillCircle`, `fillOval`, `fillArc`, `strokeArc` and
  `fillRoundRect` into coloured triangles under its current 2D matrix. Lay the result on the front face at
  z = depth/2 + ε. The simpler alternative, drawing the face into a `Bitmap` and uploading it with `GLUtils` every
  frame, costs a texture upload per frame and lives only in `android/`.
- **Accents, sky and weather stay 2D.** Bubbles, z's, notes and the sky read best as flat billboards. In the view that
  KS hosts, stack a `FrameLayout` of three layers:
  - a Canvas View for the sky and `BEHIND_HOUSE` weather
  - a `TextureView` for the 3D house (transparent)
  - a Canvas View for `IN_FRONT` weather and the accents

  These are ordinary views, which KS supports (SDK: `docs/overlays.md:90`). `ShowScene` would need splitting at
  `ShowScene.java:48-50` into "behind" and "front" passes.
- **Animation stays the source of truth.**
  - Map `Pose` to a model matrix exactly as `BodyFrame.enter()` does: translate, rotate about z by tilt at the floor
    middle, scale.
  - For spins, add an explicit yaw to the pose (for example a turn in degrees) that `DanceMove` and `MoonwalkRoute` set
    from `SpinTurn`. The 2D renderer keeps deriving width from it, and the 3D renderer rotates for real. That way the
    3D renderer never has to reverse-engineer yaw from `scaleX`.
  - Light can follow the screensaver's `SunPosition` (a directional light from the sun's elevation). The body color
    still comes from `CasitaStyle.bodyColorAt(sleepiness)`.

### Where the code would go, under the package rules

- **Plain Java, no `android.*`:** mesh building (`HouseMesh`, the extruder, primitives), a small `Mat4` and the
  `TessellatingPainter`, preferably inside `render/`.
  - That keeps it inside what the PostToolUse hook compiles on its own (`.claude/hooks/compile-pure-java.sh`), what
    `tools/render_preview.py` compiles (`tools/render_preview.py:19`), and what `tools/test.py` covers.
  - A new package such as `render3d/` would have to be added to all three by hand (CLAUDE.md, "Rules that are easy to
    miss").
  - Tests stay plain `main` methods with `assert`, for example "the mesh is closed", "normals are unit length", "the
    head-on silhouette matches `HOUSE`", each added to the `tests` list in `tools/test.py`.
- **`android/` only:** the `TextureView` subclass, the EGL and `Choreographer` thread, the GLES30 program, and the
  buffer upload. CLAUDE.md: "Only `android/` imports `android.*`". `CasitaPlugin` stays wiring only.
- **Relation to `Painter`:** a 3D renderer doesn't fit behind `Painter`, which is a 2D immediate-mode canvas API. It
  sits beside it as a second sink for the same `Pose`, while `Painter` keeps drawing the 2D layers and, through
  `TessellatingPainter`, feeds the face decal.

### Effect on the Java2D preview

- `tools/render_preview.py` compiles `animation/`, `render/` and `tools/preview/` with plain javac and renders through
  `Java2DPainter` (`tools/render_preview.py:19-28`; `tools/preview/.../Java2DPainter.java:22-26`). It needs no Android
  SDK and is deterministic (CLAUDE.md, Build and test).
- *Inference:*
  - GLES can't run there. Preview 3D frames would need a small plain-Java rasteriser (z-buffer, flat or Gouraud
    shading) in `tools/preview/` that consumes the same meshes. Such a rasteriser can be deterministic, but it won't
    match a device GPU pixel for pixel.
  - `/preview compare` keeps working unchanged for every 2D picture. `assets/skin.webp` and `assets/icon.png` could
    stay 2D, or come from the rasteriser.

## 5. Recommendation and trade-offs

| | Canvas "software 3D" through `Painter` (option 0) | GLES30 on `TextureView` | Filament on `TextureView` |
|---|---|---|---|
| Extra dependencies | none (fact: `Painter` already exists) | none; all in `android.jar` (fact, section 2) | filament-android AAR plus `libfilament-jni.so` plus `matc` output (fact, section 3) |
| Package size | unchanged | small, own code only (inference) | about 3 MB expanded for one ABI; two ABIs exceed 4 MB (fact plus arithmetic) |
| Device coverage | every device that runs Casita today (inference) | needs a GLES 3.0 GPU, so keep a Canvas fallback (inference) | one ABI only; other ABIs fail to start the plugin at all (fact, `PluginBridge.kt:282-284`) |
| KS hosting risk | none: plain `View.onDraw` (fact, `overlays.md:90`) | `TextureView` in a TLHC platform view is undocumented; must test (inference) | same as GLES30, plus native code in KS's process |
| Template alignment | full | full: Java 8, javac plus d8, no Gradle (fact, SDK: `tools/build.py:49-56`) | breaks it: AAR, native packaging, `matc` in CI (fact plus inference) |
| "Drawn entirely in code" | yes | yes: GLSL strings plus procedural meshes (inference) | partly: binary `.filamat` materials (fact, `Material.java:40`) |
| Visual ceiling | flat-shaded polygons sorted back to front; no real depth buffer (inference) | lit, depth-buffered, smooth shading; cheap at this polygon count (inference) | physically based rendering, shadows, IBL; well beyond what a toy house needs (inference) |
| Preview | works as-is through `Java2DPainter` (inference) | needs a plain-Java rasteriser (inference) | same as GLES30 (inference) |

**Recommendation** (*inference*):

1. Build the mesh layer first, in plain Java in `render/`: the extruded `HOUSE`, the primitives and
   `TessellatingPainter`.
2. Prove the 3D look cheaply with option 0, by projecting the meshes through the existing `Painter` (sort faces back
   to front, flat shading). That gives a deterministic preview and device output with no hosting risk.
3. Move to a GLES30 `TextureView` renderer in `android/` only if option 0 falls short visually, and only after an
   on-device spike shows a `TextureView` composites properly in KS's overlay (both modes) and in the screensaver.
4. Leave Filament out for good. *(Corrected after review; originally "while the 4 MB per-package limit and the fatal
   missing-ABI rule stand". See ADR 0001.)*

## Open questions

These were open when the note was written. ADR 0001 settles the ones it can; the rest stay open until GLES is
reconsidered.

- Does a `TextureView` with its own EGL context update reliably inside KS's TLHC platform view, in the hybrid overlay
  mode, and in the screensaver (which always uses `AndroidView`)? Is alpha compositing over the dashboard correct? A
  device spike is needed, preferably on the slow-GPU device from KS: `CHANGELOG.md:1105`. *(Deferred with GLES.)*
- Which GLES versions and ABIs do KS's actual target devices have (Echo Show, Fire tablets, Lenovo Smart Clock 2)? The
  answer decides whether GLES 3.0 is safe without a fallback, and whether an arm64-only Filament build would matter.
  *(Deferred with GLES; moot for Filament.)*
- Should 3D cover the voice skin (full screen and the 112 dp docked card, `CasitaOverlayLooks.java:19-20`), only the
  screensaver, or be a manifest switch? A switch needs a `*_KEY` constant and a manifest entry (CLAUDE.md, "Manifest
  and code must agree"), README text and a minor version bump. *(Settled: both, behind a setting.)*
- How should the faked motions (`SpinTurn` width, skateboard roll) become real 3D without breaking the 2D renderer and
  its tests? The explicit yaw field proposed in section 4 is one option, not a decision. *(Settled: `Pose.turn`.)*
- Can two GL contexts (skin over screensaver) coexist within KS's frame budget on low-end devices? *(Deferred with
  GLES.)*
- Would the KS maintainer accept a prebuilt third-party `.so` in a Community Plugins submission (SDK: `README.md:23`,
  `creating-plugins.md:78`)? This matters only if Filament comes back into consideration. *(Moot: Filament rejected.)*
