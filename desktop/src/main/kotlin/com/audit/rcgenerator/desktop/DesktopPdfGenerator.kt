package com.audit.rcgenerator.desktop

import com.audit.rcgenerator.domain.engine.CalculationEngine
import com.audit.rcgenerator.domain.engine.ValidationEngine
import com.audit.rcgenerator.domain.model.*
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.pdmodel.PDPage
import org.apache.pdfbox.pdmodel.PDPageContentStream
import org.apache.pdfbox.pdmodel.common.PDRectangle
import org.apache.pdfbox.pdmodel.font.PDFont
import org.apache.pdfbox.pdmodel.font.PDType0Font
import org.apache.pdfbox.pdmodel.font.PDType1Font
import java.awt.Color
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

object DesktopPdfGenerator {

    fun generatePdf(
        outputFile: File,
        calcResult: CalculationEngine.CalculationResult,
        validation: ValidationEngine.ValidationSummary,
        observations: List<AuditObservation>,
        language: AppLanguage = AppLanguage.TAMIL
    ) {
        FileOutputStream(outputFile).use { fos ->
            writePdfToStream(fos, calcResult, validation, observations, language)
        }
    }

    fun writePdfToStream(
        outputStream: OutputStream,
        calcResult: CalculationEngine.CalculationResult,
        validation: ValidationEngine.ValidationSummary,
        observations: List<AuditObservation>,
        language: AppLanguage = AppLanguage.TAMIL
    ) {
        val document = PDDocument()
        try {
            // Load bundled fonts if available, or fall back to standard Helvetica
            val baseFont: PDFont = try {
                val fontStream = when (language) {
                    AppLanguage.TAMIL -> javaClass.getResourceAsStream("/fonts/NotoSansTamil.ttf")
                    AppLanguage.HINDI -> javaClass.getResourceAsStream("/fonts/NotoSansDevanagari.ttf")
                    AppLanguage.ENGLISH -> javaClass.getResourceAsStream("/fonts/NotoSansTamil.ttf")
                }
                if (fontStream != null) {
                    PDType0Font.load(document, fontStream)
                } else {
                    PDType1Font.HELVETICA
                }
            } catch (e: Exception) {
                PDType1Font.HELVETICA
            }

            val boldFont: PDFont = try {
                val fontStream = when (language) {
                    AppLanguage.TAMIL -> javaClass.getResourceAsStream("/fonts/NotoSansTamil.ttf")
                    AppLanguage.HINDI -> javaClass.getResourceAsStream("/fonts/NotoSansDevanagari.ttf")
                    AppLanguage.ENGLISH -> javaClass.getResourceAsStream("/fonts/NotoSansTamil.ttf")
                }
                if (fontStream != null) {
                    PDType0Font.load(document, fontStream)
                } else {
                    PDType1Font.HELVETICA_BOLD
                }
            } catch (e: Exception) {
                PDType1Font.HELVETICA_BOLD
            }

            val profile = calcResult.statement.societyProfile
            val strings = AuditStrings.get(language)

            // Page 1: Receipts & Charges Statement
            val page1 = PDPage(PDRectangle.A4)
            document.addPage(page1)
            var cs = PDPageContentStream(document, page1)

            val pageWidth = PDRectangle.A4.width
            val pageHeight = PDRectangle.A4.height

            // Header Banner
            cs.setNonStrokingColor(Color(0x1B, 0x5E, 0x20))
            cs.addRect(20f, pageHeight - 50f, pageWidth - 40f, 32f)
            cs.fill()

            cs.setNonStrokingColor(Color.WHITE)
            cs.beginText()
            cs.setFont(boldFont, 12f)
            val titleText = "${profile.societyName(language)} (${profile.societyCode})"
            val titleW = boldFont.getStringWidth(titleText) / 1000f * 12f
            cs.newLineAtOffset((pageWidth - titleW) / 2f, pageHeight - 32f)
            cs.showText(titleText)
            cs.endText()

            cs.beginText()
            cs.setFont(baseFont, 9f)
            val subText = "Receipts & Charges Audit Statement | FY: ${profile.financialYear} (Comparative: ${profile.previousFinancialYear})"
            val subW = baseFont.getStringWidth(subText) / 1000f * 9f
            cs.newLineAtOffset((pageWidth - subW) / 2f, pageHeight - 44f)
            cs.showText(subText)
            cs.endText()

            // Balance Summary Callout
            var curY = pageHeight - 75f
            val isBalanced = calcResult.statement.isBalanced
            val bannerColor = if (isBalanced) Color(0xE8, 0xF5, 0xE9) else Color(0xFF, 0xEB, 0xEE)
            val textColor = if (isBalanced) Color(0x2E, 0x7D, 0x32) else Color(0xC6, 0x28, 0x28)

            cs.setNonStrokingColor(bannerColor)
            cs.addRect(20f, curY - 14f, pageWidth - 40f, 20f)
            cs.fill()

            cs.setNonStrokingColor(textColor)
            cs.beginText()
            cs.setFont(boldFont, 9.5f)
            cs.newLineAtOffset(28f, curY - 8f)
            val balText = if (isBalanced) {
                "✓ BALANCED: Total Receipts + Opening = Total Payments + Closing (₹ ${calcResult.statement.grandTotalReceiptsCurrent})"
            } else {
                "✗ UNBALANCED: Receipts Grand Total != Payments Grand Total (Diff: ₹ ${calcResult.statement.balanceDifference})"
            }
            cs.showText(balText)
            cs.endText()

            // Table headers
            curY -= 30f
            val halfW = (pageWidth - 46f) / 2f
            val leftX = 20f
            val rightX = 26f + halfW

            // Column Header Box
            cs.setNonStrokingColor(Color(0x1B, 0x5E, 0x20))
            cs.beginText()
            cs.setFont(boldFont, 9f)
            cs.newLineAtOffset(leftX, curY)
            cs.showText("RECEIPTS (வரவுகள் / प्राप्तियाँ)")
            cs.endText()

            cs.beginText()
            cs.setFont(boldFont, 9f)
            cs.newLineAtOffset(rightX, curY)
            cs.showText("PAYMENTS (வழங்கல்கள் / भुगतान)")
            cs.endText()

            curY -= 15f
            cs.setStrokingColor(Color(0xCC, 0xCC, 0xCC))
            cs.setLineWidth(0.8f)
            cs.moveTo(20f, curY)
            cs.lineTo(pageWidth - 20f, curY)
            cs.stroke()

            // Draw line items (up to 20 rows per column)
            val recLines = calcResult.statement.receiptsLines.take(24)
            val payLines = calcResult.statement.paymentsLines.take(24)
            val maxLines = maxOf(recLines.size, payLines.size)

            val rowH = 13f
            var rowY = curY - 12f

            for (i in 0 until maxLines) {
                if (i < recLines.size) {
                    val rl = recLines[i]
                    cs.setNonStrokingColor(Color.BLACK)
                    cs.beginText()
                    cs.setFont(if (rl.isHeader) boldFont else baseFont, 7.5f)
                    cs.newLineAtOffset(leftX, rowY)
                    val p = rl.particulars(language)
                    val truncated = if (p.length > 22) p.take(21) + "…" else p
                    cs.showText("${rl.sNo}. $truncated")
                    cs.endText()

                    if (!rl.isHeader) {
                        cs.beginText()
                        cs.setFont(baseFont, 7.5f)
                        cs.newLineAtOffset(leftX + halfW - 45f, rowY)
                        cs.showText(rl.currentYearAmount)
                        cs.endText()
                    }
                }

                if (i < payLines.size) {
                    val pl = payLines[i]
                    cs.setNonStrokingColor(Color.BLACK)
                    cs.beginText()
                    cs.setFont(if (pl.isHeader) boldFont else baseFont, 7.5f)
                    cs.newLineAtOffset(rightX, rowY)
                    val p = pl.particulars(language)
                    val truncated = if (p.length > 22) p.take(21) + "…" else p
                    cs.showText("${pl.sNo}. $truncated")
                    cs.endText()

                    if (!pl.isHeader) {
                        cs.beginText()
                        cs.setFont(baseFont, 7.5f)
                        cs.newLineAtOffset(rightX + halfW - 45f, rowY)
                        cs.showText(pl.currentYearAmount)
                        cs.endText()
                    }
                }

                rowY -= rowH
            }

            // Summary Totals
            rowY -= 8f
            cs.setNonStrokingColor(Color(0xF9, 0xFB, 0xE7))
            cs.addRect(20f, rowY - 35f, pageWidth - 40f, 40f)
            cs.fill()

            cs.setNonStrokingColor(Color(0x1B, 0x5E, 0x20))
            cs.beginText()
            cs.setFont(boldFont, 8f)
            cs.newLineAtOffset(leftX + 6f, rowY - 10f)
            cs.showText("Total Receipts: ₹ ${calcResult.statement.totalReceiptsCurrent}  |  Opening: ₹ ${calcResult.statement.openingBalanceCurrent}")
            cs.endText()

            cs.beginText()
            cs.setFont(boldFont, 8.5f)
            cs.newLineAtOffset(leftX + 6f, rowY - 24f)
            cs.showText("GRAND TOTAL RECEIPTS: ₹ ${calcResult.statement.grandTotalReceiptsCurrent}")
            cs.endText()

            cs.beginText()
            cs.setFont(boldFont, 8f)
            cs.newLineAtOffset(rightX + 6f, rowY - 10f)
            cs.showText("Total Payments: ₹ ${calcResult.statement.totalPaymentsCurrent}  |  Closing: ₹ ${calcResult.statement.closingBalanceCurrent}")
            cs.endText()

            cs.beginText()
            cs.setFont(boldFont, 8.5f)
            cs.newLineAtOffset(rightX + 6f, rowY - 24f)
            cs.showText("GRAND TOTAL PAYMENTS: ₹ ${calcResult.statement.grandTotalPaymentsCurrent}")
            cs.endText()

            // Footer
            cs.setNonStrokingColor(Color.GRAY)
            cs.beginText()
            cs.setFont(baseFont, 7.5f)
            cs.newLineAtOffset(20f, 25f)
            cs.showText("R&C Generator Desktop Application – Department of Cooperative Audit | Page 1 of 1")
            cs.endText()

            cs.close()

            document.save(outputStream)
        } finally {
            document.close()
        }
    }

