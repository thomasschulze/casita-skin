# ADR 0001: A solid (3D) look, drawn through Painter

- Status: accepted, 2026-12-18. Steps 1 to 3 done; the manual device run before tagging 3.5.0 is open.
- Evidence: [0001-solid-look-research.md](0001-solid-look-research.md), the research note that compares GLES30,
  Filament and a software projection through `Painter`, with sources.

## Context

Casita is a flat house drawn in code through the `Painter` interface, on an Android `Canvas` on the kiosk and with
Java2D for the deterministic preview. The question was whether it can become 3D, built from the existing 2D model,
with the Java stack row "same GLES30 and Filament Java APIs, zero extra deps with GLES, staying aligned with the
upstream SDK template".

What the research found (details and sources in the note):

- KS hosts a plugin's skin and screensaver views as Flutter platform views composited from a texture. `SurfaceView`,
  and so `GLSurfaceView`, is not supported. A `TextureView` with its own EGL context probably works, but nothing
  documents it and it needs a device test.
- Filament's Java API is a JNI front for `libfilament-jni.so` (2.2 to 3.2 MB per ABI) against a 4 MB package limit.
  A plugin with the `native` capability fails to start on any ABI it does not carry, voice skin included. Filament
  also needs `matc`-compiled binary materials and an AAR build step the template's `build.py` lacks. Filament and
  `android.opengl.GLES30` are different APIs; the stack row's "same Java APIs" is wrong.
- GLES30, EGL14 and `TextureView` ship in `android.jar` below the plugin's `minAndroidSdk` 24: no dependencies.

What the code review during the decision added:

- `Painter` fills each shape with one colour (its only gradient is `fillVerticalGradient`) and has no polygon fill;
  `Outline` can only be made by `roundedPolygon`.
- The flat house shows its face on both sides: a negative `scaleX` in a spin mirrors the whole drawing, face included.
- In the moonwalk spin the body turns 360 degrees (`SpinTurn.widthAt`) while the shoes turn 180 (`SpinTurn.pointingAt`),
  so the house walks off the other way (`MoonwalkRoute.Spin`).
- The somersault (`FlipAct`) already turns about the screen axis through `tilt`; only the spin, the moonwalk and dance
  turns and the kickflip's board roll fake a rotation.
- Accents are drawn inside the house's `BodyFrame`, after the outline and the face.

## Decision

### Goal and scope

- Casita gets a **solid look that shows depth at rest**, not only real rotation during turns.
- It covers the **voice skin** (full screen and the 112 dp docked card) **and the screensaver**.
- It is a **setting**: boolean key `solid`, title "3D look", default off. The flat renderer stays for good; the default
  may change in a later release once Solid has proven itself. (The name avoids the existing `Look` enum in
  `CasitaOverlayLooks`.)

### Rendering path

- **Filament is rejected for good**, not only while the 4 MB limit stands: any `native` library makes a missing ABI
  fatal for the whole plugin, it breaks the template build, and `.filamat` blobs are not "drawn in code".
- **Option 0: project the 3D house through the existing `Painter`.** Device and preview run the same code, so the
  deterministic Java2D preview and `/preview compare` cover every Solid frame pixel for pixel. This is a hard rule.
- **GLES30 on a `TextureView` is deferred.** Reopen it only if option 0 is judged visually insufficient, and only
  after an on-device spike shows a `TextureView` with its own EGL context composites correctly in KS's texture
  platform view, in the hybrid overlay mode and in the screensaver. No GL code goes into `android/` before that.

### Look

- **Low-poly, flat-shaded on purpose.** One colour per facet; the rounded corners show as a few facets. A test caps the
  whole figure, house, board, legs and shoes, at 150 filled polygons per frame (`POLYGON_CAP`, the house's silhouette
  included); the acts today reach at most 40.
- **One fixed key light aimed straight at the resting front wall**, in the skin and the screensaver alike, so the
  front shows the picked colour exactly and every side facet seen at rest gets the ambient shade. A facet's colour is
  `CasitaStyle.bodyColorAt(sleepiness)` shaded by `ambient + diffuse * max(0, n·l)` with ambient 0.6 and diffuse 0.4;
  darker facets mix toward a deeper shade of the body colour, not black. Both numbers are constants pinned by a test.
  No outline strokes between facets. The board, the shoes and the legs are lit by the same light in their own colours.
- **Orthographic camera**, turned about 20 degrees (yaw) and looking about 10 degrees from above (pitch) at rest, both
  constants. The resting yaw is fixed whichever way the house walks; `Pose.turn` adds to it.
