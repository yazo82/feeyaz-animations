# Component Inventory

Status: all entries below compile in `:animations:assembleRelease` and are demonstrated by the
playground app. Every component is a native Compose implementation. Entries marked **Colorion**
are adapted from the Colorion CSS Loader Library or the Colorion CSS Text Effects library,
entries marked **Uiverse** come from Uiverse, and entries marked **ScrollTide** re-implement
components published by ScrollTide; see the licensing notes at the end.

## Buttons

### `SpringPressButton` — `buttons/SpringPressButton.kt`

Gradient action button with press compression and a bouncy release.

| Parameter | Default | Purpose |
| --- | --- | --- |
| `text` | required | Label |
| `onClick` | required | Tap callback |
| `enabled` | `true` | Disables and dims the button |
| `accent`, `accentSecondary` | violet / aqua | Gradient colours |
| `contentColor` | white | Label colour |
| `cornerRadius` | `18.dp` | Capsule radius |
| `elevation` | `10.dp` | Resting elevation |
| `contentPadding` | 28 × 16 dp | Inner padding |
| `leadingContent` | `null` | Optional leading slot |

Uses `collectIsPressedAsState`, `animateFloatAsState`, `animateDpAsState` and `graphicsLayer`.

### `LiquidMetalButton` — `buttons/LiquidMetalButton.kt` **(Wensity UI: Liquid Metal Button)**

Pill or circle button whose rim is a flowing chrome ring. Parameters: `text`, `onClick`, `enabled`,
`size` (`Sm`/`Md`/`Lg` presets for padding, label size, circle diameter and rim), `shape`
(`Pill`/`Circle`), `themeMode` (`Auto`/`Light`/`Dark`), `tint`, `speed` (0–3), `iridescence`
(0–1), `rim`, `contentColor`, `leadingContent`, `contentDescription`.

The ring is the difference of two rounded-rect paths, clipped and filled with a tilted
brushed-chrome gradient plus two travelling layers: white crests from a raised-cosine and a faint
hue-shifted sheen at the same crest positions. Phase advances on the frame clock (`withFrameNanos`)
so `speed`, `LocalAnimationSpeed` and a press surge (2.6×) scale the flow without restarting an
infinite transition; reduced motion freezes it. There is no hover on touch, so a press stands in
for the original's hover speed-up.

### `SakugaImpactButton` — `buttons/SakugaImpactButton.kt` **(Sakuga VFX: Button)**

Anime impact-frame button: squash, one-frame invert, burst, clouds and ドン!. Parameters: `text`,
`onClick`, `enabled`, `done`, `background`, `contentColor`, `borderColor`, `shadowColor`,
`cornerRadius`, `borderWidth`, `contentPadding`, `fxColors`. Press compresses to half height on a
stiff spring; release pops to 1.24 and spawns a 17-spike burst, crystals, four clouds and lettering
on the shared effects canvas, followed by three smoke rings. `done` draws a confirm check.

### `SakugaSecondaryButton` — `buttons/SakugaSecondaryButton.kt` **(Sakuga VFX: Button, secondary variant)**

The restrained variant: a small squash and three wedges at the top-right corner. Parameters match
`SakugaImpactButton` minus `done`, with a 0.72 press depth.

## Cards

### `ExpandableTiltCard` — `cards/ExpandableTiltCard.kt`

Tilts toward the touch point, lifts, and expands a body slot on tap.

Key parameters: `title`, `subtitle`, `accent`, `containerColor`, `cornerRadius`,
`initiallyExpanded`, `onExpandedChange`, `body`. Tilt uses two `Animatable` values and is skipped
when reduced motion is enabled. Expansion uses `AnimatedVisibility`.

### `BentoBoxGrid` — `cards/BentoBoxGrid.kt` **(Wensity UI: Bento Grid Layout)**

Responsive bento grid whose tiles glide into place when one is promoted to the front. Parameters:
`tiles` (`BentoTile`: `id`, `size`, `accent`, `title`, `description`), `expandable`, `gap`
(`14.dp`), `rowHeight` (`96.dp`), `compactBreakpoint` (`520.dp`), `cornerRadius`, `containerColor`,
`titleColor`, `descriptionColor`, `onTileClick`, `tileContent`.

