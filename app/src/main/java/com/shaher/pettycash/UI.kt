package com.shaher.pettycash

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import kotlinx.coroutines.delay
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import java.io.File
import java.util.Calendar
import java.util.TimeZone

fun loadThumb(path: String, maxPx: Int = 480): android.graphics.Bitmap? {
    val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
    android.graphics.BitmapFactory.decodeFile(path, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sample = 1
    while (bounds.outWidth / (sample * 2) >= maxPx || bounds.outHeight / (sample * 2) >= maxPx) sample *= 2
    val opts = android.graphics.BitmapFactory.Options().apply { inSampleSize = sample }
    return android.graphics.BitmapFactory.decodeFile(path, opts)
}

enum class LedgerFilter { ALL, EXPENSES, ADDITIONS }

@Composable
fun t(ar: String, en: String): String = if (LocalLang.current == Lang.EN) en else ar

@Composable
fun animatedMoney(value: Double): String {
    val reduced = LocalReducedMotion.current
    val v by animateFloatAsState(
        targetValue = value.toFloat(),
        animationSpec = if (reduced) snap() else tween(520, easing = FastOutSlowInEasing),
        label = "money"
    )
    return Fmt.money(v.toDouble())
}

@Composable
fun AmountInput(value: String, onValueChange: (String) -> Unit, autoFocus: Boolean = true) {
    val extra = LocalExtra.current
    val focus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    var focused by remember { mutableStateOf(false) }
    val hint = t("اكتب المبلغ", "Enter amount")

    LaunchedEffect(autoFocus) {
        if (autoFocus) {
            delay(220)
            runCatching { focus.requestFocus() }
            keyboard?.show()
        }
    }

    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(extra.cardSoft)
            .border(
                if (focused) 1.5.dp else 1.dp,
                if (focused) extra.primary else extra.line,
                RoundedCornerShape(14.dp)
            )
            .clickable {
                runCatching { focus.requestFocus() }
                keyboard?.show()
            }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.weight(1f)) {
            if (value.isEmpty()) {
                Text(
                    hint,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = extra.textMuted.copy(alpha = 0.75f)
                )
            }
            BasicTextField(
                value = value,
                onValueChange = { v -> onValueChange(v.filter { c -> c.isDigit() || c == '.' }.take(10)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                cursorBrush = SolidColor(extra.primary),
                textStyle = TextStyle(
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = extra.text,
                    fontFeatureSettings = "tnum"
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focus)
                    .onFocusChanged { focused = it.isFocused }
            )
        }
        Text("EGP", fontSize = 11.sp, color = extra.textMuted)
    }
}

@Composable
fun MainScreen(store: AppStore, onSettings: () -> Unit) {
    val extra = LocalExtra.current
    val context = LocalContext.current
    val ledger = store.ledger
    var showSheet by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Entry?>(null) }
    var showTopUp by remember { mutableStateOf(false) }
    var showOpening by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<Entry?>(null) }
    var filter by remember { mutableStateOf(LedgerFilter.ALL) }
    var errorText by remember { mutableStateOf<String?>(null) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val visible = remember(ledger.entries, filter, store.sort) {
        val base = when (filter) {
            LedgerFilter.ALL -> ledger.entries
            LedgerFilter.EXPENSES -> ledger.entries.filter { it.kind == EntryKind.EXPENSE }
            LedgerFilter.ADDITIONS -> ledger.entries.filter { it.kind == EntryKind.TOPUP }
        }
        when (store.sort) {
            SortOrder.NEWEST -> base.sortedByDescending { it.timeMillis }
            SortOrder.OLDEST -> base.sortedBy { it.timeMillis }
            SortOrder.HIGHEST -> base.sortedByDescending { it.amount }
        }
    }

    fun export() {
        runCatching {
            val file = Report.buildPdf(context, ledger)
            Report.sharePdf(context, file)
        }.onFailure { errorText = Loc.pick("تعذر إنشاء الملف، جرب تاني.", "Couldn't create the file. Try again.") }
    }

    Box(Modifier.fillMaxSize().background(extra.bg)) {
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(listOf(extra.headerStart, extra.headerEnd)))
                    .statusBarsPadding()
                    .padding(start = 18.dp, end = 8.dp, top = 12.dp, bottom = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(t("عهدة الشغل", "Work Petty Cash"), color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text(t("المتبقي من عهدتك في أي وقت", "Your petty cash at a glance"), color = Color(0xCCFFFFFF), fontSize = 10.sp)
                }
                IconButton(onClick = { export() }) {
                    Icon(Icons.Rounded.PictureAsPdf, t("تصدير", "Export"), tint = Color.White, modifier = Modifier.size(22.dp))
                }
                IconButton(onClick = onSettings) {
                    Icon(Icons.Rounded.Settings, t("الإعدادات", "Settings"), tint = Color.White, modifier = Modifier.size(22.dp))
                }
            }

            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp)
            ) {
                Spacer(Modifier.height(14.dp))
                BalanceCard(ledger, onEdit = { showOpening = true })
                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { showTopUp = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, extra.primary),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = extra.primary)
                    ) {
                        Text(t("استلمت عهدة", "Advance received"), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { showSheet = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(t("صرفت", "Spent"), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(16.dp))
                LedgerFilterChips(filter, { filter = it }, store.sort, { store.updateSort(it) })
                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(t("الحركة", "Ledger"), fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = extra.text)
                    Spacer(Modifier.width(5.dp))
                    Text(visible.size.toString(), fontSize = 11.sp, color = extra.textMuted)
                    Spacer(Modifier.weight(1f))
                    if (visible.isNotEmpty()) {
                        Text(t("اضغط على الحركة لحذفها", "Tap to edit or delete"), fontSize = 9.sp, color = extra.textMuted)
                    }
                }
                Spacer(Modifier.height(8.dp))
                if (visible.isEmpty()) {
                    EmptyState()
                } else {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(extra.card)
                            .padding(horizontal = 12.dp, vertical = 3.dp)
                    ) {
                        val sorted = visible
                        sorted.forEachIndexed { i, e ->
                            EntryRow(e) { editing = e }
                            if (i < sorted.size - 1) {
                                Box(Modifier.fillMaxWidth().height(1.dp).background(extra.line.copy(alpha = 0.7f)))
                            }
                        }
                    }
                }
                Spacer(Modifier.height(40.dp))
            }
        }

        SnackbarHost(
            hostState = snackbar,
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
        )
    }

    if (showSheet) {
        EntrySheet(
            store = store,
            existing = null,
            onDismiss = { showSheet = false },
            onSave = { amount, purpose, receipt, _ ->
                store.addExpense(amount, purpose, receipt)
                showSheet = false
            }
        )
    }

    editing?.let { target ->
        EntrySheet(
            store = store,
            existing = target,
            onDismiss = { editing = null },
            onSave = { amount, purpose, receipt, time ->
                store.updateEntry(
                    target.copy(
                        amount = amount,
                        purpose = purpose.trim(),
                        receiptPath = receipt,
                        timeMillis = time
                    )
                )
                editing = null
            },
            onDelete = {
                editing = null
                pendingDelete = target
            }
        )
    }

    if (showOpening) {
        AmountDialog(
            title = t("الرصيد الافتتاحي", "Opening balance"),
            hint = t("اكتب إجمالي العهدة اللي بدأت بيها. المتبقي هيتحسب على طول.", "Enter the total advance you started with. The balance updates immediately."),
            initial = if (ledger.openingAmount > 0.0) Fmt.plain(ledger.openingAmount) else "",
            onDismiss = { showOpening = false },
            onConfirm = { amount ->
                store.setOpeningBalance(amount)
                showOpening = false
            }
        )
    }

    // On a brand-new app the first "استلمت عهدة" is the advance he starts with, so it sets the
    // opening balance instead of adding a log entry. Every later one is a normal addition.
    val firstReceiptSetsOpening = ledger.entries.isEmpty() && ledger.openingAmount <= 0.0
    if (showTopUp) {
        AmountDialog(
            title = t("استلمت عهدة", "Advance received"),
            hint = if (firstReceiptSetsOpening) {
                t(
                    "اكتب المبلغ اللي استلمته. هيتسجل كرصيد افتتاحي لأنه أول استلام.",
                    "Enter the amount you received. It is saved as your opening balance, since it is the first one."
                )
            } else {
                t("اكتب المبلغ اللي استلمته", "Enter the amount you received")
            },
            onDismiss = { showTopUp = false },
            onConfirm = { amount ->
                store.receiveAdvance(amount, Loc.pick("عهدة", "Advance"))
                showTopUp = false
            }
        )
    }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(t("حذف الحركة؟", "Delete entry?"), fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    target.title + " — " + Fmt.money(target.amount) + " EGP",
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    store.deleteEntry(target)
                    pendingDelete = null
                }) { Text(t("حذف", "Delete"), color = extra.red) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text(t("إلغاء", "Cancel")) }
            }
        )
    }

    errorText?.let { msg ->
        AlertDialog(
            onDismissRequest = { errorText = null },
            title = { Text(t("حصلت مشكلة", "Something went wrong"), fontWeight = FontWeight.Bold) },
            text = { Text(msg, fontSize = 13.sp) },
            confirmButton = { TextButton(onClick = { errorText = null }) { Text(t("تمام", "OK")) } }
        )
    }
}

