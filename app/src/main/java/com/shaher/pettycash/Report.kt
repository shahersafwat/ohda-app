package com.shaher.pettycash

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import java.io.File

private class PdfBuilder(private val doc: PdfDocument) {
    val w = 595
    val h = 842
    val m = 40f
    private var pageNo = 0
    private var page: PdfDocument.Page? = null
    var canvas: Canvas? = null
        private set
    var y = 40f
        private set

    fun newPage() {
        page?.let { doc.finishPage(it) }
        pageNo += 1
        page = doc.startPage(PdfDocument.PageInfo.Builder(w, h, pageNo).create())
        canvas = page!!.canvas
        y = m
    }

    fun ensure(space: Float) {
        if (canvas == null || y + space > h - m - 18f) newPage()
    }

    fun gap(v: Float) {
        y += v
    }

    fun text(txt: String, x: Float, align: Paint.Align, p: Paint) {
        val c = canvas ?: return
        p.textAlign = align
        c.drawText(txt, x, y, p)
    }

    fun line() {
        val c = canvas ?: return
        c.drawLine(m, y, w - m, y, Paint().apply { color = Color.rgb(224, 232, 232); strokeWidth = 1f })
    }

    fun fill(top: Float, height: Float, color: Int) {
        canvas?.drawRect(m, top, w - m, top + height, Paint().apply { this.color = color })
    }

    fun finish() {
        page?.let { doc.finishPage(it) }
        page = null
    }
}

object Report {
    private val ink = Color.rgb(16, 27, 26)
    private val muted = Color.rgb(108, 124, 123)
    private val brand = Color.rgb(168, 120, 34)

    private fun paint(size: Float, color: Int, bold: Boolean): Paint = Paint().apply {
        textSize = size
        this.color = color
        typeface = Typeface.create(Typeface.DEFAULT, if (bold) Typeface.BOLD else Typeface.NORMAL)
        isAntiAlias = true
    }

    fun buildPdf(context: Context, ledger: Ledger): File {
        val doc = PdfDocument()
        val b = PdfBuilder(doc)
        val title = paint(20f, brand, true)
        val sub = paint(9.5f, muted, false)
        val section = paint(12f, ink, true)
        val body = paint(10.5f, ink, false)
        val bodyBold = paint(10.5f, ink, true)
        val small = paint(8.5f, muted, false)

        b.newPage()
        b.text("كشف عهدة", b.w - b.m, Paint.Align.RIGHT, title)
        b.gap(22f)
        b.text("تطبيق عهدة الشغل", b.w - b.m, Paint.Align.RIGHT, sub)
        b.text("تاريخ الإصدار: " + Fmt.date(System.currentTimeMillis()), b.m, Paint.Align.LEFT, sub)
        b.gap(16f)
        b.line()
        b.gap(24f)

        val boxTop = b.y - 12f
        b.fill(boxTop, 92f, Color.rgb(250, 244, 232))
        b.gap(10f)
        b.text("إجمالي العهدة", b.w - b.m - 14f, Paint.Align.RIGHT, body)
        b.text(Fmt.money(ledger.advance) + " EGP", b.m + 14f, Paint.Align.LEFT, bodyBold)
        b.gap(20f)
        b.text("إجمالي المصروفات", b.w - b.m - 14f, Paint.Align.RIGHT, body)
        b.text(Fmt.money(ledger.totalOut) + " EGP", b.m + 14f, Paint.Align.LEFT, bodyBold)
        b.gap(20f)
        b.text("المتبقي", b.w - b.m - 14f, Paint.Align.RIGHT, section)
        b.text(Fmt.money(ledger.remaining) + " EGP", b.m + 14f, Paint.Align.LEFT, section)
        b.gap(46f)

        b.text("الحركة", b.w - b.m, Paint.Align.RIGHT, section)
        b.gap(18f)
        b.text("المبلغ", b.m + 6f, Paint.Align.LEFT, bodyBold)
        b.text("التاريخ", b.m + 96f, Paint.Align.LEFT, bodyBold)
        b.text("البيان", b.w - b.m, Paint.Align.RIGHT, bodyBold)
        b.gap(8f)
        b.line()
        b.gap(14f)

        if (ledger.entries.isEmpty()) {
            b.text("لا توجد حركات مسجلة", b.w - b.m, Paint.Align.RIGHT, body)
            b.gap(16f)
        }
        ledger.sorted.forEach { e ->
            b.ensure(30f)
            val sign = if (e.kind == EntryKind.TOPUP) "+" else "-"
            b.text(sign + Fmt.money(e.amount), b.m + 6f, Paint.Align.LEFT, body)
            b.text(Fmt.rowTime(e.timeMillis), b.m + 96f, Paint.Align.LEFT, small)
            val label = e.title + (if (e.hasReceipt) " (فاتورة)" else "")
            b.text(label.take(52), b.w - b.m, Paint.Align.RIGHT, body)
            b.gap(16f)
        }
        b.gap(14f)
        b.line()
        b.gap(18f)
        b.text("المتبقي: " + Fmt.money(ledger.remaining) + " EGP", b.w - b.m, Paint.Align.RIGHT, section)
        b.finish()

        val dir = File(context.cacheDir, "reports").apply { mkdirs() }
        val file = File(dir, "ohda_" + System.currentTimeMillis() + ".pdf")
        file.outputStream().use { out -> doc.writeTo(out) }
        doc.close()
        return file
    }

    fun sharePdf(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "كشف عهدة")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "مشاركة كشف العهدة"))
    }
}
