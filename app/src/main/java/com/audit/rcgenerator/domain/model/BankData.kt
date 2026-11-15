package com.audit.rcgenerator.domain.model

import kotlinx.serialization.Serializable
import java.math.BigDecimal

@Serializable
data class BankTransactionItem(
    val id: String,
    val descriptionEn: String,
    val descriptionTa: String,
    val descriptionHi: String = "",
    val amount: String = "0.00",
    val isDebit: Boolean, // true = bank debit (money out of bank), false = bank credit (money into bank)
    val isContra: Boolean = false,
    val targetRcLine: String? = null
) {
    fun amountBD(): BigDecimal = MoneyUtils.of(amount)

    fun displayName(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> descriptionEn
        AppLanguage.TAMIL -> descriptionTa.ifBlank { descriptionEn }
        AppLanguage.HINDI -> descriptionHi.ifBlank { descriptionEn }
    }
}

@Serializable
data class BankAccountData(
    val bankOpeningBalance: String = "0.00",
    val bankClosingBalancePassBook: String = "0.00",

    // Bank Credit side (Money into bank account)
    val unionBillReceivedIntoBank: String = "0.00", // Union payment - which must equal Expected_Bank_Receipt
    val bankInterestMiscIncome: String = "0.00",     // Bank misc income
    val paymentReturn: String = "0.00",              // Payment return due to various reasons
    val cashDepositedIntoBank: String = "0.00",      // Cash deposit (contra, matches Day Book 2d)
    val otherCredits: List<HeadEntry> = emptyList(), // Other bank credits

    // Bank Debit side (Money out of bank account)
    val bankWithdrawals: String = "0.00",           // Debited amount from Day Book credit 1(d)
    val bankCommissionExpenses: String = "0.00",     // Bank commission
    val otherDebits: List<HeadEntry> = emptyList(),  // Other bank debits

    // Cash Book Details
    val cashInHandOpening: String = "0.00",
    val cashInHandClosing: String = "0.00"
) {
    fun bankOpeningBalanceBD(): BigDecimal = MoneyUtils.of(bankOpeningBalance)
    fun bankClosingBalancePassBookBD(): BigDecimal = MoneyUtils.of(bankClosingBalancePassBook)
    fun cashInHandOpeningBD(): BigDecimal = MoneyUtils.of(cashInHandOpening)
    fun cashInHandClosingBD(): BigDecimal = MoneyUtils.of(cashInHandClosing)

    fun unionBillReceivedIntoBankBD(): BigDecimal = MoneyUtils.of(unionBillReceivedIntoBank)
    fun bankInterestMiscIncomeBD(): BigDecimal = MoneyUtils.of(bankInterestMiscIncome)
    fun paymentReturnBD(): BigDecimal = MoneyUtils.of(paymentReturn)
    fun cashDepositedIntoBankBD(): BigDecimal = MoneyUtils.of(cashDepositedIntoBank)
    fun bankWithdrawalsBD(): BigDecimal = MoneyUtils.of(bankWithdrawals)
    fun bankCommissionExpensesBD(): BigDecimal = MoneyUtils.of(bankCommissionExpenses)

    /**
     * Total Bank Credit = Union payment + Bank misc income + Payment return + Cash deposit + sum(Other credits)
     */
    fun totalBankCreditsBD(): BigDecimal {
        var total = unionBillReceivedIntoBankBD()
            .add(bankInterestMiscIncomeBD())
            .add(paymentReturnBD())
            .add(cashDepositedIntoBankBD())
        for (item in otherCredits) {
            total = total.add(item.amountBD())
        }
        return total.setScale(2)
    }

    /**
     * Total Bank Debit = Bank withdrawals + Bank commission + sum(Other debits)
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
     * Bank Closing Balance = Bank o/b + Total Credit - Total Debit
     */
    fun calculatedBankClosingBD(): BigDecimal {
        return bankOpeningBalanceBD()
            .add(totalBankCreditsBD())
            .subtract(totalBankDebitsBD())
            .setScale(2)
    }

    /**
     * Bank Reconciliation Difference = Calculated Bank C/B - Pass Book C/B
     */
    fun bankReconciliationDifferenceBD(): BigDecimal {
        return calculatedBankClosingBD().subtract(bankClosingBalancePassBookBD()).setScale(2)
    }

    /**
     * Total opening balance for R&C = Bank o/b + Cash o/b
     */
    fun totalOpeningBalanceBD(): BigDecimal {
        return bankOpeningBalanceBD().add(cashInHandOpeningBD()).setScale(2)
    }

    /**
     * Total physical closing balance = Bank Pass Book C/B + Cash Closing
     */
    fun totalClosingBalancePhysicalBD(): BigDecimal {
        return bankClosingBalancePassBookBD().add(cashInHandClosingBD()).setScale(2)
    }
}
