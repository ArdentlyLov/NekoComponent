package com.neko.nekocomponent.screens.userProfile

import com.neko.nekocomponent.data.model.Song
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

data class ListeningSummary(
    val days: List<ListeningDay> = emptyList(),
    val repeatedSongs: List<ListeningSong> = emptyList(),
    val otherSongs: List<ListeningSong> = emptyList(),
    val artists: List<ListeningArtist> = emptyList(),
)

data class ListeningDay(
    val date: LocalDate,
    val minutes: Int,
    val hourlyMinutes: List<Int> = emptyList(),
) {
    init {
        require(minutes >= 0)
        require(hourlyMinutes.isEmpty() || hourlyMinutes.size == 24)
        require(hourlyMinutes.all { it >= 0 })
        require(hourlyMinutes.isEmpty() || hourlyMinutes.sum() == minutes)
    }
}

data class ListeningSong(val song: Song, val playCount: Int)

data class ListeningArtist(
    val id: String,
    val name: String,
    val songCount: Int,
    val avatarUrl: String = "",
)

internal enum class ListeningPeriod { DAY, WEEK, MONTH, YEAR }

internal data class ListeningWindow(val start: LocalDate, val endExclusive: LocalDate) {
    operator fun contains(date: LocalDate): Boolean = date >= start && date < endExclusive
}

internal data class ListeningBucket(
    val date: LocalDate,
    val minutes: Int,
    val hour: Int? = null,
)

internal fun ListeningPeriod.window(anchor: LocalDate): ListeningWindow {
    val start = when (this) {
        ListeningPeriod.DAY -> anchor
        ListeningPeriod.WEEK -> anchor.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        ListeningPeriod.MONTH -> anchor.withDayOfMonth(1)
        ListeningPeriod.YEAR -> anchor.withDayOfYear(1)
    }
    val end = when (this) {
        ListeningPeriod.DAY -> start.plusDays(1)
        ListeningPeriod.WEEK -> start.plusWeeks(1)
        ListeningPeriod.MONTH -> start.plusMonths(1)
        ListeningPeriod.YEAR -> start.plusYears(1)
    }
    return ListeningWindow(start, end)
}

internal fun ListeningPeriod.move(anchor: LocalDate, amount: Long): LocalDate {
    val start = window(anchor).start
    return when (this) {
        ListeningPeriod.DAY -> start.plusDays(amount)
        ListeningPeriod.WEEK -> start.plusWeeks(amount)
        ListeningPeriod.MONTH -> start.plusMonths(amount)
        ListeningPeriod.YEAR -> start.plusYears(amount)
    }
}

internal fun ListeningPeriod.buckets(
    anchor: LocalDate,
    days: List<ListeningDay>,
): List<ListeningBucket> {
    val window = window(anchor)
    val inRange = days.filter { it.date in window }
    // Show hourly values only if every record has a breakdown. Never invent hourly history.
    if (this == ListeningPeriod.DAY) {
        return if (inRange.isNotEmpty() && inRange.all { it.hourlyMinutes.size == 24 }) {
            (0..23).map { hour ->
                ListeningBucket(window.start, inRange.sumOf { it.hourlyMinutes[hour] }, hour)
            }
        } else {
            listOf(ListeningBucket(window.start, inRange.sumOf { it.minutes }))
        }
    }
    if (this == ListeningPeriod.YEAR) {
        return (0L..11L).map { offset ->
            val month = window.start.plusMonths(offset)
            ListeningBucket(month, inRange.filter {
                it.date.year == month.year && it.date.month == month.month
            }.sumOf { it.minutes })
        }
    }
    val byDate = inRange.groupBy { it.date }
    return generateSequence(window.start) { it.plusDays(1) }
        .takeWhile { it < window.endExclusive }
        .map { ListeningBucket(it, byDate[it].orEmpty().sumOf { day -> day.minutes }) }
        .toList()
}
