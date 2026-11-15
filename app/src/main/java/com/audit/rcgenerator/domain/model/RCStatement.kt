package com.audit.rcgenerator.domain.model

import kotlinx.serialization.Serializable
import java.math.BigDecimal

@Serializable
data class RCStatementLine(
    val sNo: String,
    val ledgerFolio: String,
    val particularsEn: String,
    val particularsTa: String,
    val scheduleNo: String,
    val currentYearAmount: String,
    val previousYearAmount: String,
    val isHeader: Boolean = false,
    val isTotalLine: Boolean = false,
    val particularsHi: String = ""
) {
    fun currentYearBD(): BigDecimal = MoneyUtils.of(currentYearAmount)
    fun previousYearBD(): BigDecimal = MoneyUtils.of(previousYearAmount)

    fun particulars(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> particularsEn
        AppLanguage.TAMIL -> particularsTa.ifBlank { particularsEn }
        AppLanguage.HINDI -> particularsHi.ifBlank { particularsEn }
    }
}

@Serializable
data class RCStatement(
    val societyProfile: SocietyProfile,
    val receiptsLines: List<RCStatementLine>,
    val totalReceiptsCurrent: String,
    val totalReceiptsPrevious: String,
    val openingBalanceCurrent: String,
    val openingBalancePrevious: String,
    val grandTotalReceiptsCurrent: String,
    val grandTotalReceiptsPrevious: String,

    val paymentsLines: List<RCStatementLine>,
    val totalPaymentsCurrent: String,
    val totalPaymentsPrevious: String,
    val closingBalanceCurrent: String,
    val closingBalancePrevious: String,
    val grandTotalPaymentsCurrent: String,
    val grandTotalPaymentsPrevious: String,

    val isBalanced: Boolean,
    val balanceDifference: String
) {
    fun totalReceiptsCurrentBD(): BigDecimal = MoneyUtils.of(totalReceiptsCurrent)
    fun openingBalanceCurrentBD(): BigDecimal = MoneyUtils.of(openingBalanceCurrent)
    fun grandTotalReceiptsCurrentBD(): BigDecimal = MoneyUtils.of(grandTotalReceiptsCurrent)

    fun totalPaymentsCurrentBD(): BigDecimal = MoneyUtils.of(totalPaymentsCurrent)
    fun closingBalanceCurrentBD(): BigDecimal = MoneyUtils.of(closingBalanceCurrent)
    fun grandTotalPaymentsCurrentBD(): BigDecimal = MoneyUtils.of(grandTotalPaymentsCurrent)
}

