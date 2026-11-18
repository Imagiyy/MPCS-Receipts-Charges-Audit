package com.audit.rcgenerator

import com.audit.rcgenerator.domain.engine.CalculationEngine
import com.audit.rcgenerator.domain.engine.DefaultPostingRules
import com.audit.rcgenerator.domain.engine.SampleData
import com.audit.rcgenerator.domain.engine.ValidationEngine
import com.audit.rcgenerator.domain.model.*
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.math.BigDecimal

class CalculationEngineTest {

    @Test
    fun testTPD728AcceptanceCriteria() {
        val engine = CalculationEngine()
        val profile = SampleData.getTPD728Profile()
        val prevYear = SampleData.getTPD728PreviousYearData()
        val milk = SampleData.getTPD728MilkData()
        val union = SampleData.getTPD728UnionAccountData()
        val dayBookCredit = SampleData.getTPD728DayBookCredit()
        val dayBookDebit = SampleData.getTPD728DayBookDebit()
        val bank = SampleData.getTPD728BankAccountData()
        val manualLines = SampleData.getTPD728ManualLines()
        val debtorOpen = SampleData.getTPD728DebtorOpeningHeads()
        val creditorOpen = SampleData.getTPD728CreditorOpeningHeads()

        val result = engine.calculate(
            profile = profile,
            milkData = milk,
            dayBookCredit = dayBookCredit,
            dayBookDebit = dayBookDebit,
            unionData = union,
            bankData = bank,
            manualLines = manualLines,
            previousYearData = prevYear,
            debtorOpeningHeads = debtorOpen,
            creditorOpeningHeads = creditorOpen
        )

        val stmt = result.statement

        // 1. Receipts Total (includes Bank Debit / With Drawn Investments: 450,350.00)
        assertEquals("36,830,678.40", stmt.totalReceiptsCurrent, "Receipts total must include With Drawn Investments")

        // 2. Opening Balance
        assertEquals("5,388.00", stmt.openingBalanceCurrent, "Opening balance must match: 5,388.00")

        // 3. Grand Total Receipts
        assertEquals("36,836,066.40", stmt.grandTotalReceiptsCurrent, "Grand total receipts must match: 36,836,066.40")

        // 4. Payments Total (includes Bank Credit / Investments Made in Bank: 35,821,000.00)
        assertEquals("72,204,626.40", stmt.totalPaymentsCurrent, "Payments total must include Investments Made in Bank")

        // 5. Closing Balance
        assertEquals("-35,368,560.00", stmt.closingBalanceCurrent)

        // 6. Grand Total Payments
        assertEquals("36,836,066.40", stmt.grandTotalPaymentsCurrent, "Grand total payments must equal Grand total receipts")

        // 7. Balance Equilibrium
        assertTrue(stmt.isBalanced, "R&C must be perfectly balanced")
        assertEquals("0.00", stmt.balanceDifference, "Balance difference must be 0.00")

        // Bank entries in R&C
        val withdrawnInv = stmt.receiptsLines.find { it.sNo == "6" }
        assertEquals("With Drawn Investments", withdrawnInv?.particularsEn)
        assertEquals("450,350.00", withdrawnInv?.currentYearAmount)

        val invInBank = stmt.paymentsLines.find { it.sNo == "7" }
        assertEquals("Investments Made in Bank", invInBank?.particularsEn)
        assertEquals("35,821,000.00", invInBank?.currentYearAmount)

        // 8. Previous Year comparative column
        assertEquals("36,621,949.87", stmt.totalReceiptsPrevious, "Previous year receipts must match: 36,621,949.87")
        assertEquals("36,628,539.57", stmt.totalPaymentsPrevious, "Previous year payments must match: 36,628,539.57")
        assertEquals("5,388.00", MoneyUtils.format(prevYear.closingBalanceBD()), "Previous year closing must equal current opening: 5,388.00")

        // 9. Resale at cost checks (Section 6, Rule 5)
        val feedSale = stmt.receiptsLines.find { it.sNo == "2d" }?.currentYearAmount
        val feedPurchase = stmt.paymentsLines.find { it.sNo == "3b" }?.currentYearAmount
        val byProdSale = stmt.receiptsLines.find { it.sNo == "2e" }?.currentYearAmount
        val byProdPurchase = stmt.paymentsLines.find { it.sNo == "3c" }?.currentYearAmount

        assertEquals("139,419.36", feedSale)
        assertEquals("139,419.36", feedPurchase)
        assertEquals("38,487.48", byProdSale)
        assertEquals("38,487.48", byProdPurchase)

        // 10. Cash and Bank Tie-Out Contras
        val tieOut = result.cashAndBankTieOut
        assertTrue(tieOut.bankWithdrawalContraMatches, "Bank withdrawal contras must match")
        assertTrue(tieOut.cashDepositContraMatches, "Cash deposit contras must match")

        // 11. Run Validation Engine
        val valEngine = ValidationEngine()
        val rules = DefaultPostingRules.getDefaultRules()
        val validation = valEngine.validate(
            calcResult = result,
            previousYearData = prevYear,
            customHeads = emptyList(),
            postingRules = rules
        )

        val failures = validation.results.filter { it.status == AuditStatus.FAIL }
        assertTrue(failures.isEmpty(), "Audit failures: ${failures.map { "${it.ruleNumber}: ${it.ruleNameEn} - ${it.detailsEn}" }}")
        assertFalse(validation.hasErrors, "Acceptance data must have zero audit failures")
        val rule1 = validation.results.find { it.ruleNumber == 1 }
        val rule2 = validation.results.find { it.ruleNumber == 2 }
        val rule3 = validation.results.find { it.ruleNumber == 3 }
        val rule4 = validation.results.find { it.ruleNumber == 4 }
        val rule5 = validation.results.find { it.ruleNumber == 5 }
        val rule6 = validation.results.find { it.ruleNumber == 6 }

        assertEquals(AuditStatus.PASS, rule1?.status)
        assertEquals(AuditStatus.PASS, rule2?.status)
        assertEquals(AuditStatus.PASS, rule3?.status)
        assertEquals(AuditStatus.PASS, rule4?.status)
        assertEquals(AuditStatus.PASS, rule5?.status)
        assertEquals(AuditStatus.PASS, rule6?.status)
    }

