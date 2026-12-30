# BaseAndroid

Ứng dụng Android dùng Kotlin, Compose, Material 3 và Koin. Yêu cầu JDK 17 và Android SDK 37.2 (minSdk 26).

```sh
./gradlew :app:assembleDevDebug
./gradlew testDevDebugUnitTest lintDevDebug assembleDevDebug assembleProdRelease
```

Sau splash, ứng dụng mở các tab trong `presentation/main/MainScreen.kt`.
Đăng ký ViewModel tại `core/di/FeatureModules.kt`, thêm route tại `presentation/navigation/AppNavHost.kt`.

[Hướng dẫn phát triển](docs/development.md) · [Quy ước dữ liệu và UI](docs/contracts.md)
