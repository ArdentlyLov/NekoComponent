package com.neko.nekocomponent.screens.userProfile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.os.ConfigurationCompat
import com.neko.nekocomponent.R
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.designsystem.components.NekoCard
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import ui.feice.mochi.basic.MochiSegmentedControl
import ui.feice.mochi.chart.MochiBarChart
import ui.feice.mochi.chart.MochiChartDefaults
import ui.feice.mochi.chart.MochiChartPoint

@Composable
internal fun ListeningCalendarCard(
    summary: ListeningSummary?,
    modifier: Modifier = Modifier,
    today: LocalDate = LocalDate.now(),
) {
    val spacing = NekoDesign.spacing
    val colors = NekoDesign.colors
    val locale = ConfigurationCompat.getLocales(LocalConfiguration.current)[0] ?: Locale.getDefault()
    var periodIndex by rememberSaveable { mutableIntStateOf(ListeningPeriod.WEEK.ordinal) }
    var anchorDay by rememberSaveable { mutableStateOf(today.toEpochDay()) }
    val period = ListeningPeriod.entries[periodIndex]
    val anchor = LocalDate.ofEpochDay(anchorDay)
    val window = remember(period, anchor) { period.window(anchor) }
    val days = summary?.days.orEmpty()
    val buckets = remember(period, anchor, days) { period.buckets(anchor, days) }
    var selectedIndex by remember(period, anchor, days) { mutableStateOf<Int?>(null) }
    val selected = selectedIndex?.let { buckets.getOrNull(it) }
    val total = buckets.sumOf { it.minutes }
    val activeDays = days.filter { it.date in window && it.minutes > 0 }.map { it.date }.distinct().size
    val points = remember(buckets, locale, period) {
        buckets.map { bucket ->
            val label = when {
                bucket.hour != null -> String.format(locale, "%02d", bucket.hour)
                period == ListeningPeriod.WEEK -> bucket.date.dayOfWeek.getDisplayName(TextStyle.SHORT, locale)
                period == ListeningPeriod.MONTH -> bucket.date.dayOfMonth.toString()
                period == ListeningPeriod.YEAR -> bucket.date.month.getDisplayName(TextStyle.SHORT, locale)
                else -> bucket.date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT).withLocale(locale))
            }
            MochiChartPoint(label, bucket.minutes.toFloat())
        }.toImmutableList()
    }
    val minutePattern = stringResource(R.string.profile_listening_minutes)

    NekoCard(modifier = modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.medium)) {
            Text(
                text = stringResource(R.string.profile_calendar_title),
                style = NekoDesign.typography.labelLarge,
                color = colors.onSurfaceVariant,
                modifier = Modifier.semantics { heading() },
            )

            MochiSegmentedControl(
                selectedIndex = periodIndex,
                onSelect = { index ->
                    // Switching granularity returns to the current period.
                    periodIndex = index
                    anchorDay = today.toEpochDay()
                },
                items = persistentListOf(
                    stringResource(R.string.profile_period_day),
                    stringResource(R.string.profile_period_week),
                    stringResource(R.string.profile_period_month),
                    stringResource(R.string.profile_period_year),
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                IconButton(onClick = { anchorDay = period.move(anchor, -1).toEpochDay() }) {
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = stringResource(R.string.profile_period_previous),
                    )
                }
                Text(
                    text = when (period) {
                        ListeningPeriod.DAY -> window.start.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale))
                        ListeningPeriod.WEEK -> "${window.start} — ${window.endExclusive.minusDays(1)}"
                        ListeningPeriod.MONTH -> window.start.format(DateTimeFormatter.ofPattern("yyyy / MM", locale))
                        ListeningPeriod.YEAR -> window.start.year.toString()
                    },
                    style = NekoDesign.typography.bodyMedium,
                    color = colors.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = { anchorDay = period.move(anchor, 1).toEpochDay() },
                    enabled = period.move(anchor, 1) <= today,
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = stringResource(R.string.profile_period_next),
                    )
                }
            }

            Text(
                text = if (summary == null) "—" else stringResource(
                    R.string.profile_listening_minutes,
                    selected?.minutes ?: total,
                ),
                style = NekoDesign.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface,
            )
            Text(
                text = stringResource(R.string.profile_listening_duration),
                style = NekoDesign.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
            Text(
                text = when {
                    summary == null -> stringResource(R.string.profile_statistics_pending)
                    selected != null -> {
                        val date = selected.date.toString()
                        val hour = selected.hour?.let { " ${String.format(locale, "%02d:00", it)}" }.orEmpty()
                        "$date$hour · ${String.format(locale, minutePattern, selected.minutes)}"
                    }
                    else -> stringResource(R.string.profile_calendar_total)
                },
                style = NekoDesign.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )

            Box(Modifier.fillMaxWidth().height(220.dp)) {
                MochiBarChart(
                    points = points,
                    modifier = Modifier.fillMaxSize(),
                    color = colors.primary,
                    cornerRadius = 6.dp,
                    yTickCount = 3,
                    valueFormatter = { String.format(locale, minutePattern, it.toInt()) },
                    axisValueFormatter = { it.toInt().toString() },
                    colors = MochiChartDefaults.colors(
                        grid = colors.outlineVariant.copy(alpha = 0.25f),
                        axisLabel = colors.onSurfaceVariant,
                    ),
                    onSelectionChange = { selectedIndex = it },
                )
                if (total == 0) {
                    Box(Modifier.fillMaxSize().padding(bottom = spacing.large), contentAlignment = Alignment.Center) {
                        Text(
                            text = stringResource(
                                if (summary == null) R.string.profile_statistics_pending_hint
                                else R.string.profile_calendar_empty,
                            ),
                            style = NekoDesign.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(spacing.large),
                        )
                    }
                }
            }

            Text(
                text = if (summary == null) stringResource(R.string.profile_statistics_pending)
                else stringResource(R.string.profile_calendar_active_days, activeDays),
                style = NekoDesign.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }
    }
}
