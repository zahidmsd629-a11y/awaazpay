package com.awaazpay.soundbox.export

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.awaazpay.soundbox.data.PaymentRepository
import com.awaazpay.soundbox.data.PaymentTransaction
import com.awaazpay.soundbox.util.Formatters
import java.io.File
import java.io.FileOutputStream

object PdfReportGenerator {

    fun exportAndShare(
        context: Context,
        shopName: String,
        periodLabel: String,
        transactions: List<PaymentTransaction>
    ): Result<File> {
        return runCatching {
            val file = generatePdf(context, shopName, periodLabel, transactions)
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "AwaazPay Hisaab Report - $periodLabel")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "Share PDF Hisaab Report").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            file
        }
    }

    fun generatePdf(
        context: Context,
        shopName: String,
        periodLabel: String,
        transactions: List<PaymentTransaction>
    ): File {
        val doc = PdfDocument()
        val pageWidth = 595 // A4 width in points
        val pageHeight = 842 // A4 height in points

        val summary = PaymentRepository.summarize(transactions)
        val breakdown = PaymentRepository.breakdownByWallet(transactions)

        val bgPaint = Paint()
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val linePaint = Paint().apply {
            color = Color.parseColor("#DDE5E0")
            strokeWidth = 1f
        }

        var pageNumber = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
        var canvas = page.canvas
        var y = 0f

        // Header Banner
        bgPaint.color = Color.parseColor("#0B6E4F")
        canvas.drawRect(0f, 0f, pageWidth.toFloat(), 92f, bgPaint)

        textPaint.color = Color.WHITE
        textPaint.textSize = 22f
        textPaint.isFakeBoldText = true
        canvas.drawText(shopName.ifBlank { "AwaazPay Shop Hisaab" }, 32f, 40f, textPaint)

        textPaint.textSize = 11f
        textPaint.isFakeBoldText = false
        textPaint.color = Color.parseColor("#D4F2E7")
        canvas.drawText("Payment Report • $periodLabel", 32f, 62f, textPaint)
        canvas.drawText("Generated: ${Formatters.fullDateTime(System.currentTimeMillis())}", 32f, 78f, textPaint)

        y = 118f

        // Summary KPI boxes
        val boxW = (pageWidth - 64f - 24f) / 3f
        drawKpiBox(canvas, 32f, y, boxW, "RECEIVED", Formatters.pkr(summary.receivedTotal), "${summary.receivedCount} alerts", "#E8F5E9", "#0B6E4F", bgPaint, textPaint)
        drawKpiBox(canvas, 32f + boxW + 12f, y, boxW, "SENT", Formatters.pkr(summary.sentTotal), "${summary.sentCount} alerts", "#FDECEC", "#B71C1C", bgPaint, textPaint)
        drawKpiBox(canvas, 32f + (boxW + 12f) * 2, y, boxW, "NET TOTAL", Formatters.pkr(summary.netTotal), "${summary.totalCount} total", "#F3F6F4", "#1F2933", bgPaint, textPaint)
        y += 82f

        // Wallet Breakdown section
        if (breakdown.isNotEmpty()) {
            textPaint.color = Color.parseColor("#074D37")
            textPaint.textSize = 13f
            textPaint.isFakeBoldText = true
            canvas.drawText("Wallet / Bank Breakdown", 32f, y, textPaint)
            y += 16f

            for (item in breakdown.take(6)) {
                textPaint.textSize = 10f
                textPaint.isFakeBoldText = false
                textPaint.color = Color.parseColor("#1F2933")
                canvas.drawText("${item.walletName} (${item.count})", 36f, y, textPaint)
                textPaint.color = Color.parseColor("#0B6E4F")
                canvas.drawText("+${Formatters.pkr(item.receivedTotal)}", 310f, y, textPaint)
                textPaint.color = Color.parseColor("#B71C1C")
                canvas.drawText("-${Formatters.pkr(item.sentTotal)}", 445f, y, textPaint)
                y += 15f
            }
            y += 10f
        }

        // Table Header
        bgPaint.color = Color.parseColor("#EDF3EF")
        canvas.drawRect(32f, y, pageWidth - 32f, y + 24f, bgPaint)
        textPaint.color = Color.parseColor("#074D37")
        textPaint.textSize = 9.5f
        textPaint.isFakeBoldText = true
        canvas.drawText("DATE / TIME", 38f, y + 16f, textPaint)
        canvas.drawText("WALLET / BANK", 148f, y + 16f, textPaint)
        canvas.drawText("DETAILS", 270f, y + 16f, textPaint)
        canvas.drawText("TYPE", 435f, y + 16f, textPaint)
        canvas.drawText("AMOUNT", 495f, y + 16f, textPaint)
        y += 38f

        textPaint.isFakeBoldText = false
        for (tx in transactions) {
            if (y > pageHeight - 54f) {
                drawFooter(canvas, pageWidth, pageHeight, pageNumber, textPaint)
                doc.finishPage(page)
                pageNumber++
                page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                canvas = page.canvas
                y = 42f
            }

            textPaint.color = Color.parseColor("#334155")
            textPaint.textSize = 9f
            canvas.drawText(Formatters.fullDateTime(tx.timestamp), 38f, y, textPaint)
            canvas.drawText(tx.walletName.take(18), 148f, y, textPaint)
            val detail = listOf(tx.partyName, tx.note).firstOrNull { it.isNotBlank() } ?: "-"
            canvas.drawText(detail.take(26), 270f, y, textPaint)
            textPaint.color = if (tx.isIncoming) Color.parseColor("#0B6E4F") else Color.parseColor("#B71C1C")
            canvas.drawText(if (tx.isIncoming) "IN" else "OUT", 435f, y, textPaint)
            textPaint.isFakeBoldText = true
            canvas.drawText(Formatters.pkr(tx.amount), 490f, y, textPaint)
            textPaint.isFakeBoldText = false

            canvas.drawLine(32f, y + 7f, pageWidth - 32f, y + 7f, linePaint)
            y += 20f
        }

        drawFooter(canvas, pageWidth, pageHeight, pageNumber, textPaint)
        doc.finishPage(page)

        val dir = File(context.cacheDir, "reports").apply { mkdirs() }
        val file = File(dir, "AwaazPay_Hisaab_${Formatters.fileStamp()}.pdf")
        FileOutputStream(file).use { out -> doc.writeTo(out) }
        doc.close()
        return file
    }

    private fun drawKpiBox(
        canvas: android.graphics.Canvas,
        x: Float,
        y: Float,
        width: Float,
        label: String,
        value: String,
        sub: String,
        bgHex: String,
        fgHex: String,
        bgPaint: Paint,
        textPaint: Paint
    ) {
        bgPaint.color = Color.parseColor(bgHex)
        canvas.drawRoundRect(x, y, x + width, y + 60f, 10f, 10f, bgPaint)

        textPaint.color = Color.parseColor(fgHex)
        textPaint.textSize = 9f
        textPaint.isFakeBoldText = true
        canvas.drawText(label, x + 12f, y + 18f, textPaint)

        textPaint.textSize = 15f
        canvas.drawText(value, x + 12f, y + 38f, textPaint)

        textPaint.textSize = 8.5f
        textPaint.isFakeBoldText = false
        textPaint.color = Color.parseColor("#546E7A")
        canvas.drawText(sub, x + 12f, y + 52f, textPaint)
    }

    private fun drawFooter(
        canvas: android.graphics.Canvas,
        width: Int,
        height: Int,
        page: Int,
        paint: Paint
    ) {
        val sp = runCatching { com.awaazpay.soundbox.AwaazPayApp.get().remoteConfigStore.config.value.sponsor }.getOrNull()
        val credit = if (sp != null && sp.enabled) {
            "100% Free App by ${sp.shopName}, ${sp.location} • ${sp.phoneDisplay}"
        } else {
            "100% Free AwaazPay Soundbox"
        }
        paint.color = Color.parseColor("#64748B")
        paint.textSize = 8f
        paint.isFakeBoldText = false
        canvas.drawText(
            "$credit  |  Verify settlement in official bank app.",
            32f,
            height - 20f,
            paint
        )
        canvas.drawText("Page $page", width - 66f, height - 20f, paint)
    }
}
