# Feeyaz Animation Playground

A native Android playground and reusable component library for spring-driven Jetpack Compose
motion. The playground is the demonstration app; the library is the product.

## Modules

```
FeeyazAnimationPlayground/
├── app/            Playground application (gallery, search, previews)
├── animations/     Reusable Android library, published as an AAR
└── settings.gradle.kts
```

`app` depends on `animations`. The library never depends on the app and builds independently:

```bash
./gradlew :animations:assembleRelease
./gradlew :animations:publishReleasePublicationToLocalRepository
./gradlew :app:assembleDebug
```

## Use this in your project

The library is published on [JitPack](https://jitpack.io/#yazo82/feeyaz-animations). Add the
repository where your project resolves dependencies — `settings.gradle.kts` in a module-based
setup, or the root `build.gradle.kts` → `allprojects { repositories { ... } }` if your build
still declares them there:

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

Minimal usage — every component is a plain composable:

```kotlin
import com.feeyaz.animations.buttons.SpringPressButton

SpringPressButton(
    text = "Continue",
    onClick = { /* ... */ },
)
```

Colours, sizing and timing are per-component parameters with sensible defaults; see
[`animations/COMPONENTS.md`](animations/COMPONENTS.md) for every component's signature. If you
want app-wide playback control, provide `LocalAnimationSpeed` and `LocalReducedMotion` as shown in
[`animations/README.md`](animations/README.md).

### Requirements

- **`compileSdk 37`** — the AAR records `minCompileSdk=37`, so a consumer on `compileSdk 36` fails
  at build time with an AAR metadata error rather than at runtime.
- `minSdk 29` or higher.
- A Compose-enabled build (Kotlin 2.x with the Compose compiler plugin). Compose UI, Foundation and
  Animation are pulled in transitively; Material 3 is not required.

### Releasing a new version

JitPack builds per git tag, so the tag is the version consumers resolve:

1. Change `version` in the `afterEvaluate` publication block of
   [`animations/build.gradle.kts`](animations/build.gradle.kts) (currently `0.2.0`). Optionally
   match `versionName` in `app/build.gradle.kts`.
2. Commit and push to `main`.
3. Tag the same commit and push the tag — this is what triggers the JitPack build:
   `git tag 0.2.1 && git push origin 0.2.1`.
4. Wait for `https://jitpack.io/#yazo82/feeyaz-animations/0.2.1` to go green, then update the
   dependency line above. Consumers pinned to `0.2.0` keep working.

JitPack publishes the library as `com.github.yazo82:feeyaz-animations:<tag>`: it takes the owner
as group and the repository name as artifact ID, not this module's `com.feeyaz.animations:animations`
group. Keep the dependency line in that form.

Keep the POM `version` and the tag identical; a mismatch does not break resolution (JitPack uses the
tag) but produces misleading metadata in the published POM.

## Stack

- Kotlin 2.2.10, Jetpack Compose (BOM 2026.02.01), Material 3
- AGP 9.5.2, Gradle 9.6, `minSdk 29`, `targetSdk 37`
- No web views, no embedded Kinetics code; every animation is native Compose

## Playground features

- Dark-first design system with tokens in `ui/theme`
- Branded home screen with search, category rail, featured and recently added rails
- Ten browsable categories
- Adaptive component gallery driven entirely by `ComponentRegistry`
- Preview screen with live component, replay, 0.5×–2× playback speed, per-component controls,
  implementation explanation and metadata
- Component-level reduced-motion support, wired to the system animator duration scale

## Adding a component

1. Implement the reusable composable in `animations/src/main/java/com/feeyaz/animations/<category>/`
   with documented parameters and sensible defaults.
2. Add an interactive demo in `app/src/main/java/com/feeyaz/playground/ui/demos/`.
3. Register it once in `app/src/main/java/com/feeyaz/playground/registry/ComponentRegistry.kt`.
4. Update `animations/COMPONENTS.md`.

The home screen, category collections and search update automatically from the registry.

## Licensing

Original implementations in this repository are provided under the Apache License 2.0. Kinetics
snippets remain the property of their authors; verify redistribution rights before converting and
record attribution in `animations/COMPONENTS.md`.

The loader ports in `animations/loaders` are adapted from the MIT-licensed
[Colorion CSS Loader Library](https://cssloaders.colorion.co/), and the text effects in
`animations/text` are adapted from the MIT-licensed
[Colorion CSS Text Effects](https://text-effects.colorion.co/) library. The twelve `Sakuga*`
controls are adapted from the MIT-licensed [Sakuga VFX](https://sakuga-vfx.vercel.app/gallery/)
project. Their sources, licence and the two original assets that were deliberately not copied are
recorded in `animations/COMPONENTS.md`. `PopsicleLoader` is adapted from the MIT-licensed
[lovely-cougar-22 loader](https://uiverse.io/mihocsaszilard/lovely-cougar-22) on Uiverse.

`LiquidMetalButton`, `BentoBoxGrid` and `LiquidGlassTabBar` re-implement the documented behaviour
of three [Wensity UI](https://ui.wensity.com/) components. Those components are paid "Pro" items
whose source is not published, so no code was copied; the Compose implementations are independent
and were written from the public prop and behaviour descriptions. Licensing details are recorded
in `animations/COMPONENTS.md`.

`GlassTabs` re-implements the documented behaviour of the Glass Tabs component from
[ScrollTide](https://www.scrolltide.co/components#c-glass-tabs), another paid item whose source is
not published; no code was copied, and the Compose version was written from the public description
and preview video.
