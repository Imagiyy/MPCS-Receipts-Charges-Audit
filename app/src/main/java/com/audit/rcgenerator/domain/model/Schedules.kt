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
    val isDebtor: Boolean, // true = Debtor (வரவேண்டியவை), false = Creditor (கொடுபட வேண்டியவை)
    val nameHi: String = ""
) {
    fun openingBD(): BigDecimal = MoneyUtils.of(openingBalance)
    fun additionsBD(): BigDecimal = MoneyUtils.of(additions)
    fun deductionsBD(): BigDecimal = MoneyUtils.of(deductions)
    fun closingBD(): BigDecimal = MoneyUtils.of(closingBalance)

    fun name(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> nameEn
        AppLanguage.TAMIL -> nameTa.ifBlank { nameEn }
        AppLanguage.HINDI -> nameHi.ifBlank { nameEn }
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
    val totalClosing: String,
    val titleHi: String = ""
) {
    fun totalOpeningBD(): BigDecimal = MoneyUtils.of(totalOpening)
    fun totalAdditionsBD(): BigDecimal = MoneyUtils.of(totalAdditions)
    fun totalDeductionsBD(): BigDecimal = MoneyUtils.of(totalDeductions)
    fun totalClosingBD(): BigDecimal = MoneyUtils.of(totalClosing)

    fun title(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> titleEn
        AppLanguage.TAMIL -> titleTa.ifBlank { titleEn }
        AppLanguage.HINDI -> titleHi.ifBlank { titleEn }
    }
}

@Serializable
data class ItemizedScheduleRow(
    val sNo: String,
    val nameEn: String,
    val nameTa: String,
    val amount: String = "0.00",
    val nameHi: String = ""
) {
    fun amountBD(): BigDecimal = MoneyUtils.of(amount)

    fun name(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> nameEn
        AppLanguage.TAMIL -> nameTa.ifBlank { nameEn }
        AppLanguage.HINDI -> nameHi.ifBlank { nameEn }
    }
}

@Serializable
data class ItemizedScheduleReport(
    val titleEn: String,
    val titleTa: String,
    val scheduleNumber: String,
    val rows: List<ItemizedScheduleRow>,
    val totalAmount: String,
    val titleHi: String = ""
) {
    fun totalAmountBD(): BigDecimal = MoneyUtils.of(totalAmount)

    fun title(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> titleEn
        AppLanguage.TAMIL -> titleTa.ifBlank { titleEn }
        AppLanguage.HINDI -> titleHi.ifBlank { titleEn }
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