- **The face** is drawn by the unchanged `FaceRenderer` through an affine map onto the front wall (under orthographic
  projection a plane maps affinely, which `Painter`'s rotate, scale, rotate can express). The tear goes with it.
- **The back wall is plain** body colour, shaded like any other facet. Halfway through a spin the face is gone.
- **Depth is 0.5 house widths.** The Solid figure is scaled so its resting silhouette fits the existing
  `FIGURE_WIDTH` × `FIGURE_HEIGHT` box: `FigureFit`, `PanelClearance`, the docked card and the screensaver layout stay
  as they are.
- **3D parts:** the body (extruded `HOUSE`), the shoes (a black upper on a slightly larger grey sole, each an
  extruded side view) and the skateboard (a flat middle and two kicked tails, `DECK_WIDTH` wide, on two trucks with
  eight-sided wheels; `roll()` is a real roll about its long axis and its tilt a tip about the deck's middle). The legs
  are stroked from the mesh's hip, carried with the house as it turns, leans, squashes and stretches, to the shoe's
  ankle, the knee bending as in the flat look; round, they need no mesh. The shoes point the way `Legs` says,
  independent of the body's turn, and tip onto their toes about the toe's tip, so the moonwalk keeps working
  unchanged. Where things stand sideways stays the flat look's: the house's and the board's offsets are laid on in 2D,
  and each foot stands as far from the house as the animation planted it, seen through the camera, so a foot under
  its flat hip stands under its mesh hip. The board is drawn as large on the page as the flat board, so the house
  still lands on its deck and its wheels on the floor; it does not lean with the house.
  `Pose.flatWidth()` is the flat look only; Solid rotates by `Pose.turn()` and stretches by `scaleX()`.
- **Flat parts:** every accent, the sky and the weather. Accents keep their places under the house's 2D lean, squash
  and offset but not its yaw or pitch; sound waves and sweat stay at ±`HALF_WIDTH`. Revisit those anchors only if the
  preview shows them clearly off the silhouette.

### Code

- **`Pose.turn`** (degrees about the upright axis) is set by the spin, dance and moonwalk turns. The flat renderer
  reads `Pose.flatWidth()` (its `scaleX` narrowed by the turn); the solid renderer rotates by `turn` and stretches
  by `scaleX`.
- **`Painter.fillPolygon(float[] xy, int pointCount, int argb)`**, implemented in `CanvasPainter` (one reused `Path`)
  and `Java2DPainter`. The solid parts reuse their own arrays and placements and allocate nothing per frame; a frame
  allocates only the one small `BodyFrame` the flat look allocates too, and the face and the accents, drawn as in the
  flat look, allocate what they allocate there.
- **Everything plain-Java goes in `render/`**, package-private where possible, nothing made public only for 3D, in
  small classes named for what they are (`Mesh`, `Extrusion`, `PartPlacement`, `OrthoCamera`, `ProjectedMesh`,
  `FacetShade`, `WallMap`, `SolidPart`, `SeenPart`, `DepthOrder`, `SolidBoard`, `SolidShoe`, `SolidLegs`, `BentLeg`,
  `SolidCasitaRenderer`). `PartPlacement` sets each part down in the figure's frame (the house's resting floor's
  middle at the origin): `at + turn(tip(roll(scale(point - pivot))))`. No new package, so the PostToolUse hook, `render_preview.py` and `test.py` need
  no new paths.
- **A `FigureRenderer` interface** with the existing `draw(Painter, Pose, CasitaStyle, centerX, centerY, houseWidth)`,
  implemented by `CasitaRenderer` and `SolidCasitaRenderer`. `ShowScene.draw` takes one with each frame, as it takes
  the style, so one scene serves both looks. In `android/`, `HouseFigure` (one per view, like `HouseStyle`) holds one
  renderer of each kind and picks one from `SkinSettings.isSolid()` every frame, so the setting applies at once.
  Render code never reads settings.
- **Hidden surfaces:** every part is convex, so the facets turned away are culled per part. The parts are drawn in
  fixed groups, back to front as they stand: board, legs, shoes, house, the face on the front wall, accents; within a
  group far to near by the depth of their middles. The wheels and trucks hang on the deck's bottom side, so they go
  before the deck while its grip tape shows and after it while its bottom shows. No global per-facet sort.
- **Tests** (plain `main` with `assert`, added to `tools/test.py`): every mesh is closed; normals point outward and
  have unit length; at turn 0, yaw 0 and pitch 0 the silhouette equals `HOUSE`; the polygon count stays under the cap in every frame of every act;
  the shading constants are pinned.

### Delivery

1. `Pose.turn` refactor, proven pixel-identical with `/preview compare`. No version bump. *(Done. Accepted
   exception: float rounding in the new order of operations changes 1 to 5 pixels by one colour level in 21 of 2136
   preview frames, all during the moonwalk spins; every sheet and checked-in image is byte-identical.
   `SpinTurn.widthAt`, cited above, became `SpinTurn.degreesAt` for the angle and `FlatTurn.width` for the flat
   look's narrowing; `Pose.flatWidth()` is the body's width in the flat drawing, and `SpinTurn.faded` fades a spin
   toward the nearest front.)*
2. `fillPolygon`, the mesh layer, the solid renderer and new preview sheets (skin full screen, docked card, every act
   in the screensaver), not yet wired to a setting. *(Done in two parts: 2a the solid house, 2b its board, legs and
   shoes. The flat look stays pixel-identical.)*
3. The `solid` setting with its `SOLID_KEY` constant, the wiring, README and manifest texts, and a `docs-sync-reviewer`
   pass: release **3.5.0**. `assets/skin.webp` and `assets/icon.png` stay flat; the README gets one Solid GIF.
   *(Done. The GIF, `docs/solid.gif`, shows the kickflip by day.)*

Before tagging 3.5.0, Solid runs once by hand on a real KS device: a few minutes of screensaver plus a voice
interaction.

## Consequences

- Zero new dependencies and no package growth beyond Casita's own dex; the build stays the template's `javac
  --release 8` plus `d8`.
- Every device that runs Casita today can run Solid; there is no GPU requirement and no KS hosting risk.
- The visual ceiling is flat-shaded low-poly: no smooth shading, no depth buffer, no shadows. That is the accepted
  style, not a stopgap.
- Two renderers live side by side for good, behind `FigureRenderer`; changes to the figure must be made in both.
- The house no longer shows its face from behind in Solid; flat keeps its mirror side.
- Canvas cost on slow GPUs is bounded only by the polygon cap, the allocation-free renderer and the default-off setting,
  plus the one manual device run before release.
