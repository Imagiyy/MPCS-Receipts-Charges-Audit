package com.audit.rcgenerator.export

import android.content.Context
import android.graphics.*
import android.graphics.pdf.PdfDocument
import com.audit.rcgenerator.domain.engine.CalculationEngine
import com.audit.rcgenerator.domain.engine.ValidationEngine
import com.audit.rcgenerator.domain.model.AuditStatus
import com.audit.rcgenerator.domain.model.MoneyUtils
import com.audit.rcgenerator.domain.model.RCStatementLine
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
        language: com.audit.rcgenerator.domain.model.AppLanguage = com.audit.rcgenerator.domain.model.AppLanguage.TAMIL
    ): File {
        val pdfDocument = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842

        // Paint setup
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = this@PdfReportGenerator.typeface
        }
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CCCCCC")
            strokeWidth = 0.8f
            style = Paint.Style.STROKE
        }
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1B5E20") // Deep cooperative green
            typeface = boldTypeface
            textSize = 12f
        }

        // ================= PAGE 1: R&C STATEMENT =================
        val pageInfo1 = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page1 = pdfDocument.startPage(pageInfo1)
        val canvas1 = page1.canvas

        drawPageHeader(
            canvas1,
            calcResult.statement.societyProfile.societyNameTa,
            calcResult.statement.societyProfile.societyNameEn,
            "வரவு செலவு கணக்கு அறிக்கை (Receipts & Charges Audit Statement)",
            "${calcResult.statement.societyProfile.financialYear} (ஒப்பீட்டு ஆண்டு: ${calcResult.statement.societyProfile.previousFinancialYear})",
            paint
        )

        var y = 85f
        paint.textSize = 8.5f

        // Two Column Headers: Left = Receipts, Right = Payments
        val leftX = 20f
        val leftW = 270f
        val rightX = 305f
        val rightW = 270f

        // Table titles
        paint.typeface = boldTypeface
        paint.color = Color.parseColor("#1B5E20")
        canvas1.drawText("வரவுகள் (RECEIPTS)", leftX, y, paint)
        canvas1.drawText("வழங்கல்கள் / செலவுகள் (PAYMENTS)", rightX, y, paint)
        y += 12f

        // Receipts Table
        val recLines = calcResult.statement.receiptsLines
        val payLines = calcResult.statement.paymentsLines

        val rowH = 14f
        var curYRec = y
        var curYPay = y

        curYRec = drawRcTable(canvas1, leftX, leftW, curYRec, recLines, paint, linePaint, rowH)
        curYPay = drawRcTable(canvas1, rightX, rightW, curYPay, payLines, paint, linePaint, rowH)

        val bottomY = maxOf(curYRec, curYPay) + 5f

        // Totals Box
        drawSummaryBox(
            canvas1, leftX, leftW, bottomY,
            "மொத்த வரவு (Total Receipts)", calcResult.statement.totalReceiptsCurrent, calcResult.statement.totalReceiptsPrevious,
            "தொடக்க இருப்பு (Opening Balance)", calcResult.statement.openingBalanceCurrent, calcResult.statement.openingBalancePrevious,
            "மொத்தம் (Grand Total Receipts)", calcResult.statement.grandTotalReceiptsCurrent, calcResult.statement.grandTotalReceiptsPrevious,
            paint, linePaint
        )

        drawSummaryBox(
            canvas1, rightX, rightW, bottomY,
            "மொத்த செலவு (Total Payments)", calcResult.statement.totalPaymentsCurrent, calcResult.statement.totalPaymentsPrevious,
            "இறுதி இருப்பு (Closing Balance)", calcResult.statement.closingBalanceCurrent, calcResult.statement.closingBalancePrevious,
            "மொத்தம் (Grand Total Payments)", calcResult.statement.grandTotalPaymentsCurrent, calcResult.statement.grandTotalPaymentsPrevious,
            paint, linePaint
        )

        // Balance equilibrium stamp
        val stampY = bottomY + 68f
        paint.typeface = boldTypeface
        paint.textSize = 9f
        if (calcResult.statement.isBalanced) {
            paint.color = Color.parseColor("#2E7D32")
            canvas1.drawText("✓ சமநிலை சரிபார்க்கப்பட்டது: வரவுகள் + தொடக்க இருப்பு = செலவுகள் + இறுதி இருப்பு (BALANCED: ${calcResult.statement.grandTotalReceiptsCurrent})", leftX, stampY, paint)
        } else {
            paint.color = Color.RED
            canvas1.drawText("✗ சமநிலை இல்லை! வித்தியாசம் (UNBALANCED): ₹ ${calcResult.statement.balanceDifference}", leftX, stampY, paint)
        }

        drawPageFooter(canvas1, 1, 4, paint)
        pdfDocument.finishPage(page1)

        // ================= PAGE 2: SCHEDULES 5 & 6 (DEBTORS & CREDITORS) =================
        val pageInfo2 = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 2).create()
        val page2 = pdfDocument.startPage(pageInfo2)
        val canvas2 = page2.canvas

        drawPageHeader(canvas2, calcResult.statement.societyProfile.societyNameTa, calcResult.statement.societyProfile.societyNameEn, "அட்டவணை 5 & 6: நிலுவைகள் அறிக்கை (Sundry Schedules)", calcResult.statement.societyProfile.financialYear, paint)

        var y2 = 85f
        // Schedule 5: Debtors
        y2 = drawScheduleTable(canvas2, 20f, 555f, y2, calcResult.debtorsSchedule, paint, linePaint)
        y2 += 20f
        // Schedule 6: Creditors
        drawScheduleTable(canvas2, 20f, 555f, y2, calcResult.creditorsSchedule, paint, linePaint)

        drawPageFooter(canvas2, 2, 4, paint)
        pdfDocument.finishPage(page2)

        // ================= PAGE 3: UNION, MILK & BANK RECONCILIATION =================
        val pageInfo3 = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 3).create()
        val page3 = pdfDocument.startPage(pageInfo3)
        val canvas3 = page3.canvas

        drawPageHeader(canvas3, calcResult.statement.societyProfile.societyNameTa, calcResult.statement.societyProfile.societyNameEn, "ஒப்புரவு அறிக்கைகள் (Reconciliation Statements)", calcResult.statement.societyProfile.financialYear, paint)

        var y3 = 85f
        // 1. Union Account Roll-Forward
        y3 = drawUnionStatement(canvas3, 20f, 555f, y3, calcResult.unionAccountStatement, paint, linePaint)
        y3 += 15f
        // 2. Milk Quantity & Value Statement
        y3 = drawMilkStatement(canvas3, 20f, 555f, y3, calcResult.milkReconciliation, paint, linePaint)
        y3 += 15f
        // 3. Bank & Cash Tie-out Statement
        drawBankTieOutStatement(canvas3, 20f, 555f, y3, calcResult.bankReconciliation, calcResult.cashAndBankTieOut, paint, linePaint)

        drawPageFooter(canvas3, 3, 4, paint)
        pdfDocument.finishPage(page3)

        // ================= PAGE 4: AUDIT CHECKS & SIGNATURES =================
        val pageInfo4 = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 4).create()
        val page4 = pdfDocument.startPage(pageInfo4)
        val canvas4 = page4.canvas

        drawPageHeader(canvas4, calcResult.statement.societyProfile.societyNameTa, calcResult.statement.societyProfile.societyNameEn, "தணிக்கை சோதனைகள் மற்றும் சான்றொப்பம் (Audit Report & Signatures)", calcResult.statement.societyProfile.financialYear, paint)

        var y4 = 85f
        // Audit Check Results
        paint.typeface = boldTypeface
        paint.textSize = 10f
        paint.color = Color.parseColor("#1B5E20")
        canvas4.drawText("தானியங்கி தணிக்கை சோதனைகள் (Automated Audit Verification Checks)", 20f, y4, paint)
        y4 += 14f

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
            canvas4.drawText(badge, 20f, y4, paint)

            paint.typeface = boldTypeface
            paint.color = Color.BLACK
            canvas4.drawText("விதி ${check.ruleNumber}: ${check.ruleNameTa} (${check.ruleNameEn})", 65f, y4, paint)
            y4 += 11f

            paint.typeface = typeface
            paint.color = Color.DKGRAY
            canvas4.drawText(check.detailsTa, 65f, y4, paint)
            y4 += 14f
        }

        // Observations Section
        y4 += 10f
        paint.typeface = boldTypeface
        paint.textSize = 10f
        paint.color = Color.parseColor("#1B5E20")
        canvas4.drawText("தணிக்கையாளர் குறிப்புகள் (Auditor's Observations)", 20f, y4, paint)
        y4 += 14f

        paint.textSize = 8f
        for (obs in observations) {
            paint.typeface = boldTypeface
            paint.color = Color.BLACK
            canvas4.drawText("${obs.sNo}. ${obs.observationTa}", 20f, y4, paint)
            y4 += 11f
            paint.typeface = typeface
            paint.color = Color.DKGRAY
            canvas4.drawText("   குறிப்பு: ${obs.auditorRemarkTa} (${obs.auditorRemarkEn})", 20f, y4, paint)
            y4 += 13f
        }

        // Signature Blocks
        val sigY = 750f
        drawSignatureBlocks(canvas4, sigY, calcResult.statement.societyProfile, paint, linePaint)

        drawPageFooter(canvas4, 4, 4, paint)
        pdfDocument.finishPage(page4)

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

        // Horizontal divider line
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
        rowH: Float
    ): Float {
        var curY = startY

        // Table Header Bar
        val bgPaint = Paint().apply {
            color = Color.parseColor("#E8F5E9")
            style = Paint.Style.FILL
        }
        canvas.drawRect(startX, curY - 10f, startX + width, curY + 4f, bgPaint)
        canvas.drawRect(startX, curY - 10f, startX + width, curY + 4f, linePaint)

        paint.typeface = boldTypeface
        paint.textSize = 7.5f
        paint.color = Color.parseColor("#1B5E20")

        canvas.drawText("வ.எண்", startX + 3f, curY, paint)
        canvas.drawText("விவரம் (Particulars)", startX + 30f, curY, paint)
        canvas.drawText("நடப்பு (Curr)", startX + 175f, curY, paint)
        canvas.drawText("கடந்த (Prev)", startX + 225f, curY, paint)

        curY += rowH

        for (line in lines) {
            if (line.isHeader) {
                val headerBg = Paint().apply {
                    color = Color.parseColor("#F1F8E9")
                    style = Paint.Style.FILL
                }
                canvas.drawRect(startX, curY - 9f, startX + width, curY + 3f, headerBg)
                paint.typeface = boldTypeface
                paint.color = Color.parseColor("#2E7D32")
                paint.textSize = 7.5f
                canvas.drawText("${line.sNo}. ${line.particularsTa}", startX + 5f, curY, paint)
            } else {
                paint.typeface = typeface
                paint.color = Color.BLACK
                paint.textSize = 7f

                canvas.drawText(line.sNo, startX + 3f, curY, paint)
                val partText = if (line.particularsTa.length > 24) line.particularsTa.take(24) + ".." else line.particularsTa
                canvas.drawText(partText, startX + 26f, curY, paint)

                paint.textAlign = Paint.Align.RIGHT
                canvas.drawText(line.currentYearAmount, startX + 215f, curY, paint)
                canvas.drawText(line.previousYearAmount, startX + width - 3f, curY, paint)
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
        title1: String, val1: String, prev1: String,
        title2: String, val2: String, prev2: String,
        title3: String, val3: String, prev3: String,
        paint: Paint,
        linePaint: Paint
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

        // Line 1
        paint.typeface = typeface
        paint.color = Color.BLACK
        canvas.drawText(title1, startX + 5f, y, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText(val1, startX + 215f, y, paint)
        canvas.drawText(prev1, startX + width - 3f, y, paint)
        paint.textAlign = Paint.Align.LEFT
        y += 14f

        // Line 2
        canvas.drawText(title2, startX + 5f, y, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText(val2, startX + 215f, y, paint)
        canvas.drawText(prev2, startX + width - 3f, y, paint)
        paint.textAlign = Paint.Align.LEFT
        y += 15f

        // Line 3: Grand Total
        canvas.drawLine(startX, y - 10f, startX + width, y - 10f, linePaint)
        paint.typeface = boldTypeface
        paint.color = Color.parseColor("#1B5E20")
        canvas.drawText(title3, startX + 5f, y, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText(val3, startX + 215f, y, paint)
        canvas.drawText(prev3, startX + width - 3f, y, paint)
        paint.textAlign = Paint.Align.LEFT
    }

    private fun drawScheduleTable(
        canvas: Canvas,
        startX: Float,
        width: Float,
        startY: Float,
        schedule: com.audit.rcgenerator.domain.model.ScheduleReport,
        paint: Paint,
        linePaint: Paint
    ): Float {
        var y = startY

        paint.typeface = boldTypeface
        paint.textSize = 10f
        paint.color = Color.parseColor("#1B5E20")
        canvas.drawText("${schedule.scheduleNumber}: ${schedule.titleTa} (${schedule.titleEn})", startX, y, paint)
        y += 14f

        val bgPaint = Paint().apply {
            color = Color.parseColor("#E8F5E9")
            style = Paint.Style.FILL
        }
        canvas.drawRect(startX, y - 10f, startX + width, y + 4f, bgPaint)
        canvas.drawRect(startX, y - 10f, startX + width, y + 4f, linePaint)

        paint.textSize = 8f
        canvas.drawText("தலைப்பு (Account Head)", startX + 5f, y, paint)
        canvas.drawText("தொடக்க இருப்பு (Open)", startX + 200f, y, paint)
        canvas.drawText("நடப்பு அதிகரிப்பு (Add)", startX + 295f, y, paint)
        canvas.drawText("வசூல்/வழங்கல் (Ded)", startX + 390f, y, paint)
        canvas.drawText("இறுதி இருப்பு (Close)", startX + 480f, y, paint)

        y += 14f
        paint.textSize = 7.5f

        for (row in schedule.rows) {
            paint.typeface = typeface
            paint.color = Color.BLACK
            canvas.drawText(row.nameTa, startX + 5f, y, paint)

            paint.textAlign = Paint.Align.RIGHT
            canvas.drawText(row.openingBalance, startX + 275f, y, paint)
            canvas.drawText(row.additions, startX + 370f, y, paint)
            canvas.drawText(row.deductions, startX + 460f, y, paint)
            canvas.drawText(row.closingBalance, startX + width - 5f, y, paint)
            paint.textAlign = Paint.Align.LEFT

            canvas.drawLine(startX, y + 3f, startX + width, y + 3f, linePaint)
            y += 13f
        }

        // Total Row
        paint.typeface = boldTypeface
        paint.color = Color.parseColor("#1B5E20")
        canvas.drawText("மொத்தம் (Total)", startX + 5f, y, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText(schedule.totalOpening, startX + 275f, y, paint)
        canvas.drawText(schedule.totalAdditions, startX + 370f, y, paint)
        canvas.drawText(schedule.totalDeductions, startX + 460f, y, paint)
        canvas.drawText(schedule.totalClosing, startX + width - 5f, y, paint)
        paint.textAlign = Paint.Align.LEFT
        canvas.drawLine(startX, y + 3f, startX + width, y + 3f, linePaint)
        y += 14f

        return y
    }

    private fun drawUnionStatement(
        canvas: Canvas,
        startX: Float,
        width: Float,
        startY: Float,
        union: CalculationEngine.UnionAccountSummary,
        paint: Paint,
        linePaint: Paint
    ): Float {
        var y = startY
        paint.typeface = boldTypeface
        paint.textSize = 10f
        paint.color = Color.parseColor("#1B5E20")
        canvas.drawText("1. ஒன்றியக் கணக்கு மற்றும் பிடித்தங்கள் அறிக்கை (Union Account & Deductions)", startX, y, paint)
        y += 14f

        val boxH = 95f
        val bgPaint = Paint().apply {
            color = Color.parseColor("#FAFAFA")
            style = Paint.Style.FILL
        }
        canvas.drawRect(startX, y, startX + width, y + boxH, bgPaint)
        canvas.drawRect(startX, y, startX + width, y + boxH, linePaint)

        y += 14f
        paint.textSize = 8f
        paint.typeface = typeface
        paint.color = Color.BLACK

        drawTwoColRow(canvas, startX + 10f, width - 20f, y, "தொடக்க ஒன்றிய நிலுவை (Opening Union Receivable):", "₹ ${MoneyUtils.format(union.openingReceivable)}", paint)
        y += 13f
        drawTwoColRow(canvas, startX + 10f, width - 20f, y, "நடப்பு ஆண்டு மொத்த விற்பனை (Gross Union Sales):", "₹ ${MoneyUtils.format(union.grossSales)}", paint)
        y += 13f
        drawTwoColRow(canvas, startX + 10f, width - 20f, y, "கழிக்க: மொத்த பிடித்தங்கள் (Less: Total Bill Deductions):", "(-) ₹ ${MoneyUtils.format(union.deductionsTotal)}", paint)
        y += 13f
        drawTwoColRow(canvas, startX + 10f, width - 20f, y, "நிகர ஒன்றிய பில் தொகை (Net Union Bill):", "₹ ${MoneyUtils.format(union.netBill)}", paint)
        y += 13f
        drawTwoColRow(canvas, startX + 10f, width - 20f, y, "கழிக்க: வங்கியில் பெறப்பட்ட தொகை (Less: Realized via Bank):", "(-) ₹ ${MoneyUtils.format(union.paymentsReceived)}", paint)
        y += 14f
        paint.typeface = boldTypeface
        paint.color = Color.parseColor("#1B5E20")
        drawTwoColRow(canvas, startX + 10f, width - 20f, y, "இறுதி ஒன்றிய நிலுவை (Closing Union Receivable):", "₹ ${MoneyUtils.format(union.closingReceivable)}", paint)

        return y + 10f
    }

    private fun drawMilkStatement(
        canvas: Canvas,
        startX: Float,
        width: Float,
        startY: Float,
        milk: CalculationEngine.MilkReconciliationSummary,
        paint: Paint,
        linePaint: Paint
    ): Float {
        var y = startY
        paint.typeface = boldTypeface
        paint.textSize = 10f
        paint.color = Color.parseColor("#1B5E20")
        canvas.drawText("2. பால் அளவு மற்றும் மதிப்பு ஒப்புரவு அறிக்கை (Milk Quantity & Value Reconciliation)", startX, y, paint)
        y += 14f

        val boxH = 95f
        val bgPaint = Paint().apply {
            color = Color.parseColor("#FAFAFA")
            style = Paint.Style.FILL
        }
        canvas.drawRect(startX, y, startX + width, y + boxH, bgPaint)
        canvas.drawRect(startX, y, startX + width, y + boxH, linePaint)

        y += 14f
        paint.textSize = 8f
        paint.typeface = typeface
        paint.color = Color.BLACK

        drawTwoColRow(canvas, startX + 10f, width - 20f, y, "பால் கொள்முதல் (Milk Purchase):", "${MoneyUtils.formatLitres(milk.purchaseLitres)} L  |  ₹ ${MoneyUtils.format(milk.purchaseAmount)} (சராசரி: ₹ ${milk.averagePurchaseRate}/L)", paint)
        y += 13f
        drawTwoColRow(canvas, startX + 10f, width - 20f, y, "ஒன்றிய விற்பனை (Union Sale):", "${MoneyUtils.formatLitres(milk.unionSaleLitres)} L  |  ₹ ${MoneyUtils.format(milk.unionSaleGrossAmount)}", paint)
        y += 13f
        drawTwoColRow(canvas, startX + 10f, width - 20f, y, "உள்ளூர் விற்பனை (Local Sale):", "${MoneyUtils.formatLitres(milk.localSaleLitres)} L  |  ₹ ${MoneyUtils.format(milk.localSaleAmount)}", paint)
        y += 13f
        drawTwoColRow(canvas, startX + 10f, width - 20f, y, "பணியாளர் இலவச பால் (Free Milk):", "${MoneyUtils.formatLitres(milk.freeMilkLitres)} L  |  ₹ ${MoneyUtils.format(milk.freeMilkAmount)}", paint)
        y += 13f
        drawTwoColRow(canvas, startX + 10f, width - 20f, y, "மொத்த வழங்கல் (Total Disposal):", "${MoneyUtils.formatLitres(milk.totalDisposalLitres)} L", paint)
        y += 14f
        paint.typeface = boldTypeface
        paint.color = if (milk.isShortage) Color.parseColor("#C62828") else Color.parseColor("#2E7D32")
        val statusText = if (milk.isShortage) "பால் பற்றாக்குறை (Shortage)" else "பால் உபரி (Excess)"
        drawTwoColRow(canvas, startX + 10f, width - 20f, y, "$statusText:", "${MoneyUtils.formatLitres(milk.shortageLitres.abs())} L  |  மதிப்பு: ₹ ${MoneyUtils.format(milk.shortageAmount)} (விகிதம்: ₹ ${milk.shortageRate}/L)", paint)

        return y + 10f
    }

    private fun drawBankTieOutStatement(
        canvas: Canvas,
        startX: Float,
        width: Float,
        startY: Float,
        bank: CalculationEngine.BankReconciliationSummary,
        tieOut: CalculationEngine.CashBankTieOutSummary,
        paint: Paint,
        linePaint: Paint
    ) {
        var y = startY
        paint.typeface = boldTypeface
        paint.textSize = 10f
        paint.color = Color.parseColor("#1B5E20")
        canvas.drawText("3. வங்கி மற்றும் ரொக்க இருப்பு ஒப்புரவு (Bank Reconciliation & Cash Tie-out)", startX, y, paint)
        y += 14f

        val boxH = 95f
        val bgPaint = Paint().apply {
            color = Color.parseColor("#FAFAFA")
            style = Paint.Style.FILL
        }
        canvas.drawRect(startX, y, startX + width, y + boxH, bgPaint)
        canvas.drawRect(startX, y, startX + width, y + boxH, linePaint)

        y += 14f
        paint.textSize = 8f
        paint.typeface = typeface
        paint.color = Color.BLACK

        drawTwoColRow(canvas, startX + 10f, width - 20f, y, "வங்கி பாஸ்புக் தொடக்க இருப்பு (Bank Opening):", "₹ ${MoneyUtils.format(bank.openingPassBook)}", paint)
        y += 13f
        drawTwoColRow(canvas, startX + 10f, width - 20f, y, "வங்கி வரவுகள் / வரவு செலவுகள் (Credits / Debits):", "வரவு: ₹ ${MoneyUtils.format(bank.totalBankCredits)}  |  பற்று: ₹ ${MoneyUtils.format(bank.totalBankDebits)}", paint)
        y += 13f
        drawTwoColRow(canvas, startX + 10f, width - 20f, y, "வங்கி பாஸ்புக் இறுதி இருப்பு (Bank Closing Passbook):", "₹ ${MoneyUtils.format(bank.passBookClosing)}", paint)
        y += 13f
        drawTwoColRow(canvas, startX + 10f, width - 20f, y, "ஆண்டு இறுதி கைரொக்கம் (Cash in Hand Closing):", "₹ ${MoneyUtils.format(tieOut.cashInHandClosing)}", paint)
        y += 13f
        drawTwoColRow(canvas, startX + 10f, width - 20f, y, "மொத்த இயற்பியல் இறுதி இருப்பு (Total Physical Cash + Bank):", "₹ ${MoneyUtils.format(tieOut.physicalTotalClosing)}", paint)
        y += 14f

        paint.typeface = boldTypeface
        val isZeroDiff = tieOut.unreconciledDifference.compareTo(java.math.BigDecimal.ZERO) == 0
        paint.color = if (isZeroDiff) Color.parseColor("#2E7D32") else Color.RED
        val diffLabel = if (isZeroDiff) "✓ ரொக்க/வங்கி ஒப்புரவு சமரச வித்தியாசம்: ₹ 0.00 (TIED OUT)" else "✗ சமரச வித்தியாசம் (Unreconciled Difference): ₹ ${MoneyUtils.format(tieOut.unreconciledDifference)}"
        drawTwoColRow(canvas, startX + 10f, width - 20f, y, diffLabel, "R&C இறுதி இருப்பு: ₹ ${MoneyUtils.format(tieOut.rcClosingBalance)}", paint)
    }

    private fun drawTwoColRow(canvas: Canvas, x: Float, width: Float, y: Float, label: String, value: String, paint: Paint) {
        canvas.drawText(label, x, y, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText(value, x + width, y, paint)
        paint.textAlign = Paint.Align.LEFT
    }

    private fun drawSignatureBlocks(canvas: Canvas, y: Float, profile: com.audit.rcgenerator.domain.model.SocietyProfile, paint: Paint, linePaint: Paint) {
        paint.typeface = boldTypeface
        paint.textSize = 8.5f
        paint.color = Color.parseColor("#333333")

        val col1 = 40f
        val col2 = 230f
        val col3 = 410f

        // Signature lines
        canvas.drawLine(col1, y, col1 + 130f, y, linePaint)
        canvas.drawLine(col2, y, col2 + 130f, y, linePaint)
        canvas.drawLine(col3, y, col3 + 130f, y, linePaint)

        val textY = y + 14f
        canvas.drawText("செயலாளர் (Secretary)", col1, textY, paint)
        canvas.drawText(profile.societyCode, col1, textY + 11f, paint)

        canvas.drawText("தணிக்கையாளர் (Auditor)", col2, textY, paint)
        canvas.drawText(profile.auditorName, col2, textY + 11f, paint)
        canvas.drawText(profile.auditorDesignationTa, col2, textY + 22f, paint)

        canvas.drawText("துணை இயக்குநர் / தணிக்கை அலுவலகம்", col3, textY, paint)
        canvas.drawText("கூட்டுறவு தணிக்கைத் துறை", col3, textY + 11f, paint)
        canvas.drawText("நாள்: ${profile.auditDate}", col3, textY + 22f, paint)
    }

    private fun drawPageFooter(canvas: Canvas, page: Int, totalPages: Int, paint: Paint) {
        paint.typeface = typeface
        paint.textSize = 7.5f
        paint.color = Color.GRAY
        val footerY = 825f
        canvas.drawLine(20f, footerY - 8f, 575f, footerY - 8f, Paint().apply { color = Color.LTGRAY; strokeWidth = 0.5f })
        canvas.drawText("R&C Generator – Primary Milk Cooperative Society Audit System", 20f, footerY, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText("பக்கம் $page / $totalPages", 575f, footerY, paint)
        paint.textAlign = Paint.Align.LEFT
    }
}

