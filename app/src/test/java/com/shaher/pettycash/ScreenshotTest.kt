package com.shaher.pettycash

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.core.app.ApplicationProvider
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w384dp-h832dp-xxhdpi")
class ScreenshotTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private fun store(mode: ThemeMode): AppStore {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        val s = AppStore(ctx)
        s.setOpeningBalance(10000.0)
        s.addTopUp(2000.0, "عهدة إضافية")
        s.addExpense(320.0, "بنزين السيارة", null)
        s.addExpense(650.0, "غداء عمل - وفد العميل", null)
        s.addExpense(180.0, "أدوات مكتبية وطباعة فواتير", null)
        s.addExpense(90.0, "تاكسي (توصيل عينات)", null)
        s.setTheme(mode)
        return s
    }

    private fun shoot(name: String) {
        // A focused text field keeps a blinking cursor animating forever, so the top-up tests pause
        // the clock; waiting for idle against a paused clock would spin until Espresso times out.
        if (rule.mainClock.autoAdvance) rule.waitForIdle()
        capture(name)
    }

    private fun capture(name: String) {
        val base = rule.activity.window.decorView
        val w = if (base.width > 0) base.width else 1080
        val h = if (base.height > 0) base.height else 2340
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        base.draw(canvas)
        org.robolectric.shadows.ShadowDialog.getLatestDialog()?.window?.decorView?.let { it.draw(canvas) }
        val outDir = File(System.getenv("SHOT_DIR") ?: "/downloads")
        outDir.mkdirs()
        File(outDir, "shot_$name.png").outputStream().use { out ->
            bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
    }

    private fun content(store: AppStore) {
        rule.setContent {
            val mode = store.settings.theme
            val dark = mode == ThemeMode.DARK
            val lang = store.settings.lang
            val dir = if (lang == Lang.EN) LayoutDirection.Ltr else LayoutDirection.Rtl
            CompositionLocalProvider(
                LocalLayoutDirection provides dir,
                LocalLang provides lang
            ) {
                PettyCashTheme(dark = dark, accent = store.settings.accent) { AppRoot(store) }
            }
        }
    }

    @Test
    fun mainDark() {
        val s = store(ThemeMode.DARK)
        content(s)
        rule.mainClock.advanceTimeBy(700)
        shoot("v4_main_ar_dark")
    }

    @Test
    fun settingsDark() {
        val s = store(ThemeMode.DARK)
        content(s)
        rule.mainClock.advanceTimeBy(400)
        rule.onNodeWithContentDescription("الإعدادات").performClick()
        rule.mainClock.advanceTimeBy(500)
        shoot("v4_settings_ar_dark")
    }

    @Test
    fun settingsResetRow() {
        val s = store(ThemeMode.DARK)
        content(s)
        rule.mainClock.advanceTimeBy(400)
        rule.onNodeWithContentDescription("الإعدادات").performClick()
        rule.mainClock.advanceTimeBy(500)
        shoot("v27_settings_reset_row")
    }

    @Test
    fun settingsResetDialog() {
        val s = store(ThemeMode.DARK)
        content(s)
        rule.mainClock.advanceTimeBy(400)
        rule.onNodeWithContentDescription("الإعدادات").performClick()
        rule.mainClock.advanceTimeBy(500)
        rule.onNodeWithText("إعادة تعيين التطبيق").performClick()
        rule.mainClock.advanceTimeBy(500)
        shoot("v27_settings_reset_dialog")
    }

    @Test
    fun resetClearsEverything() {
        val s = store(ThemeMode.DARK)
        content(s)
        rule.mainClock.advanceTimeBy(400)
        rule.onNodeWithContentDescription("الإعدادات").performClick()
        rule.mainClock.advanceTimeBy(500)
        rule.onNodeWithText("إعادة تعيين التطبيق").performClick()
        rule.mainClock.advanceTimeBy(400)
        rule.onNodeWithText("مسح الكل").performClick()
        rule.mainClock.advanceTimeBy(700)
        org.junit.Assert.assertTrue("entries left: " + s.ledger.entries.size, s.ledger.entries.isEmpty())
        org.junit.Assert.assertEquals(0.0, s.ledger.openingAmount, 0.001)
        org.junit.Assert.assertEquals(0.0, s.ledger.remaining, 0.001)
        shoot("v27_after_reset_main")
    }

    @Test
    fun settingsLightTheme() {
        val s = store(ThemeMode.LIGHT)
        content(s)
        rule.mainClock.advanceTimeBy(400)
        rule.onNodeWithContentDescription("الإعدادات").performClick()
        rule.mainClock.advanceTimeBy(500)
        shoot("v27_settings_light")
    }

    @Test
    fun settingsSystemTheme() {
        val s = store(ThemeMode.SYSTEM)
        content(s)
        rule.mainClock.advanceTimeBy(400)
        rule.onNodeWithContentDescription("الإعدادات").performClick()
        rule.mainClock.advanceTimeBy(500)
        shoot("v27_settings_system")
    }

    @Test
    fun topUpDialog() {
        val s = store(ThemeMode.DARK)
        content(s)
        rule.mainClock.autoAdvance = false
        rule.mainClock.advanceTimeBy(700)
        rule.onNodeWithText("استلمت عهدة").performClick()
        rule.mainClock.advanceTimeBy(600)
        shoot("v27_topup_dialog")
    }

    @Test
    fun openingDialog() {
        val s = store(ThemeMode.DARK)
        content(s)
        rule.mainClock.autoAdvance = false
        rule.mainClock.advanceTimeBy(700)
        rule.onNodeWithTag("openingLine").performClick()
        rule.mainClock.advanceTimeBy(600)
        shoot("v27_opening_dialog")
    }

    @Test
    fun firstReceiptDialog() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        val s = AppStore(ctx)
        s.setTheme(ThemeMode.DARK)
        content(s)
        rule.mainClock.autoAdvance = false
        rule.mainClock.advanceTimeBy(700)
        shoot("v27_empty_state")
        rule.onNodeWithText("استلمت عهدة").performClick()
        rule.mainClock.advanceTimeBy(600)
        shoot("v27_first_receipt_dialog")
    }

    @Test
    fun englishMain() {
        val s = store(ThemeMode.DARK)
        s.setLang(Lang.EN)
        content(s)
        rule.mainClock.advanceTimeBy(700)
        shoot("v4_main_en_dark")
    }

    @Test
    fun englishSettings() {
        val s = store(ThemeMode.LIGHT)
        s.setLang(Lang.EN)
        content(s)
        rule.mainClock.advanceTimeBy(400)
        rule.onNodeWithContentDescription("Settings").performClick()
        rule.mainClock.advanceTimeBy(500)
        shoot("v4_settings_en_light")
    }

    @Test
    fun mainLight() {
        val s = store(ThemeMode.LIGHT)
        content(s)
        rule.mainClock.advanceTimeBy(700)
        shoot("v4_main_ar_light")
    }

    @Test
    fun expenseSheet() {
        val s = store(ThemeMode.DARK)
        rule.mainClock.autoAdvance = false
        rule.setContent {
            CompositionLocalProvider(
                LocalLayoutDirection provides LayoutDirection.Rtl,
                LocalLang provides Lang.AR
            ) {
                PettyCashTheme(dark = true, accent = Accent.GOLD) {
                    EntrySheet(store = s, existing = null, onDismiss = {}, onSave = { _, _, _, _ -> })
                }
            }
        }
        rule.mainClock.advanceTimeBy(1600)
        capture("v5_sheet_dark")
    }

    @Test
    fun openingBalanceDialog() {
        val s = store(ThemeMode.DARK)
        rule.mainClock.autoAdvance = false
        rule.setContent {
            CompositionLocalProvider(
                LocalLayoutDirection provides LayoutDirection.Rtl,
                LocalLang provides Lang.AR
            ) {
                PettyCashTheme(dark = true, accent = Accent.GOLD) {
                    AmountDialog(
                        title = "الرصيد الافتتاحي",
                        hint = "اكتب إجمالي العهدة اللي بدأت بيها. المتبقي هيتحسب على طول.",
                        initial = "",
                        onDismiss = {},
                        onConfirm = {}
                    )
                }
            }
        }
        rule.mainClock.advanceTimeBy(1600)
        capture("v5_opening_dialog")
    }
}
