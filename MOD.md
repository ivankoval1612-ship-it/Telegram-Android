# Изменения мода (основа: Telegram 13.4.6)

- Настройки → «Настройки мода»: камера в начале записи кружка, переход к настройкам качества, сброс.
- Новые файлы: `org/telegram/mod/`. Правки в оригинале: по одному месту в `InstantCameraView2.java`, два в `SettingsActivity.java`.
- Сборка: `.github/workflows/mod-build.yml`, нужны секреты TG_API_ID и TG_API_HASH.
