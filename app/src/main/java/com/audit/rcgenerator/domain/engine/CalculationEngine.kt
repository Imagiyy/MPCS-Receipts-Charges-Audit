package com.audit.rcgenerator.domain.engine

import com.audit.rcgenerator.domain.model.*
import java.math.BigDecimal
import java.math.RoundingMode

class CalculationEngine {

    data class CalculationResult(
        val statement: RCStatement,
        val debtorsSchedule: ScheduleReport,
        val creditorsSchedule: ScheduleReport,
        val miscIncomeSchedule: ItemizedScheduleReport,
        val tradeExpensesSchedule: ItemizedScheduleReport,
        val ecExpensesSchedule: ItemizedScheduleReport,
        val unionAccountStatement: UnionAccountSummary,
        val milkReconciliation: MilkReconciliationSummary,
        val bankReconciliation: BankReconciliationSummary,
        val cashBookSummary: CashBookSummary,
        val cashAndBankTieOut: CashBankTieOutSummary
    )

    data class UnionAccountSummary(
        val openingReceivable: BigDecimal,
        val grossSales: BigDecimal,
        val deductionsTotal: BigDecimal,
        val netBill: BigDecimal,
        val paymentsReceived: BigDecimal,
        val closingReceivable: BigDecimal,
        val deductionItems: List<UnionDeductionItem>,
        // Section B, C, D details
        val prevGross: BigDecimal,
        val prevDeductionsTotal: BigDecimal,
        val prevNet: BigDecimal,
        val currGross: BigDecimal,
        val currDeductionsTotal: BigDecimal,
        val currNet: BigDecimal,
        val closingGrossDue: BigDecimal,
        val closingDeductionsTotal: BigDecimal,
        val closingNetReceivable: BigDecimal,
        val expectedBankReceipt: BigDecimal,
        val actualBankReceived: BigDecimal,
        val variance: BigDecimal
    )

    data class MilkReconciliationSummary(
        val purchaseLitres: BigDecimal,
        val purchaseAmount: BigDecimal,
        val averagePurchaseRate: BigDecimal,
        val localSaleLitres: BigDecimal,
        val localSaleAmount: BigDecimal,
        val unionSaleLitres: BigDecimal,
        val unionSaleGrossAmount: BigDecimal,
        val freeMilkLitres: BigDecimal,
        val freeMilkAmount: BigDecimal,
        val totalDisposalLitres: BigDecimal,
        val shortageLitres: BigDecimal,
        val shortageRate: BigDecimal,
        val shortageAmount: BigDecimal,
        val isShortage: Boolean
    )

    data class BankReconciliationSummary(
        val openingPassBook: BigDecimal,
        val totalBankCredits: BigDecimal,
        val totalBankDebits: BigDecimal,
        val calculatedClosing: BigDecimal,
        val passBookClosing: BigDecimal,
        val difference: BigDecimal,
        val unionPaymentCredit: BigDecimal,
        val expectedBankReceipt: BigDecimal,
        val unionPaymentMatchesExpected: Boolean
    )

    data class CashBookSummary(
        val openingCash: BigDecimal,
        val cashInflows: BigDecimal,
        val cashOutflows: BigDecimal,
        val calculatedClosing: BigDecimal,
        val physicalClosing: BigDecimal,
        val difference: BigDecimal
    )

    data class CashBankTieOutSummary(
        val rcClosingBalance: BigDecimal,
        val cashInHandClosing: BigDecimal,
        val bankPassBookClosing: BigDecimal,
        val physicalTotalClosing: BigDecimal,
        val unreconciledDifference: BigDecimal,
        val bankWithdrawalContraMatches: Boolean,
        val cashDepositContraMatches: Boolean,
        val bankWithdrawalDiff: BigDecimal,
        val cashDepositDiff: BigDecimal
    )

