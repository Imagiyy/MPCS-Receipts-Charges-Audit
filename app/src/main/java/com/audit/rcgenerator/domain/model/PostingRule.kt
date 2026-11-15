package com.audit.rcgenerator.domain.model

import kotlinx.serialization.Serializable

enum class BalanceEffect(val displayNameEn: String, val displayNameTa: String) {
    NONE("None (No effect on debtor/creditor)", "இல்லை (எந்த மாற்றமும் இல்லை)"),
    REDUCES_DEBTOR("Reduces Debtor Balance", "வரவேண்டியவை குறைகிறது"),
    INCREASES_DEBTOR("Increases Debtor Balance", "வரவேண்டியவை கூடுகிறது"),
    INCREASES_CREDITOR("Increases Creditor Balance", "கொடுபட வேண்டியவை கூடுகிறது"),
    REDUCES_CREDITOR("Reduces Creditor Balance", "கொடுபட வேண்டியவை குறைகிறது");

    fun displayName(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> displayNameEn
        AppLanguage.TAMIL -> displayNameTa.ifBlank { displayNameEn }
    }
}

@Serializable
data class PostingRule(
    val headCode: String,
    val headNameEn: String,
    val headNameTa: String,
    val defaultRcLine: String, // e.g. "Receipts 4a", "Payments 2", etc.
    val rcLineTa: String = "",
    val balanceEffect: BalanceEffect,
    val isDebtorOrCreditorLink: Boolean = false,
    val isEditable: Boolean = true
) {
    fun headName(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> headNameEn
        AppLanguage.TAMIL -> headNameTa.ifBlank { headNameEn }
    }

    fun rcLine(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> defaultRcLine
        AppLanguage.TAMIL -> if (rcLineTa.isNotBlank()) rcLineTa else defaultRcLine
    }
}
