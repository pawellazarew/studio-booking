# Окно

Нативное демоприложение записи в студию для iOS и Android. Выберите услугу, день и свободное время. Перед подтверждением приложение показывает все параметры. Последняя запись сохраняется на устройстве.

| | Услуги | Дата и время | Подтверждение |
|---|---|---|---|
| iOS | <img src="screenshots/ios-services.jpg" width="220" alt="Услуги на iOS"> | <img src="screenshots/ios-schedule.jpg" width="220" alt="Календарь на iOS"> | <img src="screenshots/ios-confirmation.jpg" width="220" alt="Подтверждение на iOS"> |
| Android | <img src="screenshots/android-services.jpg" width="220" alt="Услуги на Android"> | <img src="screenshots/android-schedule.jpg" width="220" alt="Календарь на Android"> | <img src="screenshots/android-confirmation.jpg" width="220" alt="Подтверждение на Android"> |

## Запуск

**iOS** — Xcode 26 или новее, iOS 26 или новее, XcodeGen.

```sh
cd ios
xcodegen generate
open Okno.xcodeproj
```

Выберите симулятор iPhone и запустите схему Okno.

**Android** — JDK 17, Android SDK 35, Build Tools 35.0.1. Минимальная версия Android — 8.0 (API 26).

```sh
cd android
./gradlew :app:assembleDebug
```

APK появится в `android/app/build/outputs/apk/debug/app-debug.apk`. Чтобы запустить приложение в эмуляторе, откройте папку `android` в Android Studio и выберите модуль `app`.

## Исходники

- `ios/` — SwiftUI и UserDefaults.
- `android/` — Kotlin, Jetpack Compose, Material 3 и SharedPreferences.

Расписание и цены вымышлены. Иконка нарисована для проекта, остальные пиктограммы входят в системные библиотеки. Код доступен по [лицензии MIT](LICENSE).
