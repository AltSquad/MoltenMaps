package app.altsquad.moltenmaps.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AltRoute
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Brightness4
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.ScreenLockPortrait
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.Update
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.altsquad.moltenmaps.core.model.MoltenSettingsState
import app.altsquad.moltenmaps.ui.components.MoltenLogoPlaceholder
import app.altsquad.moltenmaps.ui.components.MoltenSegmentedSection
import app.altsquad.moltenmaps.ui.components.SettingRowData
import app.altsquad.moltenmaps.ui.components.SettingTrailing

@Composable
fun SettingsScreen(
    settings: MoltenSettingsState,
    onUpdateSettings: ((MoltenSettingsState) -> MoltenSettingsState) -> Unit,
    onCycleThemeMode: () -> Unit,
    onCycleCoordFormat: () -> Unit,
    onNotify: (String) -> Unit,
) {
    var showServerDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MoltenLogoPlaceholder(size = 40.dp)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Настройки", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
                    Text(
                        "MoltenMaps · v0.1.0",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        item {
            MoltenSegmentedSection(
                title = "Внешний вид",
                rows = listOf(
                    SettingRowData(
                        title = "Тема оформления",
                        subtitle = settings.darkThemeMode.label,
                        icon = Icons.Rounded.Brightness4,
                        trailing = SettingTrailing.Value(settings.darkThemeMode.label),
                        onClick = onCycleThemeMode,
                    ),
                    SettingRowData(
                        title = "Динамические цвета Monet",
                        subtitle = "Подстраивать палитру под обои системы",
                        icon = Icons.Rounded.Palette,
                        trailing = SettingTrailing.Toggle(settings.monetEnabled) { v ->
                            onUpdateSettings { it.copy(monetEnabled = v) }
                        },
                    ),
                    SettingRowData(
                        title = "AMOLED чёрный",
                        subtitle = "Абсолютно чёрный фон в тёмной теме",
                        icon = Icons.Rounded.Contrast,
                        trailing = SettingTrailing.Toggle(settings.amoledMode) { v ->
                            onUpdateSettings { it.copy(amoledMode = v) }
                        },
                    ),
                    SettingRowData(
                        title = "Крупные подписи",
                        subtitle = "Увеличенные шрифты названий улиц и мест",
                        icon = Icons.Rounded.FormatSize,
                        trailing = SettingTrailing.Toggle(settings.largeMapLabels) { v ->
                            onUpdateSettings { it.copy(largeMapLabels = v) }
                        },
                    ),
                    SettingRowData(
                        title = "3D-здания",
                        subtitle = "Показывать контуры и объём застройки",
                        icon = Icons.Rounded.LocationCity,
                        trailing = SettingTrailing.Toggle(settings.show3dBuildings) { v ->
                            onUpdateSettings { it.copy(show3dBuildings = v) }
                        },
                    ),
                ),
            )
        }

        item {
            MoltenSegmentedSection(
                title = "Навигация",
                rows = listOf(
                    SettingRowData(
                        title = "Единицы измерения",
                        subtitle = if (settings.useMetricUnits) "Километры и метры" else "Мили и футы",
                        icon = Icons.Rounded.Straighten,
                        trailing = SettingTrailing.Value(if (settings.useMetricUnits) "КМ" else "МИ"),
                        onClick = { onUpdateSettings { it.copy(useMetricUnits = !it.useMetricUnits) } },
                    ),
                    SettingRowData(
                        title = "Формат координат",
                        subtitle = "Отображается в карточке места",
                        icon = Icons.Rounded.GpsFixed,
                        trailing = SettingTrailing.Value(settings.coordFormat.label),
                        onClick = onCycleCoordFormat,
                    ),
                    SettingRowData(
                        title = "Голосовые подсказки",
                        subtitle = "Озвучивать манёвры (RHVoice / eSpeak)",
                        icon = Icons.Rounded.VolumeUp,
                        trailing = SettingTrailing.Toggle(settings.voiceGuidanceEnabled) { v ->
                            onUpdateSettings { it.copy(voiceGuidanceEnabled = v) }
                        },
                    ),
                    SettingRowData(
                        title = "Называть улицы",
                        subtitle = "Добавлять названия улиц в подсказки",
                        icon = Icons.Rounded.RecordVoiceOver,
                        trailing = SettingTrailing.Toggle(settings.speakStreetNames) { v ->
                            onUpdateSettings { it.copy(speakStreetNames = v) }
                        },
                    ),
                    SettingRowData(
                        title = "Автоперестроение",
                        subtitle = "Пересчитывать маршрут при сходе",
                        icon = Icons.Rounded.AltRoute,
                        trailing = SettingTrailing.Toggle(settings.autoReroute) { v ->
                            onUpdateSettings { it.copy(autoReroute = v) }
                        },
                    ),
                    SettingRowData(
                        title = "Ограничение скорости",
                        subtitle = "Показывать дорожный знак на экране",
                        icon = Icons.Rounded.Speed,
                        trailing = SettingTrailing.Toggle(settings.showSpeedLimit) { v ->
                            onUpdateSettings { it.copy(showSpeedLimit = v) }
                        },
                    ),
                    SettingRowData(
                        title = "Не выключать экран",
                        subtitle = "Во время активного ведения по маршруту",
                        icon = Icons.Rounded.ScreenLockPortrait,
                        trailing = SettingTrailing.Toggle(settings.keepScreenOnNav) { v ->
                            onUpdateSettings { it.copy(keepScreenOnNav = v) }
                        },
                    ),
                ),
            )
        }

        item {
            MoltenSegmentedSection(
                title = "Карты и память",
                rows = listOf(
                    SettingRowData(
                        title = "Обновлять по Wi-Fi",
                        subtitle = "Автоматическая проверка новых версий карт",
                        icon = Icons.Rounded.Update,
                        trailing = SettingTrailing.Toggle(settings.autoUpdateMapsWifi) { v ->
                            onUpdateSettings { it.copy(autoUpdateMapsWifi = v) }
                        },
                    ),
                    SettingRowData(
                        title = "Автобэкап закладок",
                        subtitle = "Локальные резервные копии списков",
                        icon = Icons.Rounded.Backup,
                        trailing = SettingTrailing.Toggle(settings.autoLocalBackups) { v ->
                            onUpdateSettings { it.copy(autoLocalBackups = v) }
                        },
                    ),
                    SettingRowData(
                        title = "Хранилище карт",
                        subtitle = settings.storageLabel,
                        icon = Icons.Rounded.Storage,
                        trailing = SettingTrailing.Chevron,
                        onClick = {
                            onUpdateSettings {
                                val next = if (it.storageLabel == "Внутренняя память") "SD-карта" else "Внутренняя память"
                                it.copy(storageLabel = next)
                            }
                        },
                    ),
                    SettingRowData(
                        title = "Свой сервер карт",
                        subtitle = settings.customMapServer.ifBlank { "По умолчанию" },
                        icon = Icons.Rounded.Dns,
                        trailing = SettingTrailing.Chevron,
                        onClick = { showServerDialog = true },
                    ),
                ),
            )
        }

        item {
            MoltenSegmentedSection(
                title = "О приложении",
                rows = listOf(
                    SettingRowData(
                        title = "Движок",
                        subtitle = "OfflinePreviewEngine (готов к CoMapsSdkEngine)",
                        icon = Icons.Rounded.Code,
                        trailing = SettingTrailing.None,
                        onClick = { onNotify("Интерфейс отделён через MoltenMapsEngine для подключения :sdk") },
                    ),
                    SettingRowData(
                        title = "Версия",
                        subtitle = "0.1.0-preview · Placeholder-логотип",
                        icon = Icons.Rounded.Info,
                        trailing = SettingTrailing.None,
                    ),
                ),
            )
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Text(
                    text = "MoltenMaps создан с нуля на Jetpack Compose и Material 3 Expressive. Функциональная структура ориентирована на офлайн-карты CoMaps без заимствования исходного кода.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(14.dp),
                )
            }
        }
    }

    if (showServerDialog) {
        var server by remember { mutableStateOf(settings.customMapServer) }
        AlertDialog(
            onDismissRequest = { showServerDialog = false },
            title = { Text("Сервер офлайн-карт") },
            text = {
                OutlinedTextField(
                    value = server,
                    onValueChange = { server = it },
                    label = { Text("HTTPS URL") },
                    placeholder = { Text("https://example.org/maps/") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateSettings { it.copy(customMapServer = server.trim()) }
                        showServerDialog = false
                    },
                    shape = CircleShape,
                ) {
                    Text("Сохранить")
                }
            },
            dismissButton = {
                TextButton(onClick = { showServerDialog = false }) {
                    Text("Отмена")
                }
            },
        )
    }
}
