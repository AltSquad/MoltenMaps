# MoltenMaps

Clean-room Android-приложение на **Jetpack Compose + Material 3 Expressive + Monet** с функциональной структурой офлайн-карт по образцу CoMaps, но без копирования исходного кода CoMaps.

## Реализованные экраны и функции

- **Карта (`MapCanvasView` + `MapHudOverlay`)**: интерактивное панорамирование, зум, поворот, долгий тап для выбора произвольной точки, плавающая строка поиска, чипы категорий, слои (`Стандартная`, `Природа`, `Метро`, `Рельеф`), 3D-застройка, масштабная линейка, быстрая запись трека.
- **Карточка места (`PlacePageSheet`)**: сворачиваемая/раскрываемая шторка, маршрут туда/отсюда, добавление остановки, закладки, шаринг, переключение формата координат (`DD` / `DMS` / `UTM`), удобства, часы работы, телефон, сайт, высота.
- **Поиск (`SearchOverlay`)**: живой поиск по названию/адресу/категории/координатам, история запросов, чипы категорий.
- **Маршруты и навигация (`RoutePlanningScreen` + `NavigationOverlay`)**: режимы `Авто` / `Пешком` / `Вело` / `Транспорт`, промежуточные остановки, перестановка точек, избегание платных/грунтовых дорог, лестниц, паромов и магистралей, профиль высот, пошаговое ведение, спидометр и ограничение скорости.
- **Избранное (`FavoritesScreen`)**: папки закладок с цветами, создание/удаление, видимость на карте, запись и сохранение GPS-треков в GPX, точки входа для импорта/экспорта GPX/KML/KMZ.
- **Офлайн-карты (`MapsManagerScreen`)**: вкладки «Загруженные» / «Доступные», поиск, сводка хранилища, бейдж обновления, «Обновить все», индикатор прогресса загрузки, удаление.
- **Редактор OSM (`OsmEditorSheet`)**: локальное редактирование названия, категории, часов, телефона, сайта, Wi-Fi и доступной среды.
- **Настройки (`SettingsScreen`)**: сегментированные секции MD3 Expressive без разделителей, тема (`Система`/`Светлая`/`Тёмная`), Monet, AMOLED-режим, крупные подписи, 3D-здания, единицы измерения, координаты, голос, автоперестроение, лимит скорости, хранение карт, свой сервер, автобэкап.

## Стек

- AGP `8.9.1`, Kotlin `2.2.20`, `compileSdk = 36`, `targetSdk = 35`, `minSdk = 26`, JVM `17`
- `compose-bom:2025.09.00`, `material3:1.5.0-alpha11` (Expressive API), `graphics-shapes:1.0.1`

## Замена временного логотипа

Сейчас используется временный геометрический пин:
- Иконка лаунчера: `app/src/main/res/drawable/ic_launcher_foreground.xml` и `ic_launcher_background.xml`
- Компонент в интерфейсе: `MoltenLogoPlaceholder` в `app/src/main/java/app/altsquad/moltenmaps/ui/components/Components.kt`

После получения финального логотипа достаточно заменить эти два места.

## Подключение реального движка CoMaps (`:sdk`)

Весь UI работает через интерфейс `MoltenMapsEngine` (`core/engine/MoltenMapsEngine.kt`). Сейчас подключена автономная реализация `OfflinePreviewEngine`.

Для подключения нативного ядра CoMaps (`https://github.com/comaps/comaps`, Apache 2.0):
1. Подключить модуль `android/sdk` (`app.organicmaps.sdk.*`) как Gradle submodule (требуются CMake `3.25.3+` и NDK `28.2.13676358`).
2. Реализовать `CoMapsSdkEngine : MoltenMapsEngine` поверх `OrganicMaps`, `Framework`, `MapController`, `SearchEngine`, `RoutingController`, `BookmarkManager`, `TrackRecorder`, `MapManager`, `Editor`, `IsolinesManager`, `SubwayManager`.
3. Заменить `MapCanvasView` на `AndroidView` с `MapView` (`SurfaceView`) и прокидывать высоту нижних шторок + `WindowInsets` в `Framework.nativeSetVisibleRect`.
4. При желании обновиться до `compose-bom:2026.12.00` (стабильный `material3:1.5.0`) потребуется AGP `9.2.0+` и `compileSdk 37`.

Примечание по UI: `SurfaceView` не поддерживает backdrop blur (`Modifier.blur()` / `haze`), поэтому плавающие панели используют полупрозрачные M3 Expressive surface-токены (`surfaceContainerHigh` с `alpha = 0.94–0.96f`).
