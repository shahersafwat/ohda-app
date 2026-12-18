package com.shaher.pettycash

import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.Locale
import java.util.UUID

enum class EntryKind { TOPUP, EXPENSE }

enum class Status { SAFE, WARN, DANGER, EMPTY }

data class Entry(
    val id: String = UUID.randomUUID().toString(),
    val kind: EntryKind,
    val amount: Double = 0.0,
    val purpose: String = "",
    val timeMillis: Long = System.currentTimeMillis(),
    val receiptPath: String? = null,
    val opening: Boolean = false
) {
    val hasReceipt: Boolean get() = !receiptPath.isNullOrBlank()
    val title: String get() = if (kind == EntryKind.TOPUP) purpose.ifBlank { "عهدة" } else purpose.ifBlank { "مصروف" }

    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("kind", kind.name)
        put("amount", amount)
        put("purpose", purpose)
        put("time", timeMillis)
        put("receipt", receiptPath ?: JSONObject.NULL)
        put("opening", opening)
    }

    companion object {
        fun fromJson(o: JSONObject): Entry = Entry(
            id = o.optString("id", UUID.randomUUID().toString()),
            kind = if (o.optString("kind") == "TOPUP") EntryKind.TOPUP else EntryKind.EXPENSE,
            amount = o.optDouble("amount", 0.0),
            purpose = o.optString("purpose", ""),
            timeMillis = o.optLong("time", System.currentTimeMillis()),
            receiptPath = o.optString("receipt", "").takeIf { it.isNotBlank() },
            opening = o.optBoolean("opening", false)
        )
    }
}

data class Ledger(val entries: List<Entry> = emptyList(), val openingAmount: Double = 0.0) {
    val totalIn: Double get() = entries.filter { it.kind == EntryKind.TOPUP }.sumOf { it.amount }
    val totalOut: Double get() = entries.filter { it.kind == EntryKind.EXPENSE }.sumOf { it.amount }
    /** Opening balance plus everything received afterwards. */
    val advance: Double get() = openingAmount + totalIn
    val remaining: Double get() = advance - totalOut
    val spentRatio: Float get() = if (advance <= 0.0) 0f else (totalOut / advance).toFloat().coerceIn(0f, 1f)
    val spentPercent: Int get() = (spentRatio * 100f).toInt()
    val remainingPercent: Int
        get() = if (advance <= 0.0) 0 else ((remaining / advance) * 100).toInt().coerceIn(-999, 100)
    val status: Status
        get() = when {
            advance <= 0.0 -> Status.EMPTY
            remainingPercent >= 50 -> Status.SAFE
            remainingPercent >= 20 -> Status.WARN
            else -> Status.DANGER
        }
    val sorted: List<Entry> get() = entries.sortedByDescending { it.timeMillis }

    fun toJson(): JSONObject = JSONObject().apply {
        val arr = JSONArray()
        entries.forEach { arr.put(it.toJson()) }
        put("entries", arr)
        put("opening", openingAmount)
    }

    companion object {
        fun fromJson(o: JSONObject): Ledger {
            val arr = o.optJSONArray("entries") ?: return Ledger()
            val list = (0 until arr.length()).mapNotNull { i -> arr.optJSONObject(i)?.let { Entry.fromJson(it) } }
            if (o.has("opening")) return Ledger(list, o.optDouble("opening", 0.0))
            // Older builds stored the opening balance as a flagged ledger entry:
            // move it into the card and drop it from the list.
            val legacy = list.firstOrNull { it.opening }
            return Ledger(list.filter { !it.opening }, legacy?.amount ?: 0.0)
        }
    }
}

enum class ThemeMode(val label: String) {
    SYSTEM("افتراضي النظام"),
    LIGHT("فاتح"),
    DARK("داكن");

    fun next(): ThemeMode = when (this) {
        SYSTEM -> LIGHT
        LIGHT -> DARK
        DARK -> SYSTEM
    }

    companion object {
        fun fromName(n: String?): ThemeMode = entries.firstOrNull { it.name == n } ?: SYSTEM
    }
}

enum class DateStyle(val sample: String) {
    DMY("18/12/2026"),
    ISO("2026-12-18");

    fun next(): DateStyle = if (this == DMY) ISO else DMY

    companion object {
        fun fromName(n: String?): DateStyle = entries.firstOrNull { it.name == n } ?: DMY
    }
}

enum class TimeStyle(val label: String) {
    H12("12 ساعة"),
    H24("24 ساعة");

    fun next(): TimeStyle = if (this == H12) H24 else H12

    companion object {
        fun fromName(n: String?): TimeStyle = entries.firstOrNull { it.name == n } ?: H12
    }
}