Footprints (`Sm` 1×1, `Md` 2×1, `Wide` 4×1, `Tall` 1×2, `Lg` 2×2) are packed by a first-fit scan
into four columns, or two below the breakpoint where spans are clamped to fit. Promoting a tile
re-packs the grid; every tile animates to its new offset with `animateIntOffsetAsState` while the
promoted one takes a higher `zIndex` and a focused border. Tiles pop in with a 70 ms stagger on
first composition; reduced motion snaps both offset and entrance.

## Text

### `KineticHeadline` — `text/KineticHeadline.kt`

Staggered letter entrance with natural wrapping.

Key parameters: `text`, `playKey`, `style`, `color`, `accent`, `highlightLastWord`,
`staggerMillis`. Implemented with `FlowRow` and one `animateFloatAsState` per letter.

### `ShimmerText` — `text/ShimmerText.kt`

Sweeping highlight band painted through `TextStyle.brush`.

Key parameters: `text`, `style`, `baseColor`, `highlightColor`, `durationMillis`.

### `NeonGlowText` — `text/NeonGlowText.kt` **(Colorion: Neon-Haus)**

Neon tube with a coloured halo and an unstable flicker. Parameters: `text`, `style`, `color`,
`glowColor`, `glowRadius`, `flicker`, `durationMillis`. Four `Shadow` draws reproduce the CSS
`text-shadow` layers; the 3.2s opacity keyframes drive both the layer alpha and the halo strength.

### `WaveText` — `text/WaveText.kt` **(Colorion: Tidal-Type)**

Letters riding a rolling sine wave. Parameters: `text`, `style`, `color`, `amplitude`,
`durationMillis`, `letterDelayMillis`. Every letter samples one cycle with an index-based phase
and moves only in the layer phase.

### `ChromeText` — `text/ChromeText.kt` **(Colorion: Chromia)**

Brushed-metal gradient with a passing sheen. Parameters: `text`, `style`, `baseColor`,
`highlightColor`, `durationMillis`. A 260%-wide gradient band is supplied through `TextStyle.brush`
and travels from 130% to -130% before holding.

### `ScrambleText` — `text/ScrambleText.kt` **(Colorion: Cipher)**

Scrambled glyphs that decode and re-encrypt. Parameters: `text`, `style`, `color`,
`scrambleColor`, `durationMillis`. A 60ms ticker resolves characters left to right, holds, then
re-encrypts; a monospace style keeps the width stable.

### `ExtrudedText` — `text/ExtrudedText.kt` **(Colorion: Deep-Type)**

Six-step extrusion rocking on its axis. Parameters: `text`, `style`, `color`, `depthColor`,
`depth`, `rockDegrees`, `durationMillis`. Six offset glyph copies darken away from the face, with a
blurred ground shadow and a cosine rock of ±3.5°.

### `LongShadowText` — `text/LongShadowText.kt` **(Colorion: Sundial)**

Cast shadow rotating around the letters. Parameters: `text`, `style`, `color`, `shadowColor`,
`step`, `durationMillis`. Three shadow copies at 4dp, 8dp and 12dp follow an angle evaluated in
the draw pass.

### `ReflectionText` — `text/ReflectionText.kt` **(Colorion: Still-Water)**

Floating word with a mirrored, fading reflection. Parameters: `text`, `style`, `color`,
`reflectionAlpha`, `gap`, `floatDistance`, `durationMillis`. The flipped copy is painted with a
vertical gradient brush instead of `-webkit-box-reflect`.

### `TypewriterText` — `text/TypewriterText.kt` **(Colorion: Teletype)**

Character-by-character typing with a blinking caret. Parameters: `text`, `style`, `color`,
`caretColor`, `durationMillis`, `caretBlinkMillis`. The full string is laid out invisibly so the
block never resizes while it types.

### `RainbowText` — `text/RainbowText.kt` **(Colorion: Prisma)**

Per-letter spectrum drift. Parameters: `text`, `style`, `baseHue`, `hueStep`, `saturation`,
`value`, `durationMillis`, `letterDelayMillis`. Hues are computed with `Color.hsv`, so no filter
layer is needed.

## Loaders

### `OrbitDotsLoader` — `loaders/OrbitDotsLoader.kt`

Orbiting dots with trailing alpha and a size pulse. Parameters: `size`, `dotCount`, `color`,
`trailColor`, `durationMillis`, `strokeWidth`. Single Canvas draw pass.

### `WaveBarsLoader` — `loaders/WaveBarsLoader.kt`

