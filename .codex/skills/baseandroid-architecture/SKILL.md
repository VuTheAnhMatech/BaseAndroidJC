---
name: baseandroid-architecture
description: Build or refactor BaseAndroid non-view architecture - ViewModels, state/effects, routes, Koin modules, repositories, use cases, network, auth and Room - and end-to-end data flows without Figma. Use figma-ui for Figma-led work and compose-ui for views.
---

# BaseAndroid Architecture

Flow: `Screen → ViewModel → UseCase → Repository → Api/Dao`. Read
`docs/contracts.md` before changing network, auth or cache behavior.

## Inspect

- Screen state/effects: `<app>/presentation/common/BaseViewModel.kt`, `CollectEffects.kt`.
- Routes: `<app>/presentation/navigation/AppNavHost.kt` (`@Serializable` routes).
- DI: `<app>/core/di/` (`AppModule`, `NetworkModule`, `StorageModule`, `DomainModule`, `FeatureModules`).
- Network/auth: `<app>/core/network/` (`ApiEnvironment`, `AuthInterceptor`,
  `AuthRefreshCoordinator`, `NetworkError`, `SessionEvents`, `@PublicEndpoint`).
- Data: `<app>/data/{remote,local,repository}`; domain: `<app>/domain/{model,repository,usecase}`.
- Startup: `<app>/presentation/splash/SplashViewModel.kt`.

Read only the contracts and the nearest feature you are changing.

## Implement

- ViewModels extend `BaseViewModel<State, Effect>` (`Nothing` when no effects),
  use constructor injection and `viewModelOf` in `FeatureModules.kt`, mutate with `setState`, emit one-shot
  events with `sendEffect`. Rethrow `CancellationException`; map failures with
  `toMessageRes()`; never put raw exception text in state.
- Use cases are plain classes registered with `factoryOf` in `DomainModule.kt`; repositories are
  interfaces in `domain/repository`, implemented in `data/repository`, bound in a module.
- New Retrofit methods: Moshi DTOs with `@JsonClass(generateAdapter = true)`;
  mark unauthenticated calls `@PublicEndpoint`.
- Room: change entities → bump `BaseDatabase.version`, keep schema export, and
  write a migration when the table holds user data (cache tables may stay destructive).
- New screen route: add a `@Serializable` route and read arguments with
  `savedStateHandle.toRoute<Route>()`.
- Long or startup-critical work belongs in `SplashViewModel` only when the app
  cannot render without it; keep it short.
- Keep changes scoped; do not add libraries or modules without asking.

## Verify

Unit-test logic in network, auth, cache or domain with plain JUnit fakes, then
run the full check from AGENTS.md.