enum class SortOrder(val label: String) {
    NEWEST("الأحدث أولاً"),
    OLDEST("الأقدم أولاً"),
    HIGHEST("الأعلى مبلغاً");

    companion object {
        fun fromName(n: String?): SortOrder = entries.firstOrNull { it.name == n } ?: NEWEST
    }
}

object QuickChips {
    val DEFAULTS = listOf(
        "تذاكر" to "Tickets",
        "صيدلية" to "Pharmacy",
        "صيانة" to "Maintenance",
        "أخرى" to "Other"
    )

    fun label(stored: String, lang: Lang): String {
        val pair = DEFAULTS.firstOrNull { it.first == stored } ?: return stored
        return if (lang == Lang.EN) pair.second else pair.first
    }
}

enum class Lang(val native: String) {
    AR("العربية"),
    EN("English");

    fun next(): Lang = if (this == AR) EN else AR

    companion object {
        fun fromName(n: String?): Lang = entries.firstOrNull { it.name == n } ?: AR
    }
}

enum class Accent {
    GOLD, GREEN, BLUE, PURPLE, TEAL;

    fun label(lang: Lang): String = when (this) {
        GOLD -> if (lang == Lang.EN) "Gold" else "ذهبي"
        GREEN -> if (lang == Lang.EN) "Green" else "أخضر"
        BLUE -> if (lang == Lang.EN) "Blue" else "أزرق"
        PURPLE -> if (lang == Lang.EN) "Purple" else "بنفسجي"
        TEAL -> if (lang == Lang.EN) "Teal" else "سماوي"
    }

    companion object {
        fun fromName(n: String?): Accent = entries.firstOrNull { it.name == n } ?: GOLD
    }
}

/** Current language for non-composable code (formatting, PDF). */
object Loc {
    var lang: Lang = Lang.AR

    fun pick(ar: String, en: String): String = if (lang == Lang.EN) en else ar
}

data class Settings(
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val dateStyle: DateStyle = DateStyle.DMY,
    val timeStyle: TimeStyle = TimeStyle.H12,
    val lang: Lang = Lang.AR,
    val accent: Accent = Accent.GOLD
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("theme", theme.name)
        put("date", dateStyle.name)
        put("time", timeStyle.name)
        put("lang", lang.name)
        put("accent", accent.name)
    }

    companion object {
        fun fromJson(o: JSONObject): Settings = Settings(
            theme = ThemeMode.fromName(o.optString("theme")),
            dateStyle = DateStyle.fromName(o.optString("date")),
            timeStyle = TimeStyle.fromName(o.optString("time")),
            lang = Lang.fromName(o.optString("lang")),
            accent = Accent.fromName(o.optString("accent"))
        )
    }
}

object Fmt {
    private val MONTHS = arrayOf(
        "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
        "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
    )

    var dateStyle: DateStyle = DateStyle.DMY
    var timeStyle: TimeStyle = TimeStyle.H12

    fun applySettings(s: Settings) {
        dateStyle = s.dateStyle
        timeStyle = s.timeStyle
        Loc.lang = s.lang
    }

    fun money(v: Double): String = String.format(Locale.US, "%,.2f", v)
    fun plain(v: Double): String = String.format(Locale.US, "%.2f", v)

    fun clock(millis: Long): String {
        val c = Calendar.getInstance().apply { timeInMillis = millis }
        val h24 = c.get(Calendar.HOUR_OF_DAY)
        val mm = String.format(Locale.US, "%02d", c.get(Calendar.MINUTE))
        return if (timeStyle == TimeStyle.H24) {
            String.format(Locale.US, "%02d", h24) + ":" + mm
        } else {
            val h12 = if (h24 % 12 == 0) 12 else h24 % 12
            h12.toString() + ":" + mm + (if (h24 < 12) Loc.pick(" ص", " AM") else Loc.pick(" م", " PM"))
        }
    }

    fun date(millis: Long): String {
        val c = Calendar.getInstance().apply { timeInMillis = millis }
        val d = String.format(Locale.US, "%02d", c.get(Calendar.DAY_OF_MONTH))
        val m = String.format(Locale.US, "%02d", c.get(Calendar.MONTH) + 1)
        val y = c.get(Calendar.YEAR).toString()
        return if (dateStyle == DateStyle.ISO) "$y-$m-$d" else "$d/$m/$y"
    }

    fun dayShort(millis: Long): String {
        val c = Calendar.getInstance().apply { timeInMillis = millis }
        return c.get(Calendar.DAY_OF_MONTH).toString() + " " + MONTHS[c.get(Calendar.MONTH)]
    }

    fun rowTime(millis: Long): String = date(millis) + " · " + clock(millis)
}