Audio-meter bars driven by a shared sine phase. Parameters: `barCount`, `height`, `barWidth`,
`gap`, `color`, `highlightColor`, `playing`, `durationMillis`.

### `EchoPulseLoader` — `loaders/EchoPulseLoader.kt` **(Colorion: Echo-Pulse)**

Rings that expand and fade like sonar echoes. Parameters: `size`, `ringCount`, `color`,
`strokeWidth`, `durationMillis`. One phase drives every ring through an index offset.

### `RadarSweepLoader` — `loaders/RadarSweepLoader.kt` **(Colorion: Radar-X)**

Conic sweep inside a static ring. Parameters: `size`, `color`, `trackColor`, `sweepFraction`,
`strokeWidth`, `showCenterDot`, `durationMillis`. The wedge is a rotated `Brush.sweepGradient`.

### `QuadCoreLoader` — `loaders/QuadCoreLoader.kt` **(Colorion: Quad-Core)**

Outlined square rotating in four eased quarter turns. Parameters: `size`, `color`, `strokeWidth`,
`cornerRadius`, `durationMillis`. Built with a 90-degree `keyframes` rotation and cubic-bezier
segment easing.

### `FerrisDotsLoader` — `loaders/FerrisDotsLoader.kt` **(Colorion: Ferris-4)**

Dots on a turning wheel with a trailing alpha ramp. Parameters: `size`, `dotCount`, `dotSize`,
`color`, `durationMillis`. Generalised from the original four fixed dots to any count.

### `PendulumLoader` — `loaders/PendulumLoader.kt` **(Colorion: Pendula)**

Rod and bob swinging from a fixed pivot. Parameters: `height`, `rodWidth`, `bobRadius`,
`swingDegrees`, `color`, `rodColor`, `durationMillis`. The angle is the cosine of the cycle.

### `TriArcLoader` — `loaders/TriArcLoader.kt` **(Colorion: Tri-Arc)**

Concentric arcs at mixed speeds and directions. Parameters: `size`, `ringCount`, `color`,
`strokeWidth`, `arcDegrees`, `durationMillis`.

### `RainfallLoader` — `loaders/RainfallLoader.kt` **(Colorion: Rainfall)**

Falling streaks in a clipped column. Parameters: `width`, `height`, `dropCount`, `dropWidth`,
`dropLength`, `color`, `durationMillis`.

### `GyroRingsLoader` — `loaders/GyroRingsLoader.kt` **(Colorion: Gyro-Scope)**

Two rings tumbling on perpendicular 3D axes. Parameters: `size`, `color`, `strokeWidth`,
`perspective`, `durationMillis`. Uses `rotationX`/`rotationY` with a tightened `cameraDistance`.

### `PopsicleLoader` — `loaders/PopsicleLoader.kt` **(Uiverse: Lovely Cougar)**

Popsicle bitten away from its top corner, then the bare stick fades and the loop restarts.
Parameters: `width` (`45.dp`, height is twice the width), `creamColor`, `chocolateColor`,
`chocolateEdgeColor`, `stickColor`, `stickOutlineColor`, `durationMillis` (`6000`).

The body is a rounded path filled with a hard-split horizontal gradient. Seven circles — the
original's radial masks — are subtracted with `PathOperation.Difference`, each growing from
nothing to its final radius in its own slice of the cycle, so the bites land one after another. A
single linear clock drives the whole loop. One change from the original: its stick grows to 150x
without clipping and floods the page; here the wipe stays inside the loader and fades out.

### `SakugaProgress` — `loaders/SakugaProgress.kt` **(Sakuga VFX: Progress)**

Loading bar with a storm cloud on its leading edge. Parameters: `progress`, `label`, `autoPlay`,
`showPercent`, `onDone`, `trackColor`, `fillColor`, `borderColor`, `labelColor`, `fxColors`. The
cloud radius grows with the square root of progress while twelve lobes boil and roll on a shared
clock; wisps, speed lines, lifting pebbles, ゴゴゴ, and a completion burst with ドン! and a check
follow the original choreography.

## Transitions

### `FlipRevealCard` — `transitions/FlipRevealCard.kt`

Two-slot card that flips around the Y axis. Parameters: `initiallyFlipped`, `onFlip`,
`cornerRadius`, `flipDurationMillis`, `front`, `back`. The back face is counter-rotated.

## Gestures

### `SwipeSnapCard` — `gestures/SwipeSnapCard.kt`

