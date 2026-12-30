# BaseAndroid

Template Android dùng Kotlin, Compose, Material 3, MVVM và Koin. Có sẵn Retrofit, Moshi, Room và quản lý phiên đăng nhập.

## Tạo dự án

Chạy từ **thư mục mới, trống**. Launcher dùng `main` hoặc commit gần nhất của repo khi truyền `--local <path>`.

```sh
mkdir MyApp && cd MyApp
sh /path/to/BaseAndroid.sh --package com.company.myapp
```

App mới giữ splash, các tab trống và Koin; không kèm màn demo. Script đổi tên package, app và tạo commit đầu tiên.

## Build và kiểm tra

JDK 17 · Android SDK 37.2 · minSdk 26 · `dev` / `staging` / `prod`

```sh
./gradlew :app:assembleDevDebug
./gradlew testDevDebugUnitTest lintDevDebug assembleDevDebug assembleProdRelease
```

[Koin và cách thêm màn hình](docs/development.md) · [Quy ước dữ liệu và UI](docs/contracts.md) · [Quy tắc agent](AGENTS.md)
