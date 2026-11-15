package com.audit.rcgenerator.domain.model

import kotlinx.serialization.Serializable
import java.math.BigDecimal

enum class AuditStatus {
    PASS,
    WARNING,
    FAIL
}

@Serializable
data class AuditCheckResult(
    val ruleNumber: Int,
    val ruleNameEn: String,
    val ruleNameTa: String,
    val status: AuditStatus,
    val detailsEn: String,
    val detailsTa: String
) {
    fun ruleName(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> ruleNameEn
        AppLanguage.TAMIL -> ruleNameTa.ifBlank { ruleNameEn }
    }

    fun details(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> detailsEn
        AppLanguage.TAMIL -> detailsTa.ifBlank { detailsEn }
    }
}

@Serializable
data class YoYVarianceItem(
    val lineNameEn: String,
    val lineNameTa: String,
    val currentYearAmount: String,
    val previousYearAmount: String,
    val varianceAmount: String,
    val percentageChange: String,
    val isFlagged: Boolean,
    val flagReasonEn: String,
    val flagReasonTa: String
) {
    fun currentBD(): BigDecimal = MoneyUtils.of(currentYearAmount)
    fun previousBD(): BigDecimal = MoneyUtils.of(previousYearAmount)
    fun varianceBD(): BigDecimal = MoneyUtils.of(varianceAmount)

    fun lineName(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> lineNameEn
        AppLanguage.TAMIL -> lineNameTa.ifBlank { lineNameEn }
    }

    fun flagReason(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> flagReasonEn
        AppLanguage.TAMIL -> flagReasonTa.ifBlank { flagReasonEn }
    }
}

@Serializable
data class AuditObservation(
    val id: String,
    val sNo: Int,
    val observationEn: String,
    val observationTa: String,
    val auditorRemarkEn: String = "",
    val auditorRemarkTa: String = ""
) {
    fun observation(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> observationEn
        AppLanguage.TAMIL -> observationTa.ifBlank { observationEn }
    }

    fun auditorRemark(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> auditorRemarkEn
        AppLanguage.TAMIL -> auditorRemarkTa.ifBlank { auditorRemarkEn }
    }
}