@Composable
fun BalanceCard(ledger: Ledger, onEdit: () -> Unit) {
    val extra = LocalExtra.current
    val pillBg: Color
    val pillFg: Color
    val pillText: String
    when (ledger.status) {
        Status.SAFE -> { pillBg = extra.greenSoft; pillFg = extra.green; pillText = ledger.remainingPercent.toString() + "%" }
        Status.WARN -> { pillBg = extra.amberSoft; pillFg = extra.amber; pillText = ledger.remainingPercent.toString() + "%" }
        Status.DANGER -> { pillBg = extra.redSoft; pillFg = extra.red; pillText = ledger.remainingPercent.toString() + "%" }
        Status.EMPTY -> { pillBg = extra.cardSoft; pillFg = extra.textMuted; pillText = t("ابدأ", "Start") }
    }
    Column(
        Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(22.dp), clip = false)
            .clip(RoundedCornerShape(22.dp))
            .background(extra.card)
            .padding(18.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(t("المتبقي من العهدة", "Remaining balance"), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = extra.textMuted)
            Spacer(Modifier.weight(1f))
            Row(
                Modifier
                    .clip(RoundedCornerShape(50))
                    .background(pillBg)
                    .padding(horizontal = 9.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(pillText, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = pillFg, style = Tabular)
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                animatedMoney(ledger.remaining),
                style = Tabular,
                fontSize = 38.sp,
                fontWeight = FontWeight.Bold,
                color = extra.text,
                maxLines = 1
            )
            Spacer(Modifier.width(6.dp))
            Text("EGP", fontSize = 12.sp, color = extra.textMuted, modifier = Modifier.padding(bottom = 7.dp))
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Row(
                Modifier
                    .testTag("openingLine")
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onEdit() }
                    .padding(vertical = 2.dp, horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    t("رصيد افتتاحي: ", "Opening balance: ") + Fmt.money(ledger.openingAmount),
                    fontSize = 10.5.sp,
                    color = extra.textMuted,
                    style = Tabular
                )
                Spacer(Modifier.width(4.dp))
                Icon(Icons.Rounded.Edit, t("تعديل الرصيد الافتتاحي", "Edit opening balance"), Modifier.size(11.dp), tint = extra.textMuted)
            }
            Spacer(Modifier.weight(1f))
            Text(t("المصروف: ", "Spent: ") + Fmt.money(ledger.totalOut), fontSize = 10.5.sp, color = extra.textMuted, style = Tabular)
        }
    }
}

