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
)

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
}

@Serializable
data class AuditObservation(
    val id: String,
    val sNo: Int,
    val observationEn: String,
    val observationTa: String,
    val auditorRemarkEn: String = "",
    val auditorRemarkTa: String = ""
)

