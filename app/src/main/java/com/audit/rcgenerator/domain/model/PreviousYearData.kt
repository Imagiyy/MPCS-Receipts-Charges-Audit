package com.audit.rcgenerator.domain.model

import kotlinx.serialization.Serializable
import java.math.BigDecimal

@Serializable
data class PreviousYearLine(
    val lineKey: String,
    val nameEn: String,
    val nameTa: String,
    val amount: String = "0.00",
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
data class PreviousYearData(
    val financialYear: String = "2023-2024",
    val openingBalance: String = "0.00",
    val totalReceipts: String = "36621949.87",
    val grandTotalReceipts: String = "36627337.87",
    val closingBalance: String = "5388.00", // Current-year opening balance must equal this closing balance!
    val totalPayments: String = "36628539.57",
    val grandTotalPayments: String = "36633927.57",
    val receiptLines: List<PreviousYearLine> = emptyList(),
    val paymentLines: List<PreviousYearLine> = emptyList()
) {
    fun openingBalanceBD(): BigDecimal = MoneyUtils.of(openingBalance)
    fun closingBalanceBD(): BigDecimal = MoneyUtils.of(closingBalance)
    fun totalReceiptsBD(): BigDecimal = MoneyUtils.of(totalReceipts)
    fun totalPaymentsBD(): BigDecimal = MoneyUtils.of(totalPayments)
    fun grandTotalReceiptsBD(): BigDecimal = MoneyUtils.of(grandTotalReceipts)
    fun grandTotalPaymentsBD(): BigDecimal = MoneyUtils.of(grandTotalPayments)
}

