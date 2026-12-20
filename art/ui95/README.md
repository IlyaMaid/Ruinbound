# Ruinbound · 9.5 · Интерфейс

Ветка `refactor`. Снимки получены из рендерера игры. На ПК размер окна составляет 640×480, на Samsung SM-S942B — 2340×1080.

| Экран | ПК | Samsung |
| --- | --- | --- |
| Главное меню | [Меню](desktop/main.png) · [Наведение](desktop/hover.png) · [Нажатие](desktop/pressed.png) | [Меню](samsung/main.png) |
| Управление | [ПК](desktop/controls.png) | [Samsung](samsung/controls.png) |
| Об игре | [ПК](desktop/about.png) | [Samsung](samsung/about.png) |
| Игровой HUD | [Начало](desktop/game.png) · [Длинные названия](desktop/weapons.png) | [Начало](samsung/game.png) · [Два касания](samsung/two-pointers.png) · [Лук](samsung/bow.png) |
| Взаимодействие | [Сундук](desktop/chest.png) · [Обмен](desktop/swap.png) | [Сундук](samsung/chest.png) · [Обмен](samsung/swap.png) · [Ворота](samsung/gate.png) |
| Босс | [Голем](desktop/voxel-golem.png) · [Гигант](desktop/voxel-giant.png) · [Маг](desktop/voxel-crown.png) | [Маг](samsung/boss.png) |
| Пауза | [ПК](desktop/pause.png) | [Samsung](samsung/pause.png) |
| Смерть героя | [Падение](desktop/fall.png) | [Падение](samsung/fall.png) |
| Поражение | [ПК](desktop/defeat.png) | [Samsung](samsung/defeat.png) |
| Победа | [ПК](desktop/victory.png) | [Samsung](samsung/victory.png) |

![Главное меню](desktop/main.png)

![Сенсорное управление](samsung/two-pointers.png)

## Оформление

- `AssetLoader` хранит один экземпляр `InterfaceArt` для меню и игры. В нём собраны рамки NinePatch, цветовая палитра, пиктограммы, текст, здоровье и шкала босса. Для подписи задана максимальная ширина. Длинные названия уменьшаются до неё.
- `MenuRenderer` отрисовывает фон, логотип, выделение и нажатие. `MenuInput` сообщает о нажатой кнопке. Увеличение и смещение рамки при выборе затрагивают только изображение. `MainMenuScreen`, `ControlsScreen` и `AboutScreen` используют общий стиль.
- `HudRenderer` размещает здоровье, слоты и номер комнаты на ПК. `TouchHudRenderer` использует боковые поля игрового экрана на Android. В `TouchLayout` добавлены координаты границ поля и нижнего безопасного отступа. Расчёты областей касаний сохранены.
- `GameScreen`, `GameRenderer` и `TouchControls` подключают отрисовку панелей. Во время анимации смерти кнопки закрыты для ввода. `RoomRenderer` выводит подсказки у предметов с тёмной подложкой. `WeaponRenderer` больше не загружает отдельные старые иконки для слотов. Старые ресурсы сохранены.
- Новый растровый шрифт с кириллицей подключён через `HudFont`. Для трёх текстур из `assets/ui95` используется Nearest. Фон 1860×846, атлас 384×178 и шрифт 128×128 вместе занимают около 6,33 МиБ в пересчёте на RGBA8888 без mip-уровней. Это расчёт объёма пикселей, расход памяти процесса отдельно не измерялся.

## Проверка Samsung

Тестовая версия установлена отдельно с идентификатором `com.aniki.ruinbound.ui95check`. Сценарий `UiDeviceCheck` передавал Android MotionEvent в SurfaceView игры, проверял состояние на потоке рендеринга и снимал игровую поверхность через PixelCopy. Для сундука, гибели героя и финального боя сценарий подготавливал состояние игровой сессии.

При плотности 3,0 Android сообщил отступ слева 111 пикселей, остальные отступы нулевые. Проверены границы сенсорных элементов и читаемость по снимкам. Диаметр джойстика 321 пиксель, кнопки атаки 263 пикселя. Слоты занимают по 158×123, кнопка действия 272×114, пауза 135×108 пикселей. Проверены движение при удержании атаки, выбор лука, пауза и продолжение, перезапуск, открытие сундука, обмен, ворота, падение героя, повтор и возврат в меню. Удобство управления пальцами вручную не оценивалось.

После сохранения кадров оба временных пакета удалены. Установленная ранее игра `com.aniki.ruinbound` осталась на устройстве.

## Результаты проверок

| Проверка | Результат |
| --- | --- |
| JUnit | 153 из 153, ошибок и пропусков нет |
| CampaignCheck | Пройдены все 12 комнат |
| TouchCheck | Пройдены проверки ввода и изменения размера экрана |
| ScreenCheck | Пройдены проверки навигации, подсказок, смены слота, падения и экранов результата |
| VoxelTextureCheck в составе ScreenCheck | В 12 комнатах сохраняются три общие текстуры интерфейса с одним владельцем, без повторной загрузки и с Nearest для обоих фильтров |
| JaCoCo для core | 842 из 2217 строк (38,0 %), 633 из 1430 ветвей (44,3 %). В отчёт входят только JUnit-тесты |
| Сборки | JAR для ПК, Android Debug и Android Release собраны. Release без подписи |
| Упаковка | SHA-256 всех пяти ресурсов интерфейса совпадает с исходниками в каждом из трёх артефактов |
| Samsung | Пройден сценарий на отдельной отладочной сборке. Сохранены 14 кадров с телефона и 16 с ПК |

При сборке JDK 21 предупреждает об устаревших параметрах компиляции Java 8. Уровень совместимости проекта сохранён.

## Воспроизведение

Из корня проекта с JDK 21 можно пересобрать шрифт и атлас. Генератор использует пиктограммы Voxel Dungeon Pack 1.2, существующие изображения из `art/legacy/ui` и портрет Ember Warden из листа покоя. Панорама `terrace.png` создана для меню отдельно и уже включена в проект. Для обычной сборки генераторы не нужны.

```powershell
java art/ui95/BuildFont.java
java art/ui95/BuildUi.java ../../voxel-dungeon-pack-full-1.2
.\gradlew.bat test :core:campaignCheck :core:touchCheck :core:jacocoTestReport :lwjgl3:jar :lwjgl3:screenCheck :android:assembleDebug :android:assembleRelease
```

Сценарий для отдельной установки на Android 7+ собирается следующей командой.

```powershell
.\gradlew.bat -I art/ui95/device.init.gradle :android:assembleDebug :android:assembleDebugAndroidTest
```

Оба тестовых APK находятся в `android/build/ui95-device/outputs/apk`. После их установки на тестовое устройство сценарий запускается командой `adb shell am instrument -w com.aniki.ruinbound.ui95check.test/com.aniki.ruinbound.UiDeviceCheck`. Кадры сохраняются в `Android/data/com.aniki.ruinbound.ui95check/files/screens`.