Horizontal drag with a dismissal threshold and self-reset. Parameters: `onSwiped`,
`thresholdFraction`, `dismissDistanceFraction`, `acceptColor`, `dismissColor`, `surfaceColor`,
`borderColor`, `cornerRadius`, `content`. Reports `SwipeDirection.Left` / `Right`.

### `SakugaSlider` — `gestures/SakugaSlider.kt` **(Sakuga VFX: Slider)**

Range slider with a cloud behind the thumb. Parameters: `value` (0–1), `onValueChange`, `enabled`,
`valueText`, `trackColor`, `fillColor`, `thumbColor`, `borderColor`, `fxColors`. The thumb lags on a
damped spring and teardrops with drag velocity; fast drags emit cumulus, speed lines and chips, and
releasing at speed fires a crescent with シュッ.

### `SakugaRating` — `gestures/SakugaRating.kt` **(Sakuga VFX: Rating)**

Five stars that pop in one after another. Parameters: `value`, `onValueChange`, `enabled`,
`starCount`, `starColor`, `emptyColor`, `borderColor`, `fxColors`. Lit stars are staggered by 60ms;
the last one fans nine wedges, five stars adds a burst, chips and a larger hollow ポン.

## Feedback

### `SuccessCheck` — `feedback/SuccessCheck.kt`

Ring sweep followed by a check drawn with `PathMeasure`. Parameters: `checked`, `onCheckedChange`,
`size`, `accent`, `trackColor`, `durationMillis`, `contentDescription`. Adds checkbox semantics
when interactive.

### `HoldToConfirmButton` — `feedback/HoldToConfirmButton.kt`

Hold-to-fill confirmation with cancellation and haptics. Parameters: `text`, `confirmedText`,
`holdDurationMillis`, `accent`, `containerColor`, `contentColor`, `cornerRadius`, `onConfirmed`.
Exposes a screen-reader tap action.

### `SakugaCheckbox` — `feedback/SakugaCheckbox.kt` **(Sakuga VFX: Checkbox)**

Checkbox ticked with two crescents, chips and dotted ズザッ. Parameters: `checked`,
`onCheckedChange`, `label`, `enabled`, `boxColor`, `tickColor`, `borderColor`, `shadowColor`,
`labelColor`, `fxColors`. The tick is revealed by clipping a stroke path; unchecking emits a puff.

### `SakugaRadioGroup` — `feedback/SakugaRadioGroup.kt` **(Sakuga VFX: Radio)**

Radio dots that spring in with wedges and a hollow ポン. Parameters: `options`, `selectedIndex`,
`onSelect`, `enabled`, `dotFill`, `borderColor`, `labelColor`, `fxColors`. Each option owns its own
spring so the previous dot shrinks back as the new one lands.

### `SakugaToast` — `feedback/SakugaToast.kt` **(Sakuga VFX: Toast)**

Toast that streaks in as a smear and lands in dust. Parameters: `message`, `visible`, `onDismiss`,
`durationMillis`, `containerColor`, `contentColor`, `borderColor`, `iconColor`, `fxColors`. Arrives
with an initial spring velocity, stretches while moving, spawns speed lines, dust, dotted ズザッ and
a wobble, then shrinks before asking to be dismissed.

## Navigation

### `SegmentedTabs` — `navigation/SegmentedTabs.kt`

Segmented selector with a spring-driven pill. Parameters: `items`, `selectedIndex`, `onSelected`,
`accent`, `containerColor`, `contentColor`, `selectedContentColor`, `cornerRadius`, `height`.
Segments expose a `Tab` role.

### `SakugaTabs` — `navigation/SakugaTabs.kt` **(Sakuga VFX: Tabs)**

Raised tab that slides and stretches between labels. Parameters: `tabs`, `selectedIndex`,
`onSelect`, `enabled`, `containerColor`, `contentColor`, `selectedContentColor`, `borderColor`,
`shadowColor`, `fxColors`. Separate springs animate the indicator offset and width; landing spawns
wedges above, a puff behind and speed lines.

### `GlassTabs` — `navigation/GlassTabs.kt` **(ScrollTide: Glass Tabs)**

Pill tab bar whose selection is a thick lens of liquid glass. Parameters: `items`, `selectedIndex`,
`onSelected`, `modifier`, `trackColor`, `lensColor`, `contentColor`, `selectedContentColor`,
`height` (`56.dp`), `cornerRadius` (`100.dp`).