    @Test
    fun testUnionAccountSectionsAndUserValidationExample() {
        // User's exact validation specification:
        // Section B: Prev_Gross = 60,000, Prev_Deductions = 8,000 -> Prev_Net = 52,000
        // Section C: Curr_Gross = 48,00,000, Curr_Deductions = 2,00,000 -> Curr_Net = 46,00,000
        // Section D: Closing_Gross_Due = 75,000, Closing_Deductions = 12,000 -> Closing_Net = 63,000
        // Final: Expected_Bank_Receipt = 52,000 + 46,00,000 - 63,000 = 45,89,000

        val unionData = UnionAccountData(
            prevGross = "60000.00",
            prevDeductions = listOf(
                UnionDeductionItem("P1", "Cattle Feed", "மாட்டுத் தீவனம்", "8000.00")
            ),
            currGross = "4800000.00",
            currDeductions = listOf(
                UnionDeductionItem("C1", "TDS Q", "டி.டி.எஸ்", "200000.00")
            ),
            closingGrossDue = "75000.00",
            closingDeductions = listOf(
                UnionDeductionItem("CL1", "Pending Deductions", "நிலுவை பிடித்தம்", "12000.00")
            ),
            actualBankReceived = "4589000.00"
        )

        // Section B
        assertEquals(BigDecimal("52000.00"), unionData.prevNetBD())

        // Section C
        assertEquals(BigDecimal("4600000.00"), unionData.currNetBD())

        // Section D
        assertEquals(BigDecimal("63000.00"), unionData.closingNetReceivableBD())

        // Final Expected Bank Receipt
        assertEquals(BigDecimal("4589000.00"), unionData.expectedBankReceiptBD())

        // Variance
        assertEquals(BigDecimal("0.00"), unionData.varianceBD())
    }

