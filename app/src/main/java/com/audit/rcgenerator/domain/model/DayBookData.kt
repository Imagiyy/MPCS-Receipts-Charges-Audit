package com.audit.rcgenerator.domain.model

import kotlinx.serialization.Serializable
import java.math.BigDecimal

@Serializable
data class HeadEntry(
    val code: String,
    val nameEn: String,
    val nameTa: String,
    val amount: String = "0.00",
    val isCustom: Boolean = false,
    val mappedRcLine: String? = null,
    val targetLedgerHeadId: String? = null, // for debtor/creditor linking
    val nameHi: String = ""
) {
    fun amountBD(): BigDecimal = MoneyUtils.of(amount)

    fun displayName(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> nameEn
        AppLanguage.TAMIL -> nameTa.ifBlank { nameEn }
        AppLanguage.HINDI -> nameHi.ifBlank { nameEn }
    }
}

@Serializable
data class DayBookCreditPart(
    val paisaVaravu: String = "0.00", // Direct income -> Receipts 1
    val otherDirectIncomes: List<HeadEntry> = emptyList(), // Category A "Others" direct incomes -> Receipts 1
    val bankWithdrawalsContra: String = "0.00", // Part 1(d) Bank-1 debit
    val debtorReceipts: List<HeadEntry> = emptyList(), // Part 1(b) -> Receipts 4a, reduces debtor
    val creditorReceipts: List<HeadEntry> = emptyList() // Part 1(c) -> Receipts 4b, increases creditor
)

@Serializable
data class DayBookDebitPart(
    val tradeExpenses: List<HeadEntry> = emptyList(), // Part 2(a) Trade exp -> Payments 1
    val ecExpenses: List<HeadEntry> = emptyList(),    // Part 2(a) E&C exp -> Payments 2
    val auditFees: String = "0.00",                   // Part 2(a) Audit fee -> Payments Audit fee line
    val debtorPayments: List<HeadEntry> = emptyList(),// Part 2(b) Paid items of debtors -> Payments 5a, increases debtor
    val creditorPayments: List<HeadEntry> = emptyList(), // Part 2(c) Paid items of creditors -> Payments 5b, reduces creditor
    val bankCashDepositsContra: String = "0.00"       // Part 2(d) Bank direct cash deposits
)

@Serializable
data class ManualRcLine(
    val id: String,
    val nameEn: String,
    val nameTa: String,
    val ledgerFolio: String = "",
    val scheduleNo: String = "",
    val amount: String = "0.00",
    val isReceipt: Boolean, // true = Receipts side, false = Payments side
    val rcGroup: String, // e.g. "PURCHASES", "DEPOSITS", "CAPITAL_RETURNED", "CAPITAL_INVESTED", "OTHER"
    val nameHi: String = ""
) {
    fun amountBD(): BigDecimal = MoneyUtils.of(amount)

    fun displayName(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> nameEn
        AppLanguage.TAMIL -> nameTa.ifBlank { nameEn }
        AppLanguage.HINDI -> nameHi.ifBlank { nameEn }
    }
}
