# SchoolScheduleFresh — сборка APK через GitHub Actions

Это самостоятельный Android-проект. Для сборки APK Android Studio не требуется.

## Как загрузить проект

1. Создайте на GitHub **новый пустой репозиторий** (например, `SchoolScheduleFresh`).
2. Распакуйте ZIP на компьютере.
3. Загрузите в репозиторий **содержимое папки проекта**, а не сам ZIP.
4. Убедитесь, что папка `.github/workflows` тоже загружена. В ней находится `build.yml`.
5. Откройте вкладку **Actions** репозитория.
6. Выберите workflow **Build APK** и нажмите **Run workflow**. При первом push в `main` или `master` сборка также запускается автоматически.
7. Откройте завершившийся запуск, найдите раздел **Artifacts** и скачайте `SchoolScheduleFresh-debug-apk`.
8. Распакуйте скачанный архив — внутри будет `app-debug.apk`.

## Если Actions не запускается

- В репозитории откройте **Settings → Actions → General**.
- Проверьте, что Actions разрешены.
- Убедитесь, что workflow находится по пути `.github/workflows/build.yml`.
- Если основная ветка называется не `main` и не `master`, запустите workflow вручную через **Actions → Build APK → Run workflow**.

## Сборка

Workflow использует Java 17, Gradle 8.9 и задачу `:app:assembleDebug`.
Виджет обновляется при сохранении расписания, периодически и при смене даты/времени.

Получаемый APK — debug-сборка для установки и проверки, не подписанный релизный APK для публикации в Google Play.
