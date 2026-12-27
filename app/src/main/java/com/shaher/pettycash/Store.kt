package com.shaher.pettycash

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONObject
import java.io.File

class AppStore(private val context: Context) {
    private val prefs = context.getSharedPreferences("petty_cash_v2", Context.MODE_PRIVATE)

    var ledger by mutableStateOf(load())
        private set

    var settings by mutableStateOf(loadSettings())
        private set

    var sort by mutableStateOf(SortOrder.fromName(prefs.getString("sort", null)))
        private set

    var chips by mutableStateOf(loadChips())
        private set

    private fun loadChips(): List<String> {
        val raw = prefs.getString("chips", null) ?: return QuickChips.DEFAULTS.map { it.first }
        return raw.split("\u001F").map { it.trim() }.filter { it.isNotEmpty() }
    }

    private fun saveChips() {
        prefs.edit().putString("chips", chips.joinToString("\u001F")).apply()
    }

    fun addChip(label: String) {
        val clean = label.trim().take(20)
        if (clean.isEmpty()) return
        if (chips.any { it.equals(clean, ignoreCase = true) }) return
        chips = chips + clean
        saveChips()
    }

    fun removeChip(label: String) {
        chips = chips.filter { it != label }
        saveChips()
    }

    fun updateSort(value: SortOrder) {
        sort = value
        prefs.edit().putString("sort", value.name).apply()
    }

    private fun load(): Ledger {
        val raw = prefs.getString("ledger", null) ?: return migrateFromV1()
        return runCatching { Ledger.fromJson(JSONObject(raw)) }.getOrElse { Ledger() }
    }

    fun setOpeningBalance(amount: Double) {
        update { it.copy(openingAmount = amount.coerceAtLeast(0.0)) }
    }

    private fun loadSettings(): Settings {
        val raw = prefs.getString("settings", null) ?: return Settings()
        val s = runCatching { Settings.fromJson(JSONObject(raw)) }.getOrElse { Settings() }
        Fmt.applySettings(s)
        return s
    }

    private fun saveSettings(value: Settings) {
        settings = value
        Fmt.applySettings(value)
        prefs.edit().putString("settings", value.toJson().toString()).apply()
    }

    fun setTheme(mode: ThemeMode) = saveSettings(settings.copy(theme = mode))
    fun setDateStyle(style: DateStyle) = saveSettings(settings.copy(dateStyle = style))
    fun setTimeStyle(style: TimeStyle) = saveSettings(settings.copy(timeStyle = style))
    fun setLang(lang: Lang) = saveSettings(settings.copy(lang = lang))
    fun setAccent(accent: Accent) = saveSettings(settings.copy(accent = accent))

    private fun migrateFromV1(): Ledger {
        val v1 = context.getSharedPreferences("petty_cash_v1", Context.MODE_PRIVATE)
        val raw = v1.getString("state", null) ?: return Ledger()
        return runCatching {
            val root = JSONObject(raw)
            val active = root.optJSONObject("active") ?: return Ledger()
            val out = mutableListOf<Entry>()
            val advance = active.optDouble("advance", 0.0)
            val arr = active.optJSONArray("expenses")
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    out.add(
                        Entry(
                            kind = EntryKind.EXPENSE,
                            amount = o.optDouble("amount", 0.0),
                            purpose = o.optString("purpose", ""),
                            timeMillis = o.optLong("time", System.currentTimeMillis()),
                            receiptPath = o.optString("receipt", "").takeIf { it.isNotBlank() }
                        )
                    )
                }
            }
            Ledger(out, openingAmount = advance).also { save(it) }
        }.getOrElse { Ledger() }
    }

    private fun save(value: Ledger) {
        prefs.edit().putString("ledger", value.toJson().toString()).apply()
    }

    private fun update(block: (Ledger) -> Ledger) {
        ledger = block(ledger)
        save(ledger)
    }

    /** The first "استلمت عهدة" on a fresh app is the advance he starts with: it sets the opening
     *  balance instead of adding a log entry. Every later one is a normal addition. */
    fun receiveAdvance(amount: Double, purpose: String = "عهدة") {
        if (ledger.entries.isEmpty() && ledger.openingAmount <= 0.0) {
            setOpeningBalance(amount)
        } else {
            addTopUp(amount, purpose)
        }
    }

    fun addTopUp(amount: Double, purpose: String = "عهدة") {
        update { it.copy(entries = it.entries + Entry(kind = EntryKind.TOPUP, amount = amount, purpose = purpose)) }
    }

    fun addExpense(amount: Double, purpose: String, receiptPath: String?) {
        update {
            it.copy(
                entries = it.entries + Entry(
                    kind = EntryKind.EXPENSE,
                    amount = amount,
                    purpose = purpose.trim(),
                    receiptPath = receiptPath
                )
            )
        }
    }

    fun updateEntry(entry: Entry) {
        update { l -> l.copy(entries = l.entries.map { if (it.id == entry.id) entry else it }) }
    }

    fun deleteEntry(entry: Entry) {
        update { l -> l.copy(entries = l.entries.filterNot { it.id == entry.id }) }
    }

    /** Wipes every entry and the opening balance, plus the saved receipt photos: back to a first-run app. */
    fun resetAll() {
        ledger = Ledger()
        prefs.edit().putString("ledger", Ledger().toJson().toString()).apply()
        runCatching { File(context.filesDir, "receipts").listFiles()?.forEach { it.delete() } }
    }
}