    @Test
    fun testBankAccountDebitCreditFormula() {
        // Formula: o/b + CREDIT - DEBIT = C/B
        val bank = BankAccountData(
            bankOpeningBalance = "10000.00",
            unionBillReceivedIntoBank = "4589000.00",
            bankInterestMiscIncome = "2500.00",
            paymentReturn = "1500.00",
            cashDepositedIntoBank = "50000.00",
            otherCredits = listOf(HeadEntry("CR1", "Other Credit", "இதர வரவு", "1000.00")),
            bankWithdrawals = "30000.00",
            bankCommissionExpenses = "500.00",
            otherDebits = listOf(HeadEntry("DB1", "Other Debit", "இதர பற்று", "200.00")),
            bankClosingBalancePassBook = "4613300.00"
        )

        // Total Credit = 4589000 + 2500 + 1500 + 50000 + 1000 = 4644000.00
        assertEquals(BigDecimal("4644000.00"), bank.totalBankCreditsBD())

        // Total Debit = 30000 + 500 + 200 = 30700.00
        assertEquals(BigDecimal("30700.00"), bank.totalBankDebitsBD())

        // C/B = 10000 + 4644000 - 30700 = 4623300.00
        assertEquals(BigDecimal("4623300.00"), bank.calculatedBankClosingBD())
    }

    @Test
    fun testAdditionalSchedulesGenerated() {
        val engine = CalculationEngine()
        val profile = SampleData.getTPD728Profile()
        val prevYear = SampleData.getTPD728PreviousYearData()
        val milk = SampleData.getTPD728MilkData()
        val union = SampleData.getTPD728UnionAccountData()
        val dayBookCredit = SampleData.getTPD728DayBookCredit()
        val dayBookDebit = SampleData.getTPD728DayBookDebit()
        val bank = SampleData.getTPD728BankAccountData()
        val manualLines = SampleData.getTPD728ManualLines()
        val debtorOpen = SampleData.getTPD728DebtorOpeningHeads()
        val creditorOpen = SampleData.getTPD728CreditorOpeningHeads()

        val result = engine.calculate(
            profile = profile,
            milkData = milk,
            dayBookCredit = dayBookCredit,
            dayBookDebit = dayBookDebit,
            unionData = union,
            bankData = bank,
            manualLines = manualLines,
            previousYearData = prevYear,
            debtorOpeningHeads = debtorOpen,
            creditorOpeningHeads = creditorOpen
        )

        // Schedule 1: Misc Income
        assertNotNull(result.miscIncomeSchedule)
        assertEquals("Schedule 1", result.miscIncomeSchedule.scheduleNumber)
        assertEquals(result.statement.receiptsLines.find { it.sNo == "1" }?.currentYearAmount, result.miscIncomeSchedule.totalAmount)

        // Schedule 8: Trade Expenses
        assertNotNull(result.tradeExpensesSchedule)
        assertEquals("Schedule 8", result.tradeExpensesSchedule.scheduleNumber)
        assertEquals(result.statement.paymentsLines.find { it.sNo == "1" }?.currentYearAmount, result.tradeExpensesSchedule.totalAmount)

        // Schedule 9: E&C Expenses
        assertNotNull(result.ecExpensesSchedule)
        assertEquals("Schedule 9", result.ecExpensesSchedule.scheduleNumber)
        assertEquals(result.statement.paymentsLines.find { it.sNo == "2" }?.currentYearAmount, result.ecExpensesSchedule.totalAmount)
    }

    @Test
    fun testPreviousYearClosingRollForwardToCurrentOpening() {
        val engine = CalculationEngine()
        val prevYear = PreviousYearData(
            closingBalance = "75420.00"
        )
        val emptyBank = BankAccountData(
            bankOpeningBalance = "0.00",
            cashInHandOpening = "0.00"
        )

        val result = engine.calculate(
            profile = SampleData.getTPD728Profile(),
            milkData = MilkData(),
            dayBookCredit = DayBookCreditPart(),
            dayBookDebit = DayBookDebitPart(),
            unionData = UnionAccountData(),
            bankData = emptyBank,
            manualLines = emptyList(),
            previousYearData = prevYear,
            debtorOpeningHeads = emptyList(),
            creditorOpeningHeads = emptyList()
        )

        // Opening balance in current year statement must equal previous year closing balance
        assertEquals("75,420.00", result.statement.openingBalanceCurrent, "Current opening balance must automatically roll forward from previous closing balance")
        assertEquals(BigDecimal("75420.00"), result.statement.openingBalanceCurrentBD())
    }

