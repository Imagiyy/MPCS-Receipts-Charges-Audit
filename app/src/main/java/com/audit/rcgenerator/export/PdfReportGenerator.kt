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
import java.io.OutputStream

class PdfReportGenerator(private val context: Context) {

    private val tamilTypeface: Typeface by lazy {
        try {
            Typeface.createFromAsset(context.assets, "fonts/NotoSansTamil.ttf")
        } catch (_: Exception) {
            Typeface.DEFAULT
        }
    }

    private val devanagariTypeface: Typeface by lazy {
        try {
            Typeface.createFromAsset(context.assets, "fonts/NotoSansDevanagari.ttf")
        } catch (_: Exception) {
            Typeface.DEFAULT
        }
    }

    private var typeface: Typeface = Typeface.DEFAULT
    private var boldTypeface: Typeface = Typeface.DEFAULT

    private fun getReportTypeface(lang: AppLanguage, isBold: Boolean): Typeface {
        val base = when (lang) {
            AppLanguage.TAMIL -> tamilTypeface
            AppLanguage.HINDI -> devanagariTypeface
            AppLanguage.ENGLISH -> Typeface.SANS_SERIF
        }
        return if (isBold) Typeface.create(base, Typeface.BOLD) else base
    }

    fun generatePdf(
        calcResult: CalculationEngine.CalculationResult,
        validation: ValidationEngine.ValidationSummary,
        observations: List<com.audit.rcgenerator.domain.model.AuditObservation>,
        language: AppLanguage = AppLanguage.TAMIL
    ): File {
        val reportsDir = File(context.filesDir, "reports")
        if (!reportsDir.exists()) reportsDir.mkdirs()
        val outputFile = File(reportsDir, "RC_Statement_${calcResult.statement.societyProfile.societyCode.replace(" ", "_")}_${calcResult.statement.societyProfile.financialYear.replace("-", "_")}.pdf")

        FileOutputStream(outputFile).use { fos ->
            writePdfToStream(fos, calcResult, validation, observations, language)
        }
        return outputFile
    }

