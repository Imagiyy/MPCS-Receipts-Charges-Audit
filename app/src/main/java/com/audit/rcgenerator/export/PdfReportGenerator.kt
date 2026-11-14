package com.audit.rcgenerator.export

import android.content.Context
import android.graphics.*
import android.graphics.pdf.PdfDocument
import com.audit.rcgenerator.domain.engine.CalculationEngine
import com.audit.rcgenerator.domain.engine.ValidationEngine
import com.audit.rcgenerator.domain.model.AppLanguage
import com.audit.rcgenerator.domain.model.AuditStatus
import com.audit.rcgenerator.domain.model.ItemizedScheduleReport
import com.audit.rcgenerator.domain.model.MoneyUtils
import com.audit.rcgenerator.domain.model.RCStatementLine
import com.audit.rcgenerator.domain.model.ScheduleReport
import java.io.File
import java.io.FileOutputStream

class PdfReportGenerator(private val context: Context) {

    private val typeface: Typeface by lazy {
        try {
            Typeface.createFromAsset(context.assets, "fonts/NotoSansTamil.ttf")
        } catch (_: Exception) {
            Typeface.DEFAULT
        }
    }

    private val boldTypeface: Typeface by lazy {
        Typeface.create(typeface, Typeface.BOLD)
    }

