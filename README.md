# Доска объявлений (Android, Java + SQLite)

Индивидуальный проект по разработке мобильного приложения под ОС Android (Блок 2 — Электронная коммерция и Кафе).

## Технологический стек
- **Язык:** Java 11
- **UI:** XML (`ConstraintLayout`, `LinearLayout`, `RelativeLayout`), `RecyclerView`, `BottomNavigationView`, Material Components
- **База данных:** SQLite (`SQLiteOpenHelper`), паттерн `Repository`, фоновые потоки (`ExecutorService`)
- **Хранение сессии и темы:** `SharedPreferences`
- **Минимальная версия Android:** Android 7.0 (API 24)

## Демо-аккаунты
- **Администратор:** `admin` / `admin123`
- **Клиент:** `user` / `user123`

## Запуск проекта
1. Откройте папку `BulletinBoard` в **Android Studio** (Giraffe / Hedgehog / Jellyfish или новее).
2. Дождитесь синхронизации Gradle.
3. Запустите приложение на эмуляторе или физическом устройстве (Android 7.0+).
4. Для сборки APK: **Build → Build Bundle(s) / APK(s) → Build APK(s)** (`app/build/outputs/apk/debug/app-debug.apk`).

## Документация (`doc/`)
- [Анализ предметной области и схема БД](doc/01_analysis.md)
- [Руководство пользователя](doc/02_user_guide.md)
- [Руководство системного администратора](doc/03_admin_guide.md)
- [План тестирования (Тест-кейсы)](doc/04_test_plan.md)
## Скриншоты

![Главный экран](shot_cover_phone.png)
![Карточка товара и панель администратора](shot_dual_phones.png)
![Веб-версия](shot_web_catalog.png)
![Тёмная тема Android](shot_android_dark.png)
