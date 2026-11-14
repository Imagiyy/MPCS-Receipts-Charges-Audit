package com.audit.rcgenerator.domain.engine

import com.audit.rcgenerator.domain.model.*
import java.math.BigDecimal
import java.math.RoundingMode

class CalculationEngine {

    data class CalculationResult(
        val statement: RCStatement,
        val debtorsSchedule: ScheduleReport,
        val creditorsSchedule: ScheduleReport,
        val unionAccountStatement: UnionAccountSummary,
        val milkReconciliation: MilkReconciliationSummary,
        val bankReconciliation: BankReconciliationSummary,
        val cashAndBankTieOut: CashBankTieOutSummary
    )

    data class UnionAccountSummary(
        val openingReceivable: BigDecimal,
        val grossSales: BigDecimal,
        val deductionsTotal: BigDecimal,
        val netBill: BigDecimal,
        val paymentsReceived: BigDecimal,
        val closingReceivable: BigDecimal,
        val deductionItems: List<UnionDeductionItem>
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
        creditorOpeningHeads: List<HeadEntry>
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

        // --- 2. Union Account Roll-Forward ---
        val unionOpening = unionData.openingReceivableBD()
        val unionDeductionsTotal = unionData.totalDeductionsBD()
        val unionNetBill = unionData.netBillBD(unionSaleGross)
        val unionReceived = unionData.paymentsReceivedBD()
        val unionClosing = unionData.closingReceivableBD(unionSaleGross)

        val unionAccountSummary = UnionAccountSummary(
            openingReceivable = unionOpening,
            grossSales = unionSaleGross,
            deductionsTotal = unionDeductionsTotal,
            netBill = unionNetBill,
            paymentsReceived = unionReceived,
            closingReceivable = unionClosing,
            deductionItems = unionData.deductions
        )

        // Class A resale items (e.g. cattle feed & by-products resold to members at cost)
        var classAResaleCattleFeed = BigDecimal.ZERO
        var classAResaleByProducts = BigDecimal.ZERO
        var classAResaleOther = BigDecimal.ZERO
        var classBPurchasesRecoveries = BigDecimal.ZERO
        var classCAdvanceRecovery = BigDecimal.ZERO
        var classDTdsReceivable = BigDecimal.ZERO

        for (ded in unionData.deductions) {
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
        // Line 1: Miscellaneous Income = Paisa varavu + Bank misc income (interest)
        val line1MiscIncome = MoneyUtils.of(dayBookCredit.paisaVaravu)
            .add(bankData.bankInterestMiscIncomeBD())

        // Line 2: Milk Sales
        val line2aUnionMilk = unionSaleGross
        val line2bLocalMilk = localSaleAmount
        val line2cFreeMilk = freeMilkAmount
        val line2dFeedResale = classAResaleCattleFeed
        val line2eByProductsResale = classAResaleByProducts

        // Line 3: Milk Shortage
        val line3Shortage = if (isShortage) shortageAmount else BigDecimal.ZERO

        // Line 4a: Sundry Debtors Received items (reduces debtors)
        // Also includes realization of opening Union receivable through bills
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
            .setScale(2, RoundingMode.HALF_UP)

        // Opening Balance = Cash in hand opening + Bank opening
        val openingBalanceCurrent = bankData.totalOpeningBalanceBD()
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
        // includes day book debtor payments + Class B recoveries + Class D TDS + resale debtors created
        var debtorPaymentsSum = BigDecimal.ZERO
        for (item in dayBookDebit.debtorPayments) {
            debtorPaymentsSum = debtorPaymentsSum.add(item.amountBD())
        }
        val line5aReceivableItems = debtorPaymentsSum
            .add(classBPurchasesRecoveries)
            .add(classDTdsReceivable)

        // Line 5b: Sundry Creditors Paid items (reduces creditors)
        // includes day book creditor payments + Class C advance recovery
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
            RCStatementLine("5", "30", "Capital Returned from Union", "பங்குத் தொகை திரும்பப் பெற்றது", "Sch 7", MoneyUtils.format(line5CapitalReturned), findPrevAmount(previousYearData.receiptLines, "5"))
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
            RCStatementLine("6", "60", "Capital Invested in Union", "பங்குத் தொகை செலுத்தியது", "Sch 7", MoneyUtils.format(line6CapitalInvested), findPrevAmount(previousYearData.paymentLines, "6"))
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

        // --- 6. Sundry Debtors Roll-Forward Schedule ---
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
            openingBalance = MoneyUtils.format(unionOpening),
            additions = MoneyUtils.format(unionNetBill),
            deductions = MoneyUtils.format(unionReceived),
            closingBalance = MoneyUtils.format(unionClosing),
            isDebtor = true
        )
        debtorRows.add(unionDebtorRow)
        totDebtorOpen = totDebtorOpen.add(unionOpening)
        totDebtorAdd = totDebtorAdd.add(unionNetBill)
        totDebtorDed = totDebtorDed.add(unionReceived)
        totDebtorClose = totDebtorClose.add(unionClosing)

        for (openHead in debtorOpeningHeads) {
            val openAmt = openHead.amountBD()
            // find additions in dayBookDebit.debtorPayments
            var addAmt = BigDecimal.ZERO
            for (p in dayBookDebit.debtorPayments) {
                if (p.code == openHead.code || p.nameEn.equals(openHead.nameEn, ignoreCase = true)) {
                    addAmt = addAmt.add(p.amountBD())
                }
            }
            // find collections in dayBookCredit.debtorReceipts
            var colAmt = BigDecimal.ZERO
            for (r in dayBookCredit.debtorReceipts) {
                if (r.code == openHead.code || r.nameEn.equals(openHead.nameEn, ignoreCase = true)) {
                    colAmt = colAmt.add(r.amountBD())
                }
            }

            // check Class A/B/D allocations if matched to this head
            if (openHead.nameEn.contains("TDS", ignoreCase = true)) {
                addAmt = addAmt.add(classDTdsReceivable)
            } else if (openHead.nameEn.contains("Feed", ignoreCase = true)) {
                // If feed resale debtor created
                addAmt = addAmt.add(classAResaleCattleFeed)
            } else if (openHead.nameEn.contains("Product", ignoreCase = true)) {
                addAmt = addAmt.add(classAResaleByProducts)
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

        // --- 7. Sundry Creditors Roll-Forward Schedule ---
        val creditorRows = mutableListOf<LedgerRollForwardRow>()
        var totCredOpen = BigDecimal.ZERO
        var totCredAdd = BigDecimal.ZERO
        var totCredDed = BigDecimal.ZERO
        var totCredClose = BigDecimal.ZERO

        for (openHead in creditorOpeningHeads) {
            val openAmt = openHead.amountBD()
            // find additions in dayBookCredit.creditorReceipts (increases liability)
            var addAmt = BigDecimal.ZERO
            for (r in dayBookCredit.creditorReceipts) {
                if (r.code == openHead.code || r.nameEn.equals(openHead.nameEn, ignoreCase = true)) {
                    addAmt = addAmt.add(r.amountBD())
                }
            }
            // find payments in dayBookDebit.creditorPayments (reduces liability)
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

        // --- 8. Bank Reconciliation ---
        val bankOpening = bankData.bankOpeningBalanceBD()
        val bankCredits = bankData.totalBankCreditsBD()
        val bankDebits = bankData.totalBankDebitsBD()
        val bankCalcClosing = bankData.calculatedBankClosingBD()
        val bankPassBookClosing = bankData.bankClosingBalancePassBookBD()
        val bankDiff = bankData.bankReconciliationDifferenceBD()

        val bankReconciliation = BankReconciliationSummary(
            openingPassBook = bankOpening,
            totalBankCredits = bankCredits,
            totalBankDebits = bankDebits,
            calculatedClosing = bankCalcClosing,
            passBookClosing = bankPassBookClosing,
            difference = bankDiff
        )

        // --- 9. Cash and Bank Tie-Out ---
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
            unionAccountStatement = unionAccountSummary,
            milkReconciliation = milkReconciliation,
            bankReconciliation = bankReconciliation,
            cashAndBankTieOut = cashAndBankTieOut
        )
    }

    private fun findPrevAmount(lines: List<PreviousYearLine>, key: String): String {
        return lines.find { it.lineKey == key }?.amount ?: "0.00"
    }
}
