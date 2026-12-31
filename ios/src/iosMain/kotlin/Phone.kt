package com.iljamat.workcalendar

import kotlinx.datetime.*
import platform.Foundation.*

internal class Phone(val lookup: StoreLookup) {
    val status = StoreStatus()
    val store = Preferences()
}

internal val appVersion = NSBundle.mainBundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String ?: "1.3.0"
internal fun deviceLanguage() = (NSLocale.preferredLanguages.firstOrNull() as? String)?.take(2)?.lowercase()

internal class Pref<T>(val name: String, val read: (String) -> T?)
internal fun stringPreferencesKey(name: String) = Pref<String>(name) { it }
internal fun booleanPreferencesKey(name: String) = Pref(name) { it.toBooleanStrictOrNull() }
internal fun doublePreferencesKey(name: String) = Pref(name) { it.toDoubleOrNull() }
internal class Preferences {
    private val defaults = NSUserDefaults.standardUserDefaults
    operator fun <T> get(key: Pref<T>) = defaults.stringForKey(key.name)?.let(key.read)
    operator fun <T> set(key: Pref<T>, value: T) = defaults.setObject(value.toString(), forKey = key.name)
    fun contains(key: Pref<*>) = defaults.objectForKey(key.name) != null
    fun remove(key: Pref<*>) = defaults.removeObjectForKey(key.name)
    fun edit(block: (Preferences) -> Unit) = block(this)
}

internal fun rgb(hex: String) = ("ff" + hex.removePrefix("#")).toLong(16).toInt()
internal fun millis() = Clock.System.now().toEpochMilliseconds()
internal fun nowLocal() = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
internal fun today() = nowLocal().date
internal fun timeText() = nowLocal().time.let { timerText(it.hour, it.minute) }
internal fun timerText(vararg parts: Number) = parts.joinToString(":") { it.toString().padStart(2, '0') }
internal fun decimal(digits: Int, value: Number): String {
    val factor = if (digits == 2) 100 else 10
    val scaled = kotlin.math.floor(value.toDouble() * factor + 0.5).toLong()
    return (scaled / factor).toString() + "." + (scaled % factor).toString().padStart(digits, '0')
}

internal fun LocalDate.plusDays(n: Int) = plus(n, DateTimeUnit.DAY)
internal fun LocalDate.minusDays(n: Int) = plusDays(-n)
internal fun LocalDate.plusMonths(n: Int) = plus(n, DateTimeUnit.MONTH)
internal fun LocalDate.minusMonths(n: Int) = plusMonths(-n)
internal fun LocalDate.plusYears(n: Int) = plus(n, DateTimeUnit.YEAR)
internal fun LocalDate.minusYears(n: Int) = plusYears(-n)
internal fun LocalDate.plusWeeks(n: Int) = plusDays(n * 7)
internal fun LocalDate.minusWeeks(n: Int) = plusWeeks(-n)
internal fun LocalDate.monday() = minusDays(dayOfWeek.isoDayNumber - 1)
internal data class YearMonth(private val first: LocalDate) {
    companion object {
        fun from(date: LocalDate) = YearMonth(LocalDate(date.year, date.monthNumber, 1))
        fun now() = from(today())
    }
    fun atDay(day: Int) = first.plusDays(day - 1)
    fun plusMonths(n: Int) = YearMonth(first.plusMonths(n))
    fun minusMonths(n: Int) = plusMonths(-n)
    fun lengthOfMonth() = first.plusMonths(1).minusDays(1).dayOfMonth
}
internal fun LocalDate.label(pattern: String, language: String): String {
    val formatter = NSDateFormatter()
    formatter.locale = NSLocale(localeIdentifier = language)
    formatter.timeZone = NSTimeZone.timeZoneForSecondsFromGMT(0)
    formatter.dateFormat = pattern
    return formatter.stringFromDate(NSDate.dateWithTimeIntervalSince1970(toEpochDays() * 86400.0))
}
