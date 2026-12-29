---
name: baseandroid-compose-ui
description: Build, edit or polish BaseAndroid Jetpack Compose screens, shared components, layouts, tabs, theme, images, fonts and strings, plus their ViewModel wiring. Use figma-ui when an exact Figma node is given.
---

# BaseAndroid Compose UI

## Inspect

- Theme: `<app>/presentation/theme/Theme.kt` (`BaseTheme`).
- Tabs: `<app>/presentation/main/MainScreen.kt` (`MainTab`, `NavigationBar`).
- A full sample screen, when present in the template: `<app>/presentation/home/`.
- Strings: `app/src/main/res/values/strings.xml` and every `values-*/strings.xml`.

## Implement

- Split each screen into a stateful `XScreen(viewModel, callbacks)` that collects
  `uiState` with `collectAsStateWithLifecycle()` and effects with `CollectEffects`,
  and a stateless `XContent(state, callbacks)` with a `@Preview`.
- Navigation is passed in as lambdas; screens never hold a `NavController`.
- Insets: use `Scaffold` padding or `safeDrawingPadding()`; the app is edge-to-edge.
- Colors and type come from `MaterialTheme`; add brand tokens to `Theme.kt`,
  not literals scattered in screens.
- Every user-visible string is a resource present in all locales
  (`LocalizationKeysTest` fails otherwise). Read strings outside composition with
  `LocalResources.current`, not `LocalContext.current.getString`.
- Assets: icons as VectorDrawables in `res/drawable`; bitmaps as WebP in
  `drawable-xxhdpi` (and `-xhdpi`); fonts in `res/font`. File names are
  lowercase letters, digits and `_`.
- Accessibility: icon-only buttons get `contentDescription`; headings use
  `semantics { heading() }`; touch targets stay at least 48dp; selectable rows use `Role`.
- Lists use `LazyColumn`/`LazyRow`/`LazyVerticalGrid` with stable `key`s.

## Verify

Run the quick compile; run lint when strings, resources or Compose APIs changed.