The lens is one Canvas pass behind the labels: stacked soft shadows, a frosted body with a bright
rim and clipped inner shading, and coloured glint streaks that orbit the rim path (strongest while
the lens moves and just after it lands). An under-damped spring moves the lens between tab centres
while its width and height follow the remaining distance, so it squeezes to a rounder shape in
flight and stretches back with a wobble on landing. Dragging the lens scrubs the nearest label and
settles on release. Each label exposes a selectable `Tab` role; reduced motion removes the spring,
the glint orbit and the drag.

### `LiquidGlassTabBar` — `navigation/LiquidGlassTabBar.kt` **(Wensity UI: Liquid Glass Tab Bar)**

Floating bottom tab bar whose selected tab is marked by a sliding glass lens. Parameters: `tabs`
(`LiquidGlassTab`: `value`, `label`, `icon: (@Composable (Color) -> Unit)?`, `enabled`), `value`,
`onValueChange`, `modifier`, `size` (`Sm`/`Md`/`Lg` presets for bar height, icon size and label
size), `tone` (`Dark`/`Light`), `accent`, `showLabels` (`true`), `drag` (`true`), `magnify`
(`0.5f`), `refraction` (`0.7f`), `frost` (`0.2f`), `swell` (`0.5f`), `label` (`"Tabs"`).

A critically damped spring (no overshoot) moves the lens between tab centres and snaps it under
reduced motion. While the lens moves or is held, its width and height grow with `swell` and the
icon beneath it scales with `magnify`. Dragging the lens scrubs the nearest enabled tab and lands
on release; disabled tabs are skipped. The arrow keys, Home and End move the selection when a tab
has focus, and the container exposes its accessible name from `label`. Without `showLabels` the
bar uses a shorter icon-only height and keeps each label as the tab's content description.

The track and lens are painted in one Canvas pass: a translucent tinted body, frost veil, gloss
cap and rim light for the track, and a clear body with side caustics, gloss, bright rim and
hairline for the lens. Compose cannot sample sibling page content, so the original's backdrop
refraction is approximated with these rim gradients, scaled by `refraction`.

## Backgrounds

### `AuroraBackground` — `backgrounds/AuroraBackground.kt`

Procedural drifting light blobs with optional pointer parallax and a content slot. Parameters:
`colors`, `durationMillis`, `parallaxEnabled`, `content`.

## Miscellaneous

### `ShimmerSkeleton` — `misc/ShimmerSkeleton.kt`

Loading placeholder with a draw-phase shimmer. Parameters: `shape`, `baseColor`,
`highlightColor`, `durationMillis`.

### `ConfettiBurst` — `misc/ConfettiBurst.kt`

One-shot particle burst overlay. Parameters: `trigger`, `particleCount`, `colors`,
`durationMillis`, `content`.

### `SakugaToggle` — `misc/SakugaToggle.kt` **(Sakuga VFX: Toggle)**

Switch whose flip is a drawn animation. Parameters: `checked`, `onCheckedChange`, `enabled`,
`trackOn`, `trackOff`, `knobColor`, `borderColor`, `shadowColor`, `fxColors`. The knob smears with a
torn tail, the track floods, and a splash crown, chips and a glint land with the knob.

### `SakugaTextField` — `misc/SakugaTextField.kt` **(Sakuga VFX: Input)**

Text field that kicks up dust as you type. Parameters: `value`, `onValueChange`, `placeholder`,
`enabled`, `singleLine`, `textColor`, `placeholderColor`, `containerColor`, `borderColor`,
`shadowColor`, `cornerRadius`, `borderWidth`, `contentPadding`, `textStyle`, `fxColors`. The caret's
line width places each puff at the insertion point; focus throws three wedges.

### `SakugaTooltip` — `misc/SakugaTooltip.kt` **(Sakuga VFX: Tooltip)**

Help button whose hint springs out as a speech bubble. Parameters: `hint`, `enabled`, `buttonText`,
`containerColor`, `contentColor`, `borderColor`, `shadowColor`, `fxColors`. Opening drifts puffs off
both sides of the bubble, snaps wedges above it, expands a ring off the button and lands hollow カチッ.

## Licensing notes

No Kinetics-derived components are present yet. When adding a converted snippet, append an entry
with its source URL, author, licence and any reproduction limitations.

### Wensity UI (Pro components)

