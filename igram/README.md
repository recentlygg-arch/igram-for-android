# iGram — Telegram-клиент в стиле iOS для Android 13+

Kotlin + Jetpack Compose + TDLib 1.8.72. minSdk 33.

## Сборка

1. Соберите TDLib (нужны bash, JDK, PHP, perl, gperf, C++-компилятор):
   ```
   cd td-master/example/android
   ./check-environment.sh
   ./fetch-sdk.sh
   ./build-openssl.sh
   ./build-tdlib.sh '' '' '' '' '' 33 'arm64-v8a x86_64'
   ```
   (или `docker build --output tdlib .` в этой же папке)
2. Скопируйте результат в проект:
   ```
   ./setup-tdlib.sh /путь/к/td-master/example/android/tdlib
   ```
   Скрипт положит `Client.java` / `TdApi.java` в `app/src/main/java/org/drinkless/tdlib/` и `.so` в `app/src/main/jniLibs/`.
3. Откройте папку в Android Studio (Koala+ / JDK 17), дождитесь синхронизации Gradle, Run.

`api_id` / `api_hash` лежат в `gradle.properties`.

## Что работает
Вход (телефон → код → 2FA-пароль), список чатов (аватары, закрепы, непрочитанные, mute, поиск),
чат (история, отправка текста, плашки дней, статусы ✓ / ✓✓, чтение), нижний таб-бар, настройки, выход, светлая/тёмная тема.

## Дальше
Контакты, звонки, медиа/стикеры/голосовые, реакции, ответы/пересылка, группы с именами отправителей, уведомления (FCM/foreground-сервис), регистрация нового аккаунта.
