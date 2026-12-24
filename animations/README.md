# Feeyaz Animations

A reusable Jetpack Compose animation and UI component library. It has no dependency on the
playground application and can be built, tested and published on its own.

```bash
./gradlew :animations:assembleRelease
./gradlew :animations:publishReleasePublicationToLocalRepository
```

The published AAR is written to `animations/build/repo/com/feeyaz/animations/animations/0.2.0/`
and the raw artifact to `animations/build/outputs/aar/animations-release.aar`.

## Installation

The library is published on [JitPack](https://jitpack.io/#yazo82/feeyaz-animations). Add the
repository where your project resolves dependencies (`settings.gradle.kts` for a module-based
setup, or the root `build.gradle.kts` if your build declares repositories there):

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}
```

Then add the dependency:

```kotlin
dependencies {
    implementation("com.github.yazo82:feeyaz-animations:0.2.0")
}
```

JitPack serves the artifact under `com.github.yazo82` with the repository name as the artifact ID,
which is why the coordinate is `com.github.yazo82:feeyaz-animations` rather than the module's own
`com.feeyaz.animations:animations` (that form only applies to the local publication below).

The module is built against Jetpack Compose (UI, Foundation and Animation) and Material 3 is not
required. Consumers must supply a Compose-enabled project with `compileSdk 37` (`minCompileSdk=37`
is recorded in the AAR) and `minSdk 29` or higher.

To consume an unpublished build locally instead, run
`./gradlew :animations:publishReleasePublicationToLocalRepository` and use
`implementation("com.feeyaz.animations:animations:0.2.0")` with the generated
`animations/build/repo` maven repository.

## Global controls

Provide these composition locals to control the whole library:

```kotlin
CompositionLocalProvider(
    LocalAnimationSpeed provides 1f,       // 0.25f – 4f playback multiplier
    LocalReducedMotion provides false,    // true disables decorative and looping motion
) {
    // your app
}
```

`AnimationDefaults` exposes shared durations, spring specs and default colours. Every component
also accepts its own colour, dimension and timing parameters.

## Components

| Category | Component | File |
| --- | --- | --- |
| Buttons | `SpringPressButton` | `buttons/SpringPressButton.kt` |
| Buttons | `LiquidMetalButton` | `buttons/LiquidMetalButton.kt` |
| Buttons | `SakugaImpactButton` | `buttons/SakugaImpactButton.kt` |
| Buttons | `SakugaSecondaryButton` | `buttons/SakugaSecondaryButton.kt` |
| Cards | `ExpandableTiltCard` | `cards/ExpandableTiltCard.kt` |
| Cards | `BentoBoxGrid` | `cards/BentoBoxGrid.kt` |
| Text | `KineticHeadline` | `text/KineticHeadline.kt` |
| Text | `ShimmerText` | `text/ShimmerText.kt` |
| Text | `NeonGlowText` | `text/NeonGlowText.kt` |
| Text | `WaveText` | `text/WaveText.kt` |
| Text | `ChromeText` | `text/ChromeText.kt` |
| Text | `ScrambleText` | `text/ScrambleText.kt` |
| Text | `ExtrudedText` | `text/ExtrudedText.kt` |
| Text | `LongShadowText` | `text/LongShadowText.kt` |
| Text | `ReflectionText` | `text/ReflectionText.kt` |
| Text | `TypewriterText` | `text/TypewriterText.kt` |
| Text | `RainbowText` | `text/RainbowText.kt` |
| Loaders | `OrbitDotsLoader` | `loaders/OrbitDotsLoader.kt` |
| Loaders | `WaveBarsLoader` | `loaders/WaveBarsLoader.kt` |
| Loaders | `EchoPulseLoader` | `loaders/EchoPulseLoader.kt` |
| Loaders | `RadarSweepLoader` | `loaders/RadarSweepLoader.kt` |
| Loaders | `QuadCoreLoader` | `loaders/QuadCoreLoader.kt` |
| Loaders | `FerrisDotsLoader` | `loaders/FerrisDotsLoader.kt` |
| Loaders | `PendulumLoader` | `loaders/PendulumLoader.kt` |
| Loaders | `TriArcLoader` | `loaders/TriArcLoader.kt` |
| Loaders | `RainfallLoader` | `loaders/RainfallLoader.kt` |
| Loaders | `GyroRingsLoader` | `loaders/GyroRingsLoader.kt` |
| Loaders | `PopsicleLoader` | `loaders/PopsicleLoader.kt` |
| Loaders | `SakugaProgress` | `loaders/SakugaProgress.kt` |
| Transitions | `FlipRevealCard` | `transitions/FlipRevealCard.kt` |
| Gestures | `SwipeSnapCard` | `gestures/SwipeSnapCard.kt` |
| Gestures | `SakugaSlider` | `gestures/SakugaSlider.kt` |
| Gestures | `SakugaRating` | `gestures/SakugaRating.kt` |
| Feedback | `SuccessCheck` | `feedback/SuccessCheck.kt` |
| Feedback | `HoldToConfirmButton` | `feedback/HoldToConfirmButton.kt` |
| Feedback | `SakugaCheckbox` | `feedback/SakugaCheckbox.kt` |
| Feedback | `SakugaRadioGroup` | `feedback/SakugaRadioGroup.kt` |
| Feedback | `SakugaToast` | `feedback/SakugaToast.kt` |
| Navigation | `SegmentedTabs` | `navigation/SegmentedTabs.kt` |
| Navigation | `SakugaTabs` | `navigation/SakugaTabs.kt` |
| Navigation | `GlassTabs` | `navigation/GlassTabs.kt` |
| Navigation | `LiquidGlassTabBar` | `navigation/LiquidGlassTabBar.kt` |
| Backgrounds | `AuroraBackground` | `backgrounds/AuroraBackground.kt` |
| Miscellaneous | `ShimmerSkeleton` | `misc/ShimmerSkeleton.kt` |
| Miscellaneous | `ConfettiBurst` | `misc/ConfettiBurst.kt` |
| Miscellaneous | `SakugaToggle` | `misc/SakugaToggle.kt` |
| Miscellaneous | `SakugaTextField` | `misc/SakugaTextField.kt` |
| Miscellaneous | `SakugaTooltip` | `misc/SakugaTooltip.kt` |

See [COMPONENTS.md](COMPONENTS.md) for parameters, usage notes and implementation details.

## Example

```kotlin
SpringPressButton(
    text = "Continue",
    onClick = { /* ... */ },
    accent = Color(0xFF8B7CFF),
    accentSecondary = Color(0xFF46D6C8),
)
```

## Licensing

Components are released under the Apache License 2.0. Components adapted from third-party sources
must record their source and licence in [COMPONENTS.md](COMPONENTS.md) before they are published;
do not add a converted snippet unless its licence permits redistribution.

The eight loader ports (`EchoPulseLoader`, `RadarSweepLoader`, `QuadCoreLoader`,
`FerrisDotsLoader`, `PendulumLoader`, `TriArcLoader`, `RainfallLoader`, `GyroRingsLoader`) are
adapted from the MIT-licensed [Colorion CSS Loader Library](https://cssloaders.colorion.co/).
`PopsicleLoader` is adapted from the MIT-licensed
[lovely-cougar-22 loader](https://uiverse.io/mihocsaszilard/lovely-cougar-22) on Uiverse, a
variation of [om_6153's loader](https://uiverse.io/om_6153/sour-pig-20).

Nine text effects (`NeonGlowText`, `WaveText`, `ChromeText`, `ScrambleText`, `ExtrudedText`,
`LongShadowText`, `ReflectionText`, `TypewriterText`, `RainbowText`) are adapted from the
MIT-licensed [Colorion CSS Text Effects](https://text-effects.colorion.co/) library.

Three components (`LiquidMetalButton`, `BentoBoxGrid`, `LiquidGlassTabBar`) are independent native
re-implementations of components published by [Wensity UI](https://ui.wensity.com/). Those
components are paid "Pro" items on the Wensity site, so their source was never available or copied
here: they were written from the public documentation of their props and behaviour. If you need
visual parity with the original, obtain a Wensity licence and compare against their source; the
Apache-2.0 licence on this library covers the Compose code in this repository, not Wensity's
design or names.

`GlassTabs` is an independent native re-implementation of a component published by
[ScrollTide](https://www.scrolltide.co/components#c-glass-tabs). It is a paid "Pro" item whose
source is not published, so no code was copied: the Compose version was written from the public
description and preview video. See [COMPONENTS.md](COMPONENTS.md) for the licence details.

Twelve control animations (`SakugaImpactButton`, `SakugaSecondaryButton`, `SakugaToggle`,
`SakugaSlider`, `SakugaCheckbox`, `SakugaRadioGroup`, `SakugaTextField`, `SakugaTabs`,
`SakugaProgress`, `SakugaRating`, `SakugaToast`, `SakugaTooltip`) are adapted from the MIT-licensed
[Sakuga VFX](https://sakuga-vfx.vercel.app/gallery/) project. Its painted sound-effect lettering is
redrawn here as outlined display type and its 43-frame toggle sheet is rebuilt procedurally, so no
binary artwork is redistributed. See [COMPONENTS.md](COMPONENTS.md) for details.
