package com.audit.rcgenerator.domain.model

import kotlinx.serialization.Serializable
import java.math.BigDecimal

@Serializable
data class BankTransactionItem(
    val id: String,
    val descriptionEn: String,
    val descriptionTa: String,
    val amount: String = "0.00",
    val isDebit: Boolean, // true = bank debit (money out of bank), false = bank credit (money into bank)
    val isContra: Boolean = false,
    val targetRcLine: String? = null // e.g. "RECEIPTS_1_MISC", "PAYMENTS_1_TRADE"
) {
    fun amountBD(): BigDecimal = MoneyUtils.of(amount)
}

@Serializable
data class BankAccountData(
    val bankOpeningBalance: String = "0.00",
    val bankClosingBalancePassBook: String = "0.00",
    val cashInHandOpening: String = "0.00",
    val cashInHandClosing: String = "0.00",
    val unionBillReceivedIntoBank: String = "0.00",
    val bankInterestMiscIncome: String = "0.00",
    val cashDepositedIntoBank: String = "0.00", // Contra - matches Day Book Part 2(d)
    val bankWithdrawals: String = "0.00",       // Contra - matches Day Book Part 1(d)
    val bankCommissionExpenses: String = "0.00",
    val otherCredits: List<BankTransactionItem> = emptyList(),
    val otherDebits: List<BankTransactionItem> = emptyList()
) {
    fun bankOpeningBalanceBD(): BigDecimal = MoneyUtils.of(bankOpeningBalance)
    fun bankClosingBalancePassBookBD(): BigDecimal = MoneyUtils.of(bankClosingBalancePassBook)
    fun cashInHandOpeningBD(): BigDecimal = MoneyUtils.of(cashInHandOpening)
    fun cashInHandClosingBD(): BigDecimal = MoneyUtils.of(cashInHandClosing)
    fun unionBillReceivedIntoBankBD(): BigDecimal = MoneyUtils.of(unionBillReceivedIntoBank)
    fun bankInterestMiscIncomeBD(): BigDecimal = MoneyUtils.of(bankInterestMiscIncome)
    fun cashDepositedIntoBankBD(): BigDecimal = MoneyUtils.of(cashDepositedIntoBank)
    fun bankWithdrawalsBD(): BigDecimal = MoneyUtils.of(bankWithdrawals)
    fun bankCommissionExpensesBD(): BigDecimal = MoneyUtils.of(bankCommissionExpenses)

    /**
     * Total Bank Credits (money into bank)
     */
    fun totalBankCreditsBD(): BigDecimal {
        var total = unionBillReceivedIntoBankBD()
            .add(bankInterestMiscIncomeBD())
            .add(cashDepositedIntoBankBD())
        for (item in otherCredits) {
            total = total.add(item.amountBD())
        }
        return total.setScale(2)
    }

    /**
     * Total Bank Debits (money out of bank)
     */
    fun totalBankDebitsBD(): BigDecimal {
        var total = bankWithdrawalsBD()
            .add(bankCommissionExpensesBD())
        for (item in otherDebits) {
            total = total.add(item.amountBD())
        }
        return total.setScale(2)
    }

    /**
     * Calculated bank closing as per reconciliation
     */
    fun calculatedBankClosingBD(): BigDecimal {
        return bankOpeningBalanceBD()
            .add(totalBankCreditsBD())
            .subtract(totalBankDebitsBD())
            .setScale(2)
    }

    /**
     * Bank reconciliation difference = Calculated - Pass Book
     */
    fun bankReconciliationDifferenceBD(): BigDecimal {
        return calculatedBankClosingBD().subtract(bankClosingBalancePassBookBD())
    }

    /**
     * Total opening balance for R&C = Cash opening + Bank opening
     */
    fun totalOpeningBalanceBD(): BigDecimal {
        return cashInHandOpeningBD().add(bankOpeningBalanceBD()).setScale(2)
    }

    /**
     * Total physical closing balance = Cash closing + Bank Pass Book closing
     */
    fun totalClosingBalancePhysicalBD(): BigDecimal {
        return cashInHandClosingBD().add(bankClosingBalancePassBookBD()).setScale(2)
    }
}

