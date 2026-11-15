package com.audit.rcgenerator.export

import android.content.Context
import com.audit.rcgenerator.domain.engine.CalculationEngine
import com.audit.rcgenerator.domain.engine.ValidationEngine
import com.audit.rcgenerator.domain.model.AppLanguage
import com.audit.rcgenerator.domain.model.AuditObservation
import com.audit.rcgenerator.domain.model.MoneyUtils
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.nio.charset.StandardCharsets

class ExcelExportGenerator(private val context: Context) {

    fun generateExcelXml(
        calcResult: CalculationEngine.CalculationResult,
        validation: ValidationEngine.ValidationSummary,
        observations: List<AuditObservation>,
        language: AppLanguage = AppLanguage.TAMIL
    ): File {
        val stmt = calcResult.statement
        val profile = stmt.societyProfile

        val reportsDir = File(context.filesDir, "reports")
        if (!reportsDir.exists()) reportsDir.mkdirs()
        val outputFile = File(reportsDir, "RC_Statement_${profile.societyCode.replace(" ", "_")}_${profile.financialYear.replace("-", "_")}.xls")

        FileOutputStream(outputFile).use { fos ->
            writeExcelToStream(fos, calcResult, validation, observations, language)
        }

        return outputFile
    }

    fun writeExcelToStream(
        outputStream: OutputStream,
        calcResult: CalculationEngine.CalculationResult,
        validation: ValidationEngine.ValidationSummary,
        observations: List<AuditObservation>,
        language: AppLanguage = AppLanguage.TAMIL
    ) {
        val stmt = calcResult.statement
        val profile = stmt.societyProfile

        val sb = StringBuilder()
        sb.append("""<?xml version="1.0" encoding="UTF-8"?>
<?mso-application progid="Excel.Sheet"?>
<Workbook xmlns="urn:schemas-microsoft-com:office:spreadsheet"
 xmlns:o="urn:schemas-microsoft-com:office:office"
 xmlns:x="urn:schemas-microsoft-com:office:excel"
 xmlns:ss="urn:schemas-microsoft-com:office:spreadsheet"
 xmlns:html="http://www.w3.org/TR/REC-html40">
 <Styles>
  <Style ss:ID="Default" ss:Name="Normal">
   <Alignment ss:Vertical="Center"/>
   <Borders/>
   <Font ss:FontName="Calibri" ss:Size="11" ss:Color="#000000"/>
   <Interior/>
   <NumberFormat/>
   <Protection/>
  </Style>
  <Style ss:ID="HeaderStyle">
   <Font ss:FontName="Calibri" ss:Size="12" ss:Bold="1" ss:Color="#FFFFFF"/>
   <Interior ss:Color="#1B5E20" ss:Pattern="Solid"/>
   <Alignment ss:Horizontal="Center" ss:Vertical="Center"/>
  </Style>
  <Style ss:ID="SubHeaderStyle">
   <Font ss:FontName="Calibri" ss:Size="11" ss:Bold="1" ss:Color="#1B5E20"/>
   <Interior ss:Color="#E8F5E9" ss:Pattern="Solid"/>
   <Alignment ss:Horizontal="Left" ss:Vertical="Center"/>
  </Style>
  <Style ss:ID="BoldStyle">
   <Font ss:FontName="Calibri" ss:Size="11" ss:Bold="1"/>
  </Style>
  <Style ss:ID="CurrencyStyle">
   <Alignment ss:Horizontal="Right" ss:Vertical="Center"/>
   <NumberFormat ss:Format="#,##0.00"/>
  </Style>
  <Style ss:ID="PassStyle">
   <Font ss:FontName="Calibri" ss:Size="11" ss:Bold="1" ss:Color="#2E7D32"/>
  </Style>
  <Style ss:ID="FailStyle">
   <Font ss:FontName="Calibri" ss:Size="11" ss:Bold="1" ss:Color="#C62828"/>
  </Style>
 </Styles>
""")

        // --- WORKSHEET 1: R&C STATEMENT ---
        sb.append(""" <Worksheet ss:Name="Receipts &amp; Charges">
  <Table ss:DefaultColumnWidth="120">
   <Column ss:Width="50"/>
   <Column ss:Width="60"/>
   <Column ss:Width="190"/>
   <Column ss:Width="190"/>
   <Column ss:Width="190"/>
   <Column ss:Width="80"/>
   <Column ss:Width="120"/>
   <Column ss:Width="120"/>
   <Row>
    <Cell ss:MergeAcross="7" ss:StyleID="HeaderStyle"><Data ss:Type="String">${escapeXml(profile.societyNameTa)} | ${escapeXml(profile.societyNameEn)} | ${escapeXml(profile.societyNameHi)}</Data></Cell>
   </Row>
   <Row>
    <Cell ss:MergeAcross="7" ss:StyleID="SubHeaderStyle"><Data ss:Type="String">Receipts &amp; Charges Audit Statement | Financial Year: ${escapeXml(profile.financialYear)}</Data></Cell>
   </Row>
   <Row><Cell><Data ss:Type="String"></Data></Cell></Row>
   <Row>
    <Cell ss:MergeAcross="7" ss:StyleID="SubHeaderStyle"><Data ss:Type="String">வரவுகள் / प्राप्तियाँ (RECEIPTS)</Data></Cell>
   </Row>
   <Row ss:StyleID="BoldStyle">
    <Cell><Data ss:Type="String">S.No</Data></Cell>
    <Cell><Data ss:Type="String">L.F.</Data></Cell>
    <Cell><Data ss:Type="String">Particulars (Tamil)</Data></Cell>
    <Cell><Data ss:Type="String">Particulars (English)</Data></Cell>
    <Cell><Data ss:Type="String">Particulars (Hindi)</Data></Cell>
    <Cell><Data ss:Type="String">Schedule</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="String">Current Year (₹)</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="String">Previous Year (₹)</Data></Cell>
   </Row>
""")
        for (l in stmt.receiptsLines) {
            sb.append("""   <Row>
    <Cell><Data ss:Type="String">${escapeXml(l.sNo)}</Data></Cell>
    <Cell><Data ss:Type="String">${escapeXml(l.ledgerFolio)}</Data></Cell>
    <Cell><Data ss:Type="String">${escapeXml(l.particularsTa)}</Data></Cell>
    <Cell><Data ss:Type="String">${escapeXml(l.particularsEn)}</Data></Cell>
    <Cell><Data ss:Type="String">${escapeXml(l.particularsHi)}</Data></Cell>
    <Cell><Data ss:Type="String">${escapeXml(l.scheduleNo)}</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="${if (l.isHeader) "String" else "Number"}">${if (l.isHeader) "" else l.currentYearBD()}</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="${if (l.isHeader) "String" else "Number"}">${if (l.isHeader) "" else l.previousYearBD()}</Data></Cell>
   </Row>
""")
        }
        sb.append("""   <Row ss:StyleID="BoldStyle">
    <Cell ss:MergeAcross="5"><Data ss:Type="String">மொத்த வரவு / कुल प्राप्तियाँ (Total Receipts)</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="Number">${stmt.totalReceiptsCurrentBD()}</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="Number">${MoneyUtils.of(stmt.totalReceiptsPrevious)}</Data></Cell>
   </Row>
   <Row ss:StyleID="BoldStyle">
    <Cell ss:MergeAcross="5"><Data ss:Type="String">தொடக்க இருப்பு / प्रारंभिक शेष (Opening Balance)</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="Number">${stmt.openingBalanceCurrentBD()}</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="Number">${MoneyUtils.of(stmt.openingBalancePrevious)}</Data></Cell>
   </Row>
   <Row ss:StyleID="HeaderStyle">
    <Cell ss:MergeAcross="5"><Data ss:Type="String">மொத்த வரவுகள் / कुल योग (Grand Total Receipts)</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="Number">${stmt.grandTotalReceiptsCurrentBD()}</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="Number">${MoneyUtils.of(stmt.grandTotalReceiptsPrevious)}</Data></Cell>
   </Row>
   <Row><Cell><Data ss:Type="String"></Data></Cell></Row>
   <Row>
    <Cell ss:MergeAcross="7" ss:StyleID="SubHeaderStyle"><Data ss:Type="String">வழங்கல்கள் / செலவுகள் / भुगतान (PAYMENTS)</Data></Cell>
   </Row>
   <Row ss:StyleID="BoldStyle">
    <Cell><Data ss:Type="String">S.No</Data></Cell>
    <Cell><Data ss:Type="String">L.F.</Data></Cell>
    <Cell><Data ss:Type="String">Particulars (Tamil)</Data></Cell>
    <Cell><Data ss:Type="String">Particulars (English)</Data></Cell>
    <Cell><Data ss:Type="String">Particulars (Hindi)</Data></Cell>
    <Cell><Data ss:Type="String">Schedule</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="String">Current Year (₹)</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="String">Previous Year (₹)</Data></Cell>
   </Row>
""")
        for (l in stmt.paymentsLines) {
            sb.append("""   <Row>
    <Cell><Data ss:Type="String">${escapeXml(l.sNo)}</Data></Cell>
    <Cell><Data ss:Type="String">${escapeXml(l.ledgerFolio)}</Data></Cell>
    <Cell><Data ss:Type="String">${escapeXml(l.particularsTa)}</Data></Cell>
    <Cell><Data ss:Type="String">${escapeXml(l.particularsEn)}</Data></Cell>
    <Cell><Data ss:Type="String">${escapeXml(l.particularsHi)}</Data></Cell>
    <Cell><Data ss:Type="String">${escapeXml(l.scheduleNo)}</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="${if (l.isHeader) "String" else "Number"}">${if (l.isHeader) "" else l.currentYearBD()}</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="${if (l.isHeader) "String" else "Number"}">${if (l.isHeader) "" else l.previousYearBD()}</Data></Cell>
   </Row>
""")
        }
        sb.append("""   <Row ss:StyleID="BoldStyle">
    <Cell ss:MergeAcross="5"><Data ss:Type="String">மொத்த செலவு / कुल भुगतान (Total Payments)</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="Number">${stmt.totalPaymentsCurrentBD()}</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="Number">${MoneyUtils.of(stmt.totalPaymentsPrevious)}</Data></Cell>
   </Row>
   <Row ss:StyleID="BoldStyle">
    <Cell ss:MergeAcross="5"><Data ss:Type="String">இறுதி இருப்பு / अंतिम शेष (Closing Balance)</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="Number">${stmt.closingBalanceCurrentBD()}</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="Number">${MoneyUtils.of(stmt.closingBalancePrevious)}</Data></Cell>
   </Row>
   <Row ss:StyleID="HeaderStyle">
    <Cell ss:MergeAcross="5"><Data ss:Type="String">மொத்த செலவுகள் / कुल योग (Grand Total Payments)</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="Number">${stmt.grandTotalPaymentsCurrentBD()}</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="Number">${MoneyUtils.of(stmt.grandTotalPaymentsPrevious)}</Data></Cell>
   </Row>
  </Table>
 </Worksheet>
""")

        // --- WORKSHEET 2: SUNDRY DEBTORS & CREDITORS ---
        sb.append(""" <Worksheet ss:Name="Sundry Schedules">
  <Table ss:DefaultColumnWidth="120">
   <Column ss:Width="180"/>
   <Column ss:Width="180"/>
   <Column ss:Width="180"/>
   <Column ss:Width="110"/>
   <Column ss:Width="110"/>
   <Column ss:Width="110"/>
   <Column ss:Width="110"/>
   <Row>
    <Cell ss:MergeAcross="6" ss:StyleID="HeaderStyle"><Data ss:Type="String">Schedule 5: Sundry Debtors (வரவேண்டிய இனங்கள் / विविध देनदार)</Data></Cell>
   </Row>
   <Row ss:StyleID="BoldStyle">
    <Cell><Data ss:Type="String">Account Head (Tamil)</Data></Cell>
    <Cell><Data ss:Type="String">Account Head (English)</Data></Cell>
    <Cell><Data ss:Type="String">Account Head (Hindi)</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="String">Opening (₹)</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="String">Additions (₹)</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="String">Collections (₹)</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="String">Closing (₹)</Data></Cell>
   </Row>
""")
        for (r in calcResult.debtorsSchedule.rows) {
            sb.append("""   <Row>
    <Cell><Data ss:Type="String">${escapeXml(r.nameTa)}</Data></Cell>
    <Cell><Data ss:Type="String">${escapeXml(r.nameEn)}</Data></Cell>
    <Cell><Data ss:Type="String">${escapeXml(r.nameHi)}</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="Number">${r.openingBD()}</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="Number">${r.additionsBD()}</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="Number">${r.deductionsBD()}</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="Number">${r.closingBD()}</Data></Cell>
   </Row>
""")
        }
        sb.append("""   <Row ss:StyleID="BoldStyle">
    <Cell ss:MergeAcross="2"><Data ss:Type="String">Total Debtors</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="Number">${calcResult.debtorsSchedule.totalOpeningBD()}</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="Number">${calcResult.debtorsSchedule.totalAdditionsBD()}</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="Number">${calcResult.debtorsSchedule.totalDeductionsBD()}</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="Number">${calcResult.debtorsSchedule.totalClosingBD()}</Data></Cell>
   </Row>
   <Row><Cell><Data ss:Type="String"></Data></Cell></Row>
   <Row>
    <Cell ss:MergeAcross="6" ss:StyleID="HeaderStyle"><Data ss:Type="String">Schedule 6: Sundry Creditors (கொடுபட வேண்டியது / विविध लेनदार)</Data></Cell>
   </Row>
   <Row ss:StyleID="BoldStyle">
    <Cell><Data ss:Type="String">Account Head (Tamil)</Data></Cell>
    <Cell><Data ss:Type="String">Account Head (English)</Data></Cell>
    <Cell><Data ss:Type="String">Account Head (Hindi)</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="String">Opening (₹)</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="String">Additions (₹)</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="String">Payments (₹)</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="String">Closing (₹)</Data></Cell>
   </Row>
""")
        for (r in calcResult.creditorsSchedule.rows) {
            sb.append("""   <Row>
    <Cell><Data ss:Type="String">${escapeXml(r.nameTa)}</Data></Cell>
    <Cell><Data ss:Type="String">${escapeXml(r.nameEn)}</Data></Cell>
    <Cell><Data ss:Type="String">${escapeXml(r.nameHi)}</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="Number">${r.openingBD()}</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="Number">${r.additionsBD()}</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="Number">${r.deductionsBD()}</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="Number">${r.closingBD()}</Data></Cell>
   </Row>
""")
        }
        sb.append("""   <Row ss:StyleID="BoldStyle">
    <Cell ss:MergeAcross="2"><Data ss:Type="String">Total Creditors</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="Number">${calcResult.creditorsSchedule.totalOpeningBD()}</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="Number">${calcResult.creditorsSchedule.totalAdditionsBD()}</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="Number">${calcResult.creditorsSchedule.totalDeductionsBD()}</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="Number">${calcResult.creditorsSchedule.totalClosingBD()}</Data></Cell>
   </Row>
  </Table>
 </Worksheet>
""")

        // --- WORKSHEET 3: ADDITIONAL SCHEDULES (1, 8, 9) ---
        sb.append(""" <Worksheet ss:Name="Income &amp; Exp Schedules">
  <Table ss:DefaultColumnWidth="120">
   <Column ss:Width="60"/>
   <Column ss:Width="180"/>
   <Column ss:Width="180"/>
   <Column ss:Width="180"/>
   <Column ss:Width="120"/>
   <Row>
    <Cell ss:MergeAcross="4" ss:StyleID="HeaderStyle"><Data ss:Type="String">Schedule 1: Miscellaneous Income (இதர வரவுகள் / विविध आय)</Data></Cell>
   </Row>
   <Row ss:StyleID="BoldStyle">
    <Cell><Data ss:Type="String">S.No</Data></Cell>
    <Cell><Data ss:Type="String">Particulars (Tamil)</Data></Cell>
    <Cell><Data ss:Type="String">Particulars (English)</Data></Cell>
    <Cell><Data ss:Type="String">Particulars (Hindi)</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="String">Amount (₹)</Data></Cell>
   </Row>
""")
        for (r in calcResult.miscIncomeSchedule.rows) {
            sb.append("""   <Row>
    <Cell><Data ss:Type="String">${escapeXml(r.sNo)}</Data></Cell>
    <Cell><Data ss:Type="String">${escapeXml(r.nameTa)}</Data></Cell>
    <Cell><Data ss:Type="String">${escapeXml(r.nameEn)}</Data></Cell>
    <Cell><Data ss:Type="String">${escapeXml(r.nameHi)}</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="Number">${r.amountBD()}</Data></Cell>
   </Row>
""")
        }
        sb.append("""   <Row ss:StyleID="BoldStyle">
    <Cell ss:MergeAcross="3"><Data ss:Type="String">Total Miscellaneous Income</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="Number">${calcResult.miscIncomeSchedule.totalAmountBD()}</Data></Cell>
   </Row>
   <Row><Cell><Data ss:Type="String"></Data></Cell></Row>
   <Row>
    <Cell ss:MergeAcross="4" ss:StyleID="HeaderStyle"><Data ss:Type="String">Schedule 8: Trade Expenses (வியாபாரச் செலவுகள் / व्यापार व्यय)</Data></Cell>
   </Row>
   <Row ss:StyleID="BoldStyle">
    <Cell><Data ss:Type="String">S.No</Data></Cell>
    <Cell><Data ss:Type="String">Particulars (Tamil)</Data></Cell>
    <Cell><Data ss:Type="String">Particulars (English)</Data></Cell>
    <Cell><Data ss:Type="String">Particulars (Hindi)</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="String">Amount (₹)</Data></Cell>
   </Row>
""")
        for (r in calcResult.tradeExpensesSchedule.rows) {
            sb.append("""   <Row>
    <Cell><Data ss:Type="String">${escapeXml(r.sNo)}</Data></Cell>
    <Cell><Data ss:Type="String">${escapeXml(r.nameTa)}</Data></Cell>
    <Cell><Data ss:Type="String">${escapeXml(r.nameEn)}</Data></Cell>
    <Cell><Data ss:Type="String">${escapeXml(r.nameHi)}</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="Number">${r.amountBD()}</Data></Cell>
   </Row>
""")
        }
        sb.append("""   <Row ss:StyleID="BoldStyle">
    <Cell ss:MergeAcross="3"><Data ss:Type="String">Total Trade Expenses</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="Number">${calcResult.tradeExpensesSchedule.totalAmountBD()}</Data></Cell>
   </Row>
   <Row><Cell><Data ss:Type="String"></Data></Cell></Row>
   <Row>
    <Cell ss:MergeAcross="4" ss:StyleID="HeaderStyle"><Data ss:Type="String">Schedule 9: Establishment &amp; Contingencies (நிர்வாகச் செலவுகள் / स्थापना व्यय)</Data></Cell>
   </Row>
   <Row ss:StyleID="BoldStyle">
    <Cell><Data ss:Type="String">S.No</Data></Cell>
    <Cell><Data ss:Type="String">Particulars (Tamil)</Data></Cell>
    <Cell><Data ss:Type="String">Particulars (English)</Data></Cell>
    <Cell><Data ss:Type="String">Particulars (Hindi)</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="String">Amount (₹)</Data></Cell>
   </Row>
""")
        for (r in calcResult.ecExpensesSchedule.rows) {
            sb.append("""   <Row>
    <Cell><Data ss:Type="String">${escapeXml(r.sNo)}</Data></Cell>
    <Cell><Data ss:Type="String">${escapeXml(r.nameTa)}</Data></Cell>
    <Cell><Data ss:Type="String">${escapeXml(r.nameEn)}</Data></Cell>
    <Cell><Data ss:Type="String">${escapeXml(r.nameHi)}</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="Number">${r.amountBD()}</Data></Cell>
   </Row>
""")
        }
        sb.append("""   <Row ss:StyleID="BoldStyle">
    <Cell ss:MergeAcross="3"><Data ss:Type="String">Total E&amp;C Expenses</Data></Cell>
    <Cell ss:StyleID="CurrencyStyle"><Data ss:Type="Number">${calcResult.ecExpensesSchedule.totalAmountBD()}</Data></Cell>
   </Row>
  </Table>
 </Worksheet>
""")

        // --- WORKSHEET 4: AUDIT CHECKS ---
        sb.append(""" <Worksheet ss:Name="Audit Checks">
  <Table ss:DefaultColumnWidth="140">
   <Column ss:Width="60"/>
   <Column ss:Width="80"/>
   <Column ss:Width="200"/>
   <Column ss:Width="200"/>
   <Column ss:Width="200"/>
   <Column ss:Width="300"/>
   <Row>
    <Cell ss:MergeAcross="5" ss:StyleID="HeaderStyle"><Data ss:Type="String">Audit Checks Verification Report (Rules 1 to 10)</Data></Cell>
   </Row>
   <Row ss:StyleID="BoldStyle">
    <Cell><Data ss:Type="String">Rule #</Data></Cell>
    <Cell><Data ss:Type="String">Status</Data></Cell>
    <Cell><Data ss:Type="String">Rule Name (Tamil)</Data></Cell>
    <Cell><Data ss:Type="String">Rule Name (English)</Data></Cell>
    <Cell><Data ss:Type="String">Rule Name (Hindi)</Data></Cell>
    <Cell><Data ss:Type="String">Audit Verification Result Details</Data></Cell>
   </Row>
""")
        for (c in validation.results) {
            val statusStyle = if (c.status == com.audit.rcgenerator.domain.model.AuditStatus.PASS) "PassStyle" else "FailStyle"
            sb.append("""   <Row>
    <Cell><Data ss:Type="Number">${c.ruleNumber}</Data></Cell>
    <Cell ss:StyleID="$statusStyle"><Data ss:Type="String">${c.status.name}</Data></Cell>
    <Cell><Data ss:Type="String">${escapeXml(c.ruleNameTa)}</Data></Cell>
    <Cell><Data ss:Type="String">${escapeXml(c.ruleNameEn)}</Data></Cell>
    <Cell><Data ss:Type="String">${escapeXml(c.ruleNameHi)}</Data></Cell>
    <Cell><Data ss:Type="String">${escapeXml(c.details(language))}</Data></Cell>
   </Row>
""")
        }
        sb.append("""  </Table>
 </Worksheet>
</Workbook>""")

        outputStream.write(sb.toString().toByteArray(StandardCharsets.UTF_8))
    }

    private fun escapeXml(text: String?): String {
        if (text == null) return ""
        return text.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")
    }
}
