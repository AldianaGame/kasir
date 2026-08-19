package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.model.CategoryPerformance
import com.example.data.model.ExpenseEntity
import com.example.data.model.MonthlyFinanceSummary
import com.example.data.model.ProductSaleStat
import com.example.data.model.StoreProfile
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfReportExporter {

    private const val PAGE_WIDTH = 595 // A4 standard width in points (72 dpi)
    private const val PAGE_HEIGHT = 842 // A4 standard height in points (72 dpi)
    private const val MARGIN = 36f
    private const val CONTENT_WIDTH = PAGE_WIDTH - (MARGIN * 2)

    data class ReportData(
        val storeProfile: StoreProfile,
        val monthDisplay: String,
        val summary: MonthlyFinanceSummary,
        val expenses: List<ExpenseEntity>,
        val productStats: List<ProductSaleStat>,
        val categoryStats: List<CategoryPerformance>
    )

    fun generateMonthlyReportPdf(context: Context, data: ReportData): File? {
        val document = PdfDocument()

        try {
            val titlePaint = Paint().apply {
                isAntiAlias = true
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textSize = 16f
                color = Color.rgb(27, 27, 31)
            }

            val subtitlePaint = Paint().apply {
                isAntiAlias = true
                typeface = Typeface.DEFAULT
                textSize = 9f
                color = Color.rgb(80, 80, 85)
            }

            val sectionHeaderPaint = Paint().apply {
                isAntiAlias = true
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textSize = 11f
                color = Color.rgb(44, 44, 49)
            }

            val tableHeaderPaint = Paint().apply {
                isAntiAlias = true
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textSize = 8.5f
                color = Color.rgb(255, 255, 255)
            }

            val bodyPaint = Paint().apply {
                isAntiAlias = true
                typeface = Typeface.DEFAULT
                textSize = 8.5f
                color = Color.rgb(30, 30, 30)
            }

            val boldBodyPaint = Paint().apply {
                isAntiAlias = true
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textSize = 8.5f
                color = Color.rgb(30, 30, 30)
            }

            val bgPaint = Paint().apply {
                isAntiAlias = true
                style = Paint.Style.FILL
            }

            val borderPaint = Paint().apply {
                isAntiAlias = true
                style = Paint.Style.STROKE
                strokeWidth = 0.8f
                color = Color.rgb(220, 220, 225)
            }

            // ================= PAGE 1: Financial Overview & Expenses =================
            val pageInfo1 = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
            val page1 = document.startPage(pageInfo1)
            val canvas1: Canvas = page1.canvas

            var yPos = MARGIN + 10f

            // 1. Header Banner
            bgPaint.color = Color.rgb(240, 240, 245)
            canvas1.drawRoundRect(
                RectF(MARGIN, yPos, MARGIN + CONTENT_WIDTH, yPos + 65f),
                10f, 10f, bgPaint
            )

            canvas1.drawText(data.storeProfile.name.uppercase(), MARGIN + 16f, yPos + 22f, titlePaint)
            val storeMeta = buildString {
                if (data.storeProfile.tagline.isNotBlank()) append("${data.storeProfile.tagline} • ")
                if (data.storeProfile.address.isNotBlank()) append("${data.storeProfile.address} • ")
                if (data.storeProfile.phone.isNotBlank()) append("Telp: ${data.storeProfile.phone}")
            }.trim().removeSuffix("•")
            canvas1.drawText(if (storeMeta.isNotBlank()) storeMeta else "Laporan Resmi Toko", MARGIN + 16f, yPos + 38f, subtitlePaint)

            val currentDateStr = SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale("id", "ID")).format(Date())
            canvas1.drawText("Dicetak pada: $currentDateStr", MARGIN + 16f, yPos + 52f, subtitlePaint)

            yPos += 80f

            // 2. Report Period Title
            canvas1.drawText("LAPORAN KINERJA KEUANGAN BULANAN", MARGIN, yPos, sectionHeaderPaint)
            yPos += 14f
            subtitlePaint.textSize = 10f
            subtitlePaint.color = Color.rgb(75, 59, 204)
            canvas1.drawText("Periode: ${data.monthDisplay}", MARGIN, yPos, subtitlePaint)
            subtitlePaint.textSize = 9f
            subtitlePaint.color = Color.rgb(80, 80, 85)

            yPos += 20f

            // 3. Executive Financial Summary Cards (2x3 Grid)
            val cardW = (CONTENT_WIDTH - 12f) / 2f
            val cardH = 42f

            // Card 1: Total Omset
            drawKpiCard(canvas1, MARGIN, yPos, cardW, cardH, "Total Omset (Penjualan)", Formatters.formatRupiah(data.summary.omset), Color.rgb(238, 242, 255), Color.rgb(75, 59, 204))
            // Card 2: HPP (Modal Barang)
            drawKpiCard(canvas1, MARGIN + cardW + 12f, yPos, cardW, cardH, "HPP / Modal Barang", Formatters.formatRupiah(data.summary.hpp), Color.rgb(245, 245, 247), Color.rgb(60, 60, 65))
            yPos += cardH + 8f

            // Card 3: Laba Kotor (Gross Margin)
            val grossMarginText = "${Formatters.formatRupiah(data.summary.grossMargin)} (${Formatters.formatPercent(data.summary.grossMarginPercentage)})"
            drawKpiCard(canvas1, MARGIN, yPos, cardW, cardH, "Laba Kotor (Gross Margin)", grossMarginText, Color.rgb(236, 253, 245), Color.rgb(16, 185, 129))
            // Card 4: Total Biaya Operasional
            drawKpiCard(canvas1, MARGIN + cardW + 12f, yPos, cardW, cardH, "Pengeluaran Operasional", Formatters.formatRupiah(data.summary.totalExpenses), Color.rgb(254, 242, 242), Color.rgb(239, 68, 68))
            yPos += cardH + 8f

            // Card 5: Laba Bersih (Net Profit)
            val netColor = if (data.summary.netProfit >= 0) Color.rgb(16, 185, 129) else Color.rgb(239, 68, 68)
            val netBg = if (data.summary.netProfit >= 0) Color.rgb(236, 253, 245) else Color.rgb(254, 242, 242)
            val netProfitText = "${Formatters.formatRupiah(data.summary.netProfit)} (${Formatters.formatPercent(data.summary.netMarginPercentage)})"
            drawKpiCard(canvas1, MARGIN, yPos, cardW, cardH, "Laba Bersih (Net Profit)", netProfitText, netBg, netColor)
            // Card 6: Jumlah Transaksi & Rata-rata
            val ticketText = "${data.summary.totalTransactionsCount} Trx (Avg: ${Formatters.formatRupiah(data.summary.averageTicketSize)})"
            drawKpiCard(canvas1, MARGIN + cardW + 12f, yPos, cardW, cardH, "Total Transaksi Kasir", ticketText, Color.rgb(245, 245, 247), Color.rgb(60, 60, 65))
            yPos += cardH + 22f

            // 4. Section: Rincian Pengeluaran Operasional
            canvas1.drawText("RINCIAN PENGELUARAN OPERASIONAL BULAN INI", MARGIN, yPos, sectionHeaderPaint)
            yPos += 12f

            // Expenses Table Header
            bgPaint.color = Color.rgb(75, 59, 204)
            canvas1.drawRoundRect(RectF(MARGIN, yPos, MARGIN + CONTENT_WIDTH, yPos + 18f), 4f, 4f, bgPaint)
            canvas1.drawText("No", MARGIN + 6f, yPos + 12f, tableHeaderPaint)
            canvas1.drawText("Tanggal", MARGIN + 28f, yPos + 12f, tableHeaderPaint)
            canvas1.drawText("Kategori", MARGIN + 95f, yPos + 12f, tableHeaderPaint)
            canvas1.drawText("Keterangan Pengeluaran", MARGIN + 180f, yPos + 12f, tableHeaderPaint)
            canvas1.drawText("Jumlah (Rp)", MARGIN + CONTENT_WIDTH - 70f, yPos + 12f, tableHeaderPaint)
            yPos += 18f

            if (data.expenses.isEmpty()) {
                yPos += 16f
                canvas1.drawText("Tidak ada pengeluaran tercatat pada bulan ini.", MARGIN + 10f, yPos, subtitlePaint)
                yPos += 16f
            } else {
                val expenseDateFormat = SimpleDateFormat("dd/MM/yyyy", Locale("id", "ID"))
                data.expenses.take(15).forEachIndexed { idx, exp ->
                    if (idx % 2 == 1) {
                        bgPaint.color = Color.rgb(248, 248, 250)
                        canvas1.drawRect(RectF(MARGIN, yPos, MARGIN + CONTENT_WIDTH, yPos + 16f), bgPaint)
                    }
                    canvas1.drawText("${idx + 1}", MARGIN + 6f, yPos + 11f, bodyPaint)
                    canvas1.drawText(expenseDateFormat.format(Date(exp.timestamp)), MARGIN + 28f, yPos + 11f, bodyPaint)
                    canvas1.drawText(exp.category, MARGIN + 95f, yPos + 11f, bodyPaint)
                    val noteText = if (exp.title.length > 32) exp.title.take(30) + "..." else exp.title
                    canvas1.drawText(noteText, MARGIN + 180f, yPos + 11f, bodyPaint)
                    canvas1.drawText(Formatters.formatRupiah(exp.amount), MARGIN + CONTENT_WIDTH - 70f, yPos + 11f, boldBodyPaint)
                    yPos += 16f
                }
                if (data.expenses.size > 15) {
                    canvas1.drawText("... dan ${data.expenses.size - 15} transaksi pengeluaran lainnya.", MARGIN + 10f, yPos + 12f, subtitlePaint)
                    yPos += 16f
                }

                // Total Expense Row
                bgPaint.color = Color.rgb(254, 242, 242)
                canvas1.drawRoundRect(RectF(MARGIN, yPos, MARGIN + CONTENT_WIDTH, yPos + 18f), 4f, 4f, bgPaint)
                canvas1.drawText("TOTAL PENGELUARAN BULAN INI", MARGIN + 10f, yPos + 12f, boldBodyPaint)
                canvas1.drawText(Formatters.formatRupiah(data.summary.totalExpenses), MARGIN + CONTENT_WIDTH - 70f, yPos + 12f, boldBodyPaint)
                yPos += 24f
            }

            // Footer info on page 1
            val footerY = PAGE_HEIGHT - MARGIN
            canvas1.drawLine(MARGIN, footerY - 14f, MARGIN + CONTENT_WIDTH, footerY - 14f, borderPaint)
            canvas1.drawText("${data.storeProfile.name} • Laporan Keuangan", MARGIN, footerY, subtitlePaint)
            canvas1.drawText("Halaman 1 dari 2", MARGIN + CONTENT_WIDTH - 60f, footerY, subtitlePaint)

            document.finishPage(page1)

            // ================= PAGE 2: Product & Category Performance =================
            val pageInfo2 = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 2).create()
            val page2 = document.startPage(pageInfo2)
            val canvas2: Canvas = page2.canvas

            yPos = MARGIN + 15f

            // Top Header Mini
            canvas2.drawText("STATISTIK PENJUALAN PRODUK & KATEGORI", MARGIN, yPos, sectionHeaderPaint)
            yPos += 12f
            canvas2.drawText("Periode: ${data.monthDisplay} | ${data.storeProfile.name}", MARGIN, yPos, subtitlePaint)
            yPos += 20f

            // Product Sales Table
            canvas2.drawText("1. Kinerja Penjualan Barang Terlaris & Margin", MARGIN, yPos, sectionHeaderPaint)
            yPos += 12f

            bgPaint.color = Color.rgb(75, 59, 204)
            canvas2.drawRoundRect(RectF(MARGIN, yPos, MARGIN + CONTENT_WIDTH, yPos + 18f), 4f, 4f, bgPaint)
            canvas2.drawText("No", MARGIN + 6f, yPos + 12f, tableHeaderPaint)
            canvas2.drawText("Nama Produk", MARGIN + 28f, yPos + 12f, tableHeaderPaint)
            canvas2.drawText("Kategori", MARGIN + 170f, yPos + 12f, tableHeaderPaint)
            canvas2.drawText("Terjual", MARGIN + 250f, yPos + 12f, tableHeaderPaint)
            canvas2.drawText("Total Omset", MARGIN + 310f, yPos + 12f, tableHeaderPaint)
            canvas2.drawText("Laba Kotor (Rp)", MARGIN + 400f, yPos + 12f, tableHeaderPaint)
            canvas2.drawText("Margin %", MARGIN + CONTENT_WIDTH - 42f, yPos + 12f, tableHeaderPaint)
            yPos += 18f

            if (data.productStats.isEmpty()) {
                yPos += 16f
                canvas2.drawText("Belum ada penjualan barang pada periode ini.", MARGIN + 10f, yPos, subtitlePaint)
                yPos += 16f
            } else {
                data.productStats.take(18).forEachIndexed { idx, item ->
                    if (idx % 2 == 1) {
                        bgPaint.color = Color.rgb(248, 248, 250)
                        canvas2.drawRect(RectF(MARGIN, yPos, MARGIN + CONTENT_WIDTH, yPos + 15f), bgPaint)
                    }
                    canvas2.drawText("${idx + 1}", MARGIN + 6f, yPos + 11f, bodyPaint)
                    val pName = if (item.productName.length > 25) item.productName.take(23) + ".." else item.productName
                    canvas2.drawText(pName, MARGIN + 28f, yPos + 11f, bodyPaint)
                    canvas2.drawText(item.category.take(14), MARGIN + 170f, yPos + 11f, bodyPaint)
                    canvas2.drawText("${item.totalQtySold} pcs", MARGIN + 250f, yPos + 11f, bodyPaint)
                    canvas2.drawText(Formatters.formatRupiah(item.totalRevenue), MARGIN + 310f, yPos + 11f, bodyPaint)
                    canvas2.drawText(Formatters.formatRupiah(item.totalMargin), MARGIN + 400f, yPos + 11f, boldBodyPaint)
                    canvas2.drawText(Formatters.formatPercent(item.marginPercentage), MARGIN + CONTENT_WIDTH - 42f, yPos + 11f, bodyPaint)
                    yPos += 15f
                }
            }

            yPos += 15f

            // Category Summary Table
            canvas2.drawText("2. Kontribusi Penjualan per Kategori", MARGIN, yPos, sectionHeaderPaint)
            yPos += 12f

            bgPaint.color = Color.rgb(55, 65, 81)
            canvas2.drawRoundRect(RectF(MARGIN, yPos, MARGIN + CONTENT_WIDTH, yPos + 18f), 4f, 4f, bgPaint)
            canvas2.drawText("Kategori", MARGIN + 12f, yPos + 12f, tableHeaderPaint)
            canvas2.drawText("Item Terjual", MARGIN + 160f, yPos + 12f, tableHeaderPaint)
            canvas2.drawText("Omset Kategori", MARGIN + 280f, yPos + 12f, tableHeaderPaint)
            canvas2.drawText("Laba Kotor (Rp)", MARGIN + CONTENT_WIDTH - 90f, yPos + 12f, tableHeaderPaint)
            yPos += 18f

            if (data.categoryStats.isEmpty()) {
                yPos += 14f
                canvas2.drawText("Belum ada data kategori.", MARGIN + 10f, yPos, subtitlePaint)
                yPos += 14f
            } else {
                data.categoryStats.take(6).forEachIndexed { idx, cat ->
                    if (idx % 2 == 1) {
                        bgPaint.color = Color.rgb(248, 248, 250)
                        canvas2.drawRect(RectF(MARGIN, yPos, MARGIN + CONTENT_WIDTH, yPos + 15f), bgPaint)
                    }
                    canvas2.drawText(cat.category, MARGIN + 12f, yPos + 11f, bodyPaint)
                    canvas2.drawText("${cat.totalQtySold} pcs", MARGIN + 160f, yPos + 11f, bodyPaint)
                    canvas2.drawText(Formatters.formatRupiah(cat.totalRevenue), MARGIN + 280f, yPos + 11f, bodyPaint)
                    canvas2.drawText(Formatters.formatRupiah(cat.totalMargin), MARGIN + CONTENT_WIDTH - 90f, yPos + 11f, boldBodyPaint)
                    yPos += 15f
                }
            }

            // Signatures block at bottom of Page 2
            yPos = PAGE_HEIGHT - MARGIN - 75f
            val signWidth = 140f
            canvas2.drawText("Disiapkan Oleh:", MARGIN + 20f, yPos, subtitlePaint)
            canvas2.drawText("Disetujui / Pemilik Toko:", MARGIN + CONTENT_WIDTH - signWidth - 20f, yPos, subtitlePaint)
            yPos += 45f
            canvas2.drawLine(MARGIN + 10f, yPos, MARGIN + 10f + signWidth, yPos, borderPaint)
            canvas2.drawLine(MARGIN + CONTENT_WIDTH - signWidth - 30f, yPos, MARGIN + CONTENT_WIDTH - 30f, yPos, borderPaint)
            yPos += 12f
            canvas2.drawText("Kasir / Finance", MARGIN + 40f, yPos, subtitlePaint)
            canvas2.drawText(data.storeProfile.name, MARGIN + CONTENT_WIDTH - signWidth - 10f, yPos, subtitlePaint)

            // Footer info on page 2
            canvas2.drawLine(MARGIN, footerY - 14f, MARGIN + CONTENT_WIDTH, footerY - 14f, borderPaint)
            canvas2.drawText("${data.storeProfile.name} • Laporan Keuangan", MARGIN, footerY, subtitlePaint)
            canvas2.drawText("Halaman 2 dari 2", MARGIN + CONTENT_WIDTH - 60f, footerY, subtitlePaint)

            document.finishPage(page2)

            // Save PDF to reports directory
            val reportsDir = File(context.cacheDir, "reports").apply { if (!exists()) mkdirs() }
            val sanitizedMonth = data.monthDisplay.replace(" ", "_").replace("/", "-")
            val sanitizedStore = data.storeProfile.name.replace(" ", "_").take(15)
            val fileName = "Laporan_${sanitizedStore}_${sanitizedMonth}.pdf"
            val file = File(reportsDir, fileName)

            val outputStream = FileOutputStream(file)
            document.writeTo(outputStream)
            outputStream.flush()
            outputStream.close()

            return file
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        } finally {
            document.close()
        }
    }

    fun sharePdf(context: Context, file: File, title: String = "Bagikan Laporan PDF") {
        try {
            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, file.name)
                putExtra(Intent.EXTRA_TEXT, "Berikut terlampir ${file.name}")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooser = Intent.createChooser(shareIntent, title).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Gagal membagikan file PDF: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
        }
    }

    fun openPdf(context: Context, file: File) {
        try {
            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                file
            )

            val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            context.startActivity(viewIntent)
        } catch (e: Exception) {
            e.printStackTrace()
            // If no PDF reader app installed, fallback to share
            sharePdf(context, file, "Buka atau Bagikan Laporan PDF")
        }
    }

    private fun drawKpiCard(
        canvas: Canvas,
        x: Float,
        y: Float,
        w: Float,
        h: Float,
        title: String,
        value: String,
        bgColor: Int,
        textColor: Int
    ) {
        val bgPaint = Paint().apply {
            isAntiAlias = true
            style = Paint.Style.FILL
            color = bgColor
        }
        val borderPaint = Paint().apply {
            isAntiAlias = true
            style = Paint.Style.STROKE
            strokeWidth = 0.6f
            color = Color.rgb(225, 225, 230)
        }
        val titlePaint = Paint().apply {
            isAntiAlias = true
            typeface = Typeface.DEFAULT
            textSize = 7.5f
            color = Color.rgb(100, 100, 105)
        }
        val valuePaint = Paint().apply {
            isAntiAlias = true
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = 10.5f
            color = textColor
        }

        val rect = RectF(x, y, x + w, y + h)
        canvas.drawRoundRect(rect, 6f, 6f, bgPaint)
        canvas.drawRoundRect(rect, 6f, 6f, borderPaint)

        canvas.drawText(title, x + 8f, y + 15f, titlePaint)
        canvas.drawText(value, x + 8f, y + 32f, valuePaint)
    }
}