@Composable
fun EntryRow(e: Entry, onClick: () -> Unit) {
    val extra = LocalExtra.current
    val isIn = e.kind == EntryKind.TOPUP
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 2.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(extra.accentSoft),
            contentAlignment = Alignment.Center
        ) {
            Text(
                if (isIn) "+" else "−",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = extra.green
            )
        }
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    e.title,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = extra.text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (e.hasReceipt) {
                    Spacer(Modifier.width(4.dp))
                    Text("•", fontSize = 12.sp, color = extra.textMuted)
                }
            }
            Text(Fmt.rowTime(e.timeMillis), fontSize = 9.5.sp, color = extra.textMuted)
        }
        Spacer(Modifier.width(6.dp))
        Text(
            "\u200E" + (if (isIn) "+" else "−") + Fmt.money(e.amount),
            style = Tabular,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = if (isIn) extra.green else extra.text
        )
        Spacer(Modifier.width(3.dp))
        Text("EGP", fontSize = 7.5.sp, color = extra.textMuted)
    }
}

@Composable
fun EmptyState() {
    val extra = LocalExtra.current
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(extra.card)
            .border(1.dp, extra.line, RoundedCornerShape(18.dp))
            .padding(horizontal = 22.dp, vertical = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(t("مفيش حركة لسه", "No entries yet"), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = extra.text)
        Spacer(Modifier.height(4.dp))
        Text(
            t(
                "ابدأ بـ \"استلمت عهدة\" — أول مبلغ بيتسجل كرصيد افتتاحي، وبعدها سجّل كل مصروف",
                "Start with \"Advance received\" — the first amount becomes your opening balance, then log each expense"
            ),
            fontSize = 10.5.sp,
            color = extra.textMuted,
            textAlign = TextAlign.Center
        )
    }
}

