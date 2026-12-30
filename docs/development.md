# Phát triển ứng dụng Android

## Koin

`BaseAndroidApplication` starts `appModule` once. Modules live in `core/di/`:

- `NetworkModule.kt`: session events, authenticated API and separate refresh client.
- `StorageModule.kt`: token storage, language settings, Room and repository bindings.
- `DomainModule.kt`: register use cases with `factoryOf(::MyUseCase)`.
- `FeatureModules.kt`: register screens with `viewModelOf(::MyViewModel)`. Use `koinViewModel()` inside each navigation destination and `by viewModel()` for the activity splash.

Run `AppModuleTest` after changing bindings. Keep screen dependencies in constructors.

## Build variants

| Flavor | Application ID | Backend rules |
| --- | --- | --- |
| `dev` | `….dev` | HTTP allowed (local backends) |
| `staging` | `….staging` | HTTPS only |
| `prod` | base ID | HTTPS only |

Each flavor sets `API_ENVIRONMENT` and `API_BASE_URL` in `app/build.gradle.kts`. Release builds
run R8 with resource shrinking.

## Benchmark và Baseline Profile

Module `:benchmark` dùng bản Dev có đuôi `.dev.perf`, tách dữ liệu khỏi các bản thông thường. CI chỉ build APK kiểm thử. Không cần thiết bị để build hay chạy unit test.

Khi đã chọn máy Android thử nghiệm riêng (nên dùng máy thật API 33+), chạy lần lượt:

```sh
./gradlew :app:generateBaselineProfile
./gradlew :benchmark:connectedBenchmarkReleaseAndroidTest
```

Hai lệnh này cài ứng dụng thử nghiệm. Kiểm tra các tệp profile được tạo trong `app/src/main/generated/baselineProfiles/` trước khi đưa vào Git. Tạo lại sau khi đổi package hoặc luồng khởi động, không tái sử dụng profile của template. So sánh riêng 10 lần khởi động lạnh và 10 lần khởi động ấm với và không có profile trên cùng thiết bị trong `benchmark/build/outputs/`. Mốc `startup_shell` xác nhận giao diện chính đã qua splash, không đợi dữ liệu mạng của màn demo.

## Screen conventions

- Extend `BaseViewModel<State, Effect>`; use `Nothing` as `Effect` when a screen has none.
- Publish durable UI state with `setState { copy(...) }` and read it with `collectAsStateWithLifecycle()`.
- Send transient messages with `sendEffect(...)`. Use a single `CollectEffects(viewModel.effects)` at the screen boundary. Keep dialogs and ongoing work in state.
- Keep navigation in `AppNavHost` and route callbacks. Shared UI belongs in `presentation/common/`; feature-specific content stays with the screen.
- Add a `@Serializable` route to `AppNavHost.kt`. Read route arguments with
  `savedStateHandle.toRoute<Route>()`.
- Add a string key to every `values*/strings.xml`; `LocalizationKeysTest` enforces it.

## Auth conventions

- Annotate Retrofit methods that must not carry a token with `@PublicEndpoint`.
- When the refresh token is rejected, credentials are cleared and `SessionEvents` emits
  `SessionEvent.Expired`. `MainActivity` handles it; route to sign-in there once the product has one.
- The demo refresh path is `POST auth/refresh` in `NetworkApi.kt`. Replace it with the real backend contract.


## Product checklist

1. Set the backend URLs per flavor and replace the refresh endpoint and DTOs.
2. Replace brand colors in `presentation/theme/Theme.kt`, `splash_background` in `res/values/colors.xml`
   and the launcher icon in `res/drawable`.
3. Plant a release `Timber.Tree` that forwards to the product's crash reporter in `BaseAndroidApplication`.
4. Add a signing config for release.
5. Add new locales to `AppLanguage` and a `values-xx/strings.xml`; system settings pick them up.
6. Replace the tab placeholders in `presentation/main/MainScreen.kt` with real features, keeping the same layering.
