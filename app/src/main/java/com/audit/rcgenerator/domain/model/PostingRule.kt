package com.audit.rcgenerator.domain.model

import kotlinx.serialization.Serializable

enum class BalanceEffect(val displayNameEn: String, val displayNameTa: String) {
    NONE("None (No effect on debtor/creditor)", "இல்லை (எந்த மாற்றமும் இல்லை)"),
    REDUCES_DEBTOR("Reduces Debtor Balance", "வரவேண்டியவை குறைகிறது"),
    INCREASES_DEBTOR("Increases Debtor Balance", "வரவேண்டியவை கூடுகிறது"),
    INCREASES_CREDITOR("Increases Creditor Balance", "கொடுபட வேண்டியவை கூடுகிறது"),
    REDUCES_CREDITOR("Reduces Creditor Balance", "கொடுபட வேண்டியவை குறைகிறது")
}

@Serializable
data class PostingRule(
    val headCode: String,
    val headNameEn: String,
    val headNameTa: String,
    val defaultRcLine: String, // e.g. "Receipts 4a", "Payments 2", etc.
    val balanceEffect: BalanceEffect,
    val isDebtorOrCreditorLink: Boolean = false,
    val isEditable: Boolean = true
)

