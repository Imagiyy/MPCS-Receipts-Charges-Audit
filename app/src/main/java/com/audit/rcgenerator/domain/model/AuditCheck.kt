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
    val ruleNameHi: String = "",
    val status: AuditStatus,
    val detailsEn: String,
    val detailsTa: String,
    val detailsHi: String = ""
) {
    fun ruleName(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> ruleNameEn
        AppLanguage.TAMIL -> ruleNameTa.ifBlank { ruleNameEn }
        AppLanguage.HINDI -> ruleNameHi.ifBlank { ruleNameEn }
    }

    fun details(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> detailsEn
        AppLanguage.TAMIL -> detailsTa.ifBlank { detailsEn }
        AppLanguage.HINDI -> detailsHi.ifBlank { detailsEn }
    }
}

@Serializable
data class YoYVarianceItem(
    val lineNameEn: String,
    val lineNameTa: String,
    val lineNameHi: String = "",
    val currentYearAmount: String,
    val previousYearAmount: String,
    val varianceAmount: String,
    val percentageChange: String,
    val isFlagged: Boolean,
    val flagReasonEn: String,
    val flagReasonTa: String,
    val flagReasonHi: String = ""
) {
    fun currentBD(): BigDecimal = MoneyUtils.of(currentYearAmount)
    fun previousBD(): BigDecimal = MoneyUtils.of(previousYearAmount)
    fun varianceBD(): BigDecimal = MoneyUtils.of(varianceAmount)

    fun lineName(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> lineNameEn
        AppLanguage.TAMIL -> lineNameTa.ifBlank { lineNameEn }
        AppLanguage.HINDI -> lineNameHi.ifBlank { lineNameEn }
    }

    fun flagReason(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> flagReasonEn
        AppLanguage.TAMIL -> flagReasonTa.ifBlank { flagReasonEn }
        AppLanguage.HINDI -> flagReasonHi.ifBlank { flagReasonEn }
    }
}

@Serializable
data class AuditObservation(
    val id: String,
    val sNo: Int,
    val observationEn: String,
    val observationTa: String,
    val observationHi: String = "",
    val auditorRemarkEn: String = "",
    val auditorRemarkTa: String = "",
    val auditorRemarkHi: String = ""
) {
    fun observation(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> observationEn
        AppLanguage.TAMIL -> observationTa.ifBlank { observationEn }
        AppLanguage.HINDI -> observationHi.ifBlank { observationEn }
    }

    fun auditorRemark(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> auditorRemarkEn
        AppLanguage.TAMIL -> auditorRemarkTa.ifBlank { auditorRemarkEn }
        AppLanguage.HINDI -> auditorRemarkHi.ifBlank { auditorRemarkEn }
    }
}
