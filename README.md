# BaseAndroid

Android counterpart to BaseSwiftUI, kept in a separate repository and aligned through
platform-neutral contracts (`docs/contracts.md`).

## Foundation

- Kotlin, Jetpack Compose and Material 3 (`BaseTheme` with placeholder brand colors, dark mode)
- `ViewModel` + `StateFlow` screen state with explicit loading, content, empty, error and offline states
- Domain → UseCase → Repository → Service boundaries, wired with Hilt
- OkHttp + Retrofit + Moshi (KSP codegen) with coordinated token refresh
- Tokens encrypted with an Android Keystore AES-GCM key
- Room cache that keeps server order and reports when data is served offline
- DataStore settings, Timber logging, en/vi resources

| BaseSwiftUI | BaseAndroid |
| --- | --- |
| SwiftUI | Jetpack Compose |
| Combine / ObservableObject | Coroutines / StateFlow |
| Factory | Hilt |
| Alamofire | OkHttp + Retrofit |
| Keychain | Android Keystore |
| CoreData | Room |

## Toolchain

AGP 9.5, Gradle 9.9, Kotlin 2.4, JDK 17. `compileSdk` 37.2 (required by current AndroidX),
`targetSdk` 36 (Google Play requirement since August 2026), `minSdk` 26.

## Build variants

| Flavor | Application ID | Backend rules |
| --- | --- | --- |
| `dev` | `….dev` | HTTP allowed (local backends) |
| `staging` | `….staging` | HTTPS only |
| `prod` | base ID | HTTPS only |

Each flavor sets `API_ENVIRONMENT` and `API_BASE_URL` in `app/build.gradle.kts`. Release builds
run R8 with resource shrinking.

## Auth conventions

- Annotate Retrofit methods that must not carry a token with `@PublicEndpoint`.
- When the refresh token is rejected, credentials are cleared and `SessionEvents` emits
  `SessionEvent.Expired`. `MainActivity` handles it; route to sign-in there once the product has one.
- The demo refresh path is `POST auth/refresh` in `NetworkApi.kt`. Replace it with the real backend contract.

## Starting a new product from this base

1. Rename the package `com.vutheanh.baseandroid` and update `namespace` and `applicationId`.
2. Set the backend URLs per flavor and replace the refresh endpoint and DTOs.
3. Replace brand colors in `presentation/theme/Theme.kt` and the launcher icon in `res/drawable`.
4. Plant a release `Timber.Tree` that forwards to the product's crash reporter in `BaseAndroidApplication`.
5. Add a signing config for release.
6. Replace the sample Home feature with real features, keeping the same layering.

## Verification

```sh
./gradlew testDevDebugUnitTest lintDevDebug assembleDevDebug assembleProdRelease
```

CI runs the same command. Tests are deliberately lean: offline contract tests for URL validation,
refresh coordination, cache fallback, duplicate filtering and localization keys. Keep them green
before changing the network, auth or cache layers.