    fun generatePdf(
        calcResult: CalculationEngine.CalculationResult,
        validation: ValidationEngine.ValidationSummary,
        observations: List<com.audit.rcgenerator.domain.model.AuditObservation>,
        language: AppLanguage = AppLanguage.TAMIL
    ): File {
        val pdfDocument = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val totalPages = 5
        val isEn = language == AppLanguage.ENGLISH

        // Paint setup
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = this@PdfReportGenerator.typeface
        }
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CCCCCC")
            strokeWidth = 0.8f
            style = Paint.Style.STROKE
        }

        // ================= PAGE 1: R&C STATEMENT =================
        val pageInfo1 = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page1 = pdfDocument.startPage(pageInfo1)
        val canvas1 = page1.canvas

        drawPageHeader(
            canvas1,
            calcResult.statement.societyProfile.societyNameTa,
            calcResult.statement.societyProfile.societyNameEn,
            if (isEn) "Receipts & Charges Audit Statement" else "வரவு செலவு கணக்கு அறிக்கை (Receipts & Charges Audit Statement)",
            "${calcResult.statement.societyProfile.financialYear} (Comparative: ${calcResult.statement.societyProfile.previousFinancialYear})",
            paint
        )

        var y = 85f
        paint.textSize = 8.5f

        val leftX = 20f
        val leftW = 270f
        val rightX = 305f
        val rightW = 270f

        paint.typeface = boldTypeface
        paint.color = Color.parseColor("#1B5E20")
        canvas1.drawText(if (isEn) "RECEIPTS (வரவுகள்)" else "வரவுகள் (RECEIPTS)", leftX, y, paint)
        canvas1.drawText(if (isEn) "PAYMENTS / CHARGES (வழங்கல்கள்)" else "வழங்கல்கள் / செலவுகள் (PAYMENTS)", rightX, y, paint)
        y += 12f

        val recLines = calcResult.statement.receiptsLines
        val payLines = calcResult.statement.paymentsLines
        val rowH = 14f

        val curYRec = drawRcTable(canvas1, leftX, leftW, y, recLines, paint, linePaint, rowH, isEn)
        val curYPay = drawRcTable(canvas1, rightX, rightW, y, payLines, paint, linePaint, rowH, isEn)
        val bottomY = maxOf(curYRec, curYPay) + 5f

        drawSummaryBox(
            canvas1, leftX, leftW, bottomY,
            if (isEn) "Total Receipts" else "மொத்த வரவு (Total Receipts)", calcResult.statement.totalReceiptsCurrent, calcResult.statement.totalReceiptsPrevious,
            if (isEn) "Opening Balance" else "தொடக்க இருப்பு (Opening Balance)", calcResult.statement.openingBalanceCurrent, calcResult.statement.openingBalancePrevious,
            if (isEn) "Grand Total Receipts" else "மொத்தம் (Grand Total Receipts)", calcResult.statement.grandTotalReceiptsCurrent, calcResult.statement.grandTotalReceiptsPrevious,
            paint, linePaint, isEn
        )

        drawSummaryBox(
            canvas1, rightX, rightW, bottomY,
            if (isEn) "Total Payments" else "மொத்த செலவு (Total Payments)", calcResult.statement.totalPaymentsCurrent, calcResult.statement.totalPaymentsPrevious,
            if (isEn) "Closing Balance" else "இறுதி இருப்பு (Closing Balance)", calcResult.statement.closingBalanceCurrent, calcResult.statement.closingBalancePrevious,
            if (isEn) "Grand Total Payments" else "மொத்தம் (Grand Total Payments)", calcResult.statement.grandTotalPaymentsCurrent, calcResult.statement.grandTotalPaymentsPrevious,
            paint, linePaint, isEn
        )

        val stampY = bottomY + 68f
        paint.typeface = boldTypeface
        paint.textSize = 9f
        if (calcResult.statement.isBalanced) {
            paint.color = Color.parseColor("#2E7D32")
            canvas1.drawText(
                if (isEn) "✓ BALANCED: Total Receipts + Opening = Total Payments + Closing (₹ ${calcResult.statement.grandTotalReceiptsCurrent})"
                else "✓ சமநிலை சரிபார்க்கப்பட்டது: வரவுகள் + தொடக்க இருப்பு = செலவுகள் + இறுதி இருப்பு (BALANCED: ₹ ${calcResult.statement.grandTotalReceiptsCurrent})",
                leftX, stampY, paint
            )
        } else {
            paint.color = Color.RED
            canvas1.drawText("✗ சமநிலை இல்லை! வித்தியாசம் (UNBALANCED): ₹ ${calcResult.statement.balanceDifference}", leftX, stampY, paint)
        }

        drawPageFooter(canvas1, 1, totalPages, paint)
        pdfDocument.finishPage(page1)

        // ================= PAGE 2: SCHEDULES 5 & 6 (DEBTORS & CREDITORS) =================
        val pageInfo2 = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 2).create()
        val page2 = pdfDocument.startPage(pageInfo2)
        val canvas2 = page2.canvas

        drawPageHeader(canvas2, calcResult.statement.societyProfile.societyNameTa, calcResult.statement.societyProfile.societyNameEn, if (isEn) "Schedules 5 & 6: Debtors & Creditors Roll-Forward" else "அட்டவணை 5 & 6: நிலுவைகள் அறிக்கை (Sundry Schedules)", calcResult.statement.societyProfile.financialYear, paint)

        var y2 = 85f
        y2 = drawScheduleTable(canvas2, 20f, 555f, y2, calcResult.debtorsSchedule, paint, linePaint, isEn)
        y2 += 20f
        drawScheduleTable(canvas2, 20f, 555f, y2, calcResult.creditorsSchedule, paint, linePaint, isEn)

        drawPageFooter(canvas2, 2, totalPages, paint)
        pdfDocument.finishPage(page2)

        // ================= PAGE 3: SCHEDULES 1, 8 & 9 (MISC INCOME, TRADE & E&C) =================
        val pageInfo3 = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 3).create()
        val page3 = pdfDocument.startPage(pageInfo3)
        val canvas3 = page3.canvas

        drawPageHeader(canvas3, calcResult.statement.societyProfile.societyNameTa, calcResult.statement.societyProfile.societyNameEn, if (isEn) "Supporting Schedules 1, 8 & 9 (Income & Expenditure Details)" else "துணை அட்டவணைகள் 1, 8 & 9 (வருவாய் & செலவுகள் விவரம்)", calcResult.statement.societyProfile.financialYear, paint)

        var y3 = 85f
        y3 = drawItemizedSchedule(canvas3, 20f, 555f, y3, calcResult.miscIncomeSchedule, paint, linePaint, isEn)
        y3 += 16f
        y3 = drawItemizedSchedule(canvas3, 20f, 555f, y3, calcResult.tradeExpensesSchedule, paint, linePaint, isEn)
        y3 += 16f
        drawItemizedSchedule(canvas3, 20f, 555f, y3, calcResult.ecExpensesSchedule, paint, linePaint, isEn)

        drawPageFooter(canvas3, 3, totalPages, paint)
        pdfDocument.finishPage(page3)

        // ================= PAGE 4: UNION, MILK & BANK RECONCILIATION =================
        val pageInfo4 = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 4).create()
        val page4 = pdfDocument.startPage(pageInfo4)
        val canvas4 = page4.canvas

        drawPageHeader(canvas4, calcResult.statement.societyProfile.societyNameTa, calcResult.statement.societyProfile.societyNameEn, if (isEn) "Reconciliation Statements" else "ஒப்புரவு அறிக்கைகள் (Reconciliation Statements)", calcResult.statement.societyProfile.financialYear, paint)

        var y4 = 85f
        y4 = drawUnionStatement(canvas4, 20f, 555f, y4, calcResult.unionAccountStatement, paint, linePaint, isEn)
        y4 += 15f
        y4 = drawMilkStatement(canvas4, 20f, 555f, y4, calcResult.milkReconciliation, paint, linePaint, isEn)
        y4 += 15f
        drawBankTieOutStatement(canvas4, 20f, 555f, y4, calcResult.bankReconciliation, calcResult.cashBookSummary, calcResult.cashAndBankTieOut, paint, linePaint, isEn)

        drawPageFooter(canvas4, 4, totalPages, paint)
        pdfDocument.finishPage(page4)

        // ================= PAGE 5: AUDIT CHECKS & SIGNATURES =================
        val pageInfo5 = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 5).create()
        val page5 = pdfDocument.startPage(pageInfo5)
        val canvas5 = page5.canvas

        drawPageHeader(canvas5, calcResult.statement.societyProfile.societyNameTa, calcResult.statement.societyProfile.societyNameEn, if (isEn) "Audit Verification Checks & Signatures" else "தணிக்கை சோதனைகள் மற்றும் சான்றொப்பம் (Audit Report & Signatures)", calcResult.statement.societyProfile.financialYear, paint)

        var y5 = 85f
        paint.typeface = boldTypeface
        paint.textSize = 10f
        paint.color = Color.parseColor("#1B5E20")
        canvas5.drawText(if (isEn) "Automated Audit Verification Checks" else "தானியங்கி தணிக்கை சோதனைகள் (Automated Audit Verification Checks)", 20f, y5, paint)
        y5 += 14f

        paint.textSize = 8f
        for (check in validation.results) {
            val statusColor = when (check.status) {
                AuditStatus.PASS -> Color.parseColor("#2E7D32")
                AuditStatus.WARNING -> Color.parseColor("#E65100")
                AuditStatus.FAIL -> Color.RED
            }
            paint.typeface = boldTypeface
            paint.color = statusColor
            val badge = "[${check.status.name}]"
            canvas5.drawText(badge, 20f, y5, paint)

            paint.typeface = boldTypeface
            paint.color = Color.BLACK
            canvas5.drawText("Rule ${check.ruleNumber}: ${if (isEn) check.ruleNameEn else check.ruleNameTa}", 65f, y5, paint)
            y5 += 11f

            paint.typeface = typeface
            paint.color = Color.DKGRAY
            canvas5.drawText(if (isEn) check.detailsEn else check.detailsTa, 65f, y5, paint)
            y5 += 13f
        }

        // Observations Section
        y5 += 8f
        paint.typeface = boldTypeface
        paint.textSize = 10f
        paint.color = Color.parseColor("#1B5E20")
        canvas5.drawText(if (isEn) "Auditor's Observations" else "தணிக்கையாளர் குறிப்புகள் (Auditor's Observations)", 20f, y5, paint)
        y5 += 13f

        paint.textSize = 8f
        for (obs in observations) {
            paint.typeface = boldTypeface
            paint.color = Color.BLACK
            canvas5.drawText("${obs.sNo}. ${if (isEn) obs.observationEn else obs.observationTa}", 20f, y5, paint)
            y5 += 11f
            paint.typeface = typeface
            paint.color = Color.DKGRAY
            canvas5.drawText("   Remark: ${if (isEn) obs.auditorRemarkEn else obs.auditorRemarkTa}", 20f, y5, paint)
            y5 += 12f
        }

        // Signature Blocks
        val sigY = 750f
        drawSignatureBlocks(canvas5, sigY, calcResult.statement.societyProfile, paint, linePaint, isEn)

        drawPageFooter(canvas5, 5, totalPages, paint)
        pdfDocument.finishPage(page5)

        // Write to File
        val reportsDir = File(context.filesDir, "reports")
        if (!reportsDir.exists()) reportsDir.mkdirs()
        val outputFile = File(reportsDir, "RC_Statement_${calcResult.statement.societyProfile.societyCode.replace(" ", "_")}_${calcResult.statement.societyProfile.financialYear.replace("-", "_")}.pdf")

        FileOutputStream(outputFile).use { fos ->
            pdfDocument.writeTo(fos)
        }
        pdfDocument.close()

        return outputFile
    }

    private fun drawPageHeader(
        canvas: Canvas,
        societyTa: String,
        societyEn: String,
        reportTitle: String,
        yearInfo: String,
        paint: Paint
    ) {
        val centerX = 297.5f
        paint.textAlign = Paint.Align.CENTER

        paint.typeface = boldTypeface
        paint.textSize = 12f
        paint.color = Color.parseColor("#1B5E20")
        canvas.drawText(societyTa, centerX, 25f, paint)

        paint.textSize = 9.5f
        paint.color = Color.parseColor("#333333")
        canvas.drawText(societyEn, centerX, 38f, paint)

        paint.textSize = 9f
        paint.color = Color.parseColor("#0D47A1")
        canvas.drawText(reportTitle, centerX, 51f, paint)

        paint.typeface = typeface
        paint.textSize = 8f
        paint.color = Color.DKGRAY
        canvas.drawText(yearInfo, centerX, 63f, paint)

        val dividerPaint = Paint().apply {
            color = Color.parseColor("#1B5E20")
            strokeWidth = 1.2f
        }
        canvas.drawLine(20f, 70f, 575f, 70f, dividerPaint)
        paint.textAlign = Paint.Align.LEFT
    }

    private fun drawRcTable(
        canvas: Canvas,
        startX: Float,
        width: Float,
        startY: Float,
        lines: List<RCStatementLine>,
        paint: Paint,
        linePaint: Paint,
        rowH: Float,
        isEn: Boolean
    ): Float {
        var curY = startY

        val bgPaint = Paint().apply {
            color = Color.parseColor("#E8F5E9")
            style = Paint.Style.FILL
        }
        canvas.drawRect(startX, curY - 10f, startX + width, curY + 4f, bgPaint)
        canvas.drawRect(startX, curY - 10f, startX + width, curY + 4f, linePaint)

        paint.typeface = boldTypeface
        paint.textSize = 7.5f
        paint.color = Color.parseColor("#1B5E20")
        canvas.drawText(if (isEn) "No" else "வ.எ", startX + 2f, curY, paint)
        canvas.drawText("LF", startX + 20f, curY, paint)
        canvas.drawText(if (isEn) "Particulars" else "விவரம்", startX + 36f, curY, paint)
        canvas.drawText("Sch", startX + 160f, curY, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText(if (isEn) "Current" else "நடப்பு", startX + 218f, curY, paint)
        canvas.drawText(if (isEn) "Previous" else "கடந்த", startX + width - 2f, curY, paint)
        paint.textAlign = Paint.Align.LEFT

        curY += rowH

        for (line in lines) {
            if (line.isHeader) {
                val headerBg = Paint().apply { color = Color.parseColor("#F1F8E9"); style = Paint.Style.FILL }
                canvas.drawRect(startX, curY - 10f, startX + width, curY + 3f, headerBg)
                paint.typeface = boldTypeface
                paint.color = Color.parseColor("#2E7D32")
                paint.textSize = 7.5f
                canvas.drawText("${line.sNo}. ${if (isEn) line.particularsEn else line.particularsTa}", startX + 4f, curY, paint)
            } else {
                paint.typeface = typeface
                paint.color = Color.BLACK
                paint.textSize = 7.5f
                canvas.drawText(line.sNo, startX + 2f, curY, paint)
                paint.color = Color.DKGRAY
                canvas.drawText(line.ledgerFolio, startX + 20f, curY, paint)
                paint.color = Color.BLACK
                val particular = if (isEn) line.particularsEn else line.particularsTa
                canvas.drawText(if (particular.length > 24) particular.take(23) + "…" else particular, startX + 36f, curY, paint)
                paint.color = Color.GRAY
                canvas.drawText(line.scheduleNo, startX + 160f, curY, paint)

                paint.color = Color.BLACK
                paint.typeface = boldTypeface
                paint.textAlign = Paint.Align.RIGHT
                canvas.drawText(line.currentYearAmount, startX + 218f, curY, paint)
                paint.color = Color.DKGRAY
                paint.typeface = typeface
                canvas.drawText(line.previousYearAmount, startX + width - 2f, curY, paint)
                paint.textAlign = Paint.Align.LEFT
            }
            canvas.drawLine(startX, curY + 3f, startX + width, curY + 3f, linePaint)
            curY += rowH
        }

        return curY
    }

    private fun drawSummaryBox(
        canvas: Canvas,
        startX: Float,
        width: Float,
        startY: Float,
        lbl1: String, val1Cur: String, val1Prev: String,
        lbl2: String, val2Cur: String, val2Prev: String,
        lbl3: String, val3Cur: String, val3Prev: String,
        paint: Paint,
        linePaint: Paint,
        isEn: Boolean
    ) {
        val boxH = 55f
        val bgPaint = Paint().apply {
            color = Color.parseColor("#F9FBE7")
            style = Paint.Style.FILL
        }
        canvas.drawRect(startX, startY, startX + width, startY + boxH, bgPaint)
        canvas.drawRect(startX, startY, startX + width, startY + boxH, linePaint)

        var y = startY + 14f
        paint.textSize = 7.5f

        // Line 1: Total
        paint.typeface = boldTypeface
        paint.color = Color.BLACK
        canvas.drawText(lbl1, startX + 6f, y, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText(val1Cur, startX + 218f, y, paint)
        paint.color = Color.DKGRAY
        canvas.drawText(val1Prev, startX + width - 6f, y, paint)
        paint.textAlign = Paint.Align.LEFT

        // Line 2: Balance
        y += 14f
        paint.color = Color.BLACK
        canvas.drawText(lbl2, startX + 6f, y, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText(val2Cur, startX + 218f, y, paint)
        paint.color = Color.DKGRAY
        canvas.drawText(val2Prev, startX + width - 6f, y, paint)
        paint.textAlign = Paint.Align.LEFT

        // Line 3: Grand Total
        y += 16f
        paint.color = Color.parseColor("#1B5E20")
        canvas.drawText(lbl3, startX + 6f, y, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText(val3Cur, startX + 218f, y, paint)
        paint.color = Color.parseColor("#333333")
        canvas.drawText(val3Prev, startX + width - 6f, y, paint)
        paint.textAlign = Paint.Align.LEFT
    }

    private fun drawScheduleTable(
        canvas: Canvas,
        startX: Float,
        width: Float,
        startY: Float,
        schedule: ScheduleReport,
        paint: Paint,
        linePaint: Paint,
        isEn: Boolean
    ): Float {
        var y = startY
        paint.typeface = boldTypeface
        paint.textSize = 9.5f
        paint.color = Color.parseColor("#1B5E20")
        canvas.drawText("${schedule.scheduleNumber}: ${if (isEn) schedule.titleEn else schedule.titleTa}", startX, y, paint)
        y += 12f

        val headerBg = Paint().apply { color = Color.parseColor("#E8F5E9"); style = Paint.Style.FILL }
        canvas.drawRect(startX, y - 9f, startX + width, y + 4f, headerBg)
        canvas.drawRect(startX, y - 9f, startX + width, y + 4f, linePaint)

        paint.textSize = 8f
        paint.color = Color.parseColor("#1B5E20")
        canvas.drawText(if (isEn) "Head" else "கணக்கு தலைப்பு", startX + 4f, y, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText(if (isEn) "Opening" else "தொடக்க இருப்பு", startX + 220f, y, paint)
        canvas.drawText(if (isEn) "Additions" else "அதிகரிப்பு", startX + 330f, y, paint)
        canvas.drawText(if (isEn) "Collections" else "வசூல்/குறைவு", startX + 440f, y, paint)
        canvas.drawText(if (isEn) "Closing" else "இறுதி இருப்பு", startX + width - 4f, y, paint)
        paint.textAlign = Paint.Align.LEFT

        y += 13f

        for (row in schedule.rows) {
            paint.typeface = typeface
            paint.color = Color.BLACK
            paint.textSize = 7.5f
            val name = if (isEn) row.nameEn else row.nameTa
            canvas.drawText(if (name.length > 30) name.take(29) + "…" else name, startX + 4f, y, paint)

            paint.textAlign = Paint.Align.RIGHT
            canvas.drawText(row.openingBalance, startX + 220f, y, paint)
            canvas.drawText(row.additions, startX + 330f, y, paint)
            canvas.drawText(row.deductions, startX + 440f, y, paint)
            paint.typeface = boldTypeface
            paint.color = Color.parseColor("#1B5E20")
            canvas.drawText(row.closingBalance, startX + width - 4f, y, paint)
            paint.textAlign = Paint.Align.LEFT

            canvas.drawLine(startX, y + 3f, startX + width, y + 3f, linePaint)
            y += 13f
        }

        // Schedule Total Row
        val totalBg = Paint().apply { color = Color.parseColor("#F9FBE7"); style = Paint.Style.FILL }
        canvas.drawRect(startX, y - 9f, startX + width, y + 4f, totalBg)
        canvas.drawRect(startX, y - 9f, startX + width, y + 4f, linePaint)

        paint.typeface = boldTypeface
        paint.textSize = 8f
        paint.color = Color.BLACK
        canvas.drawText(if (isEn) "Total:" else "மொத்தம்:", startX + 4f, y, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText(schedule.totalOpening, startX + 220f, y, paint)
        canvas.drawText(schedule.totalAdditions, startX + 330f, y, paint)
        canvas.drawText(schedule.totalDeductions, startX + 440f, y, paint)
        paint.color = Color.parseColor("#1B5E20")
        canvas.drawText(schedule.totalClosing, startX + width - 4f, y, paint)
        paint.textAlign = Paint.Align.LEFT

        return y + 10f
    }

    private fun drawItemizedSchedule(
        canvas: Canvas,
        startX: Float,
        width: Float,
        startY: Float,
        schedule: ItemizedScheduleReport,
        paint: Paint,
        linePaint: Paint,
        isEn: Boolean
    ): Float {
        var y = startY
        paint.typeface = boldTypeface
        paint.textSize = 9.5f
        paint.color = Color.parseColor("#1B5E20")
        canvas.drawText("${schedule.scheduleNumber}: ${if (isEn) schedule.titleEn else schedule.titleTa}", startX, y, paint)
        y += 12f

        val headerBg = Paint().apply { color = Color.parseColor("#E8F5E9"); style = Paint.Style.FILL }
        canvas.drawRect(startX, y - 9f, startX + width, y + 4f, headerBg)
        canvas.drawRect(startX, y - 9f, startX + width, y + 4f, linePaint)

        paint.textSize = 8f
        paint.color = Color.parseColor("#1B5E20")
        canvas.drawText(if (isEn) "S.No" else "வ.எண்", startX + 4f, y, paint)
        canvas.drawText(if (isEn) "Particulars (Account Head)" else "விவரம் (கணக்கு தலைப்பு)", startX + 40f, y, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText(if (isEn) "Amount (₹)" else "தொகை (₹)", startX + width - 6f, y, paint)
        paint.textAlign = Paint.Align.LEFT
        y += 13f

        for (row in schedule.rows) {
            paint.typeface = typeface
            paint.color = Color.BLACK
            paint.textSize = 7.5f
            canvas.drawText(row.sNo, startX + 4f, y, paint)
            val name = if (isEn) row.nameEn else row.nameTa
            canvas.drawText(if (name.length > 55) name.take(54) + "…" else name, startX + 40f, y, paint)
            paint.typeface = boldTypeface
            paint.textAlign = Paint.Align.RIGHT
            canvas.drawText(row.amount, startX + width - 6f, y, paint)
            paint.textAlign = Paint.Align.LEFT

            canvas.drawLine(startX, y + 3f, startX + width, y + 3f, linePaint)
            y += 13f
        }

        // Total
        val totalBg = Paint().apply { color = Color.parseColor("#F9FBE7"); style = Paint.Style.FILL }
        canvas.drawRect(startX, y - 9f, startX + width, y + 4f, totalBg)
        canvas.drawRect(startX, y - 9f, startX + width, y + 4f, linePaint)
        paint.typeface = boldTypeface
        paint.textSize = 8f
        paint.color = Color.BLACK
        canvas.drawText(if (isEn) "Total Schedule Amount:" else "மொத்த அட்டவணைத் தொகை:", startX + 40f, y, paint)
        paint.color = Color.parseColor("#1B5E20")
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText("₹ ${schedule.totalAmount}", startX + width - 6f, y, paint)
        paint.textAlign = Paint.Align.LEFT

        return y + 8f
    }

    private fun drawUnionStatement(
        canvas: Canvas,
        startX: Float,
        width: Float,
        startY: Float,
        union: CalculationEngine.UnionAccountSummary,
        paint: Paint,
        linePaint: Paint,
        isEn: Boolean
    ): Float {
        var y = startY
        paint.typeface = boldTypeface
        paint.textSize = 10f
        paint.color = Color.parseColor("#1B5E20")
        canvas.drawText(if (isEn) "1. Union Account & Bank Realization" else "1. ஒன்றியக் கணக்கு மற்றும் பிடித்தங்கள் அறிக்கை (Union Account)", startX, y, paint)
        y += 14f

        val boxH = 92f
        val bgPaint = Paint().apply {
            color = Color.parseColor("#FAFAFA")
            style = Paint.Style.FILL
        }
        canvas.drawRect(startX, y, startX + width, y + boxH, bgPaint)
        canvas.drawRect(startX, y, startX + width, y + boxH, linePaint)

        y += 14f
        paint.textSize = 7.5f
        paint.typeface = typeface
        paint.color = Color.BLACK

        drawTwoColRow(canvas, startX + 10f, width - 20f, y, "Section B: Prev_Gross - Deductions = Prev_Net:", "₹ ${MoneyUtils.format(union.prevGross)} - ₹ ${MoneyUtils.format(union.prevDeductionsTotal)} = ₹ ${MoneyUtils.format(union.prevNet)}", paint)
        y += 13f
        drawTwoColRow(canvas, startX + 10f, width - 20f, y, "Section C: Curr_Gross - Deductions = Curr_Net:", "₹ ${MoneyUtils.format(union.currGross)} - ₹ ${MoneyUtils.format(union.currDeductionsTotal)} = ₹ ${MoneyUtils.format(union.currNet)}", paint)
        y += 13f
        drawTwoColRow(canvas, startX + 10f, width - 20f, y, "Section D: Closing_Gross_Due - Deductions = Closing_Net:", "₹ ${MoneyUtils.format(union.closingGrossDue)} - ₹ ${MoneyUtils.format(union.closingDeductionsTotal)} = ₹ ${MoneyUtils.format(union.closingNetReceivable)}", paint)
        y += 13f
        paint.typeface = boldTypeface
        paint.color = Color.parseColor("#1B5E20")
        drawTwoColRow(canvas, startX + 10f, width - 20f, y, "Expected_Bank_Receipt = Prev_Net + Curr_Net - Closing_Net:", "₹ ${MoneyUtils.format(union.expectedBankReceipt)}", paint)
        y += 13f
        paint.typeface = typeface
        paint.color = Color.BLACK
        drawTwoColRow(canvas, startX + 10f, width - 20f, y, "Actual Bank Received / Variance:", "Actual: ₹ ${MoneyUtils.format(union.actualBankReceived)} | Variance: ₹ ${MoneyUtils.format(union.variance)}", paint)

        return y + 10f
    }

    private fun drawMilkStatement(
        canvas: Canvas,
        startX: Float,
        width: Float,
        startY: Float,
        milk: CalculationEngine.MilkReconciliationSummary,
        paint: Paint,
        linePaint: Paint,
        isEn: Boolean
    ): Float {
        var y = startY
        paint.typeface = boldTypeface
        paint.textSize = 10f
        paint.color = Color.parseColor("#1B5E20")
        canvas.drawText(if (isEn) "2. Milk Quantity & Value Statement" else "2. பால் அளவு மற்றும் மதிப்பு ஒப்புரவு அறிக்கை (Milk Reconciliation)", startX, y, paint)
        y += 14f

        val boxH = 80f
        val bgPaint = Paint().apply {
            color = Color.parseColor("#FAFAFA")
            style = Paint.Style.FILL
        }
        canvas.drawRect(startX, y, startX + width, y + boxH, bgPaint)
        canvas.drawRect(startX, y, startX + width, y + boxH, linePaint)

        y += 14f
        paint.textSize = 7.5f
        paint.typeface = typeface
        paint.color = Color.BLACK

        drawTwoColRow(canvas, startX + 10f, width - 20f, y, "Milk Purchase:", "${MoneyUtils.formatLitres(milk.purchaseLitres)} L  |  ₹ ${MoneyUtils.format(milk.purchaseAmount)} (Avg: ₹ ${milk.averagePurchaseRate}/L)", paint)
        y += 13f
        drawTwoColRow(canvas, startX + 10f, width - 20f, y, "Union Sale + Local Sale + Free Milk:", "${MoneyUtils.formatLitres(milk.unionSaleLitres)} L + ${MoneyUtils.formatLitres(milk.localSaleLitres)} L + ${MoneyUtils.formatLitres(milk.freeMilkLitres)} L", paint)
        y += 13f
        drawTwoColRow(canvas, startX + 10f, width - 20f, y, "Total Disposal Litres:", "${MoneyUtils.formatLitres(milk.totalDisposalLitres)} L", paint)
        y += 14f
        paint.typeface = boldTypeface
        paint.color = if (milk.isShortage) Color.parseColor("#C62828") else Color.parseColor("#2E7D32")
        val statusText = if (milk.isShortage) "Milk Shortage Recoverable" else "Milk Excess"
        drawTwoColRow(canvas, startX + 10f, width - 20f, y, "$statusText:", "${MoneyUtils.formatLitres(milk.shortageLitres.abs())} L  |  Valuation: ₹ ${MoneyUtils.format(milk.shortageAmount)}", paint)

        return y + 10f
    }

    private fun drawBankTieOutStatement(
        canvas: Canvas,
        startX: Float,
        width: Float,
        startY: Float,
        bank: CalculationEngine.BankReconciliationSummary,
        cash: CalculationEngine.CashBookSummary,
        tieOut: CalculationEngine.CashBankTieOutSummary,
        paint: Paint,
        linePaint: Paint,
        isEn: Boolean
    ) {
        var y = startY
        paint.typeface = boldTypeface
        paint.textSize = 10f
        paint.color = Color.parseColor("#1B5E20")
        canvas.drawText(if (isEn) "3. Bank Reconciliation & Cash Tie-out" else "3. வங்கி மற்றும் ரொக்க இருப்பு ஒப்புரவு (Bank Reconciliation & Cash Tie-out)", startX, y, paint)
        y += 14f

        val boxH = 92f
        val bgPaint = Paint().apply {
            color = Color.parseColor("#FAFAFA")
            style = Paint.Style.FILL
        }
        canvas.drawRect(startX, y, startX + width, y + boxH, bgPaint)
        canvas.drawRect(startX, y, startX + width, y + boxH, linePaint)

        y += 14f
        paint.textSize = 7.5f
        paint.typeface = typeface
        paint.color = Color.BLACK

        drawTwoColRow(canvas, startX + 10f, width - 20f, y, "Bank Account: o/b + Credits - Debits = Calculated C/B:", "₹ ${MoneyUtils.format(bank.openingPassBook)} + ₹ ${MoneyUtils.format(bank.totalBankCredits)} - ₹ ${MoneyUtils.format(bank.totalBankDebits)} = ₹ ${MoneyUtils.format(bank.calculatedClosing)}", paint)
        y += 13f
        drawTwoColRow(canvas, startX + 10f, width - 20f, y, "Bank Pass Book Closing Balance / Diff:", "Pass Book: ₹ ${MoneyUtils.format(bank.passBookClosing)}  |  Diff: ₹ ${MoneyUtils.format(bank.difference)}", paint)
        y += 13f
        drawTwoColRow(canvas, startX + 10f, width - 20f, y, "Cash Book: o/b + Inflows - Outflows = Cash C/B:", "₹ ${MoneyUtils.format(cash.openingCash)} + ₹ ${MoneyUtils.format(cash.cashInflows)} - ₹ ${MoneyUtils.format(cash.cashOutflows)} = ₹ ${MoneyUtils.format(cash.calculatedClosing)}", paint)
        y += 13f
        drawTwoColRow(canvas, startX + 10f, width - 20f, y, "Physical Total (Bank Pass Book + Cash in Hand):", "₹ ${MoneyUtils.format(tieOut.physicalTotalClosing)}", paint)
        y += 14f

        paint.typeface = boldTypeface
        val isZeroDiff = tieOut.unreconciledDifference.compareTo(java.math.BigDecimal.ZERO) == 0
        paint.color = if (isZeroDiff) Color.parseColor("#2E7D32") else Color.RED
        val diffLabel = if (isZeroDiff) "✓ Unreconciled Tie-out Difference: ₹ 0.00 (PERFECT TIE-OUT)" else "✗ Unreconciled Difference: ₹ ${MoneyUtils.format(tieOut.unreconciledDifference)}"
        drawTwoColRow(canvas, startX + 10f, width - 20f, y, diffLabel, "R&C C/B: ₹ ${MoneyUtils.format(tieOut.rcClosingBalance)}", paint)
    }

    private fun drawTwoColRow(canvas: Canvas, x: Float, width: Float, y: Float, label: String, value: String, paint: Paint) {
        canvas.drawText(label, x, y, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText(value, x + width, y, paint)
        paint.textAlign = Paint.Align.LEFT
    }

    private fun drawSignatureBlocks(canvas: Canvas, y: Float, profile: com.audit.rcgenerator.domain.model.SocietyProfile, paint: Paint, linePaint: Paint, isEn: Boolean) {
        paint.typeface = boldTypeface
        paint.textSize = 8.5f
        paint.color = Color.parseColor("#333333")

        val col1 = 40f
        val col2 = 230f
        val col3 = 410f

        canvas.drawLine(col1, y, col1 + 130f, y, linePaint)
        canvas.drawLine(col2, y, col2 + 130f, y, linePaint)
        canvas.drawLine(col3, y, col3 + 130f, y, linePaint)

        val textY = y + 14f
        canvas.drawText(if (isEn) "Secretary" else "செயலாளர் (Secretary)", col1, textY, paint)
        canvas.drawText(profile.societyCode, col1, textY + 11f, paint)

        canvas.drawText(if (isEn) "Auditor" else "தணிக்கையாளர் (Auditor)", col2, textY, paint)
        canvas.drawText(profile.auditorName, col2, textY + 11f, paint)
        canvas.drawText(if (isEn) profile.auditorDesignationEn else profile.auditorDesignationTa, col2, textY + 22f, paint)

        canvas.drawText(if (isEn) "Directorate of Audit" else "துணை இயக்குநர் / தணிக்கை அலுவலகம்", col3, textY, paint)
        canvas.drawText(if (isEn) "Department of Cooperative Audit" else "கூட்டுறவு தணிக்கைத் துறை", col3, textY + 11f, paint)
        canvas.drawText("Date: ${profile.auditDate}", col3, textY + 22f, paint)
    }

    private fun drawPageFooter(canvas: Canvas, page: Int, totalPages: Int, paint: Paint) {
        paint.typeface = typeface
        paint.textSize = 7.5f
        paint.color = Color.GRAY
        val footerY = 825f
        canvas.drawLine(20f, footerY - 8f, 575f, footerY - 8f, Paint().apply { color = Color.LTGRAY; strokeWidth = 0.5f })
        canvas.drawText("R&C Generator – Primary Milk Cooperative Society Audit System", 20f, footerY, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText("Page $page of $totalPages", 575f, footerY, paint)
        paint.textAlign = Paint.Align.LEFT
    }
}