fun mergeDate(current: Long, pickedUtc: Long): Long {
    val a = Calendar.getInstance().apply { timeInMillis = current }
    val b = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = pickedUtc }
    a.set(Calendar.YEAR, b.get(Calendar.YEAR))
    a.set(Calendar.MONTH, b.get(Calendar.MONTH))
    a.set(Calendar.DAY_OF_MONTH, b.get(Calendar.DAY_OF_MONTH))
    return a.timeInMillis
}

fun mergeTime(current: Long, hour: Int, minute: Int): Long {
    val a = Calendar.getInstance().apply { timeInMillis = current }
    a.set(Calendar.HOUR_OF_DAY, hour)
    a.set(Calendar.MINUTE, minute)
    a.set(Calendar.SECOND, 0)
    return a.timeInMillis
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EntrySheet(
    store: AppStore,
    existing: Entry?,
    onDismiss: () -> Unit,
    onSave: (Double, String, String?, Long) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val extra = LocalExtra.current
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var amountText by remember { mutableStateOf(existing?.let { Fmt.plain(it.amount) } ?: "") }
    var purpose by remember { mutableStateOf(existing?.purpose ?: "") }
    var receipt by remember { mutableStateOf(existing?.receiptPath) }
    var timeMillis by remember { mutableStateOf(existing?.timeMillis ?: System.currentTimeMillis()) }
    var showAddChip by remember { mutableStateOf(false) }
    var chipText by remember { mutableStateOf("") }
    var pendingCamera by remember { mutableStateOf<String?>(null) }
    var showDate by remember { mutableStateOf(false) }
    var showTime by remember { mutableStateOf(false) }
    val amount = amountText.toDoubleOrNull() ?: 0.0

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        if (ok) receipt = pendingCamera
    }
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            val dir = File(context.filesDir, "receipts").apply { mkdirs() }
            val f = File(dir, "r_" + System.currentTimeMillis() + ".jpg")
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    f.outputStream().use { out -> input.copyTo(out) }
                }
            }
            if (f.exists() && f.length() > 0L) receipt = f.absolutePath
        }
    }

    fun openCamera() {
        val dir = File(context.filesDir, "receipts").apply { mkdirs() }
        val f = File(dir, "r_" + System.currentTimeMillis() + ".jpg")
        pendingCamera = f.absolutePath
        runCatching {
            val uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", f)
            cameraLauncher.launch(uri)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = extra.card,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(Modifier.padding(horizontal = 18.dp).navigationBarsPadding()) {
            Text(
                if (existing == null) t("صرفت كام؟", "How much did you spend?") else t("تعديل الحركة", "Edit entry"),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = extra.text
            )
            Spacer(Modifier.height(6.dp))
            AmountInput(amountText, onValueChange = { amountText = it })
            Spacer(Modifier.height(14.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(extra.cardSoft)
                    .border(1.dp, extra.line, RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.weight(1f)) {
                    if (purpose.isEmpty()) {
                        Text(t("صرفت على إيه؟", "What was it for?"), fontSize = 11.5.sp, color = extra.textMuted)
                    }
                    BasicTextField(
                        value = purpose,
                        onValueChange = { purpose = it.take(80) },
                        singleLine = true,
                        textStyle = TextStyle(fontSize = 12.5.sp, color = extra.text, fontWeight = FontWeight.Medium),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (purpose.isNotEmpty()) {
                    Icon(
                        Icons.Rounded.Close,
                        t("مسح", "Clear"),
                        Modifier.size(15.dp).clickable { purpose = "" },
                        tint = extra.textMuted
                    )
                }
            }
            Spacer(Modifier.height(9.dp))
            FlowRow(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                store.chips.forEach { stored ->
                    val label = QuickChips.label(stored, LocalLang.current)
                    QuickChip(
                        label = label,
                        onClick = { purpose = if (purpose.isBlank()) label else (purpose + " " + label).take(80) },
                        onLongClick = { store.removeChip(stored) }
                    )
                }
                QuickChip(label = "+", onClick = { showAddChip = true })
            }
            Spacer(Modifier.height(5.dp))
            Text(
                t("اضغط مطولاً على أي شيب لحذفه، و+ لإضافة واحد", "Long-press a chip to delete it, + adds your own"),
                fontSize = 9.sp,
                color = extra.textMuted
            )
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SmallTile(t("التاريخ: ", "Date: ") + Fmt.date(timeMillis), Modifier.weight(1f), false) { showDate = true }
                SmallTile(t("الوقت: ", "Time: ") + Fmt.clock(timeMillis), Modifier.weight(1f), false) { showTime = true }
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SmallTile(t("فاتورة", "Receipt"), Modifier.weight(1f), receipt == null) { openCamera() }
                SmallTile(
                    if (receipt == null) t("من المعرض", "Gallery") else t("إزالة الفاتورة", "Remove receipt"),
                    Modifier.weight(1f),
                    receipt != null
                ) {
                    if (receipt == null) {
                        galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    } else {
                        receipt = null
                    }
                }
            }
            val preview = receipt
            if (preview != null) {
                val bmp = remember(preview) { runCatching { loadThumb(preview, 360) }.getOrNull() }
                if (bmp != null) {
                    Spacer(Modifier.height(10.dp))
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = { if (amount > 0.0) onSave(amount, purpose, receipt, timeMillis) },
                enabled = amount > 0.0,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    if (existing == null) t("حفظ", "Save") else t("حفظ التعديلات", "Save changes"),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            if (onDelete != null) {
                Spacer(Modifier.height(4.dp))
                TextButton(onClick = onDelete, modifier = Modifier.fillMaxWidth()) {
                    Text(t("حذف الحركة", "Delete entry"), color = extra.red, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(18.dp))
        }
    }

    if (showDate) {
        val dpState = rememberDatePickerState(initialSelectedDateMillis = timeMillis)
        DatePickerDialog(
            onDismissRequest = { showDate = false },
            confirmButton = {
                TextButton(onClick = {
                    dpState.selectedDateMillis?.let { timeMillis = mergeDate(timeMillis, it) }
                    showDate = false
                }) { Text(t("تم", "OK")) }
            },
            dismissButton = { TextButton(onClick = { showDate = false }) { Text(t("إلغاء", "Cancel")) } }
        ) {
            DatePicker(state = dpState)
        }
    }

    if (showTime) {
        val cal = Calendar.getInstance().apply { timeInMillis = timeMillis }
        val tpState = rememberTimePickerState(
            initialHour = cal.get(Calendar.HOUR_OF_DAY),
            initialMinute = cal.get(Calendar.MINUTE),
            is24Hour = Fmt.timeStyle == TimeStyle.H24
        )
        AlertDialog(
            onDismissRequest = { showTime = false },
            title = { Text(t("الوقت", "Time"), fontWeight = FontWeight.Bold) },
            text = { TimePicker(state = tpState) },
            confirmButton = {
                TextButton(onClick = {
                    timeMillis = mergeTime(timeMillis, tpState.hour, tpState.minute)
                    showTime = false
                }) { Text(t("تم", "OK")) }
            },
            dismissButton = { TextButton(onClick = { showTime = false }) { Text(t("إلغاء", "Cancel")) } }
        )
    }

    if (showAddChip) {
        AlertDialog(
            onDismissRequest = { showAddChip = false },
            title = { Text(t("شيب جديد", "New chip"), fontWeight = FontWeight.Bold) },
            text = {
                BasicTextField(
                    value = chipText,
                    onValueChange = { chipText = it.take(20) },
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 14.sp, color = extra.text, fontWeight = FontWeight.Medium),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(extra.cardSoft)
                        .border(1.dp, extra.line, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 11.dp)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    store.addChip(chipText)
                    chipText = ""
                    showAddChip = false
                }) { Text(t("إضافة", "Add"), fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = {
                    chipText = ""
                    showAddChip = false
                }) { Text(t("إلغاء", "Cancel")) }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun QuickChip(label: String, onClick: () -> Unit, onLongClick: (() -> Unit)? = null) {
    val extra = LocalExtra.current
    Box(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(extra.cardSoft)
            .border(1.dp, extra.line, RoundedCornerShape(50))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(
            label,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = extra.text
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmallTile(label: String, modifier: Modifier = Modifier, active: Boolean, onClick: () -> Unit) {
    val extra = LocalExtra.current
    Surface(
        onClick = onClick,
        modifier = modifier.height(46.dp),
        shape = RoundedCornerShape(13.dp),
        color = if (active) extra.accentSoft else extra.cardSoft,
        border = BorderStroke(1.dp, if (active) extra.primary.copy(alpha = 0.5f) else extra.line)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (active) extra.primary else extra.textMuted
            )
        }
    }
}

@Composable
fun AmountDialog(
    title: String,
    hint: String,
    initial: String = "",
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit
) {
    var text by remember { mutableStateOf(initial) }
    val amount = text.toDoubleOrNull() ?: 0.0
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text(hint, fontSize = 12.5.sp)
                Spacer(Modifier.height(10.dp))
                AmountInput(text, onValueChange = { text = it })
            }
        },
        confirmButton = {
            Button(
                onClick = { if (amount > 0.0) onConfirm(amount) },
                enabled = amount > 0.0,
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(t("حفظ", "Save"), fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(t("إلغاء", "Cancel")) } }
    )
}

/** Sun / moon / auto icon that shows which theme is active. */
fun themeIcon(mode: ThemeMode): ImageVector = when (mode) {
    ThemeMode.SYSTEM -> Icons.Rounded.BrightnessAuto
    ThemeMode.LIGHT -> Icons.Rounded.LightMode
    ThemeMode.DARK -> Icons.Rounded.DarkMode
}

@Composable
fun SettingRow(icon: ImageVector, label: String, value: String, onClick: () -> Unit) {
    val extra = LocalExtra.current
    Row(
        Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(extra.accentSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, Modifier.size(21.dp), tint = extra.primary)
        }
        Spacer(Modifier.width(12.dp))
        Text(label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = extra.text)
        Spacer(Modifier.weight(1f))
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = extra.primary, style = Tabular)
        Spacer(Modifier.width(4.dp))
        Icon(
            Icons.Rounded.KeyboardArrowLeft,
            null,
            Modifier.size(18.dp),
            tint = extra.textMuted
        )
    }
}

@Composable
fun SettingsDivider() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(LocalExtra.current.line))
}

@Composable
fun SettingsScreen(store: AppStore, onBack: () -> Unit) {
    val extra = LocalExtra.current
    val s = store.settings
    var showLang by remember { mutableStateOf(false) }
    var showColor by remember { mutableStateOf(false) }
    var showReset by remember { mutableStateOf(false) }
    val now = System.currentTimeMillis()

    Column(Modifier.fillMaxSize().background(extra.bg)) {
        Row(
            Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, t("رجوع", "Back"), tint = extra.text, modifier = Modifier.size(22.dp))
            }
            Text(t("الإعدادات", "Settings"), fontSize = 19.sp, fontWeight = FontWeight.Bold, color = extra.text)
        }
        Column(Modifier.padding(horizontal = 14.dp)) {
            Spacer(Modifier.height(22.dp))
            Text(
                t("عام", "General"),
                fontSize = 11.sp,
                color = extra.textMuted,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start
            )
            Spacer(Modifier.height(10.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(extra.card)
                    .border(1.dp, extra.line, RoundedCornerShape(18.dp))
            ) {
                SettingRow(
                    themeIcon(s.theme),
                    t("السمة", "Theme"),
                    when (s.theme) {
                        ThemeMode.SYSTEM -> t("افتراضي النظام", "System default")
                        ThemeMode.LIGHT -> t("فاتح", "Light")
                        ThemeMode.DARK -> t("داكن", "Dark")
                    }
                ) { store.setTheme(s.theme.next()) }
                SettingsDivider()
                SettingRow(
                    Icons.Rounded.Language,
                    t("اللغة", "Language"),
                    if (s.lang == Lang.AR) "العربية" else "English"
                ) { showLang = true }
                SettingsDivider()
                SettingRow(
                    Icons.Rounded.Palette,
                    t("لون التطبيق", "App colour"),
                    s.accent.label(s.lang)
                ) { showColor = true }
                SettingsDivider()
                SettingRow(Icons.Rounded.CalendarMonth, t("تنسيق التاريخ", "Date format"), Fmt.date(now)) {
                    store.setDateStyle(s.dateStyle.next())
                }
                SettingsDivider()
                SettingRow(
                    Icons.Rounded.Schedule,
                    t("تنسيق الوقت", "Time format"),
                    (if (s.timeStyle == TimeStyle.H12) t("12 ساعة", "12-hour") else t("24 ساعة", "24-hour")) +
                        " (" + Fmt.clock(now) + ")"
                ) {
                    store.setTimeStyle(s.timeStyle.next())
                }
            }
            Spacer(Modifier.height(18.dp))
            Text(
                t("البيانات", "Data"),
                fontSize = 11.sp,
                color = extra.textMuted,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start
            )
            Spacer(Modifier.height(10.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(extra.card)
                    .border(1.dp, extra.line, RoundedCornerShape(18.dp))
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { showReset = true }
                        .padding(horizontal = 12.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(extra.redSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.RestartAlt, null, Modifier.size(21.dp), tint = extra.red)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            t("إعادة تعيين التطبيق", "Reset app"),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = extra.text
                        )
                        Text(
                            t("يمسح كل الحركات والرصيد الافتتاحي", "Clears all entries and the opening balance"),
                            fontSize = 10.5.sp,
                            color = extra.textMuted
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(
                t(
                    "اضغط على أي سطر لتغيير القيمة. الإعدادات بتتحفظ وبتفضل بعد ما تقفل التطبيق.",
                    "Tap a row to change it. Settings are saved and kept after you close the app."
                ),
                fontSize = 10.sp,
                color = extra.textMuted
            )
        }
    }

    if (showLang) {
        OptionSheet(
            title = t("اللغة", "Language"),
            options = listOf("العربية", "English"),
            selectedIndex = if (s.lang == Lang.AR) 0 else 1,
            onDismiss = { showLang = false },
            onPick = { index ->
                store.setLang(if (index == 0) Lang.AR else Lang.EN)
                showLang = false
            }
        )
    }

    if (showColor) {
        AccentSheet(
            current = s.accent,
            lang = s.lang,
            onDismiss = { showColor = false },
            onPick = { accent ->
                store.setAccent(accent)
                showColor = false
            }
        )
    }

    if (showReset) {
        AlertDialog(
            onDismissRequest = { showReset = false },
            title = { Text(t("إعادة تعيين التطبيق؟", "Reset the app?"), fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    t(
                        "هيتم مسح كل الحركات (" + store.ledger.entries.size + ") والرصيد الافتتاحي (" +
                            Fmt.money(store.ledger.openingAmount) + " ج.م) نهائي، والتطبيق يرجع زي أول مرة. مفيش رجوع في الخطوة دي.",
                        "This deletes all entries (" + store.ledger.entries.size + ") and the opening balance (" +
                            Fmt.money(store.ledger.openingAmount) + " EGP) for good, and the app goes back to a first-run state. This cannot be undone."
                    ),
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    store.resetAll()
                    showReset = false
                    onBack()
                }) { Text(t("مسح الكل", "Delete all"), color = extra.red) }
            },
            dismissButton = {
                TextButton(onClick = { showReset = false }) { Text(t("إلغاء", "Cancel")) }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OptionSheet(
    title: String,
    options: List<String>,
    selectedIndex: Int,
    onDismiss: () -> Unit,
    onPick: (Int) -> Unit
) {
    val extra = LocalExtra.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = extra.card,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(Modifier.padding(horizontal = 18.dp).navigationBarsPadding()) {
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = extra.text)
            Spacer(Modifier.height(10.dp))
            options.forEachIndexed { index, label ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onPick(index) }
                        .padding(vertical = 13.dp, horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        label,
                        fontSize = 14.sp,
                        fontWeight = if (index == selectedIndex) FontWeight.Bold else FontWeight.Normal,
                        color = if (index == selectedIndex) extra.primary else extra.text
                    )
                    Spacer(Modifier.weight(1f))
                    if (index == selectedIndex) {
                        Icon(Icons.Rounded.Check, null, Modifier.size(17.dp), tint = extra.primary)
                    }
                }
                if (index < options.size - 1) SettingsDivider()
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

fun swatchColor(a: Accent): Color = when (a) {
    Accent.GOLD -> Color(0xFFE9B24C)
    Accent.GREEN -> Color(0xFF3EDC8B)
    Accent.BLUE -> Color(0xFF6FB2FF)
    Accent.PURPLE -> Color(0xFFC09BFF)
    Accent.TEAL -> Color(0xFF4FD8CC)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccentSheet(current: Accent, lang: Lang, onDismiss: () -> Unit, onPick: (Accent) -> Unit) {
    val extra = LocalExtra.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = extra.card,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(Modifier.padding(horizontal = 18.dp).navigationBarsPadding()) {
            Text(
                if (lang == Lang.EN) "App colour" else "لون التطبيق",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = extra.text
            )
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Accent.entries.forEach { a ->
                    val isSelected = a == current
                    Column(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onPick(a) }
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(swatchColor(a))
                                .border(
                                    if (isSelected) 2.dp else 1.dp,
                                    if (isSelected) extra.text else extra.line,
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(Icons.Rounded.Check, null, Modifier.size(17.dp), tint = Color(0xFF1A1206))
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            a.label(lang),
                            fontSize = 9.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) extra.primary else extra.textMuted,
                            maxLines = 1
                        )
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
fun AppRoot(store: AppStore) {
    var showSettings by remember { mutableStateOf(false) }
    BackHandler(enabled = showSettings) { showSettings = false }
    if (showSettings) {
        SettingsScreen(store) { showSettings = false }
    } else {
        MainScreen(store) { showSettings = true }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LedgerFilterChips(
    selected: LedgerFilter,
    onSelect: (LedgerFilter) -> Unit,
    sort: SortOrder,
    onSort: (SortOrder) -> Unit
) {
    val extra = LocalExtra.current
    var menu by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            LedgerFilter.entries.forEach { f ->
                val isSelected = f == selected
                val chipLabel = when (f) {
                    LedgerFilter.ALL -> t("الكل", "All")
                    LedgerFilter.EXPENSES -> t("المصروفات", "Expenses")
                    LedgerFilter.ADDITIONS -> t("إضافات", "Additions")
                }
                Surface(
                    onClick = { onSelect(f) },
                    shape = RoundedCornerShape(50),
                    color = if (isSelected) extra.primary else Color.Transparent,
                    border = BorderStroke(1.dp, if (isSelected) extra.primary else extra.line)
                ) {
                    Text(
                        chipLabel,
                        fontSize = 10.5.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) extra.onPrimary else extra.textMuted,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                    )
                }
            }
        }
        Spacer(Modifier.weight(1f))
        Box {
            Surface(
                onClick = { menu = true },
                shape = RoundedCornerShape(50),
                color = Color.Transparent,
                border = BorderStroke(1.dp, extra.line)
            ) {
                Box(Modifier.size(30.dp), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Sort, t("ترتيب", "Sort"), Modifier.size(15.dp), tint = extra.textMuted)
                }
            }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                SortOrder.entries.forEach { o ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                when (o) {
                                    SortOrder.NEWEST -> t("الأحدث أولاً", "Newest first")
                                    SortOrder.OLDEST -> t("الأقدم أولاً", "Oldest first")
                                    SortOrder.HIGHEST -> t("الأعلى مبلغاً", "Highest amount")
                                },
                                fontSize = 12.sp,
                                fontWeight = if (o == sort) FontWeight.Bold else FontWeight.Normal,
                                color = if (o == sort) extra.primary else extra.text
                            )
                        },
                        onClick = {
                            onSort(o)
                            menu = false
                        }
                    )
                }
            }
        }
    }
}