    fun writePdfToStream(
        outputStream: OutputStream,
        calcResult: CalculationEngine.CalculationResult,
        validation: ValidationEngine.ValidationSummary,
        observations: List<com.audit.rcgenerator.domain.model.AuditObservation>,
        language: AppLanguage = AppLanguage.TAMIL
    ) {
        typeface = getReportTypeface(language, false)
        boldTypeface = getReportTypeface(language, true)

        val pdfDocument = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val totalPages = 5

        // Paint setup
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = this@PdfReportGenerator.typeface
        }
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CCCCCC")
            strokeWidth = 0.8f
            style = Paint.Style.STROKE
        }

        val profile = calcResult.statement.societyProfile
        val societyPrimary = profile.societyName(language)
        val societySecondary = if (language == AppLanguage.TAMIL) profile.societyNameEn else profile.societyNameTa

        // ================= PAGE 1: R&C STATEMENT =================
        val pageInfo1 = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page1 = pdfDocument.startPage(pageInfo1)
        val canvas1 = page1.canvas

        val p1Title = when (language) {
            AppLanguage.TAMIL -> "வரவு செலவு கணக்கு அறிக்கை (Receipts & Charges Audit Statement)"
            AppLanguage.HINDI -> "प्राप्ति एवं व्यय लेखा परीक्षा विवरण (Receipts & Charges Audit Statement)"
            AppLanguage.ENGLISH -> "Receipts & Charges Audit Statement"
        }

        drawPageHeader(
            canvas1,
            societyPrimary,
            societySecondary,
            p1Title,
            "${profile.financialYear} (Comparative: ${profile.previousFinancialYear})",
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
        val recTitle = when (language) {
            AppLanguage.TAMIL -> "வரவுகள் (RECEIPTS)"
            AppLanguage.HINDI -> "प्राप्तियाँ (RECEIPTS)"
            AppLanguage.ENGLISH -> "RECEIPTS"
        }
        val payTitle = when (language) {
            AppLanguage.TAMIL -> "வழங்கல்கள் / செலவுகள் (PAYMENTS)"
            AppLanguage.HINDI -> "भुगतान / व्यय (PAYMENTS)"
            AppLanguage.ENGLISH -> "PAYMENTS / CHARGES"
        }
        canvas1.drawText(recTitle, leftX, y, paint)
        canvas1.drawText(payTitle, rightX, y, paint)
        y += 12f

        val recLines = calcResult.statement.receiptsLines
        val payLines = calcResult.statement.paymentsLines
        val rowH = 14f

        val curYRec = drawRcTable(canvas1, leftX, leftW, y, recLines, paint, linePaint, rowH, language)
        val curYPay = drawRcTable(canvas1, rightX, rightW, y, payLines, paint, linePaint, rowH, language)
        val bottomY = maxOf(curYRec, curYPay) + 5f

        val totRecLbl = when (language) {
            AppLanguage.TAMIL -> "மொத்த வரவு (Total Receipts)"
            AppLanguage.HINDI -> "कुल प्राप्तियाँ (Total Receipts)"
            AppLanguage.ENGLISH -> "Total Receipts"
        }
        val obRecLbl = when (language) {
            AppLanguage.TAMIL -> "தொடக்க இருப்பு (Opening Balance)"
            AppLanguage.HINDI -> "प्रारंभिक शेष (Opening Balance)"
            AppLanguage.ENGLISH -> "Opening Balance"
        }
        val gtRecLbl = when (language) {
            AppLanguage.TAMIL -> "மொத்தம் (Grand Total Receipts)"
            AppLanguage.HINDI -> "कुल योग (Grand Total Receipts)"
            AppLanguage.ENGLISH -> "Grand Total Receipts"
        }

        drawSummaryBox(
            canvas1, leftX, leftW, bottomY,
            totRecLbl, calcResult.statement.totalReceiptsCurrent, calcResult.statement.totalReceiptsPrevious,
            obRecLbl, calcResult.statement.openingBalanceCurrent, calcResult.statement.openingBalancePrevious,
            gtRecLbl, calcResult.statement.grandTotalReceiptsCurrent, calcResult.statement.grandTotalReceiptsPrevious,
            paint, linePaint
        )

        val totPayLbl = when (language) {
            AppLanguage.TAMIL -> "மொத்த செலவு (Total Payments)"
            AppLanguage.HINDI -> "कुल भुगतान (Total Payments)"
            AppLanguage.ENGLISH -> "Total Payments"
        }
        val cbPayLbl = when (language) {
            AppLanguage.TAMIL -> "இறுதி இருப்பு (Closing Balance)"
            AppLanguage.HINDI -> "अंतिम शेष (Closing Balance)"
            AppLanguage.ENGLISH -> "Closing Balance"
        }
        val gtPayLbl = when (language) {
            AppLanguage.TAMIL -> "மொத்தம் (Grand Total Payments)"
            AppLanguage.HINDI -> "कुल योग (Grand Total Payments)"
            AppLanguage.ENGLISH -> "Grand Total Payments"
        }

        drawSummaryBox(
            canvas1, rightX, rightW, bottomY,
            totPayLbl, calcResult.statement.totalPaymentsCurrent, calcResult.statement.totalPaymentsPrevious,
            cbPayLbl, calcResult.statement.closingBalanceCurrent, calcResult.statement.closingBalancePrevious,
            gtPayLbl, calcResult.statement.grandTotalPaymentsCurrent, calcResult.statement.grandTotalPaymentsPrevious,
            paint, linePaint
        )

        val stampY = bottomY + 68f
        paint.typeface = boldTypeface
        paint.textSize = 9f
        if (calcResult.statement.isBalanced) {
            paint.color = Color.parseColor("#2E7D32")
            val balMsg = when (language) {
                AppLanguage.TAMIL -> "✓ சமநிலை சரிபார்க்கப்பட்டது: வரவுகள் + தொடக்க இருப்பு = செலவுகள் + இறுதி இருப்பு (BALANCED: ₹ ${calcResult.statement.grandTotalReceiptsCurrent})"
                AppLanguage.HINDI -> "✓ संतुलित: कुल प्राप्तियाँ + प्रारंभिक शेष = कुल भुगतान + अंतिम शेष (BALANCED: ₹ ${calcResult.statement.grandTotalReceiptsCurrent})"
                AppLanguage.ENGLISH -> "✓ BALANCED: Total Receipts + Opening = Total Payments + Closing (₹ ${calcResult.statement.grandTotalReceiptsCurrent})"
            }
            canvas1.drawText(balMsg, leftX, stampY, paint)
        } else {
            paint.color = Color.RED
            val unbalMsg = when (language) {
                AppLanguage.TAMIL -> "✗ சமநிலை இல்லை! வித்தியாசம் (UNBALANCED): ₹ ${calcResult.statement.balanceDifference}"
                AppLanguage.HINDI -> "✗ असंतुलित! अंतर (UNBALANCED): ₹ ${calcResult.statement.balanceDifference}"
                AppLanguage.ENGLISH -> "✗ UNBALANCED! Difference: ₹ ${calcResult.statement.balanceDifference}"
            }
            canvas1.drawText(unbalMsg, leftX, stampY, paint)
        }

        drawPageFooter(canvas1, 1, totalPages, paint)
        pdfDocument.finishPage(page1)

        // ================= PAGE 2: SCHEDULES 5 & 6 (DEBTORS & CREDITORS) =================
        val pageInfo2 = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 2).create()
        val page2 = pdfDocument.startPage(pageInfo2)
        val canvas2 = page2.canvas

        val p2Title = when (language) {
            AppLanguage.TAMIL -> "அட்டவணை 5 & 6: நிலுவைகள் அறிக்கை (Sundry Schedules)"
            AppLanguage.HINDI -> "अनुसूची 5 एवं 6: विविध देनदार एवं लेनदार रोल-फॉरवर्ड (Sundry Schedules)"
            AppLanguage.ENGLISH -> "Schedules 5 & 6: Debtors & Creditors Roll-Forward"
        }

        drawPageHeader(canvas2, societyPrimary, societySecondary, p2Title, profile.financialYear, paint)

        var y2 = 85f
        y2 = drawScheduleTable(canvas2, 20f, 555f, y2, calcResult.debtorsSchedule, paint, linePaint, language)
        y2 += 20f
        drawScheduleTable(canvas2, 20f, 555f, y2, calcResult.creditorsSchedule, paint, linePaint, language)

        drawPageFooter(canvas2, 2, totalPages, paint)
        pdfDocument.finishPage(page2)

        // ================= PAGE 3: SCHEDULES 1, 8 & 9 (MISC INCOME, TRADE & E&C) =================
        val pageInfo3 = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 3).create()
        val page3 = pdfDocument.startPage(pageInfo3)
        val canvas3 = page3.canvas

        val p3Title = when (language) {
            AppLanguage.TAMIL -> "துணை அட்டவணைகள் 1, 8 & 9 (வருவாய் & செலவுகள் விவரம்)"
            AppLanguage.HINDI -> "सहायक अनुसूचियाँ 1, 8 एवं 9 (विविध आय, व्यापार एवं स्थापना व्यय विवरण)"
            AppLanguage.ENGLISH -> "Supporting Schedules 1, 8 & 9 (Income & Expenditure Details)"
        }

        drawPageHeader(canvas3, societyPrimary, societySecondary, p3Title, profile.financialYear, paint)

        var y3 = 85f
        y3 = drawItemizedSchedule(canvas3, 20f, 555f, y3, calcResult.miscIncomeSchedule, paint, linePaint, language)
        y3 += 16f
        y3 = drawItemizedSchedule(canvas3, 20f, 555f, y3, calcResult.tradeExpensesSchedule, paint, linePaint, language)
        y3 += 16f
        drawItemizedSchedule(canvas3, 20f, 555f, y3, calcResult.ecExpensesSchedule, paint, linePaint, language)

        drawPageFooter(canvas3, 3, totalPages, paint)
        pdfDocument.finishPage(page3)

        // ================= PAGE 4: UNION, MILK & BANK RECONCILIATION =================
        val pageInfo4 = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 4).create()
        val page4 = pdfDocument.startPage(pageInfo4)
        val canvas4 = page4.canvas

        val p4Title = when (language) {
            AppLanguage.TAMIL -> "ஒப்புரவு அறிக்கைகள் (Reconciliation Statements)"
            AppLanguage.HINDI -> "समाधान विवरण (Reconciliation Statements)"
            AppLanguage.ENGLISH -> "Reconciliation Statements"
        }

        drawPageHeader(canvas4, societyPrimary, societySecondary, p4Title, profile.financialYear, paint)

        var y4 = 85f
        y4 = drawUnionStatement(canvas4, 20f, 555f, y4, calcResult.unionAccountStatement, paint, linePaint, language)
        y4 += 15f
        y4 = drawMilkStatement(canvas4, 20f, 555f, y4, calcResult.milkReconciliation, paint, linePaint, language)
        y4 += 15f
        drawBankTieOutStatement(canvas4, 20f, 555f, y4, calcResult.bankReconciliation, calcResult.cashBookSummary, calcResult.cashAndBankTieOut, paint, linePaint, language)

        drawPageFooter(canvas4, 4, totalPages, paint)
        pdfDocument.finishPage(page4)

        // ================= PAGE 5: AUDIT CHECKS & SIGNATURES =================
        val pageInfo5 = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 5).create()
        val page5 = pdfDocument.startPage(pageInfo5)
        val canvas5 = page5.canvas

        val p5Title = when (language) {
            AppLanguage.TAMIL -> "தணிக்கை சோதனைகள் மற்றும் சான்றொப்பம் (Audit Report & Signatures)"
            AppLanguage.HINDI -> "लेखा परीक्षा सत्यापन जाँच एवं हस्ताक्षर (Audit Report & Signatures)"
            AppLanguage.ENGLISH -> "Audit Verification Checks & Signatures"
        }

        drawPageHeader(canvas5, societyPrimary, societySecondary, p5Title, profile.financialYear, paint)

        var y5 = 85f
        paint.typeface = boldTypeface
        paint.textSize = 10f
        paint.color = Color.parseColor("#1B5E20")
        val checksHeader = when (language) {
            AppLanguage.TAMIL -> "தானியங்கி தணிக்கை சோதனைகள் (Automated Audit Verification Checks)"
            AppLanguage.HINDI -> "स्वचालित लेखा परीक्षा सत्यापन जाँच (Automated Audit Verification Checks)"
            AppLanguage.ENGLISH -> "Automated Audit Verification Checks"
        }
        canvas5.drawText(checksHeader, 20f, y5, paint)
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
            canvas5.drawText("Rule ${check.ruleNumber}: ${check.ruleName(language)}", 65f, y5, paint)
            y5 += 11f

            paint.typeface = typeface
            paint.color = Color.DKGRAY
            canvas5.drawText(check.details(language), 65f, y5, paint)
            y5 += 13f
        }

        // Observations Section
        y5 += 8f
        paint.typeface = boldTypeface
        paint.textSize = 10f
        paint.color = Color.parseColor("#1B5E20")
        val obsHeader = when (language) {
            AppLanguage.TAMIL -> "தணிக்கையாளர் குறிப்புகள் (Auditor's Observations)"
            AppLanguage.HINDI -> "लेखा परीक्षक की टिप्पणियाँ (Auditor's Observations)"
            AppLanguage.ENGLISH -> "Auditor's Observations"
        }
        canvas5.drawText(obsHeader, 20f, y5, paint)
        y5 += 13f

        paint.textSize = 8f
        for (obs in observations) {
            paint.typeface = boldTypeface
            paint.color = Color.BLACK
            canvas5.drawText("${obs.sNo}. ${obs.observation(language)}", 20f, y5, paint)
            y5 += 11f
            paint.typeface = typeface
            paint.color = Color.DKGRAY
            canvas5.drawText("Action: ${obs.auditorRemark(language)}", 35f, y5, paint)
            y5 += 13f
        }

        val sigY = 750f
        drawSignatureBlocks(canvas5, sigY, profile, paint, linePaint, language)

        drawPageFooter(canvas5, 5, totalPages, paint)
        pdfDocument.finishPage(page5)

        pdfDocument.writeTo(outputStream)
        pdfDocument.close()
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
        language: AppLanguage
    ): Float {
        var curY = startY

        val bgPaint = Paint().apply {
            color = Color.parseColor("#E8F5E9")
            style = Paint.Style.FILL
        }
        canvas.drawRect(startX, curY - 10f, startX + width, curY + 4f, bgPaint)
        canvas.drawRect(startX, curY - 10f, startX + width, curY + 4f, linePaint)

        val sNoLbl = when (language) { AppLanguage.TAMIL -> "வ.எ"; AppLanguage.HINDI -> "क्र.सं"; AppLanguage.ENGLISH -> "No" }
        val lfLbl = "LF"
        val partLbl = when (language) { AppLanguage.TAMIL -> "விவரம்"; AppLanguage.HINDI -> "विवरण"; AppLanguage.ENGLISH -> "Particulars" }
        val schLbl = "Sch"
        val curLbl = when (language) { AppLanguage.TAMIL -> "நடப்பு"; AppLanguage.HINDI -> "चालू"; AppLanguage.ENGLISH -> "Current" }
        val prevLbl = when (language) { AppLanguage.TAMIL -> "கடந்த"; AppLanguage.HINDI -> "गत"; AppLanguage.ENGLISH -> "Previous" }

        paint.typeface = boldTypeface
        paint.textSize = 7.5f
        paint.color = Color.parseColor("#1B5E20")
        canvas.drawText(sNoLbl, startX + 2f, curY, paint)
        canvas.drawText(lfLbl, startX + 20f, curY, paint)
        canvas.drawText(partLbl, startX + 36f, curY, paint)
        canvas.drawText(schLbl, startX + 160f, curY, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText(curLbl, startX + 218f, curY, paint)
        canvas.drawText(prevLbl, startX + width - 2f, curY, paint)
        paint.textAlign = Paint.Align.LEFT

        curY += rowH

        for (line in lines) {
            if (line.isHeader) {
                val headerBg = Paint().apply { color = Color.parseColor("#F1F8E9"); style = Paint.Style.FILL }
                canvas.drawRect(startX, curY - 10f, startX + width, curY + 3f, headerBg)
                paint.typeface = boldTypeface
                paint.color = Color.parseColor("#2E7D32")
                paint.textSize = 7.5f
                canvas.drawText("${line.sNo}. ${line.particulars(language)}", startX + 4f, curY, paint)
            } else {
                paint.typeface = typeface
                paint.color = Color.BLACK
                paint.textSize = 7.5f
                canvas.drawText(line.sNo, startX + 2f, curY, paint)
                paint.color = Color.DKGRAY
                canvas.drawText(line.ledgerFolio, startX + 20f, curY, paint)
                paint.color = Color.BLACK
                val particular = line.particulars(language)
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
        language: AppLanguage
    ): Float {
        var y = startY
        paint.typeface = boldTypeface
        paint.textSize = 9.5f
        paint.color = Color.parseColor("#1B5E20")
        canvas.drawText("${schedule.scheduleNumber}: ${schedule.title(language)}", startX, y, paint)
        y += 12f

        val headerBg = Paint().apply { color = Color.parseColor("#E8F5E9"); style = Paint.Style.FILL }
        canvas.drawRect(startX, y - 9f, startX + width, y + 4f, headerBg)
        canvas.drawRect(startX, y - 9f, startX + width, y + 4f, linePaint)

        val headLbl = when (language) { AppLanguage.TAMIL -> "கணக்கு தலைப்பு"; AppLanguage.HINDI -> "खाता शीर्षक"; AppLanguage.ENGLISH -> "Head" }
        val opnLbl = when (language) { AppLanguage.TAMIL -> "தொடக்க இருப்பு"; AppLanguage.HINDI -> "प्रारंभिक शेष"; AppLanguage.ENGLISH -> "Opening" }
        val addLbl = when (language) { AppLanguage.TAMIL -> "அதிகரிப்பு"; AppLanguage.HINDI -> "वृद्धि / जोड़"; AppLanguage.ENGLISH -> "Additions" }
        val colLbl = when (language) { AppLanguage.TAMIL -> "வசூல்/குறைவு"; AppLanguage.HINDI -> "वसूल / कटौती"; AppLanguage.ENGLISH -> "Collections" }
        val clsLbl = when (language) { AppLanguage.TAMIL -> "இறுதி இருப்பு"; AppLanguage.HINDI -> "अंतिम शेष"; AppLanguage.ENGLISH -> "Closing" }

        paint.textSize = 8f
        paint.color = Color.parseColor("#1B5E20")
        canvas.drawText(headLbl, startX + 4f, y, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText(opnLbl, startX + 220f, y, paint)
        canvas.drawText(addLbl, startX + 330f, y, paint)
        canvas.drawText(colLbl, startX + 440f, y, paint)
        canvas.drawText(clsLbl, startX + width - 4f, y, paint)
        paint.textAlign = Paint.Align.LEFT

        y += 13f

        for (row in schedule.rows) {
            paint.typeface = typeface
            paint.color = Color.BLACK
            paint.textSize = 7.5f
            val name = row.name(language)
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

        val totLbl = when (language) { AppLanguage.TAMIL -> "மொத்தம்:"; AppLanguage.HINDI -> "कुल योग:"; AppLanguage.ENGLISH -> "Total:" }
        paint.typeface = boldTypeface
        paint.textSize = 8f
        paint.color = Color.BLACK
        canvas.drawText(totLbl, startX + 4f, y, paint)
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
        language: AppLanguage
    ): Float {
        var y = startY
        paint.typeface = boldTypeface
        paint.textSize = 9.5f
        paint.color = Color.parseColor("#1B5E20")
        canvas.drawText("${schedule.scheduleNumber}: ${schedule.title(language)}", startX, y, paint)
        y += 12f

        val headerBg = Paint().apply { color = Color.parseColor("#E8F5E9"); style = Paint.Style.FILL }
        canvas.drawRect(startX, y - 9f, startX + width, y + 4f, headerBg)
        canvas.drawRect(startX, y - 9f, startX + width, y + 4f, linePaint)

        val sNoLbl = when (language) { AppLanguage.TAMIL -> "வ.எண்"; AppLanguage.HINDI -> "क्र.सं"; AppLanguage.ENGLISH -> "S.No" }
        val partLbl = when (language) { AppLanguage.TAMIL -> "விவரம் (கணக்கு தலைப்பு)"; AppLanguage.HINDI -> "विवरण (खाता शीर्षक)"; AppLanguage.ENGLISH -> "Particulars (Account Head)" }
        val amtLbl = when (language) { AppLanguage.TAMIL -> "தொகை (₹)"; AppLanguage.HINDI -> "राशि (₹)"; AppLanguage.ENGLISH -> "Amount (₹)" }

        paint.textSize = 8f
        paint.color = Color.parseColor("#1B5E20")
        canvas.drawText(sNoLbl, startX + 4f, y, paint)
        canvas.drawText(partLbl, startX + 40f, y, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText(amtLbl, startX + width - 6f, y, paint)
        paint.textAlign = Paint.Align.LEFT
        y += 13f

        for (row in schedule.rows) {
            paint.typeface = typeface
            paint.color = Color.BLACK
            paint.textSize = 7.5f
            canvas.drawText(row.sNo, startX + 4f, y, paint)
            val name = row.name(language)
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
        val totSchLbl = when (language) { AppLanguage.TAMIL -> "மொத்த அட்டவணைத் தொகை:"; AppLanguage.HINDI -> "कुल अनुसूची राशि:"; AppLanguage.ENGLISH -> "Total Schedule Amount:" }
        canvas.drawText(totSchLbl, startX + 40f, y, paint)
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
        language: AppLanguage
    ): Float {
        var y = startY
        paint.typeface = boldTypeface
        paint.textSize = 10f
        paint.color = Color.parseColor("#1B5E20")
        val uTitle = when (language) {
            AppLanguage.TAMIL -> "1. ஒன்றியக் கணக்கு மற்றும் பிடித்தங்கள் அறிக்கை (Union Account)"
            AppLanguage.HINDI -> "1. संघ खाता एवं कटौती विवरण (Union Account)"
            AppLanguage.ENGLISH -> "1. Union Account & Bank Realization"
        }
        canvas.drawText(uTitle, startX, y, paint)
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
        language: AppLanguage
    ): Float {
        var y = startY
        paint.typeface = boldTypeface
        paint.textSize = 10f
        paint.color = Color.parseColor("#1B5E20")
        val mTitle = when (language) {
            AppLanguage.TAMIL -> "2. பால் அளவு மற்றும் மதிப்பு ஒப்புரவு அறிக்கை (Milk Reconciliation)"
            AppLanguage.HINDI -> "2. दुग्ध मात्रा एवं मूल्य समाधान विवरण (Milk Reconciliation)"
            AppLanguage.ENGLISH -> "2. Milk Quantity & Value Statement"
        }
        canvas.drawText(mTitle, startX, y, paint)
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
        language: AppLanguage
    ) {
        var y = startY
        paint.typeface = boldTypeface
        paint.textSize = 10f
        paint.color = Color.parseColor("#1B5E20")
        val bTitle = when (language) {
            AppLanguage.TAMIL -> "3. வங்கி மற்றும் ரொக்க இருப்பு ஒப்புரவு (Bank Reconciliation & Cash Tie-out)"
            AppLanguage.HINDI -> "3. बैंक एवं रोकड़ समाधान विवरण (Bank Reconciliation & Cash Tie-out)"
            AppLanguage.ENGLISH -> "3. Bank Reconciliation & Cash Tie-out"
        }
        canvas.drawText(bTitle, startX, y, paint)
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

    private fun drawSignatureBlocks(canvas: Canvas, y: Float, profile: com.audit.rcgenerator.domain.model.SocietyProfile, paint: Paint, linePaint: Paint, language: AppLanguage) {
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
        val secLbl = when (language) { AppLanguage.TAMIL -> "செயலாளர் (Secretary)"; AppLanguage.HINDI -> "सचिव (Secretary)"; AppLanguage.ENGLISH -> "Secretary" }
        canvas.drawText(secLbl, col1, textY, paint)
        canvas.drawText(profile.societyCode, col1, textY + 11f, paint)

        val audLbl = when (language) { AppLanguage.TAMIL -> "தணிக்கையாளர் (Auditor)"; AppLanguage.HINDI -> "लेखा परीक्षक (Auditor)"; AppLanguage.ENGLISH -> "Auditor" }
        canvas.drawText(audLbl, col2, textY, paint)
        canvas.drawText(profile.auditorName, col2, textY + 11f, paint)
        canvas.drawText(profile.auditorDesignation(language), col2, textY + 22f, paint)

        val dirLbl = when (language) { AppLanguage.TAMIL -> "துணை இயக்குநர் / தணிக்கை அலுவலகம்"; AppLanguage.HINDI -> "उप निदेशक / लेखा परीक्षा कार्यालय"; AppLanguage.ENGLISH -> "Directorate of Audit" }
        val deptLbl = when (language) { AppLanguage.TAMIL -> "கூட்டுறவு தணிக்கைத் துறை"; AppLanguage.HINDI -> "सहकारी लेखा परीक्षा विभाग"; AppLanguage.ENGLISH -> "Department of Cooperative Audit" }
        canvas.drawText(dirLbl, col3, textY, paint)
        canvas.drawText(deptLbl, col3, textY + 11f, paint)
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
