package com.audit.rcgenerator.domain.model

import kotlinx.serialization.Serializable
import java.math.BigDecimal

@Serializable
data class LedgerRollForwardRow(
    val headId: String,
    val nameEn: String,
    val nameTa: String,
    val openingBalance: String = "0.00",
    val additions: String = "0.00",
    val deductions: String = "0.00",
    val closingBalance: String = "0.00",
    val isDebtor: Boolean // true = Debtor (வரவேண்டியவை), false = Creditor (கொடுபட வேண்டியவை)
) {
    fun openingBD(): BigDecimal = MoneyUtils.of(openingBalance)
    fun additionsBD(): BigDecimal = MoneyUtils.of(additions)
    fun totalBD(): BigDecimal = openingBD().add(additionsBD()).setScale(2, java.math.RoundingMode.HALF_UP)
    fun total(): String = MoneyUtils.format(totalBD())
    fun deductionsBD(): BigDecimal = MoneyUtils.of(deductions)
    fun closingBD(): BigDecimal = MoneyUtils.of(closingBalance)

    fun name(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> nameEn
        AppLanguage.TAMIL -> nameTa.ifBlank { nameEn }
    }
}

@Serializable
data class ScheduleReport(
    val titleEn: String,
    val titleTa: String,
    val scheduleNumber: String,
    val rows: List<LedgerRollForwardRow>,
    val totalOpening: String,
    val totalAdditions: String,
    val totalDeductions: String,
    val totalClosing: String
) {
    fun totalOpeningBD(): BigDecimal = MoneyUtils.of(totalOpening)
    fun totalAdditionsBD(): BigDecimal = MoneyUtils.of(totalAdditions)
    fun totalSumBD(): BigDecimal = totalOpeningBD().add(totalAdditionsBD()).setScale(2, java.math.RoundingMode.HALF_UP)
    fun totalSum(): String = MoneyUtils.format(totalSumBD())
    fun totalDeductionsBD(): BigDecimal = MoneyUtils.of(totalDeductions)
    fun totalClosingBD(): BigDecimal = MoneyUtils.of(totalClosing)

    fun title(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> titleEn
        AppLanguage.TAMIL -> titleTa.ifBlank { titleEn }
    }
}

@Serializable
data class ItemizedScheduleRow(
    val sNo: String,
    val nameEn: String,
    val nameTa: String,
    val amount: String = "0.00"
) {
    fun amountBD(): BigDecimal = MoneyUtils.of(amount)

    fun name(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> nameEn
        AppLanguage.TAMIL -> nameTa.ifBlank { nameEn }
    }
}

@Serializable
data class ItemizedScheduleReport(
    val titleEn: String,
    val titleTa: String,
    val scheduleNumber: String,
    val rows: List<ItemizedScheduleRow>,
    val totalAmount: String
) {
    fun totalAmountBD(): BigDecimal = MoneyUtils.of(totalAmount)

    fun title(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> titleEn
        AppLanguage.TAMIL -> titleTa.ifBlank { titleEn }
    }
}

@Serializable
data class AllSchedulesReport(
    val debtorsSchedule: ScheduleReport,
    val creditorsSchedule: ScheduleReport,
    val miscIncomeSchedule: ItemizedScheduleReport,
    val tradeExpensesSchedule: ItemizedScheduleReport,
    val ecExpensesSchedule: ItemizedScheduleReport
)