    @Test
    fun testMilkShortageValuationCalculatedByLocalSaleRate() {
        // Local sale: 1,000 litres at ₹ 42,000.00 -> Rate = 42.0000 / litre
        // Purchase: 10,000 litres at ₹ 350,000.00 -> Avg Purchase Rate = 35.0000 / litre
        // Milk Shortage = 100 litres
        val milk = MilkData(
            purchaseLitres = "10000.00",
            purchaseAmount = "350000.00",
            localSaleLitres = "1000.00",
            localSaleAmount = "42000.00",
            unionSaleLitres = "8900.00",
            unionSaleGrossAmount = "360000.00",
            freeMilkLitres = "0.00",
            freeMilkAmount = "0.00",
            manualShortageRate = null,
            manualShortageAmount = null
        )

        assertEquals(BigDecimal("42.0000"), milk.localSaleRate())
        assertEquals(BigDecimal("35.0000"), milk.averagePurchaseRate())
        // Shortage valuation rate must default to local sale rate (42.00)
        assertEquals(BigDecimal("42.0000"), milk.effectiveShortageRate())
        // Shortage amount: 100 L * 42.00 = 4,200.00
        assertEquals(BigDecimal("4200.00"), milk.shortageOrExcessAmountBD())
    }

    @Test
    fun testPaymentReturnAndSectionDPendingDeductionsInCreditorsSchedule() {
        val engine = CalculationEngine()
        val bank = BankAccountData(
            paymentReturn = "5400.00"
        )
        val union = UnionAccountData(
            closingDeductions = listOf(
                UnionDeductionItem("CL_FEED", "Pending Cattle Feed", "நிலுவை மாட்டுத் தீவனம்", "12500.00")
            )
        )
        val dayBookDebit = DayBookDebitPart(
            creditorPayments = listOf(
                HeadEntry("DB_RET", "Payment Return Repaid", "திருப்பி வரப்பெற்றது மறுபட்டுவாடா", "2000.00")
            )
        )

        val result = engine.calculate(
            profile = SampleData.getTPD728Profile(),
            milkData = MilkData(),
            dayBookCredit = DayBookCreditPart(),
            dayBookDebit = dayBookDebit,
            unionData = union,
            bankData = bank,
            manualLines = emptyList(),
            previousYearData = PreviousYearData(),
            debtorOpeningHeads = emptyList(),
            creditorOpeningHeads = emptyList()
        )

        val credSchedule = result.creditorsSchedule
        // 1. Payment Return row in Schedule 6:
        val retRow = credSchedule.rows.find { it.headId == "BANK_PAYMENT_RETURN" }
        assertNotNull(retRow)
        assertEquals("5,400.00", retRow?.additions)
        assertEquals("2,000.00", retRow?.deductions)
        assertEquals("3,400.00", retRow?.closingBalance)

        // 2. Section D pending deduction in Schedule 6:
        val dRow = credSchedule.rows.find { it.headId.contains("CL_FEED") }
        assertNotNull(dRow)
        assertEquals("12,500.00", dRow?.additions)
        assertEquals("0.00", dRow?.deductions)
        assertEquals("12,500.00", dRow?.closingBalance)
    }

