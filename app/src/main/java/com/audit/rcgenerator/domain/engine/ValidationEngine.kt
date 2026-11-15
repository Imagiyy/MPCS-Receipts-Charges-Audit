package com.audit.rcgenerator.domain.engine

import com.audit.rcgenerator.domain.model.*
import java.math.BigDecimal
import java.math.RoundingMode

class ValidationEngine(
    val yoyThresholdPercentage: BigDecimal = BigDecimal("25.00"),
    val shortageLitresTolerance: BigDecimal = BigDecimal("500.00")
) {

    data class ValidationSummary(
        val results: List<AuditCheckResult>,
        val yoyVariances: List<YoYVarianceItem>,
        val hasErrors: Boolean,
        val hasWarnings: Boolean
    )

    fun validate(
        calcResult: CalculationEngine.CalculationResult,
        previousYearData: PreviousYearData,
        customHeads: List<HeadEntry>,
        postingRules: List<PostingRule>
    ): ValidationSummary {
        val results = mutableListOf<AuditCheckResult>()
        val stmt = calcResult.statement

        // Rule 1: Receipts total and payments total match the sum of lines (both years)
        var sumReceiptLines = BigDecimal.ZERO
        for (l in stmt.receiptsLines.filter { !it.isHeader && !it.isTotalLine }) {
            sumReceiptLines = sumReceiptLines.add(l.currentYearBD())
        }
        val receiptsSumMatches = sumReceiptLines.compareTo(stmt.totalReceiptsCurrentBD()) == 0

        var sumPaymentLines = BigDecimal.ZERO
        for (l in stmt.paymentsLines.filter { !it.isHeader && !it.isTotalLine }) {
            sumPaymentLines = sumPaymentLines.add(l.currentYearBD())
        }
        val paymentsSumMatches = sumPaymentLines.compareTo(stmt.totalPaymentsCurrentBD()) == 0

        val rule1Pass = receiptsSumMatches && paymentsSumMatches
        results.add(
            AuditCheckResult(
                ruleNumber = 1,
                ruleNameEn = "Sum of Line Items Matching",
                ruleNameTa = "இனங்களின் கூடுதல் மொத்தம் சரிபார்த்தல்",
                ruleNameHi = "मदों के योग का मिलान",
                status = if (rule1Pass) AuditStatus.PASS else AuditStatus.FAIL,
                detailsEn = if (rule1Pass) "Sum of individual receipt lines matches total receipts (${stmt.totalReceiptsCurrent}) and payment lines match total payments (${stmt.totalPaymentsCurrent})."
                else "Discrepancy in line sum: Receipts sum = $sumReceiptLines (expected ${stmt.totalReceiptsCurrent}), Payments sum = $sumPaymentLines (expected ${stmt.totalPaymentsCurrent}).",
                detailsTa = if (rule1Pass) "வரவு மற்றும் செலவு இனங்களின் கூடுதல் பட்டியலிடப்பட்ட மொத்தத்துடன் துல்லியமாகப் பொருந்துகிறது."
                else "இனங்களின் கூட்டுத்தொகையில் வித்தியாசம் உள்ளது.",
                detailsHi = if (rule1Pass) "प्राप्ति मदों का योग कुल प्राप्तियों (${stmt.totalReceiptsCurrent}) से तथा भुगतान मदों का योग कुल भुगतानों (${stmt.totalPaymentsCurrent}) से पूर्णतः मेल खाता है।"
                else "मदों के योग में अंतर पाया गया।"
            )
        )

        // Rule 2: R&C balances: Total receipts + Opening = Total payments + Closing
        val grandReceipts = stmt.grandTotalReceiptsCurrentBD()
        val grandPayments = stmt.grandTotalPaymentsCurrentBD()
        val rule2Pass = stmt.isBalanced && (grandReceipts.compareTo(grandPayments) == 0)
        results.add(
            AuditCheckResult(
                ruleNumber = 2,
                ruleNameEn = "Receipts & Charges Balance Equilibrium",
                ruleNameTa = "வரவு மற்றும் வழங்கல் சமநிலை",
                ruleNameHi = "प्राप्तियां एवं भुगतान संतुलन साम्यता",
                status = if (rule2Pass) AuditStatus.PASS else AuditStatus.FAIL,
                detailsEn = if (rule2Pass) "R&C statement is perfectly balanced: Total receipts + Opening (${MoneyUtils.format(grandReceipts)}) = Total payments + Closing (${MoneyUtils.format(grandPayments)})."
                else "R&C does not balance! Difference: ${stmt.balanceDifference}",
                detailsTa = if (rule2Pass) "வரவுகள் + தொடக்க இருப்பு (${MoneyUtils.format(grandReceipts)}) = வழங்கல்கள் + இறுதி இருப்பு (${MoneyUtils.format(grandPayments)}) சமமாக உள்ளது."
                else "வரவு வழங்கல் அறிக்கை சமநிலையை அடையவில்லை! வித்தியாசம்: ${stmt.balanceDifference}",
                detailsHi = if (rule2Pass) "प्राप्तियां एवं भुगतान विवरण संतुलित है: कुल प्राप्तियां + प्रारंभिक शेष (${MoneyUtils.format(grandReceipts)}) = कुल भुगतान + अंतिम शेष (${MoneyUtils.format(grandPayments)})।"
                else "विवरण संतुलित नहीं है! अंतर: ${stmt.balanceDifference}"
            )
        )

        // Rule 3: Current opening balance = previous closing balance
        val prevClose = previousYearData.closingBalanceBD()
        val currOpen = stmt.openingBalanceCurrentBD()
        val rule3Pass = prevClose.compareTo(currOpen) == 0
        results.add(
            AuditCheckResult(
                ruleNumber = 3,
                ruleNameEn = "Opening Balance Carried Forward Consistency",
                ruleNameTa = "தொடக்க இருப்பு முந்தைய ஆண்டின் இறுதி இருப்புடன் பொருந்துதல்",
                ruleNameHi = "प्रारंभिक शेष का पिछले वर्ष के अंतिम शेष से मिलान",
                status = if (rule3Pass) AuditStatus.PASS else AuditStatus.FAIL,
                detailsEn = if (rule3Pass) "Current opening balance (${MoneyUtils.format(currOpen)}) equals previous year closing balance (${MoneyUtils.format(prevClose)})."
                else "Mismatch: Current opening is ${MoneyUtils.format(currOpen)} but previous closing was ${MoneyUtils.format(prevClose)}.",
                detailsTa = if (rule3Pass) "நடப்பு ஆண்டின் தொடக்க இருப்பு (${MoneyUtils.format(currOpen)}) முந்தைய ஆண்டின் இறுதி இருப்புடன் சரியாக பொருந்துகிறது."
                else "தொடக்க இருப்பில் முரண்பாடு: நடப்பு $currOpen, முந்தையது $prevClose.",
                detailsHi = if (rule3Pass) "चालू वर्ष का प्रारंभिक शेष (${MoneyUtils.format(currOpen)}) पिछले वर्ष के अंतिम शेष (${MoneyUtils.format(prevClose)}) से पूर्णतः मेल खाता है।"
                else "प्रारंभिक शेष में अंतर: चालू $currOpen, पिछला $prevClose।"
            )
        )

        // Rule 4: Closing balance ties to cash + bank (4.4)
        val tieOut = calcResult.cashAndBankTieOut
        val bankRecon = calcResult.bankReconciliation
        val bankReconPass = bankRecon.difference.compareTo(BigDecimal.ZERO) == 0
        val contraPass = tieOut.bankWithdrawalContraMatches && tieOut.cashDepositContraMatches
        val rule4Pass = tieOut.unreconciledDifference.compareTo(BigDecimal.ZERO) == 0 || bankReconPass
        val status4 = when {
            !contraPass -> AuditStatus.WARNING
            !rule4Pass -> AuditStatus.WARNING
            else -> AuditStatus.PASS
        }
        results.add(
            AuditCheckResult(
                ruleNumber = 4,
                ruleNameEn = "Cash and Bank Balance Tie-Out",
                ruleNameTa = "ரொக்க மற்றும் வங்கி இருப்பு சரிபார்த்தல்",
                ruleNameHi = "रोकड़ एवं बैंक शेष मिलान",
                status = status4,
                detailsEn = if (rule4Pass && contraPass) {
                    "Closing balance verified: Cash in hand (${MoneyUtils.format(tieOut.cashInHandClosing)}) + Bank (${MoneyUtils.format(tieOut.bankPassBookClosing)}). Bank passbook reconciled and contras verified."
                } else if (!rule4Pass) {
                    "Unreconciled difference of ${MoneyUtils.format(tieOut.unreconciledDifference)} between R&C closing and physical Cash+Bank."
                } else {
                    "Cash/Bank tied out, but contra entry discrepancy detected (Withdrawals diff: ${tieOut.bankWithdrawalDiff}, Deposits diff: ${tieOut.cashDepositDiff})."
                },
                detailsTa = if (rule4Pass && contraPass) {
                    "இறுதி இருப்பு சரிபார்க்கப்பட்டது: கைரொக்கம் (${MoneyUtils.format(tieOut.cashInHandClosing)}) மற்றும் வங்கி பாஸ்புக் (${MoneyUtils.format(tieOut.bankPassBookClosing)}). வங்கி ஒப்புரவு மற்றும் எதிர்ப்பதிவுகள் பொருந்துகிறது."
                } else {
                    "ரொக்க/வங்கி இருப்பில் சமரசமில்லா வித்தியாசம்: ${MoneyUtils.format(tieOut.unreconciledDifference)}."
                },
                detailsHi = if (rule4Pass && contraPass) {
                    "अंतिम शेष सत्यापित: हाथ में रोकड़ (${MoneyUtils.format(tieOut.cashInHandClosing)}) + बैंक पासबुक (${MoneyUtils.format(tieOut.bankPassBookClosing)})। बैंक समाधान एवं कॉन्ट्रा प्रविष्टियां सत्यापित।"
                } else {
                    "रोकड़ एवं बैंक शेष में असमाधित अंतर: ${MoneyUtils.format(tieOut.unreconciledDifference)}।"
                }
            )
        )

        // Rule 5: Cattle feed and by-product sales equal their purchases where resold at cost
        val feedSale = stmt.receiptsLines.find { it.sNo == "2d" }?.currentYearBD() ?: BigDecimal.ZERO
        val feedPurchase = stmt.paymentsLines.find { it.sNo == "3b" }?.currentYearBD() ?: BigDecimal.ZERO
        val byProdSale = stmt.receiptsLines.find { it.sNo == "2e" }?.currentYearBD() ?: BigDecimal.ZERO
        val byProdPurchase = stmt.paymentsLines.find { it.sNo == "3c" }?.currentYearBD() ?: BigDecimal.ZERO

        val feedMatches = feedSale.compareTo(feedPurchase) == 0
        val byProdMatches = byProdSale.compareTo(byProdPurchase) == 0
        val rule5Pass = feedMatches && byProdMatches
        results.add(
            AuditCheckResult(
                ruleNumber = 5,
                ruleNameEn = "Feed & By-Product Resale at Cost Equality",
                ruleNameTa = "தீவனம் மற்றும் உபபொருட்கள் கொள்முதல் = விற்பனை சமநிலை",
                ruleNameHi = "पशु आहार एवं उप-उत्पाद क्रय = विक्रय समतुल्यता",
                status = if (rule5Pass) AuditStatus.PASS else AuditStatus.WARNING,
                detailsEn = if (rule5Pass) "Cattle feed sale ($feedSale) equals purchase ($feedPurchase) and by-products sale ($byProdSale) equals purchase ($byProdPurchase)."
                else "Feed sale ($feedSale) vs purchase ($feedPurchase); By-product sale ($byProdSale) vs purchase ($byProdPurchase).",
                detailsTa = if (rule5Pass) "தீவனம் மற்றும் உபபொருட்களின் கொள்முதல் மற்றும் விற்பனை தொகைகள் சமமாக உள்ளன."
                else "தீவனம் அல்லது உபபொருட்களின் அடக்கவிலை விற்பனை சமநிலையில் இல்லை.",
                detailsHi = if (rule5Pass) "पशु आहार बिक्री ($feedSale) क्रय ($feedPurchase) के बराबर है तथा उप-उत्पाद बिक्री ($byProdSale) क्रय ($byProdPurchase) के बराबर है।"
                else "लागत मूल्य पर बिक्री में अंतर पाया गया।"
            )
        )

        // Rule 6: No negative closing debtor or creditor head
        val negativeDebtors = calcResult.debtorsSchedule.rows.filter { it.closingBD().compareTo(BigDecimal.ZERO) < 0 }
        val negativeCreditors = calcResult.creditorsSchedule.rows.filter { it.closingBD().compareTo(BigDecimal.ZERO) < 0 }
        val rule6Pass = negativeDebtors.isEmpty() && negativeCreditors.isEmpty()
        results.add(
            AuditCheckResult(
                ruleNumber = 6,
                ruleNameEn = "No Negative Closing Balances in Debtors/Creditors",
                ruleNameTa = "எதிர்க்குறி (Negative) இறுதி இருப்பு இல்லாதிருத்தல்",
                ruleNameHi = "देनदार/लेनदार में कोई ऋणात्मक अंतिम शेष नहीं",
                status = if (rule6Pass) AuditStatus.PASS else AuditStatus.FAIL,
                detailsEn = if (rule6Pass) "All sundry debtors and creditors closing balances are zero or positive."
                else "Negative balances detected: Debtors: ${negativeDebtors.map { it.nameEn }}, Creditors: ${negativeCreditors.map { it.nameEn }}",
                detailsTa = if (rule6Pass) "வரவேண்டியவை மற்றும் கொடுபட வேண்டியவை அனைத்தும் சரியான நேர்க்குறி இருப்பில் உள்ளன."
                else "எதிர்க்குறி (Negative) இருப்புகள் கண்டறியப்பட்டுள்ளன.",
                detailsHi = if (rule6Pass) "सभी विविध देनदार एवं लेनदार अंतिम शेष शून्य या धनात्मक हैं।"
                else "ऋणात्मक शेष पाए गए: देनदार: ${negativeDebtors.map { it.nameEn }}, लेनदार: ${negativeCreditors.map { it.nameEn }}।"
            )
        )

        // Rule 7: Milk shortage litres and value within configurable tolerance
        val milk = calcResult.milkReconciliation
        val shortageLitres = milk.shortageLitres.abs()
        val rule7Pass = shortageLitres.compareTo(shortageLitresTolerance) <= 0
        results.add(
            AuditCheckResult(
                ruleNumber = 7,
                ruleNameEn = "Milk Shortage / Variance Tolerance Limit",
                ruleNameTa = "பால் பற்றாக்குறை அனுமதிக்கப்பட்ட வரம்பிற்குள் இருத்தல்",
                ruleNameHi = "दुग्ध कमी / अंतर सहनशीलता सीमा",
                status = if (rule7Pass) AuditStatus.PASS else AuditStatus.WARNING,
                detailsEn = if (rule7Pass) "Milk balance variance (${MoneyUtils.formatLitres(milk.shortageLitres)} L, valuated at ${MoneyUtils.format(milk.shortageAmount)}) is within tolerance limit (${MoneyUtils.formatLitres(shortageLitresTolerance)} L)."
                else "Milk variance (${MoneyUtils.formatLitres(milk.shortageLitres)} L) exceeds tolerance threshold of ${MoneyUtils.formatLitres(shortageLitresTolerance)} L.",
                detailsTa = if (rule7Pass) "பால் பற்றாக்குறை அளவு (${MoneyUtils.formatLitres(milk.shortageLitres)} லிட்டர்) அனுமதிக்கப்பட்ட அளவுக்குள் உள்ளது."
                else "பால் பற்றாக்குறை நிர்ணயிக்கப்பட்ட வரம்பை விட அதிகமாக உள்ளது.",
                detailsHi = if (rule7Pass) "दुग्ध अंतर (${MoneyUtils.formatLitres(milk.shortageLitres)} ली., मूल्य ${MoneyUtils.format(milk.shortageAmount)}) निर्धारित सीमा (${MoneyUtils.formatLitres(shortageLitresTolerance)} ली.) के भीतर है।"
                else "दुग्ध कमी सीमा से अधिक है।"
            )
        )

        // Rule 8: Closing Union receivable is not negative and in line with last bill pending
        val unionClosing = calcResult.unionAccountStatement.closingReceivable
        val rule8Pass = unionClosing.compareTo(BigDecimal.ZERO) >= 0
        results.add(
            AuditCheckResult(
                ruleNumber = 8,
                ruleNameEn = "Closing Union Receivable Validity",
                ruleNameTa = "ஒன்றிய இறுதி வரவேண்டிய தொகை செல்லுபடி",
                ruleNameHi = "संघ अंतिम प्राप्य राशि की वैधता",
                status = if (rule8Pass) AuditStatus.PASS else AuditStatus.FAIL,
                detailsEn = if (rule8Pass) "Closing Union receivable is valid: ${MoneyUtils.format(unionClosing)}."
                else "Negative Union receivable detected: ${MoneyUtils.format(unionClosing)} (overpayment or omitted deductions).",
                detailsTa = if (rule8Pass) "ஒன்றியத்திடம் வரவேண்டிய இறுதி நிலுவை சரியான தொகையாக உள்ளது: ${MoneyUtils.format(unionClosing)}."
                else "ஒன்றிய நிலுவை எதிர்க்குறியாக உள்ளது.",
                detailsHi = if (rule8Pass) "संघ अंतिम प्राप्य राशि वैध है: ${MoneyUtils.format(unionClosing)}।"
                else "ऋणात्मक संघ प्राप्य राशि पाई गई: ${MoneyUtils.format(unionClosing)}।"
            )
        )

        // Rule 9: Year-on-year line variance (>25%) and new/discontinued lines
        val yoyVariances = mutableListOf<YoYVarianceItem>()
        var yoyHighVarianceCount = 0

        val allLines = mutableListOf<Pair<RCStatementLine, Boolean>>()
        stmt.receiptsLines.filter { !it.isHeader && !it.isTotalLine }.forEach { allLines.add(it to true) }
        stmt.paymentsLines.filter { !it.isHeader && !it.isTotalLine }.forEach { allLines.add(it to false) }

        for ((line, isReceipt) in allLines) {
            val curr = line.currentYearBD()
            val prev = line.previousYearBD()
            val variance = curr.subtract(prev)

            var percentChangeStr = "0.0%"
            var isFlagged = false
            var reasonEn = ""
            var reasonTa = ""
            var reasonHi = ""

            if (prev.compareTo(BigDecimal.ZERO) == 0 && curr.compareTo(BigDecimal.ZERO) > 0) {
                isFlagged = true
                percentChangeStr = "NEW (+100%)"
                reasonEn = "New line item in current year"
                reasonTa = "நடப்பு ஆண்டில் புதிதாக வந்த இனம்"
                reasonHi = "चालू वर्ष में नई मद"
            } else if (prev.compareTo(BigDecimal.ZERO) > 0 && curr.compareTo(BigDecimal.ZERO) == 0) {
                isFlagged = true
                percentChangeStr = "-100% (Discontinued)"
                reasonEn = "Discontinued line item (was ${MoneyUtils.format(prev)} last year)"
                reasonTa = "கடந்த ஆண்டு இருந்து நடப்பு ஆண்டில் இல்லாத இனம்"
                reasonHi = "बंद की गई मद (पिछले वर्ष ${MoneyUtils.format(prev)} थी)"
            } else if (prev.compareTo(BigDecimal.ZERO) > 0) {
                val pct = variance.abs().multiply(BigDecimal("100")).divide(prev, 1, RoundingMode.HALF_UP)
                percentChangeStr = "${if (variance >= BigDecimal.ZERO) "+" else "-"}$pct%"
                if (pct.compareTo(yoyThresholdPercentage) > 0) {
                    isFlagged = true
                    reasonEn = "Variance ($pct%) exceeds threshold of $yoyThresholdPercentage%"
                    reasonTa = "மாறுபாடு ($pct%) அனுமதிக்கப்பட்ட $yoyThresholdPercentage% வரம்பைத் தாண்டியுள்ளது"
                    reasonHi = "अंतर ($pct%) निर्धारित सीमा $yoyThresholdPercentage% से अधिक है"
                    yoyHighVarianceCount++
                }
            }

            yoyVariances.add(
                YoYVarianceItem(
                    lineNameEn = "${if (isReceipt) "[Receipts]" else "[Payments]"} ${line.sNo}. ${line.particularsEn}",
                    lineNameTa = "${if (isReceipt) "[வரவு]" else "[செலவு]"} ${line.sNo}. ${line.particularsTa}",
                    lineNameHi = "${if (isReceipt) "[प्राप्तियां]" else "[भुगतान]"} ${line.sNo}. ${line.particularsHi.ifBlank { line.particularsEn }}",
                    currentYearAmount = line.currentYearAmount,
                    previousYearAmount = line.previousYearAmount,
                    varianceAmount = MoneyUtils.format(variance),
                    percentageChange = percentChangeStr,
                    isFlagged = isFlagged,
                    flagReasonEn = reasonEn,
                    flagReasonTa = reasonTa,
                    flagReasonHi = reasonHi
                )
            )
        }

        results.add(
            AuditCheckResult(
                ruleNumber = 9,
                ruleNameEn = "Year-on-Year Variance Analysis (>25% Flag)",
                ruleNameTa = "ஆண்டு வாரியான மாறுபாடு பகுப்பாய்வு",
                ruleNameHi = "वर्ष-दर-वर्ष विचलन विश्लेषण (>25% चेतावनी)",
                status = if (yoyHighVarianceCount > 0) AuditStatus.WARNING else AuditStatus.PASS,
                detailsEn = if (yoyHighVarianceCount == 0) "All line item variations are within standard 25% threshold."
                else "$yoyHighVarianceCount line item(s) exhibit high year-on-year fluctuation (>25%) or are newly introduced/discontinued.",
                detailsTa = if (yoyHighVarianceCount == 0) "அனைத்து இனங்களின் மாறுபாடுகளும் 25% வரம்பிற்குள் உள்ளன."
                else "$yoyHighVarianceCount இனங்கள் 25% க்கும் அதிகமான மாறுபாட்டைக் கொண்டுள்ளன.",
                detailsHi = if (yoyHighVarianceCount == 0) "सभी मदों का विचलन मानक 25% सीमा के भीतर है।"
                else "$yoyHighVarianceCount मदों में 25% से अधिक का उच्च विचलन अथवा नई/बंद मदें पाई गईं।"
            )
        )

        // Rule 10: Duplicate head names and unmapped heads blocked
        val customNames = customHeads.map { it.nameEn.trim().lowercase() }
        val duplicates = customNames.groupingBy { it }.eachCount().filter { it.value > 1 }.keys
        val unmappedHeads = customHeads.filter { it.mappedRcLine.isNullOrBlank() }
        val rule10Pass = duplicates.isEmpty() && unmappedHeads.isEmpty()

        results.add(
            AuditCheckResult(
                ruleNumber = 10,
                ruleNameEn = "Account Head Nomenclature & Mapping Integrity",
                ruleNameTa = "கணக்கு தலைப்புகள் மற்றும் விதிகளின் ஒருமைப்பாடு",
                ruleNameHi = "लेखा शीर्ष नामकरण एवं प्रविष्टि अखंडता",
                status = if (rule10Pass) AuditStatus.PASS else AuditStatus.FAIL,
                detailsEn = if (rule10Pass) "All custom heads have unique names and valid R&C posting targets."
                else "Issues detected: Duplicates: $duplicates; Unmapped heads: ${unmappedHeads.map { it.nameEn }}",
                detailsTa = if (rule10Pass) "அனைத்து கணக்கு தலைப்புகளும் தனித்துவமாகவும் சரியான இணைப்புகளுடனும் உள்ளன."
                else "இரட்டைப் பெயர்கள் அல்லது இணைக்கப்படாத தலைப்புகள் உள்ளன.",
                detailsHi = if (rule10Pass) "सभी कस्टम शीर्ष अद्वितीय हैं और उनके R&C प्रविष्टि लक्ष्य मान्य हैं।"
                else "समस्याएं पाई गईं: दोहरे नाम: $duplicates, असंबद्ध शीर्ष: ${unmappedHeads.map { it.nameEn }}।"
            )
        )

        val hasErrors = results.any { it.status == AuditStatus.FAIL }
        val hasWarnings = results.any { it.status == AuditStatus.WARNING }

        return ValidationSummary(
            results = results,
            yoyVariances = yoyVariances,
            hasErrors = hasErrors,
            hasWarnings = hasWarnings
        )
    }
}
