# ViCal — Lịch Vạn Niên

Native Android Vietnamese Lunar & Solar Calendar app built with **Kotlin**, **Jetpack Compose**, and **Material 3** (Modern Heritage Almanac design).

## Features

- **Vietnamese Lunar Engine (UTC+7)**: Accurate Hồ Ngọc Đức astronomical conversion supporting leap months (*tháng nhuận*), 29/30-day months, Can Chi (year/month/day), 12-star *Hoàng Đạo / Hắc Đạo*, *Giờ Hoàng Đạo*, 24 *Tiết khí*, and Vietnamese holidays (including *Giao thừa*).
- **Month View & Lịch Bloc Day View**: Hairline Heritage calendar grid with *Mùng 1 / Rằm* highlights, auspicious day dots, and a modernized tear-off *Lịch Bloc* Day View.
- **Create Lunar & Solar Events**: Default Lunar event creation sheet with live Solar conversion preview, leap-month options, yearly/monthly lunar recurrence, categories, and short-month (*tháng thiếu*) clamping.
- **Local Persistence (Room) & Reminders**: Stores events locally with `AlarmManager` notifications that automatically reschedule the next recurring lunar occurrence (including after reboot).
- **Lunar ↔ Solar Converter**: Bidirectional date lookup with jump-to-day and quick event creation.
- **Home Screen Widget**: *Lịch Bloc* widget displaying today's Solar date, Lunar date, Can Chi, and status.
- **Bilingual & Theming**: Vietnamese default with instant `VI / EN` toggle; automatic Light & Dark system theme support.

## Tech Stack

- Kotlin `2.0.21`, Jetpack Compose (BOM `2024.10.01`), Material 3
- Room `2.6.1` (KSP), DataStore Preferences `1.1.1`
- `compileSdk 35`, `minSdk 26`, JDK 17 target

## Building

```bash
gradle testDebugUnitTest assembleDebug --no-daemon
```

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.