    fun generatePrintableHtml(
        file: File,
        calcResult: CalculationEngine.CalculationResult,
        validation: ValidationEngine.ValidationSummary,
        observations: List<AuditObservation>,
        language: AppLanguage = AppLanguage.TAMIL
    ) {
        val stmt = calcResult.statement
        val profile = stmt.societyProfile
        val strings = AuditStrings.get(language)

        val html = buildString {
            append("""<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<title>Receipts & Charges Audit Report - ${escape(profile.societyName(language))}</title>
<style>
  @page { size: A4 landscape; margin: 12mm; }
  body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; font-size: 11px; margin: 0; padding: 12px; color: #111; }
  .header-box { text-align: center; border-bottom: 2px solid #1b5e20; padding-bottom: 8px; margin-bottom: 12px; }
  .header-box h1 { margin: 0; color: #1b5e20; font-size: 17px; }
  .header-box h2 { margin: 3px 0; color: #333; font-size: 13px; font-weight: normal; }
  .header-box p { margin: 2px 0; color: #666; font-size: 10px; }
  .banner-balanced { background: #e8f5e9; border: 1px solid #2e7d32; color: #2e7d32; padding: 6px 12px; font-weight: bold; font-size: 12px; border-radius: 4px; margin-bottom: 12px; text-align: center; }
  .banner-unbalanced { background: #ffebee; border: 1px solid #c62828; color: #c62828; padding: 6px 12px; font-weight: bold; font-size: 12px; border-radius: 4px; margin-bottom: 12px; text-align: center; }
  .split-container { display: flex; gap: 16px; margin-bottom: 12px; }
  .split-col { flex: 1; }
  table.audit-table { width: 100%; border-collapse: collapse; font-size: 10px; }
  table.audit-table th { background: #1b5e20; color: white; padding: 5px 6px; text-align: left; font-weight: bold; border: 1px solid #1b5e20; }
  table.audit-table td { padding: 4px 6px; border: 1px solid #e0e0e0; }
  table.audit-table tr.header-row { background: #f1f8e9; font-weight: bold; color: #2e7d32; }
  table.audit-table tr.summary-row { background: #f9fbe7; font-weight: bold; }
  .text-right { text-align: right; }
  .text-center { text-align: center; }
  .status-pass { color: #2e7d32; font-weight: bold; }
  .status-warn { color: #e65100; font-weight: bold; }
  .status-fail { color: #c62828; font-weight: bold; }
  .signature-bar { display: flex; justify-content: space-between; margin-top: 25px; padding-top: 10px; border-top: 1px solid #999; font-size: 10px; }
  @media print {
    .no-print { display: none; }
  }
</style>
</head>
<body>
<div class="no-print" style="margin-bottom: 10px; text-align: right;">
  <button onclick="window.print()" style="padding: 6px 14px; background: #1b5e20; color: white; border: none; border-radius: 4px; cursor: pointer; font-weight: bold;">🖨️ Print / Save as PDF</button>
</div>

<div class="header-box">
  <h1>${escape(profile.societyName(language))}</h1>
  <h2>${escape(if (language == AppLanguage.TAMIL) profile.societyNameEn else profile.societyNameTa)} | Code: ${escape(profile.societyCode)}</h2>
  <p>Receipts & Charges Audit Statement | Financial Year: ${escape(profile.financialYear)} (Comparative: ${escape(profile.previousFinancialYear)})</p>
</div>

${if (stmt.isBalanced) 
    """<div class="banner-balanced">✓ BALANCED: Total Receipts + Opening Balance = Total Payments + Closing Balance (₹ ${stmt.grandTotalReceiptsCurrent})</div>"""
  else 
    """<div class="banner-unbalanced">✗ UNBALANCED: Balance Difference: ₹ ${stmt.balanceDifference}</div>"""
}

<div class="split-container">
  <div class="split-col">
    <table class="audit-table">
      <thead>
        <tr>
          <th style="width: 30px;">No</th>
          <th style="width: 25px;">LF</th>
          <th>RECEIPTS (வரவுகள் / प्राप्तियाँ)</th>
          <th style="width: 30px;">Sch</th>
          <th class="text-right" style="width: 80px;">Current (₹)</th>
          <th class="text-right" style="width: 75px;">Previous (₹)</th>
        </tr>
      </thead>
      <tbody>
""")
            for (l in stmt.receiptsLines) {
                if (l.isHeader) {
                    append("""        <tr class="header-row">
          <td colspan="6">${escape(l.sNo)}. ${escape(l.particulars(language))}</td>
        </tr>
""")
                } else {
                    append("""        <tr>
          <td class="text-center">${escape(l.sNo)}</td>
          <td class="text-center" style="color: #666;">${escape(l.ledgerFolio)}</td>
          <td>${escape(l.particulars(language))}</td>
          <td class="text-center" style="color: #666;">${escape(l.scheduleNo)}</td>
          <td class="text-right" style="font-weight: bold;">${l.currentYearAmount}</td>
          <td class="text-right" style="color: #555;">${l.previousYearAmount}</td>
        </tr>
""")
                }
            }
            append("""        <tr class="summary-row">
          <td colspan="4">Total Receipts</td>
          <td class="text-right">${stmt.totalReceiptsCurrent}</td>
          <td class="text-right">${stmt.totalReceiptsPrevious}</td>
        </tr>
        <tr class="summary-row">
          <td colspan="4">Opening Balance</td>
          <td class="text-right">${stmt.openingBalanceCurrent}</td>
          <td class="text-right">${stmt.openingBalancePrevious}</td>
        </tr>
        <tr class="summary-row" style="background: #e8f5e9; font-size: 11px;">
          <td colspan="4">GRAND TOTAL RECEIPTS</td>
          <td class="text-right" style="color: #1b5e20;">₹ ${stmt.grandTotalReceiptsCurrent}</td>
          <td class="text-right">₹ ${stmt.grandTotalReceiptsPrevious}</td>
        </tr>
      </tbody>
    </table>
  </div>

  <div class="split-col">
    <table class="audit-table">
      <thead>
        <tr>
          <th style="width: 30px;">No</th>
          <th style="width: 25px;">LF</th>
          <th>PAYMENTS (வழங்கல்கள் / भुगतान)</th>
          <th style="width: 30px;">Sch</th>
          <th class="text-right" style="width: 80px;">Current (₹)</th>
          <th class="text-right" style="width: 75px;">Previous (₹)</th>
        </tr>
      </thead>
      <tbody>
""")
            for (l in stmt.paymentsLines) {
                if (l.isHeader) {
                    append("""        <tr class="header-row">
          <td colspan="6">${escape(l.sNo)}. ${escape(l.particulars(language))}</td>
        </tr>
""")
                } else {
                    append("""        <tr>
          <td class="text-center">${escape(l.sNo)}</td>
          <td class="text-center" style="color: #666;">${escape(l.ledgerFolio)}</td>
          <td>${escape(l.particulars(language))}</td>
          <td class="text-center" style="color: #666;">${escape(l.scheduleNo)}</td>
          <td class="text-right" style="font-weight: bold;">${l.currentYearAmount}</td>
          <td class="text-right" style="color: #555;">${l.previousYearAmount}</td>
        </tr>
""")
                }
            }
            append("""        <tr class="summary-row">
          <td colspan="4">Total Payments</td>
          <td class="text-right">${stmt.totalPaymentsCurrent}</td>
          <td class="text-right">${stmt.totalPaymentsPrevious}</td>
        </tr>
        <tr class="summary-row">
          <td colspan="4">Closing Balance</td>
          <td class="text-right">${stmt.closingBalanceCurrent}</td>
          <td class="text-right">${stmt.closingBalancePrevious}</td>
        </tr>
        <tr class="summary-row" style="background: #e8f5e9; font-size: 11px;">
          <td colspan="4">GRAND TOTAL PAYMENTS</td>
          <td class="text-right" style="color: #1b5e20;">₹ ${stmt.grandTotalPaymentsCurrent}</td>
          <td class="text-right">₹ ${stmt.grandTotalPaymentsPrevious}</td>
        </tr>
      </tbody>
    </table>
  </div>
</div>

<div class="signature-bar">
  <div>
    <strong>Secretary</strong><br>
    ${escape(profile.societyCode)}
  </div>
  <div style="text-align: center;">
    <strong>Auditor</strong><br>
    ${escape(profile.auditorName)}<br>
    ${escape(profile.auditorDesignation(language))}
  </div>
  <div style="text-align: right;">
    <strong>Department of Cooperative Audit</strong><br>
    Date: ${escape(profile.auditDate)}
  </div>
</div>

</body>
</html>
""")
        }
        file.writeText(html, Charsets.UTF_8)
    }

    private fun escape(text: String?): String {
        if (text == null) return ""
        return text.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;")
    }
}

