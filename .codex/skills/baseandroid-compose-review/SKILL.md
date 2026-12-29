---
name: baseandroid-compose-review
description: Review BaseAndroid Kotlin/Compose source for correctness, state, coroutines, navigation, recomposition, accessibility, localization and API use. Use for quality audits; route dedicated security audits to security-review.
---

# BaseAndroid Review

Review only the requested scope (a diff, file or feature). Report findings
ranked by impact with `file:line`, the failure scenario and a concrete fix.

## Check

- **Coroutines:** `CancellationException` rethrown; no `GlobalScope`; jobs
  cancelled before restart; no blocking calls on the main thread.
- **State:** single source of truth in the ViewModel; one-shot events via
  effects, not state flags; `rememberSaveable` for state that must survive rotation.
- **Compose:** stable list `key`s; no heavy work in composition; lambdas and
  derived values remembered when they cause recomposition.
- **Navigation:** routes are `@Serializable`; arguments read with `toRoute`;
  screens receive lambdas, not `NavController`.
- **Data:** errors mapped to `NetworkError` and localized messages; cache order
  and offline flags per `docs/contracts.md`; Room schema/version consistent.
- **UI quality:** insets handled; strings in every locale; content descriptions
  and 48dp touch targets; no hard-coded colors outside the theme.
- **Release:** new reflection-based libraries have R8 rules; `assembleProdRelease` still builds.

Run lint and the unit tests for touched areas; cite their output.
