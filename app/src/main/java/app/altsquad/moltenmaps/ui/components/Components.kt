package app.altsquad.moltenmaps.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.altsquad.moltenmaps.R
import app.altsquad.moltenmaps.core.model.CoordFormat
import app.altsquad.moltenmaps.core.model.GeoPoint
import app.altsquad.moltenmaps.ui.theme.MoltenRadii
import app.altsquad.moltenmaps.ui.theme.segmentedShape
import app.altsquad.moltenmaps.viewmodel.AppTab
import kotlin.math.abs

/** Official MoltenMaps vector logo tinted with the active Material 3 / Monet color scheme. */
@Composable
fun MoltenLogoPlaceholder(
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_moltenmaps_logo),
            contentDescription = "MoltenMaps",
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(size * 0.78f),
        )
    }
}

sealed interface SettingTrailing {
    data class Toggle(val checked: Boolean, val onChange: (Boolean) -> Unit) : SettingTrailing
    data class Value(val text: String) : SettingTrailing
    data object Chevron : SettingTrailing
    data object None : SettingTrailing
}

data class SettingRowData(
    val title: String,
    val subtitle: String? = null,
    val icon: ImageVector? = null,
    val trailing: SettingTrailing = SettingTrailing.Chevron,
    val onClick: (() -> Unit)? = null,
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MoltenSegmentedSection(
    title: String,
    rows: List<SettingRowData>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(MoltenRadii.SegmentGap),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 16.dp, top = 14.dp, bottom = 6.dp),
        )
        rows.forEachIndexed { index, row ->
            val shape = segmentedShape(index, rows.size)
            val clickHandler = row.onClick ?: when (val t = row.trailing) {
                is SettingTrailing.Toggle -> ({ t.onChange(!t.checked) })
                else -> null
            }
            Surface(
                shape = shape,
                color = MaterialTheme.colorScheme.surfaceContainer,
                contentColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .then(if (clickHandler != null) Modifier.clickable(onClick = clickHandler) else Modifier),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (row.icon != null) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = row.icon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = row.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (!row.subtitle.isNullOrBlank()) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = row.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    when (val t = row.trailing) {
                        is SettingTrailing.Toggle -> Switch(
                            checked = t.checked,
                            onCheckedChange = t.onChange,
                        )
                        is SettingTrailing.Value -> Text(
                            text = t.text,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        SettingTrailing.Chevron -> Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        SettingTrailing.None -> Unit
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MoltenFloatingNavBar(
    activeTab: AppTab,
    onSelect: (AppTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(MoltenRadii.FloatingNavCapsule),
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 0.dp,
        shadowElevation = 8.dp,
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 6.dp, vertical = 6.dp)
                .animateContentSize(MaterialTheme.motionScheme.fastSpatialSpec()),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppTab.entries.forEach { tab ->
                val selected = tab == activeTab
                val bg by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                    label = "navBg",
                )
                val fg by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                    label = "navFg",
                )
                val icon = when (tab) {
                    AppTab.MAP -> Icons.Rounded.Map
                    AppTab.ROUTE -> Icons.Rounded.Route
                    AppTab.FAVORITES -> if (selected) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder
                    AppTab.MAPS -> Icons.Rounded.Download
                    AppTab.SETTINGS -> Icons.Rounded.Settings
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .background(bg)
                        .clickable { onSelect(tab) }
                        .padding(horizontal = if (selected) 14.dp else 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = tab.label,
                        tint = fg,
                        modifier = Modifier.size(22.dp),
                    )
                    if (selected) {
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = fg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

fun formatDistance(meters: Int, metric: Boolean = true): String {
    return if (metric) {
        if (meters < 1000) "$meters м" else "${"%.1f".format(meters / 1000.0)} км"
    } else {
        val feet = meters * 3.28084
        if (feet < 1000) "${feet.toInt()} фт" else "${"%.1f".format(meters / 1609.34)} ми"
    }
}

fun formatDuration(seconds: Int): String {
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
}

fun formatCoordinates(point: GeoPoint, format: CoordFormat): String {
    return when (format) {
        CoordFormat.DD -> "${"%.5f".format(point.lat)}, ${"%.5f".format(point.lon)}"
        CoordFormat.DMS -> "${toDms(point.lat, 'N', 'S')} ${toDms(point.lon, 'E', 'W')}"
        CoordFormat.UTM -> {
            val zone = ((point.lon + 180.0) / 6.0).toInt() + 1
            val easting = ((point.lon - (zone * 6 - 183)) * 68000 + 500000).toInt()
            val northing = (point.lat * 110574).toInt()
            "${zone}U $easting $northing"
        }
    }
}

private fun toDms(value: Double, pos: Char, neg: Char): String {
    val hemi = if (value >= 0) pos else neg
    val absVal = abs(value)
    val deg = absVal.toInt()
    val minFull = (absVal - deg) * 60.0
    val min = minFull.toInt()
    val sec = (minFull - min) * 60.0
    return "$hemi $deg° $min' ${"%.1f".format(sec)}\""
}
