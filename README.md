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
recorded in `animations/COMPONENTS.md`.
