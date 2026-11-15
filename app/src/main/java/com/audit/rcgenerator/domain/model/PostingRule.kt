package com.audit.rcgenerator.domain.model

import kotlinx.serialization.Serializable

enum class BalanceEffect(val displayNameEn: String, val displayNameTa: String, val displayNameHi: String) {
    NONE("None (No effect on debtor/creditor)", "இல்லை (எந்த மாற்றமும் இல்லை)", "कोई नहीं (देनदार/लेनदार पर कोई प्रभाव नहीं)"),
    REDUCES_DEBTOR("Reduces Debtor Balance", "வரவேண்டியவை குறைகிறது", "देनदार शेष कम होता है"),
    INCREASES_DEBTOR("Increases Debtor Balance", "வரவேண்டியவை கூடுகிறது", "देनदार शेष बढ़ता है"),
    INCREASES_CREDITOR("Increases Creditor Balance", "கொடுபட வேண்டியவை கூடுகிறது", "लेनदार शेष बढ़ता है"),
    REDUCES_CREDITOR("Reduces Creditor Balance", "கொடுபட வேண்டியவை குறைகிறது", "लेनदार शेष कम होता है");

    fun displayName(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> displayNameEn
        AppLanguage.TAMIL -> displayNameTa.ifBlank { displayNameEn }
        AppLanguage.HINDI -> displayNameHi.ifBlank { displayNameEn }
    }
}

@Serializable
data class PostingRule(
    val headCode: String,
    val headNameEn: String,
    val headNameTa: String,
    val headNameHi: String = "",
    val defaultRcLine: String, // e.g. "Receipts 4a", "Payments 2", etc.
    val rcLineTa: String = "",
    val rcLineHi: String = "",
    val balanceEffect: BalanceEffect,
    val isDebtorOrCreditorLink: Boolean = false,
    val isEditable: Boolean = true
) {
    fun headName(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> headNameEn
        AppLanguage.TAMIL -> headNameTa.ifBlank { headNameEn }
        AppLanguage.HINDI -> headNameHi.ifBlank { headNameEn }
    }

    fun rcLine(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> defaultRcLine
        AppLanguage.TAMIL -> if (rcLineTa.isNotBlank()) rcLineTa else defaultRcLine
        AppLanguage.HINDI -> if (rcLineHi.isNotBlank()) rcLineHi else defaultRcLine
    }
}
