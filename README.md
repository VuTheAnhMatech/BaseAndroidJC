# BaseAndroid

Android counterpart to BaseSwiftUI, kept in a separate repository and aligned through platform-neutral contracts.

## Foundation

- Kotlin and Jetpack Compose
- MVI-style state ownership with `ViewModel` and `StateFlow`
- Domain → UseCase → Repository → Service boundaries
- Network and auth error taxonomy aligned with BaseSwiftUI
- Environment URL validation with credential/query/fragment rejection
- Android resources for localization and Compose semantics for accessibility

## Planned platform mappings

| BaseSwiftUI | BaseAndroid |
| --- | --- |
| SwiftUI | Jetpack Compose |
| Combine / ObservableObject | Coroutines / StateFlow |
| Factory | Hilt or Koin, selected before production wiring |
| Alamofire | OkHttp + Retrofit |
| Keychain | Android Keystore + encrypted DataStore |
| CoreData | Room |

The project now includes the first production-shaped implementations for network transport,
coordinated auth refresh, encrypted token storage, Hilt DI, Room caching and DataStore settings.
Replace the demo endpoint and refresh path before shipping a real product.

## Verification

This environment does not include Android SDK, Gradle or JDK 17, so the project has not
been compiled locally yet. CI runs `./gradlew test` and `./gradlew assembleDebug` on JDK 17. Local compilation still needs Android SDK and JDK 17.
