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
    val balanceEffect: BalanceEffect = BalanceEffect.NONE,
    val isDebtorOrCreditorLink: Boolean = false,
    val isEditable: Boolean = true,
    // Multi-place & Multi-effect support:
    val targetRcLines: List<String> = emptyList(), // Multiple target R&C lines
    val balanceEffects: List<BalanceEffect> = emptyList(), // Multiple balance effects
    val secondaryRcLine: String = "", // Secondary R&C line or destination
    val affectsSchedule5Debtors: Boolean = false,
    val affectsSchedule6Creditors: Boolean = false
) {
    fun headName(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> headNameEn
        AppLanguage.TAMIL -> headNameTa.ifBlank { headNameEn }
    }

    fun rcLine(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> defaultRcLine
        AppLanguage.TAMIL -> if (rcLineTa.isNotBlank()) rcLineTa else defaultRcLine
    }

    fun allEffects(): List<BalanceEffect> {
        val list = mutableListOf<BalanceEffect>()
        if (balanceEffects.isNotEmpty()) {
            list.addAll(balanceEffects.filter { it != BalanceEffect.NONE })
        }
        if (list.isEmpty() && balanceEffect != BalanceEffect.NONE) {
            list.add(balanceEffect)
        }
        if (list.isEmpty()) {
            list.add(BalanceEffect.NONE)
        }
        return list.distinct()
    }

    fun allTargetLines(lang: AppLanguage = AppLanguage.ENGLISH): List<String> {
        val list = mutableListOf<String>()
        if (targetRcLines.isNotEmpty()) {
            list.addAll(targetRcLines)
        } else {
            val prim = rcLine(lang)
            if (prim.isNotBlank()) list.add(prim)
            if (secondaryRcLine.isNotBlank()) list.add(secondaryRcLine)
        }
        if (affectsSchedule5Debtors && list.none { it.contains("Schedule 5") || it.contains("அட்டவணை 5") }) {
            list.add(if (lang == AppLanguage.TAMIL) "அட்டவணை 5 (வரவேண்டியவை)" else "Schedule 5 (Sundry Debtors)")
        }
        if (affectsSchedule6Creditors && list.none { it.contains("Schedule 6") || it.contains("அட்டவணை 6") }) {
            list.add(if (lang == AppLanguage.TAMIL) "அட்டவணை 6 (கொடுபட வேண்டியவை)" else "Schedule 6 (Sundry Creditors)")
        }
        return list.distinct()
    }

    fun displayEffects(lang: AppLanguage): String {
        val effs = allEffects()
        if (effs.isEmpty() || (effs.size == 1 && effs[0] == BalanceEffect.NONE)) {
            return BalanceEffect.NONE.displayName(lang)
        }
        return effs.joinToString(", ") { it.displayName(lang) }
    }

    fun displayTargetLines(lang: AppLanguage): String {
        val lines = allTargetLines(lang)
        if (lines.isEmpty()) return rcLine(lang)
        return lines.joinToString(" | ")
    }

    fun hasMultiplePlaces(): Boolean {
        return allTargetLines().size > 1 || allEffects().size > 1 || affectsSchedule5Debtors || affectsSchedule6Creditors
    }
}
