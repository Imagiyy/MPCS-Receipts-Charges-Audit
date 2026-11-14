package com.audit.rcgenerator

import com.audit.rcgenerator.domain.engine.CalculationEngine
import com.audit.rcgenerator.domain.engine.DefaultPostingRules
import com.audit.rcgenerator.domain.engine.SampleData
import com.audit.rcgenerator.domain.engine.ValidationEngine
import com.audit.rcgenerator.domain.model.AuditStatus
import com.audit.rcgenerator.domain.model.MoneyUtils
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

        // 1. Receipts Total
        assertEquals("36,380,328.40", stmt.totalReceiptsCurrent, "Receipts total must match acceptance test: 36,380,328.40")

        // 2. Opening Balance
        assertEquals("5,388.00", stmt.openingBalanceCurrent, "Opening balance must match: 5,388.00")

        // 3. Grand Total Receipts
        assertEquals("36,385,716.40", stmt.grandTotalReceiptsCurrent, "Grand total receipts must match: 36,385,716.40")

        // 4. Payments Total
        assertEquals("36,383,626.40", stmt.totalPaymentsCurrent, "Payments total must match: 36,383,626.40")

        // 5. Closing Balance
        assertEquals("2,090.00", stmt.closingBalanceCurrent, "Closing balance must match: 2,090.00")

        // 6. Grand Total Payments
        assertEquals("36,385,716.40", stmt.grandTotalPaymentsCurrent, "Grand total payments must match: 36,385,716.40")

        // 7. Balance Equilibrium
        assertTrue(stmt.isBalanced, "R&C must be perfectly balanced")
        assertEquals("0.00", stmt.balanceDifference, "Balance difference must be 0.00")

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

        // 10. Cash and Bank Tie-Out
        val tieOut = result.cashAndBankTieOut
        assertEquals(BigDecimal("0.00"), tieOut.unreconciledDifference, "Unreconciled cash/bank difference must be 0.00")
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
}