    fun calculate(
        profile: SocietyProfile,
        milkData: MilkData,
        dayBookCredit: DayBookCreditPart,
        dayBookDebit: DayBookDebitPart,
        unionData: UnionAccountData,
        bankData: BankAccountData,
        manualLines: List<ManualRcLine>,
        previousYearData: PreviousYearData,
        debtorOpeningHeads: List<HeadEntry>,
        creditorOpeningHeads: List<HeadEntry>,
        postingRules: List<PostingRule> = DefaultPostingRules.getDefaultRules()
    ): CalculationResult {
        // --- 1. Milk Calculations ---
        val purchaseLitres = milkData.purchaseLitresBD()
        val purchaseAmount = milkData.purchaseAmountBD()
        val avgPurchaseRate = milkData.averagePurchaseRate()
        val localSaleLitres = milkData.localSaleLitresBD()
        val localSaleAmount = milkData.localSaleAmountBD()
        val unionSaleLitres = milkData.unionSaleLitresBD()
        val unionSaleGross = milkData.unionSaleGrossAmountBD()
        val freeMilkLitres = milkData.freeMilkLitresBD()
        val freeMilkAmount = milkData.freeMilkAmountBD()
        val totalDisposalLitres = milkData.totalDisposalLitresBD()
        val shortageLitres = milkData.shortageOrExcessLitresBD()
        val shortageRate = milkData.effectiveShortageRate()
        val shortageAmount = milkData.shortageOrExcessAmountBD()
        val isShortage = milkData.isShortage()

        val milkReconciliation = MilkReconciliationSummary(
            purchaseLitres = purchaseLitres,
            purchaseAmount = purchaseAmount,
            averagePurchaseRate = avgPurchaseRate,
            localSaleLitres = localSaleLitres,
            localSaleAmount = localSaleAmount,
            unionSaleLitres = unionSaleLitres,
            unionSaleGrossAmount = unionSaleGross,
            freeMilkLitres = freeMilkLitres,
            freeMilkAmount = freeMilkAmount,
            totalDisposalLitres = totalDisposalLitres,
            shortageLitres = shortageLitres,
            shortageRate = shortageRate,
            shortageAmount = shortageAmount,
            isShortage = isShortage
        )

        // --- 2. Union Account (Sections B, C, D & Expected Bank Receipt) ---
        val prevGross = unionData.prevGrossBD()
        val prevDedSum = unionData.sumPrevDeductionsBD()
        val prevNet = unionData.prevNetBD()

        val currGross = unionData.currGrossBD(unionSaleGross)
        val currDedSum = unionData.sumCurrDeductionsBD()
        val currNet = unionData.currNetBD(unionSaleGross)

        val closingGrossDue = unionData.closingGrossDueBD()
        val closingDedSum = unionData.sumClosingDeductionsBD()
        val closingNet = unionData.closingNetReceivableBD()

        val expectedBankReceipt = unionData.expectedBankReceiptBD(unionSaleGross)
        val actualBankReceived = unionData.actualBankReceivedBD()
        val unionVariance = unionData.varianceBD(unionSaleGross)

        val unionAccountSummary = UnionAccountSummary(
            openingReceivable = prevGross,
            grossSales = currGross,
            deductionsTotal = currDedSum,
            netBill = currNet,
            paymentsReceived = actualBankReceived,
            closingReceivable = closingNet,
            deductionItems = unionData.activeCurrDeductions(),
            prevGross = prevGross,
            prevDeductionsTotal = prevDedSum,
            prevNet = prevNet,
            currGross = currGross,
            currDeductionsTotal = currDedSum,
            currNet = currNet,
            closingGrossDue = closingGrossDue,
            closingDeductionsTotal = closingDedSum,
            closingNetReceivable = closingNet,
            expectedBankReceipt = expectedBankReceipt,
            actualBankReceived = actualBankReceived,
            variance = unionVariance
        )

        // Class A resale items (e.g. cattle feed & by-products resold to members at cost)
        var classAResaleCattleFeed = BigDecimal.ZERO
        var classAResaleByProducts = BigDecimal.ZERO
        var classAResaleOther = BigDecimal.ZERO
        var classBPurchasesRecoveries = BigDecimal.ZERO
        var classCAdvanceRecovery = BigDecimal.ZERO
        var classDTdsReceivable = BigDecimal.ZERO

        for (ded in unionData.activeCurrDeductions()) {
            val amt = ded.amountBD()
            when (ded.deductionClass) {
                DeductionClass.A_GOODS -> {
                    if (ded.resoldToMembersAtCost) {
                        val lower = ded.nameEn.lowercase()
                        if (lower.contains("feed") || lower.contains("cattle")) {
                            classAResaleCattleFeed = classAResaleCattleFeed.add(amt)
                        } else if (lower.contains("product")) {
                            classAResaleByProducts = classAResaleByProducts.add(amt)
                        } else {
                            classAResaleOther = classAResaleOther.add(amt)
                        }
                    }
                }
                DeductionClass.B_RECOVERIES -> {
                    if (ded.postsToRcDirectly) {
                        classBPurchasesRecoveries = classBPurchasesRecoveries.add(amt)
                    }
                }
                DeductionClass.C_ADVANCE -> {
                    if (ded.postsToRcDirectly) {
                        classCAdvanceRecovery = classCAdvanceRecovery.add(amt)
                    }
                }
                DeductionClass.D_TAX -> {
                    if (ded.postsToRcDirectly) {
                        classDTdsReceivable = classDTdsReceivable.add(amt)
                    }
                }
                DeductionClass.E_UNCLASSIFIED -> {
                    // Handled per configuration
                }
            }
        }

        // --- 3. Receipts Side Lines ---
        // Line 1: Miscellaneous Income = Paisa varavu + other direct incomes + Bank misc income (interest)
        // (Payment return removed: per requirement 10, payment return is a creditor liability to be repaid, not misc income)
        var otherDirectIncomesSum = BigDecimal.ZERO
        for (item in dayBookCredit.otherDirectIncomes) {
            otherDirectIncomesSum = otherDirectIncomesSum.add(item.amountBD())
        }
        val line1MiscIncome = MoneyUtils.of(dayBookCredit.paisaVaravu)
            .add(otherDirectIncomesSum)
            .add(bankData.bankInterestMiscIncomeBD())

        // Line 2: Milk Sales
        val line2aUnionMilk = currGross
        val line2bLocalMilk = localSaleAmount
        val line2cFreeMilk = freeMilkAmount
        val line2dFeedResale = classAResaleCattleFeed
        val line2eByProductsResale = classAResaleByProducts

        // Line 3: Milk Shortage
        val line3Shortage = if (isShortage) shortageAmount else BigDecimal.ZERO

        // Line 4a: Sundry Debtors Received items (reduces debtors)
        var debtorReceiptsSum = BigDecimal.ZERO
        for (item in dayBookCredit.debtorReceipts) {
            debtorReceiptsSum = debtorReceiptsSum.add(item.amountBD())
        }
        val line4aReceivableItems = debtorReceiptsSum

        // Line 4b: Sundry Creditors Received items (increases creditors)
        var creditorReceiptsSum = BigDecimal.ZERO
        for (item in dayBookCredit.creditorReceipts) {
            creditorReceiptsSum = creditorReceiptsSum.add(item.amountBD())
        }
        val line4bPayableItems = creditorReceiptsSum

        // Line 5: Capital Returned (Manual lines)
        var line5CapitalReturned = BigDecimal.ZERO
        for (line in manualLines.filter { it.isReceipt && it.rcGroup == "CAPITAL_RETURNED" }) {
            line5CapitalReturned = line5CapitalReturned.add(line.amountBD())
        }

        // Other manual receipts
        var otherManualReceipts = BigDecimal.ZERO
        for (line in manualLines.filter { it.isReceipt && it.rcGroup != "CAPITAL_RETURNED" }) {
            otherManualReceipts = otherManualReceipts.add(line.amountBD())
        }

        // Line 6: With Drawn Investments (Bank Debit) - திரும்ப பெற்ற முதலீடுகள்
        val line6WithdrawnInvestments = bankData.totalBankDebitsBD()

        val totalReceiptsCurrent = line1MiscIncome
            .add(line2aUnionMilk)
            .add(line2bLocalMilk)
            .add(line2cFreeMilk)
            .add(line2dFeedResale)
            .add(line2eByProductsResale)
            .add(line3Shortage)
            .add(line4aReceivableItems)
            .add(line4bPayableItems)
            .add(line5CapitalReturned)
            .add(otherManualReceipts)
            .add(line6WithdrawnInvestments)
            .setScale(2, RoundingMode.HALF_UP)

        // Opening Balance: Total opening balance of Bank + Cash.
        // Automatically brings forward Previous Year Closing Balance if bank/cash opening was not manually split.
        val bankCashOpening = bankData.totalOpeningBalanceBD()
        val openingBalanceCurrent = if (bankCashOpening.compareTo(BigDecimal.ZERO) > 0) {
            bankCashOpening
        } else {
            previousYearData.closingBalanceBD()
        }
        val grandTotalReceiptsCurrent = totalReceiptsCurrent.add(openingBalanceCurrent).setScale(2, RoundingMode.HALF_UP)

        // --- 4. Payments Side Lines ---
        // Line 1: Trade Expenses = Day book 2a trade expenses + Bank commission
        var dayBookTradeExpensesSum = BigDecimal.ZERO
        for (item in dayBookDebit.tradeExpenses) {
            dayBookTradeExpensesSum = dayBookTradeExpensesSum.add(item.amountBD())
        }
        val line1TradeExpenses = dayBookTradeExpensesSum.add(bankData.bankCommissionExpensesBD())

        // Line 2: Establishment Expenses = Day book 2a E&C expenses
        var dayBookEcExpensesSum = BigDecimal.ZERO
        for (item in dayBookDebit.ecExpenses) {
            dayBookEcExpensesSum = dayBookEcExpensesSum.add(item.amountBD())
        }
        val line2EcExpenses = dayBookEcExpensesSum

        // Separate Audit Fee line
        val lineAuditFees = MoneyUtils.of(dayBookDebit.auditFees)

        // Line 3a: Milk Purchase
        val line3aMilkPurchase = purchaseAmount

        // Line 3b-3d, 4: Purchases & Implements / Deposits
        var line3bFeedPurchase = classAResaleCattleFeed
        var line3cByProductsPurchase = classAResaleByProducts
        var line3dOtherPurchases = classAResaleOther
        var line4DepositsAndImplements = BigDecimal.ZERO

        for (line in manualLines.filter { !it.isReceipt }) {
            when (line.rcGroup) {
                "FEED_PURCHASE" -> line3bFeedPurchase = line3bFeedPurchase.add(line.amountBD())
                "BYPRODUCTS_PURCHASE" -> line3cByProductsPurchase = line3cByProductsPurchase.add(line.amountBD())
                "PURCHASES" -> line3dOtherPurchases = line3dOtherPurchases.add(line.amountBD())
                "DEPOSITS", "IMPLEMENTS" -> line4DepositsAndImplements = line4DepositsAndImplements.add(line.amountBD())
                else -> { /* handled below */ }
            }
        }

        // Line 5a: Sundry Debtors Paid items (increases debtors)
        var debtorPaymentsSum = BigDecimal.ZERO
        for (item in dayBookDebit.debtorPayments) {
            debtorPaymentsSum = debtorPaymentsSum.add(item.amountBD())
        }
        val line5aReceivableItems = debtorPaymentsSum
            .add(classBPurchasesRecoveries)
            .add(classDTdsReceivable)

        // Line 5b: Sundry Creditors Paid items (reduces creditors)
        var creditorPaymentsSum = BigDecimal.ZERO
        for (item in dayBookDebit.creditorPayments) {
            creditorPaymentsSum = creditorPaymentsSum.add(item.amountBD())
        }
        val line5bPayableItems = creditorPaymentsSum.add(classCAdvanceRecovery)

        // Line 6: Capital Invested (Manual)
        var line6CapitalInvested = BigDecimal.ZERO
        for (line in manualLines.filter { !it.isReceipt && it.rcGroup == "CAPITAL_INVESTED" }) {
            line6CapitalInvested = line6CapitalInvested.add(line.amountBD())
        }

        // Other manual payments
        var otherManualPayments = BigDecimal.ZERO
        for (line in manualLines.filter { !it.isReceipt && it.rcGroup == "OTHER" }) {
            otherManualPayments = otherManualPayments.add(line.amountBD())
        }

        // Line 7: Investments Made in Bank (Bank Credit) - செய்யப்பட்ட முதலீடுகள்
        val line7InvestmentsInBank = bankData.totalBankCreditsBD()

        val totalPaymentsCurrent = line1TradeExpenses
            .add(line2EcExpenses)
            .add(lineAuditFees)
            .add(line3aMilkPurchase)
            .add(line3bFeedPurchase)
            .add(line3cByProductsPurchase)
            .add(line3dOtherPurchases)
            .add(line4DepositsAndImplements)
            .add(line5aReceivableItems)
            .add(line5bPayableItems)
            .add(line6CapitalInvested)
            .add(otherManualPayments)
            .add(line7InvestmentsInBank)
            .setScale(2, RoundingMode.HALF_UP)

        // R&C Closing Balance = Total Receipts + Opening Balance - Total Payments
        val closingBalanceCurrent = grandTotalReceiptsCurrent.subtract(totalPaymentsCurrent).setScale(2, RoundingMode.HALF_UP)
        val grandTotalPaymentsCurrent = totalPaymentsCurrent.add(closingBalanceCurrent).setScale(2, RoundingMode.HALF_UP)

        // Verify balance
        val isBalanced = grandTotalReceiptsCurrent.compareTo(grandTotalPaymentsCurrent) == 0
        val balanceDifference = grandTotalReceiptsCurrent.subtract(grandTotalPaymentsCurrent)

        // --- 5. Build R&C Statement Lines ---
        val receiptsLines = listOf(
            RCStatementLine("1", "12", "Miscellaneous Income", "இதர வரவுகள்", "Sch 1", MoneyUtils.format(line1MiscIncome), findPrevAmount(previousYearData.receiptLines, "1")),
            RCStatementLine("2", "", "Milk Sales & Recoveries", "பால் விற்பனை மற்றும் இனங்கள்", "", "", "", isHeader = true),
            RCStatementLine("2a", "14", "Union Milk Gross Sales", "ஒன்றிய பால் விற்பனை", "Sch 2", MoneyUtils.format(line2aUnionMilk), findPrevAmount(previousYearData.receiptLines, "2a")),
            RCStatementLine("2b", "16", "Local Milk Sales", "உள்ளூர் பால் விற்பனை", "Sch 2", MoneyUtils.format(line2bLocalMilk), findPrevAmount(previousYearData.receiptLines, "2b")),
            RCStatementLine("2c", "18", "Free Milk to Employees", "ஊழியர் இலவச பால் மதிப்பு", "Sch 2", MoneyUtils.format(line2cFreeMilk), findPrevAmount(previousYearData.receiptLines, "2c")),
            RCStatementLine("2d", "20", "Cattle Feed Resale", "மாட்டுத் தீவன விற்பனை", "Sch 3", MoneyUtils.format(line2dFeedResale), findPrevAmount(previousYearData.receiptLines, "2d")),
            RCStatementLine("2e", "22", "By-Products Resale", "உப பொருட்கள் விற்பனை", "Sch 3", MoneyUtils.format(line2eByProductsResale), findPrevAmount(previousYearData.receiptLines, "2e")),
            RCStatementLine("3", "24", "Milk Shortage Recoverable", "பால் பற்றாக்குறை மதிப்பு", "Sch 4", MoneyUtils.format(line3Shortage), findPrevAmount(previousYearData.receiptLines, "3")),
            RCStatementLine("4a", "26", "Sundry Debtors Collection", "வரவேண்டிய இனங்கள் வசூல்", "Sch 5", MoneyUtils.format(line4aReceivableItems), findPrevAmount(previousYearData.receiptLines, "4a")),
            RCStatementLine("4b", "28", "Sundry Creditors Receipts", "கொடுபட வேண்டியது வரவு", "Sch 6", MoneyUtils.format(line4bPayableItems), findPrevAmount(previousYearData.receiptLines, "4b")),
            RCStatementLine("5", "30", "Capital Returned from Union", "பங்குத் தொகை திரும்பப் பெற்றது", "Sch 7", MoneyUtils.format(line5CapitalReturned), findPrevAmount(previousYearData.receiptLines, "5")),
            RCStatementLine("6", "32", "With Drawn Investments", "திரும்ப பெற்ற முதலீடுகள்", "Sch 14", MoneyUtils.format(line6WithdrawnInvestments), findPrevAmount(previousYearData.receiptLines, "6"))
        )

        val paymentsLines = listOf(
            RCStatementLine("1", "40", "Trade Expenses", "வியாபாரச் செலவுகள்", "Sch 8", MoneyUtils.format(line1TradeExpenses), findPrevAmount(previousYearData.paymentLines, "1")),
            RCStatementLine("2", "42", "Establishment & Contingency Expenses", "நிர்வாக மற்றும் இதர செலவுகள்", "Sch 9", MoneyUtils.format(line2EcExpenses), findPrevAmount(previousYearData.paymentLines, "2")),
            RCStatementLine("2b", "44", "Audit Fees", "தணிக்கைக் கட்டணம்", "Sch 10", MoneyUtils.format(lineAuditFees), findPrevAmount(previousYearData.paymentLines, "2b")),
            RCStatementLine("3", "", "Purchases", "கொள்முதல்கள்", "", "", "", isHeader = true),
            RCStatementLine("3a", "46", "Milk Purchase Amount", "பால் கொள்முதல் பட்டுவாடா", "Sch 11", MoneyUtils.format(line3aMilkPurchase), findPrevAmount(previousYearData.paymentLines, "3a")),
            RCStatementLine("3b", "48", "Cattle Feed Purchase", "மாட்டுத் தீவனம் கொள்முதல்", "Sch 12", MoneyUtils.format(line3bFeedPurchase), findPrevAmount(previousYearData.paymentLines, "3b")),
            RCStatementLine("3c", "50", "By-Products Purchase", "உப பொருட்கள் கொள்முதல்", "Sch 12", MoneyUtils.format(line3cByProductsPurchase), findPrevAmount(previousYearData.paymentLines, "3c")),
            RCStatementLine("3d", "52", "A-Centre & Other Purchases", "A சென்டர் மற்றும் இதர கொள்முதல்", "Sch 12", MoneyUtils.format(line3dOtherPurchases), findPrevAmount(previousYearData.paymentLines, "3d")),
            RCStatementLine("4", "54", "Deposits Paid & Implements Purchase", "வைப்புத் தொகை / கருவிகள்", "Sch 13", MoneyUtils.format(line4DepositsAndImplements), findPrevAmount(previousYearData.paymentLines, "4")),
            RCStatementLine("5a", "56", "Sundry Debtors Additions", "வரவேண்டிய இனங்கள் அதிகரிப்பு", "Sch 5", MoneyUtils.format(line5aReceivableItems), findPrevAmount(previousYearData.paymentLines, "5a")),
            RCStatementLine("5b", "58", "Sundry Creditors Payments", "கொடுபட வேண்டியது வழங்கல்", "Sch 6", MoneyUtils.format(line5bPayableItems), findPrevAmount(previousYearData.paymentLines, "5b")),
            RCStatementLine("6", "60", "Capital Invested in Union", "பங்குத் தொகை செலுத்தியது", "Sch 7", MoneyUtils.format(line6CapitalInvested), findPrevAmount(previousYearData.paymentLines, "6")),
            RCStatementLine("7", "62", "Investments Made in Bank", "செய்யப்பட்ட முதலீடுகள்", "Sch 15", MoneyUtils.format(line7InvestmentsInBank), findPrevAmount(previousYearData.paymentLines, "7"))
        )

        val statement = RCStatement(
            societyProfile = profile,
            receiptsLines = receiptsLines,
            totalReceiptsCurrent = MoneyUtils.format(totalReceiptsCurrent),
            totalReceiptsPrevious = MoneyUtils.format(previousYearData.totalReceiptsBD()),
            openingBalanceCurrent = MoneyUtils.format(openingBalanceCurrent),
            openingBalancePrevious = MoneyUtils.format(previousYearData.openingBalanceBD()),
            grandTotalReceiptsCurrent = MoneyUtils.format(grandTotalReceiptsCurrent),
            grandTotalReceiptsPrevious = MoneyUtils.format(previousYearData.grandTotalReceiptsBD()),

            paymentsLines = paymentsLines,
            totalPaymentsCurrent = MoneyUtils.format(totalPaymentsCurrent),
            totalPaymentsPrevious = MoneyUtils.format(previousYearData.totalPaymentsBD()),
            closingBalanceCurrent = MoneyUtils.format(closingBalanceCurrent),
            closingBalancePrevious = MoneyUtils.format(previousYearData.closingBalanceBD()),
            grandTotalPaymentsCurrent = MoneyUtils.format(grandTotalPaymentsCurrent),
            grandTotalPaymentsPrevious = MoneyUtils.format(previousYearData.grandTotalPaymentsBD()),

            isBalanced = isBalanced,
            balanceDifference = MoneyUtils.format(balanceDifference)
        )

        // --- 6. Sundry Debtors Roll-Forward Schedule (Schedule 5) ---
        val debtorRows = mutableListOf<LedgerRollForwardRow>()
        var totDebtorOpen = BigDecimal.ZERO
        var totDebtorAdd = BigDecimal.ZERO
        var totDebtorDed = BigDecimal.ZERO
        var totDebtorClose = BigDecimal.ZERO

        // Union Receivable row
        val unionDebtorRow = LedgerRollForwardRow(
            headId = "UNION_RECEIVABLE",
            nameEn = "Union Receivable",
            nameTa = "ஒன்றியத்திடம் வரவேண்டியது",
            openingBalance = MoneyUtils.format(prevNet),
            additions = MoneyUtils.format(currNet),
            deductions = MoneyUtils.format(actualBankReceived),
            closingBalance = MoneyUtils.format(closingNet),
            isDebtor = true
        )
        debtorRows.add(unionDebtorRow)
        totDebtorOpen = totDebtorOpen.add(prevNet)
        totDebtorAdd = totDebtorAdd.add(currNet)
        totDebtorDed = totDebtorDed.add(actualBankReceived)
        totDebtorClose = totDebtorClose.add(closingNet)

        val processedDebtorUnionDeds = mutableSetOf<String>()
        // 1. Process all debtorOpeningHeads
        for (openHead in debtorOpeningHeads) {
            val openAmt = openHead.amountBD()
            var addAmt = BigDecimal.ZERO
            for (p in dayBookDebit.debtorPayments) {
                if (p.code == openHead.code || p.nameEn.equals(openHead.nameEn, ignoreCase = true)) {
                    addAmt = addAmt.add(p.amountBD())
                }
            }
            var colAmt = BigDecimal.ZERO
            for (r in dayBookCredit.debtorReceipts) {
                if (r.code == openHead.code || r.nameEn.equals(openHead.nameEn, ignoreCase = true)) {
                    colAmt = colAmt.add(r.amountBD())
                }
            }

            val oName = openHead.nameEn.lowercase()
            if (oName.contains("tds")) {
                addAmt = addAmt.add(classDTdsReceivable)
                processedDebtorUnionDeds.add("tds")
            } else if (oName.contains("feed") && !oName.contains("sales")) {
                addAmt = addAmt.add(classAResaleCattleFeed)
                processedDebtorUnionDeds.add("feed")
            } else if (oName.contains("product") && !oName.contains("sales")) {
                addAmt = addAmt.add(classAResaleByProducts)
                processedDebtorUnionDeds.add("product")
            }

            val closeAmt = openAmt.add(addAmt).subtract(colAmt).setScale(2, RoundingMode.HALF_UP)

            debtorRows.add(
                LedgerRollForwardRow(
                    headId = openHead.code,
                    nameEn = openHead.nameEn,
                    nameTa = openHead.nameTa,
                    openingBalance = MoneyUtils.format(openAmt),
                    additions = MoneyUtils.format(addAmt),
                    deductions = MoneyUtils.format(colAmt),
                    closingBalance = MoneyUtils.format(closeAmt),
                    isDebtor = true
                )
            )

            totDebtorOpen = totDebtorOpen.add(openAmt)
            totDebtorAdd = totDebtorAdd.add(addAmt)
            totDebtorDed = totDebtorDed.add(colAmt)
            totDebtorClose = totDebtorClose.add(closeAmt)
        }

        // 2. Member receivable deductions from Union Account Section C:
        // Anna fund, By Product, TDS Q, Vetfen 600 medicine, NLM Insurance, Ex gratia Kalaignar fund, Cattle feed, Mineral mixture
        for (ded in unionData.activeCurrDeductions()) {
            val dedAmt = ded.amountBD()
            if (dedAmt.compareTo(BigDecimal.ZERO) <= 0) continue

            val dId = ded.id.trim().lowercase()
            val dEn = ded.nameEn.trim().lowercase()
            val rule = findPostingRule(ded.id, ded.nameEn, ded.nameTa, postingRules)
            val isDebtorItem = (rule != null && (rule.affectsSchedule5Debtors || rule.allEffects().contains(BalanceEffect.INCREASES_DEBTOR))) ||
                dEn.contains("anna") || dEn.contains("product") || dEn.contains("tds") ||
                dEn.contains("vetfen") || dEn.contains("medicine") || dEn.contains("nlm") ||
                dEn.contains("insurance") || dEn.contains("gratia") || dEn.contains("kalaignar") ||
                dEn.contains("feed") || dEn.contains("mineral")

            if (!isDebtorItem) continue

            // Check if already processed in debtorOpeningHeads
            val alreadyProcessed = (dEn.contains("tds") && processedDebtorUnionDeds.contains("tds")) ||
                (dEn.contains("feed") && processedDebtorUnionDeds.contains("feed")) ||
                (dEn.contains("product") && processedDebtorUnionDeds.contains("product")) ||
                processedDebtorUnionDeds.contains(dId) ||
                processedDebtorUnionDeds.contains(dEn)

            if (alreadyProcessed) continue

            var addAmt = dedAmt
            for (p in dayBookDebit.debtorPayments) {
                if (p.code == ded.id || p.nameEn.equals(ded.nameEn, ignoreCase = true)) {
                    addAmt = addAmt.add(p.amountBD())
                }
            }
            var colAmt = BigDecimal.ZERO
            for (r in dayBookCredit.debtorReceipts) {
                if (r.code == ded.id || r.nameEn.equals(ded.nameEn, ignoreCase = true)) {
                    colAmt = colAmt.add(r.amountBD())
                }
            }
            val closeAmt = addAmt.subtract(colAmt).setScale(2, RoundingMode.HALF_UP)
            debtorRows.add(
                LedgerRollForwardRow(
                    headId = "UNION_DEBTOR_${ded.id}",
                    nameEn = "Union: ${ded.nameEn}",
                    nameTa = "ஒன்றியம்: ${ded.nameTa}",
                    openingBalance = "0.00",
                    additions = MoneyUtils.format(addAmt),
                    deductions = MoneyUtils.format(colAmt),
                    closingBalance = MoneyUtils.format(closeAmt),
                    isDebtor = true
                )
            )
            totDebtorAdd = totDebtorAdd.add(addAmt)
            totDebtorDed = totDebtorDed.add(colAmt)
            totDebtorClose = totDebtorClose.add(closeAmt)
            processedDebtorUnionDeds.add(dId)
            processedDebtorUnionDeds.add(dEn)
        }

        // 2. Add custom / newly added debtor heads from Day Book Debit or Credit
        val addedDebtorCustomCodes = mutableSetOf<String>()
        val customDebtorDisbursements = dayBookDebit.debtorPayments.filter { p ->
            p.isCustom && debtorOpeningHeads.none { it.code == p.code || it.nameEn.equals(p.nameEn, ignoreCase = true) }
        }
        val customDebtorReceipts = dayBookCredit.debtorReceipts.filter { r ->
            r.isCustom && debtorOpeningHeads.none { it.code == r.code || it.nameEn.equals(r.nameEn, ignoreCase = true) }
        }

        for (p in customDebtorDisbursements) {
            val code = p.code.ifBlank { p.nameEn }
            addedDebtorCustomCodes.add(code)
            val addAmt = p.amountBD()
            var colAmt = BigDecimal.ZERO
            for (r in customDebtorReceipts) {
                if (r.code == code || r.nameEn.equals(p.nameEn, ignoreCase = true)) {
                    colAmt = colAmt.add(r.amountBD())
                }
            }
            val closeAmt = addAmt.subtract(colAmt).setScale(2, RoundingMode.HALF_UP)
            debtorRows.add(
                LedgerRollForwardRow(
                    headId = code,
                    nameEn = p.nameEn,
                    nameTa = p.nameTa,
                    openingBalance = "0.00",
                    additions = MoneyUtils.format(addAmt),
                    deductions = MoneyUtils.format(colAmt),
                    closingBalance = MoneyUtils.format(closeAmt),
                    isDebtor = true
                )
            )
            totDebtorAdd = totDebtorAdd.add(addAmt)
            totDebtorDed = totDebtorDed.add(colAmt)
            totDebtorClose = totDebtorClose.add(closeAmt)
        }

        for (r in customDebtorReceipts) {
            val code = r.code.ifBlank { r.nameEn }
            if (!addedDebtorCustomCodes.contains(code)) {
                val colAmt = r.amountBD()
                val closeAmt = BigDecimal.ZERO.subtract(colAmt).setScale(2, RoundingMode.HALF_UP)
                debtorRows.add(
                    LedgerRollForwardRow(
                        headId = code,
                        nameEn = r.nameEn,
                        nameTa = r.nameTa,
                        openingBalance = "0.00",
                        additions = "0.00",
                        deductions = MoneyUtils.format(colAmt),
                        closingBalance = MoneyUtils.format(closeAmt),
                        isDebtor = true
                    )
                )
                totDebtorDed = totDebtorDed.add(colAmt)
                totDebtorClose = totDebtorClose.add(closeAmt)
            }
        }

        // 4. Any custom heads from other Day Book sections whose PostingRule affects Schedule 5 Debtors
        val otherCustomDebitHeads = (dayBookDebit.tradeExpenses + dayBookDebit.ecExpenses).filter { it.isCustom }
        for (p in otherCustomDebitHeads) {
            val rule = findPostingRule(p.code, p.nameEn, p.nameTa, postingRules)
            if (rule != null && (rule.affectsSchedule5Debtors || rule.allEffects().contains(BalanceEffect.INCREASES_DEBTOR))) {
                val code = p.code.ifBlank { p.nameEn }
                if (debtorRows.none { it.headId.equals(code, ignoreCase = true) || it.nameEn.equals(p.nameEn, ignoreCase = true) }) {
                    val addAmt = p.amountBD()
                    debtorRows.add(
                        LedgerRollForwardRow(
                            headId = code,
                            nameEn = p.nameEn,
                            nameTa = p.nameTa,
                            openingBalance = "0.00",
                            additions = MoneyUtils.format(addAmt),
                            deductions = "0.00",
                            closingBalance = MoneyUtils.format(addAmt),
                            isDebtor = true
                        )
                    )
                    totDebtorAdd = totDebtorAdd.add(addAmt)
                    totDebtorClose = totDebtorClose.add(addAmt)
                }
            }
        }

        val otherCustomCreditHeads = dayBookCredit.otherDirectIncomes.filter { it.isCustom }
        for (r in otherCustomCreditHeads) {
            val rule = findPostingRule(r.code, r.nameEn, r.nameTa, postingRules)
            if (rule != null && (rule.affectsSchedule5Debtors || rule.allEffects().contains(BalanceEffect.REDUCES_DEBTOR))) {
                val code = r.code.ifBlank { r.nameEn }
                if (debtorRows.none { it.headId.equals(code, ignoreCase = true) || it.nameEn.equals(r.nameEn, ignoreCase = true) }) {
                    val colAmt = r.amountBD()
                    val closeAmt = BigDecimal.ZERO.subtract(colAmt).setScale(2, RoundingMode.HALF_UP)
                    debtorRows.add(
                        LedgerRollForwardRow(
                            headId = code,
                            nameEn = r.nameEn,
                            nameTa = r.nameTa,
                            openingBalance = "0.00",
                            additions = "0.00",
                            deductions = MoneyUtils.format(colAmt),
                            closingBalance = MoneyUtils.format(closeAmt),
                            isDebtor = true
                        )
                    )
                    totDebtorDed = totDebtorDed.add(colAmt)
                    totDebtorClose = totDebtorClose.add(closeAmt)
                }
            }
        }

        val debtorsSchedule = ScheduleReport(
            titleEn = "Sundry Debtors Schedule (Receivable Items)",
            titleTa = "வரவேண்டிய இனங்கள் இருப்பு அறிக்கை",
            scheduleNumber = "Schedule 5",
            rows = debtorRows,
            totalOpening = MoneyUtils.format(totDebtorOpen),
            totalAdditions = MoneyUtils.format(totDebtorAdd),
            totalDeductions = MoneyUtils.format(totDebtorDed),
            totalClosing = MoneyUtils.format(totDebtorClose)
        )

        // --- 7. Sundry Creditors Roll-Forward Schedule (Schedule 6) ---
        val creditorRows = mutableListOf<LedgerRollForwardRow>()
        var totCredOpen = BigDecimal.ZERO
        var totCredAdd = BigDecimal.ZERO
        var totCredDed = BigDecimal.ZERO
        var totCredClose = BigDecimal.ZERO

        // 1. Process all creditorOpeningHeads
        for (openHead in creditorOpeningHeads) {
            val openAmt = openHead.amountBD()
            var addAmt = BigDecimal.ZERO
            for (r in dayBookCredit.creditorReceipts) {
                if (r.code == openHead.code || r.nameEn.equals(openHead.nameEn, ignoreCase = true)) {
                    addAmt = addAmt.add(r.amountBD())
                }
            }
            var payAmt = BigDecimal.ZERO
            for (p in dayBookDebit.creditorPayments) {
                if (p.code == openHead.code || p.nameEn.equals(openHead.nameEn, ignoreCase = true)) {
                    payAmt = payAmt.add(p.amountBD())
                }
            }

            if (openHead.nameEn.contains("Advance", ignoreCase = true) && !openHead.nameEn.contains("Secretary", ignoreCase = true)) {
                payAmt = payAmt.add(classCAdvanceRecovery)
            }

            val closeAmt = openAmt.add(addAmt).subtract(payAmt).setScale(2, RoundingMode.HALF_UP)

            creditorRows.add(
                LedgerRollForwardRow(
                    headId = openHead.code,
                    nameEn = openHead.nameEn,
                    nameTa = openHead.nameTa,
                    openingBalance = MoneyUtils.format(openAmt),
                    additions = MoneyUtils.format(addAmt),
                    deductions = MoneyUtils.format(payAmt),
                    closingBalance = MoneyUtils.format(closeAmt),
                    isDebtor = false
                )
            )

            totCredOpen = totCredOpen.add(openAmt)
            totCredAdd = totCredAdd.add(addAmt)
            totCredDed = totCredDed.add(payAmt)
            totCredClose = totCredClose.add(closeAmt)
        }

        // 2. Add custom / newly added creditor heads from Day Book Credit or Debit
        val addedCreditorCustomCodes = mutableSetOf<String>()
        val customCreditorReceipts = dayBookCredit.creditorReceipts.filter { r ->
            r.isCustom && creditorOpeningHeads.none { it.code == r.code || it.nameEn.equals(r.nameEn, ignoreCase = true) }
        }
        val customCreditorPayments = dayBookDebit.creditorPayments.filter { p ->
            p.isCustom && creditorOpeningHeads.none { it.code == p.code || it.nameEn.equals(p.nameEn, ignoreCase = true) }
        }

        for (r in customCreditorReceipts) {
            val code = r.code.ifBlank { r.nameEn }
            addedCreditorCustomCodes.add(code)
            val addAmt = r.amountBD()
            var payAmt = BigDecimal.ZERO
            for (p in customCreditorPayments) {
                if (p.code == code || p.nameEn.equals(r.nameEn, ignoreCase = true)) {
                    payAmt = payAmt.add(p.amountBD())
                }
            }
            val closeAmt = addAmt.subtract(payAmt).setScale(2, RoundingMode.HALF_UP)
            creditorRows.add(
                LedgerRollForwardRow(
                    headId = code,
                    nameEn = r.nameEn,
                    nameTa = r.nameTa,
                    openingBalance = "0.00",
                    additions = MoneyUtils.format(addAmt),
                    deductions = MoneyUtils.format(payAmt),
                    closingBalance = MoneyUtils.format(closeAmt),
                    isDebtor = false
                )
            )
            totCredAdd = totCredAdd.add(addAmt)
            totCredDed = totCredDed.add(payAmt)
            totCredClose = totCredClose.add(closeAmt)
        }

        for (p in customCreditorPayments) {
            val code = p.code.ifBlank { p.nameEn }
            if (!addedCreditorCustomCodes.contains(code)) {
                val payAmt = p.amountBD()
                val closeAmt = BigDecimal.ZERO.subtract(payAmt).setScale(2, RoundingMode.HALF_UP)
                creditorRows.add(
                    LedgerRollForwardRow(
                        headId = code,
                        nameEn = p.nameEn,
                        nameTa = p.nameTa,
                        openingBalance = "0.00",
                        additions = "0.00",
                        deductions = MoneyUtils.format(payAmt),
                        closingBalance = MoneyUtils.format(closeAmt),
                        isDebtor = false
                    )
                )
                totCredDed = totCredDed.add(payAmt)
                totCredClose = totCredClose.add(closeAmt)
            }
        }

        // 3. Any custom heads from other Day Book sections whose PostingRule affects Schedule 6 Creditors
        for (r in otherCustomCreditHeads) {
            val rule = findPostingRule(r.code, r.nameEn, r.nameTa, postingRules)
            if (rule != null && (rule.affectsSchedule6Creditors || rule.allEffects().contains(BalanceEffect.INCREASES_CREDITOR))) {
                val code = r.code.ifBlank { r.nameEn }
                if (creditorRows.none { it.headId.equals(code, ignoreCase = true) || it.nameEn.equals(r.nameEn, ignoreCase = true) }) {
                    val addAmt = r.amountBD()
                    creditorRows.add(
                        LedgerRollForwardRow(
                            headId = code,
                            nameEn = r.nameEn,
                            nameTa = r.nameTa,
                            openingBalance = "0.00",
                            additions = MoneyUtils.format(addAmt),
                            deductions = "0.00",
                            closingBalance = MoneyUtils.format(addAmt),
                            isDebtor = false
                        )
                    )
                    totCredAdd = totCredAdd.add(addAmt)
                    totCredClose = totCredClose.add(addAmt)
                }
            }
        }

        for (p in otherCustomDebitHeads) {
            val rule = findPostingRule(p.code, p.nameEn, p.nameTa, postingRules)
            if (rule != null && (rule.affectsSchedule6Creditors || rule.allEffects().contains(BalanceEffect.REDUCES_CREDITOR))) {
                val code = p.code.ifBlank { p.nameEn }
                if (creditorRows.none { it.headId.equals(code, ignoreCase = true) || it.nameEn.equals(p.nameEn, ignoreCase = true) }) {
                    val payAmt = p.amountBD()
                    val closeAmt = BigDecimal.ZERO.subtract(payAmt).setScale(2, RoundingMode.HALF_UP)
                    creditorRows.add(
                        LedgerRollForwardRow(
                            headId = code,
                            nameEn = p.nameEn,
                            nameTa = p.nameTa,
                            openingBalance = "0.00",
                            additions = "0.00",
                            deductions = MoneyUtils.format(payAmt),
                            closingBalance = MoneyUtils.format(closeAmt),
                            isDebtor = false
                        )
                    )
                    totCredDed = totCredDed.add(payAmt)
                    totCredClose = totCredClose.add(closeAmt)
                }
            }
        }

        // Requirement 10: Payment return in Bank Account - must be in creditors schedule to repay that amount.
        // If paid, it can be retrieved from day book debit section.
        val retAmt = bankData.paymentReturnBD()
        if (retAmt.compareTo(BigDecimal.ZERO) > 0) {
            var retPaid = BigDecimal.ZERO
            for (p in dayBookDebit.creditorPayments) {
                val lName = p.nameEn.lowercase()
                val lTa = p.nameTa
                if (lName.contains("return") || lName.contains("repay") || lTa.contains("திருப்பி") || lTa.contains("மறுபட்டுவாடா")) {
                    retPaid = retPaid.add(p.amountBD())
                }
            }
            val retClose = retAmt.subtract(retPaid).setScale(2, RoundingMode.HALF_UP)
            creditorRows.add(
                LedgerRollForwardRow(
                    headId = "BANK_PAYMENT_RETURN",
                    nameEn = "Payment Return (Undisbursed Liability to be Repaid)",
                    nameTa = "காரணங்களால் திருப்பி வரப்பெற்ற தொகை (மறுபட்டுவாடா செய்ய வேண்டியது)",
                    openingBalance = "0.00",
                    additions = MoneyUtils.format(retAmt),
                    deductions = MoneyUtils.format(retPaid),
                    closingBalance = MoneyUtils.format(retClose),
                    isDebtor = false
                )
            )
            totCredAdd = totCredAdd.add(retAmt)
            totCredDed = totCredDed.add(retPaid)
            totCredClose = totCredClose.add(retClose)
        }

        // Union Account Section C Deductions in Creditors Schedule (Schedule 6):
        // All Section C deductions are placed in Paid, EXCEPT the Section D deduction which is the only due/pending.
        val sectionDPendingMap = mutableMapOf<String, BigDecimal>()
        for (d in unionData.closingDeductions) {
            val amt = d.amountBD()
            if (amt.compareTo(BigDecimal.ZERO) > 0) {
                sectionDPendingMap[d.id.trim().lowercase()] = amt
                sectionDPendingMap[d.nameEn.trim().lowercase()] = amt
                sectionDPendingMap[d.nameTa.trim()] = amt
            }
        }

        val processedCreditorDeds = mutableSetOf<String>()
        for (ded in unionData.activeCurrDeductions()) {
            val dedAmt = ded.amountBD()
            if (dedAmt.compareTo(BigDecimal.ZERO) > 0) {
                val dId = ded.id.trim().lowercase()
                val dEn = ded.nameEn.trim().lowercase()
                val dTa = ded.nameTa.trim()

                // Find pending due from Section D
                val pendingDue = sectionDPendingMap[dId]
                    ?: sectionDPendingMap[dEn]
                    ?: sectionDPendingMap[dTa]
                    ?: unionData.closingDeductions.firstOrNull { d ->
                        val n = d.nameEn.lowercase()
                        (dEn.contains("feed") && n.contains("feed")) ||
                        (dEn.contains("product") && n.contains("product")) ||
                        (dEn.contains("tds") && n.contains("tds")) ||
                        (dEn.contains("medicine") && (n.contains("medicine") || n.contains("vetfen"))) ||
                        (dEn.contains("insurance") && (n.contains("insurance") || n.contains("nlm"))) ||
                        (dEn.contains("anna") && n.contains("anna")) ||
                        (dEn.contains("mineral") && n.contains("mineral"))
                    }?.amountBD()
                    ?: BigDecimal.ZERO

                val paidAmt = if (dedAmt >= pendingDue) dedAmt.subtract(pendingDue) else dedAmt
                val finalDue = if (dedAmt >= pendingDue) pendingDue else BigDecimal.ZERO

                creditorRows.add(
                    LedgerRollForwardRow(
                        headId = "UNION_DED_${ded.id}",
                        nameEn = "Union Deduction: ${ded.nameEn}",
                        nameTa = "ஒன்றிய பிடித்தம்: ${ded.nameTa}",
                        openingBalance = "0.00",
                        additions = MoneyUtils.format(dedAmt),
                        deductions = MoneyUtils.format(paidAmt),
                        closingBalance = MoneyUtils.format(finalDue),
                        isDebtor = false
                    )
                )
                totCredAdd = totCredAdd.add(dedAmt)
                totCredDed = totCredDed.add(paidAmt)
                totCredClose = totCredClose.add(finalDue)

                processedCreditorDeds.add(dId)
                processedCreditorDeds.add(dEn)
            }
        }

        // Add any Section D pending deduction not already covered in Section C
        for (dItem in unionData.closingDeductions) {
            val dAmt = dItem.amountBD()
            val dId = dItem.id.trim().lowercase()
            val dEn = dItem.nameEn.trim().lowercase()
            if (dAmt.compareTo(BigDecimal.ZERO) > 0 &&
                !processedCreditorDeds.contains(dId) &&
                !processedCreditorDeds.contains(dEn) &&
                processedCreditorDeds.none { it.contains(dId) || dEn.contains(it) }) {
                creditorRows.add(
                    LedgerRollForwardRow(
                        headId = "UNION_DED_D_${dItem.id}",
                        nameEn = "Union Pending Deduction: ${dItem.nameEn}",
                        nameTa = "ஒன்றிய நிலுவை பிடித்தம்: ${dItem.nameTa}",
                        openingBalance = "0.00",
                        additions = MoneyUtils.format(dAmt),
                        deductions = "0.00",
                        closingBalance = MoneyUtils.format(dAmt),
                        isDebtor = false
                    )
                )
                totCredAdd = totCredAdd.add(dAmt)
                totCredClose = totCredClose.add(dAmt)
            }
        }

        val creditorsSchedule = ScheduleReport(
            titleEn = "Sundry Creditors Schedule (Payable Items)",
            titleTa = "கொடுபட வேண்டியது இருப்பு அறிக்கை",
            scheduleNumber = "Schedule 6",
            rows = creditorRows,
            totalOpening = MoneyUtils.format(totCredOpen),
            totalAdditions = MoneyUtils.format(totCredAdd),
            totalDeductions = MoneyUtils.format(totCredDed),
            totalClosing = MoneyUtils.format(totCredClose)
        )

        // --- 8. Schedule 1: Miscellaneous Income Schedule ---
        val miscIncomeRows = mutableListOf<ItemizedScheduleRow>()
        var miscRowIdx = 1
        if (MoneyUtils.of(dayBookCredit.paisaVaravu).compareTo(BigDecimal.ZERO) != 0) {
            miscIncomeRows.add(
                ItemizedScheduleRow(
                    sNo = "${miscRowIdx++}",
                    nameEn = "Paisa Varavu",
                    nameTa = "பைசா வரவு",
                    amount = MoneyUtils.format(MoneyUtils.of(dayBookCredit.paisaVaravu))
                )
            )
        }
        for (item in dayBookCredit.otherDirectIncomes) {
            miscIncomeRows.add(
                ItemizedScheduleRow(
                    sNo = "${miscRowIdx++}",
                    nameEn = item.nameEn.ifBlank { "Other Income" },
                    nameTa = item.nameTa.ifBlank { "இதர நேரடி வரவு" },
                    amount = MoneyUtils.format(item.amountBD())
                )
            )
        }
        if (bankData.bankInterestMiscIncomeBD().compareTo(BigDecimal.ZERO) != 0) {
            miscIncomeRows.add(
                ItemizedScheduleRow(
                    sNo = "${miscRowIdx++}",
                    nameEn = "Bank Interest & Misc Income",
                    nameTa = "வங்கி வட்டி / இதர வரவு",
                    amount = MoneyUtils.format(bankData.bankInterestMiscIncomeBD())
                )
            )
        }
        for (extra in bankData.otherCredits) {
            miscIncomeRows.add(
                ItemizedScheduleRow(
                    sNo = "${miscRowIdx++}",
                    nameEn = extra.nameEn.ifBlank { "Other Bank Credit" },
                    nameTa = extra.nameTa.ifBlank { "இதர வங்கி வரவு" },
                    amount = MoneyUtils.format(extra.amountBD())
                )
            )
        }

        val miscIncomeSchedule = ItemizedScheduleReport(
            titleEn = "Miscellaneous Income Schedule",
            titleTa = "இதர வரவுகள் அறிக்கை",
            scheduleNumber = "Schedule 1",
            rows = miscIncomeRows,
            totalAmount = MoneyUtils.format(line1MiscIncome)
        )

        // --- 9. Schedule 8: Trade Expenses Schedule ---
        val tradeExpRows = mutableListOf<ItemizedScheduleRow>()
        var tradeRowIdx = 1
        for (item in dayBookDebit.tradeExpenses) {
            tradeExpRows.add(
                ItemizedScheduleRow(
                    sNo = "${tradeRowIdx++}",
                    nameEn = item.nameEn,
                    nameTa = item.nameTa,
                    amount = MoneyUtils.format(item.amountBD())
                )
            )
        }
        if (bankData.bankCommissionExpensesBD().compareTo(BigDecimal.ZERO) != 0) {
            tradeExpRows.add(
                ItemizedScheduleRow(
                    sNo = "${tradeRowIdx++}",
                    nameEn = "Bank Commission & Charges",
                    nameTa = "வங்கி கமிஷன் / கட்டணம்",
                    amount = MoneyUtils.format(bankData.bankCommissionExpensesBD())
                )
            )
        }

        val tradeExpensesSchedule = ItemizedScheduleReport(
            titleEn = "Trade Expenses Schedule",
            titleTa = "வியாபாரச் செலவுகள் அறிக்கை",
            scheduleNumber = "Schedule 8",
            rows = tradeExpRows,
            totalAmount = MoneyUtils.format(line1TradeExpenses)
        )

        // --- 10. Schedule 9: Establishment & Contingencies Expenses Schedule ---
        val ecExpRows = mutableListOf<ItemizedScheduleRow>()
        var ecRowIdx = 1
        for (item in dayBookDebit.ecExpenses) {
            ecExpRows.add(
                ItemizedScheduleRow(
                    sNo = "${ecRowIdx++}",
                    nameEn = item.nameEn,
                    nameTa = item.nameTa,
                    amount = MoneyUtils.format(item.amountBD())
                )
            )
        }

        val ecExpensesSchedule = ItemizedScheduleReport(
            titleEn = "Establishment & Contingency Expenses Schedule",
            titleTa = "நிர்வாக மற்றும் இதர செலவுகள் அறிக்கை",
            scheduleNumber = "Schedule 9",
            rows = ecExpRows,
            totalAmount = MoneyUtils.format(line2EcExpenses)
        )

        // --- 11. Bank Reconciliation ---
        val bankOpening = bankData.bankOpeningBalanceBD()
        val bankCredits = bankData.totalBankCreditsBD()
        val bankDebits = bankData.totalBankDebitsBD()
        val bankCalcClosing = bankData.calculatedBankClosingBD()
        val bankPassBookClosing = bankData.bankClosingBalancePassBookBD()
        val bankDiff = bankData.bankReconciliationDifferenceBD()
        val unionPaymentCredit = bankData.unionBillReceivedIntoBankBD()
        val unionPaymentMatches = unionPaymentCredit.compareTo(expectedBankReceipt) == 0

        val bankReconciliation = BankReconciliationSummary(
            openingPassBook = bankOpening,
            totalBankCredits = bankCredits,
            totalBankDebits = bankDebits,
            calculatedClosing = bankCalcClosing,
            passBookClosing = bankPassBookClosing,
            difference = bankDiff,
            unionPaymentCredit = unionPaymentCredit,
            expectedBankReceipt = expectedBankReceipt,
            unionPaymentMatchesExpected = unionPaymentMatches
        )

        // --- 12. Cash Book Summary ---
        val cashOpening = bankData.cashInHandOpeningBD()
        val cashInflows = debtorReceiptsSum
            .add(creditorReceiptsSum)
            .add(MoneyUtils.of(dayBookCredit.paisaVaravu))
            .add(otherDirectIncomesSum)
            .add(MoneyUtils.of(dayBookCredit.bankWithdrawalsContra))

        val cashOutflows = dayBookTradeExpensesSum
            .add(dayBookEcExpensesSum)
            .add(MoneyUtils.of(dayBookDebit.auditFees))
            .add(debtorPaymentsSum)
            .add(creditorPaymentsSum)
            .add(MoneyUtils.of(dayBookDebit.bankCashDepositsContra))

        val calcCashClosing = cashOpening.add(cashInflows).subtract(cashOutflows).setScale(2, RoundingMode.HALF_UP)
        val physCashClosing = bankData.cashInHandClosingBD()
        val cashDiff = calcCashClosing.subtract(physCashClosing)

        val cashBookSummary = CashBookSummary(
            openingCash = cashOpening,
            cashInflows = cashInflows,
            cashOutflows = cashOutflows,
            calculatedClosing = calcCashClosing,
            physicalClosing = physCashClosing,
            difference = cashDiff
        )

        // --- 13. Cash and Bank Tie-Out ---
        val physicalClosing = bankData.totalClosingBalancePhysicalBD()
        val unreconciledDiff = closingBalanceCurrent.subtract(physicalClosing)

        val bankWithdrawalDayBook = MoneyUtils.of(dayBookCredit.bankWithdrawalsContra)
        val bankWithdrawalBankDebit = bankData.bankWithdrawalsBD()
        val bankWithdrawalDiff = bankWithdrawalDayBook.subtract(bankWithdrawalBankDebit)
        val bankWithdrawalMatches = bankWithdrawalDiff.compareTo(BigDecimal.ZERO) == 0

        val cashDepositDayBook = MoneyUtils.of(dayBookDebit.bankCashDepositsContra)
        val cashDepositBankCredit = bankData.cashDepositedIntoBankBD()
        val cashDepositDiff = cashDepositDayBook.subtract(cashDepositBankCredit)
        val cashDepositMatches = cashDepositDiff.compareTo(BigDecimal.ZERO) == 0

        val cashAndBankTieOut = CashBankTieOutSummary(
            rcClosingBalance = closingBalanceCurrent,
            cashInHandClosing = bankData.cashInHandClosingBD(),
            bankPassBookClosing = bankPassBookClosing,
            physicalTotalClosing = physicalClosing,
            unreconciledDifference = unreconciledDiff,
            bankWithdrawalContraMatches = bankWithdrawalMatches,
            cashDepositContraMatches = cashDepositMatches,
            bankWithdrawalDiff = bankWithdrawalDiff,
            cashDepositDiff = cashDepositDiff
        )

        return CalculationResult(
            statement = statement,
            debtorsSchedule = debtorsSchedule,
            creditorsSchedule = creditorsSchedule,
            miscIncomeSchedule = miscIncomeSchedule,
            tradeExpensesSchedule = tradeExpensesSchedule,
            ecExpensesSchedule = ecExpensesSchedule,
            unionAccountStatement = unionAccountSummary,
            milkReconciliation = milkReconciliation,
            bankReconciliation = bankReconciliation,
            cashBookSummary = cashBookSummary,
            cashAndBankTieOut = cashAndBankTieOut
        )
    }

    private fun findPrevAmount(lines: List<PreviousYearLine>, key: String): String {
        return lines.find { it.lineKey == key }?.amount ?: "0.00"
    }

    fun findPostingRule(
        headCode: String,
        nameEn: String,
        nameTa: String,
        postingRules: List<PostingRule>
    ): PostingRule? {
        val cleanCode = headCode.trim()
        val cleanEn = nameEn.trim()
        val cleanTa = nameTa.trim()
        return postingRules.firstOrNull { r ->
            (cleanCode.isNotBlank() && r.headCode.equals(cleanCode, ignoreCase = true)) ||
            (cleanEn.isNotBlank() && r.headNameEn.equals(cleanEn, ignoreCase = true)) ||
            (cleanTa.isNotBlank() && r.headNameTa.equals(cleanTa, ignoreCase = true)) ||
            (cleanEn.isNotBlank() && (r.headNameEn.contains(cleanEn, ignoreCase = true) || cleanEn.contains(r.headNameEn, ignoreCase = true)))
        }
    }
}