    @Test
    fun testDynamicHeadsAddedInDayBookAppearInSchedules() {
        val engine = CalculationEngine()
        val customDebtorReceipt = HeadEntry("CUST_D1", "Farmer Loan Recovery", "விவசாய கடன் வசூல்", "7500.00", isCustom = true)
        val customCreditorPayment = HeadEntry("CUST_C1", "Vendor Security Deposit Repaid", "விற்பனையாளர் வைப்புத்தொகை திரும்ப கொடுத்தது", "15000.00", isCustom = true)
        val customDirectIncome = HeadEntry("CUST_INC", "Scrap Material Sale", "பழைய இரும்பு விற்பனை", "3200.00", isCustom = true)

        val dayBookCredit = DayBookCreditPart(
            debtorReceipts = listOf(customDebtorReceipt),
            otherDirectIncomes = listOf(customDirectIncome)
        )
        val dayBookDebit = DayBookDebitPart(
            creditorPayments = listOf(customCreditorPayment)
        )

        val result = engine.calculate(
            profile = SampleData.getTPD728Profile(),
            milkData = MilkData(),
            dayBookCredit = dayBookCredit,
            dayBookDebit = dayBookDebit,
            unionData = UnionAccountData(),
            bankData = BankAccountData(),
            manualLines = emptyList(),
            previousYearData = PreviousYearData(),
            debtorOpeningHeads = emptyList(),
            creditorOpeningHeads = emptyList()
        )

        // Must appear in Schedule 5 (Sundry Debtors)
        val debtorRow = result.debtorsSchedule.rows.find { it.headId == "CUST_D1" }
        assertNotNull(debtorRow)
        assertEquals("7,500.00", debtorRow?.deductions)

        // Must appear in Schedule 6 (Sundry Creditors)
        val creditorRow = result.creditorsSchedule.rows.find { it.headId == "CUST_C1" }
        assertNotNull(creditorRow)
        assertEquals("15,000.00", creditorRow?.deductions)

        // Must appear in Schedule 1 (Misc Income)
        val miscRow = result.miscIncomeSchedule.rows.find { it.nameEn == "Scrap Material Sale" }
        assertNotNull(miscRow)
        assertEquals("3,200.00", miscRow?.amount)
    }

    @Test
    fun testUnionSectionCDeductionsInSchedulesAndCurrNetCalculation() {
        val engine = CalculationEngine()
        val secCDeductions = listOf(
            UnionDeductionItem("D01", "Anna Fund", "அண்ணா நிதி", "12000.00"),
            UnionDeductionItem("D02", "By-Product", "உப பொருட்கள்", "18000.00"),
            UnionDeductionItem("D04", "TDS Q", "டி.டி.எஸ்", "25000.00"),
            UnionDeductionItem("D05", "Vetfen 600 Medicine", "கால்நடை மருந்து", "6500.00"),
            UnionDeductionItem("D06", "NLM Insurance", "NLM காப்பீடு", "9000.00"),
            UnionDeductionItem("D07", "Ex Gratia Kalaignar Fund", "கருணைத் தொகை கலைஞர் நிதி", "15000.00"),
            UnionDeductionItem("D08", "Cattle Feed", "மாட்டுத் தீவனம்", "75000.00"),
            UnionDeductionItem("D09", "Mineral Mixture", "தாது உப்பு", "8500.00")
        )
        // Total deductions = 12000 + 18000 + 25000 + 6500 + 9000 + 15000 + 75000 + 8500 = 169,000.00
        val secDPending = listOf(
            UnionDeductionItem("D08", "Cattle Feed", "மாட்டுத் தீவனம்", "15000.00") // 15,000 pending due
        )

        val unionData = UnionAccountData(
            prevGross = "100000.00",
            currGross = "5000000.00",
            currDeductions = secCDeductions,
            closingGrossDue = "120000.00",
            closingDeductions = secDPending,
            actualBankReceived = "4800000.00"
        )

        // 1. Verify currNet: All Section C deductions are deducted from Current gross sales
        assertEquals(BigDecimal("169000.00"), unionData.sumCurrDeductionsBD())
        assertEquals(BigDecimal("4831000.00"), unionData.currNetBD()) // 5,000,000 - 169,000 = 4,831,000.00

        val result = engine.calculate(
            profile = SampleData.getTPD728Profile(),
            milkData = MilkData(),
            dayBookCredit = DayBookCreditPart(),
            dayBookDebit = DayBookDebitPart(),
            unionData = unionData,
            bankData = BankAccountData(),
            manualLines = emptyList(),
            previousYearData = PreviousYearData(),
            debtorOpeningHeads = emptyList(),
            creditorOpeningHeads = emptyList()
        )

        // 2. Verify Sundry Debtors (Schedule 5) contains Section C deductions
        val debtors = result.debtorsSchedule.rows
        assertNotNull(debtors.find { it.headId.contains("D01") }) // Anna Fund
        assertNotNull(debtors.find { it.headId.contains("D02") }) // By-Product
        assertNotNull(debtors.find { it.headId.contains("D04") }) // TDS Q
        assertNotNull(debtors.find { it.headId.contains("D05") }) // Vetfen 600 Medicine
        assertNotNull(debtors.find { it.headId.contains("D06") }) // NLM Insurance
        assertNotNull(debtors.find { it.headId.contains("D07") }) // Ex Gratia Kalaignar Fund
        assertNotNull(debtors.find { it.headId.contains("D08") }) // Cattle Feed
        assertNotNull(debtors.find { it.headId.contains("D09") }) // Mineral Mixture

        val feedDebtor = debtors.find { it.headId.contains("D08") }
        assertEquals("75,000.00", feedDebtor?.additions)
        assertEquals("75,000.00", feedDebtor?.closingBalance)

        // 3. Verify Sundry Creditors (Schedule 6):
        // All Section C items placed in Paid, EXCEPT Section D pending which is the only due
        val creditors = result.creditorsSchedule.rows
        val feedCreditor = creditors.find { it.headId == "UNION_DED_D08" }
        assertNotNull(feedCreditor)
        assertEquals("75,000.00", feedCreditor?.additions)
        assertEquals("60,000.00", feedCreditor?.deductions) // 75,000 - 15,000 pending = 60,000 paid
        assertEquals("15,000.00", feedCreditor?.closingBalance) // 15,000 pending due

        val annaCreditor = creditors.find { it.headId == "UNION_DED_D01" }
        assertNotNull(annaCreditor)
        assertEquals("12,000.00", annaCreditor?.additions)
        assertEquals("12,000.00", annaCreditor?.deductions) // No Section D pending -> fully paid
        assertEquals("0.00", annaCreditor?.closingBalance) // 0 due
    }