`LiquidMetalButton`, `BentoBoxGrid` and `LiquidGlassTabBar` re-implement the behaviour of three
Wensity UI components:

- Site: <https://ui.wensity.com/components/liquid-metal-button>,
  <https://ui.wensity.com/components/bento-box-grid> and
  <https://ui.wensity.com/components/liquid-glass-tab-bar>
- Licence: Wensity Pro (paid). The source is not published and is not covered by an open licence.

Nothing was copied: the components were written from the public prop tables and behaviour
descriptions, with no access to the original React/Tailwind/WebGL code (`LiquidGlassTabBar` also
uses the public preview still for its look). They are independent
Compose implementations, so the Apache-2.0 licence of this library covers this code only, not
Wensity's designs, names or source. If a Wensity licence is obtained later, compare against their
source before claiming visual parity. Do not replace these files with converted Wensity source
unless the licence held by this project permits redistribution.

### Colorion CSS Loader Library

Eight loaders are adapted from the Colorion CSS Loader Library:

- Site: <https://cssloaders.colorion.co/>
- Source: <https://github.com/ckissi/colorion-css-loaders>
- Licence: MIT (stated by the project and its README)

No CSS is shipped with this library. Each loader was re-authored as a Compose Canvas or
`graphicsLayer` implementation that reproduces the original geometry, timing and easing, and the
class-level KDoc of every port names the loader it came from. MIT permits reuse and modification
provided the copyright and permission notice travel with the work, so keep this attribution block
and the MIT notice with any redistribution of the AAR.

If a future Colorion loader is added, list it here with its original name and keep the source link
in the component's KDoc.

### Colorion CSS Text Effects

Nine text effects are adapted from the Colorion CSS Text Effects library:

- Site: <https://text-effects.colorion.co/>
- Source: <https://github.com/ckissi/colorion-text-effects>
- Licence: MIT (stated by the project, its footer and its README)

No CSS is shipped with this library. Each effect was re-authored with Compose text measurement,
`drawText` shadows, gradient brushes or per-letter layers, and every class KDoc names the original
effect and links its page. Keep this attribution block and the MIT notice with any redistribution
of the AAR.

### Uiverse

`PopsicleLoader` is adapted from the popsicle loader by mihocsaszilard on Uiverse
(<https://uiverse.io/mihocsaszilard/lovely-cougar-22>), which is a variation of om_6153's loader
(<https://uiverse.io/om_6153/sour-pig-20>).

- Licence: MIT (stated on both pages, with a copyright notice for om_6153 and mihocsaszilard)

No CSS is shipped with this library. The loader was re-authored with a Compose Canvas path and a
subtracted bite path, and the KDoc names both originals. Keep this attribution block and the MIT
notice with any redistribution of the AAR.

### ScrollTide (Pro components)

`GlassTabs` re-implements the Glass Tabs component published by ScrollTide:

- Page: <https://www.scrolltide.co/components#c-glass-tabs>
- Licence: ScrollTide Terms (proprietary, paid). A paid plan grants a personal and client-use
  licence, not a redistribution licence.

The component is a paid "Pro" item and its code fields are empty on the public page
(`sourceCodeEnabled: false`), so no code or prompt was copied. The Compose implementation was
written from the public description, stills and preview video. The web original refracts the track
through a real glass lens; here the refraction is approximated with concentric rim gradients, a
clipped frosted body and orbiting glints, without WebGL or backdrop sampling. If you need visual
parity, obtain a ScrollTide licence and compare against the original. The Apache-2.0 licence on
this library covers this Compose code only, not ScrollTide's design or names.

### Sakuga VFX

Twelve control animations are adapted from Sakuga VFX:

- Site: <https://sakuga-vfx.vercel.app/gallery/>
- Source: <https://github.com/finktheartist/sakuga-vfx>
- Licence: MIT (stated by the project and its README)

No JavaScript or CSS is shipped with this library. Each control was re-authored as a native Compose
component, and the spring, burst, puff, crystal, crescent, splash, ring, speed-line and impact
primitives were re-implemented in `sakuga/SakugaFx.kt`. Two assets from the original were **not**
copied: the painted manga lettering (the source ships GPT Image artwork traced to paths) is drawn
here as outlined display type with the same words and placements, and the toggle's 43 painted
frames are replaced by a procedural smear, flood and splash. Keep this attribution block and the
MIT notice with any redistribution of the AAR.