    @Test
    fun testPostingRulesMultiPlaceAndMultiEffectReflectInSchedules() {
        val engine = CalculationEngine()
        val customRule = PostingRule(
            headCode = "SPECIAL_01",
            headNameEn = "Member Welfare & Vendor Levy",
            headNameTa = "உறுப்பினர் நலம் மற்றும் வணிகர் கட்டணம்",
            defaultRcLine = "Payments 5a",
            balanceEffect = BalanceEffect.NONE,
            targetRcLines = listOf("Payments 5a", "Payments 5b"),
            balanceEffects = listOf(BalanceEffect.INCREASES_DEBTOR, BalanceEffect.REDUCES_CREDITOR),
            affectsSchedule5Debtors = true,
            affectsSchedule6Creditors = true
        )
        val customRules = DefaultPostingRules.getDefaultRules() + customRule

        val customDebit = HeadEntry(
            code = "SPECIAL_01",
            nameEn = "Member Welfare & Vendor Levy",
            nameTa = "உறுப்பினர் நலம் மற்றும் வணிகர் கட்டணம்",
            amount = "14000.00",
            isCustom = true
        )

        val dayBookDebit = DayBookDebitPart(
            tradeExpenses = listOf(customDebit) // Entered in trade expenses
        )

        val result = engine.calculate(
            profile = SampleData.getTPD728Profile(),
            milkData = MilkData(),
            dayBookCredit = DayBookCreditPart(),
            dayBookDebit = dayBookDebit,
            unionData = UnionAccountData(),
            bankData = BankAccountData(),
            manualLines = emptyList(),
            previousYearData = PreviousYearData(),
            debtorOpeningHeads = emptyList(),
            creditorOpeningHeads = emptyList(),
            postingRules = customRules
        )

        // Must reflect in Schedule 5 (Sundry Debtors) as addition because of INCREASES_DEBTOR
        val debtorRow = result.debtorsSchedule.rows.find { it.headId == "SPECIAL_01" }
        assertNotNull(debtorRow, "Custom head with multi-effect must reflect in Schedule 5")
        assertEquals("14,000.00", debtorRow?.additions)

        // Must reflect in Schedule 6 (Sundry Creditors) as deduction because of REDUCES_CREDITOR
        val creditorRow = result.creditorsSchedule.rows.find { it.headId == "SPECIAL_01" }
        assertNotNull(creditorRow, "Custom head with multi-effect must reflect in Schedule 6")
        assertEquals("14,000.00", creditorRow?.deductions)
    }
}
