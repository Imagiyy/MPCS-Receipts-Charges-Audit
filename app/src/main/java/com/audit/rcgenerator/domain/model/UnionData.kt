package com.audit.rcgenerator.domain.model

import kotlinx.serialization.Serializable
import java.math.BigDecimal

enum class DeductionClass(val displayNameEn: String, val displayNameTa: String) {
    A_GOODS("Class A: Goods Supplied", "வகுப்பு A: வழங்கப்பட்ட பொருட்கள்"),
    B_RECOVERIES("Class B: Member Recoveries", "வகுப்பு B: உறுப்பினர் மீட்புகள்"),
    C_ADVANCE("Class C: Advance Recovery", "வகுப்பு C: ஒன்றிய முன்பணம் கழிவு"),
    D_TAX("Class D: Tax Deduction", "வகுப்பு D: வரிப் பிடித்தம் (TDS)"),
    E_UNCLASSIFIED("Class E: Unclassified / Incentive", "வகுப்பு E: இதர / ஊக்கத்தொகை");

    fun displayName(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> displayNameEn
        AppLanguage.TAMIL -> displayNameTa.ifBlank { displayNameEn }
    }
}

@Serializable
data class UnionDeductionItem(
    val id: String,
    val nameEn: String,
    val nameTa: String,
    val amount: String = "0.00",
    val deductionClass: DeductionClass = DeductionClass.A_GOODS,
    val isAddition: Boolean = false, // true for addition e.g. MPCS incentive if added to bill
    val resoldToMembersAtCost: Boolean = false, // for Class A: creates Receipts 2d/2e & Payments 3b/3c
    val postsToRcDirectly: Boolean = false, // true if not already recorded in Day Book heads
    val customTargetLine: String? = null, // optional override
    val isCustom: Boolean = false
) {
    fun amountBD(): BigDecimal = MoneyUtils.of(amount)

    fun displayName(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> nameEn
        AppLanguage.TAMIL -> nameTa.ifBlank { nameEn }
    }
}

@Serializable
data class UnionAccountData(
    // Section B: Previous Year Receivables
    val prevGross: String = "0.00",
    val prevDeductions: List<UnionDeductionItem> = emptyList(),
    val prevAddAmount: String = "0.00",

    // Section C: Current Year Receivables
    val currGross: String = "0.00", // Gross Union sales generated
    val currDeductions: List<UnionDeductionItem> = emptyList(),
    val currAddAmount: String = "0.00",

    // Section D: Closing Pending Dues (Carry Forward)
    val closingGrossDue: String = "0.00",
    val closingDeductions: List<UnionDeductionItem> = emptyList(),
    val closingAddAmount: String = "0.00",

    // Final Bank Reconciliation
    val actualBankReceived: String = "0.00",

    // Compatibility fields
    val openingReceivable: String = "0.00",
    val deductions: List<UnionDeductionItem> = emptyList(),
    val paymentsReceived: String = "0.00"
) {
    fun prevGrossBD(): BigDecimal {
        val g = MoneyUtils.of(prevGross)
        return if (g.compareTo(BigDecimal.ZERO) != 0) g else MoneyUtils.of(openingReceivable)
    }

    fun prevAddAmountBD(): BigDecimal {
        var total = MoneyUtils.of(prevAddAmount)
        for (item in prevDeductions) {
            if (item.isAddition) {
                total = total.add(item.amountBD())
            }
        }
        return total.setScale(2)
    }

    fun sumPrevDeductionsBD(): BigDecimal {
        var total = BigDecimal.ZERO
        for (item in prevDeductions) {
            if (!item.isAddition) {
                total = total.add(item.amountBD())
            }
        }
        return total.setScale(2)
    }

    fun prevNetBD(): BigDecimal = prevGrossBD().subtract(sumPrevDeductionsBD()).add(prevAddAmountBD()).setScale(2)

    fun currGrossBD(fallbackGross: BigDecimal = BigDecimal.ZERO): BigDecimal {
        val entered = MoneyUtils.of(currGross)
        return if (entered.compareTo(BigDecimal.ZERO) != 0) entered else fallbackGross
    }

    fun activeCurrDeductions(): List<UnionDeductionItem> {
        return if (currDeductions.isNotEmpty()) currDeductions else deductions
    }

    fun currAddAmountBD(): BigDecimal {
        var total = MoneyUtils.of(currAddAmount)
        for (item in activeCurrDeductions()) {
            if (item.isAddition) {
                total = total.add(item.amountBD())
            }
        }
        return total.setScale(2)
    }

    fun sumCurrDeductionsBD(): BigDecimal {
        var total = BigDecimal.ZERO
        for (item in activeCurrDeductions()) {
            if (!item.isAddition) {
                total = total.add(item.amountBD())
            }
        }
        return total.setScale(2)
    }

    fun currNetBD(fallbackGross: BigDecimal = BigDecimal.ZERO): BigDecimal {
        return currGrossBD(fallbackGross).subtract(sumCurrDeductionsBD()).add(currAddAmountBD()).setScale(2)
    }

    fun closingGrossDueBD(): BigDecimal = MoneyUtils.of(closingGrossDue)

    fun closingAddAmountBD(): BigDecimal {
        var total = MoneyUtils.of(closingAddAmount)
        for (item in closingDeductions) {
            if (item.isAddition) {
                total = total.add(item.amountBD())
            }
        }
        return total.setScale(2)
    }

    fun sumClosingDeductionsBD(): BigDecimal {
        var total = BigDecimal.ZERO
        for (item in closingDeductions) {
            if (!item.isAddition) {
                total = total.add(item.amountBD())
            }
        }
        return total.setScale(2)
    }

    fun closingNetReceivableBD(): BigDecimal {
        return closingGrossDueBD().subtract(sumClosingDeductionsBD()).add(closingAddAmountBD()).setScale(2)
    }

    fun expectedBankReceiptBD(fallbackGross: BigDecimal = BigDecimal.ZERO): BigDecimal {
        return prevNetBD()
            .add(currNetBD(fallbackGross))
            .subtract(closingNetReceivableBD())
            .setScale(2)
    }

    fun actualBankReceivedBD(): BigDecimal {
        val r = MoneyUtils.of(actualBankReceived)
        return if (r.compareTo(BigDecimal.ZERO) != 0) r else MoneyUtils.of(paymentsReceived)
    }

    fun varianceBD(fallbackGross: BigDecimal = BigDecimal.ZERO): BigDecimal {
        return actualBankReceivedBD().subtract(expectedBankReceiptBD(fallbackGross)).setScale(2)
    }

    // Legacy helpers for calculation compatibility
    fun openingReceivableBD(): BigDecimal = prevGrossBD()
    fun totalDeductionsBD(): BigDecimal = sumCurrDeductionsBD()
    fun netBillBD(grossUnionSales: BigDecimal): BigDecimal = currNetBD(grossUnionSales)
    fun paymentsReceivedBD(): BigDecimal = actualBankReceivedBD()
    fun closingReceivableBD(grossUnionSales: BigDecimal): BigDecimal = closingNetReceivableBD()

    companion object {
        fun defaultCurrentDeductions(): List<UnionDeductionItem> = listOf(
            UnionDeductionItem("D01", "Anna Fund", "அண்ணா நிதி பிடித்தம்", "0.00", DeductionClass.B_RECOVERIES),
            UnionDeductionItem("D02", "By-Product", "உப பொருட்கள் பிடித்தம்", "0.00", DeductionClass.A_GOODS),
            UnionDeductionItem("D03", "Advance Recovery", "ஒன்றிய முன்பணம் கழிவு", "0.00", DeductionClass.C_ADVANCE),
            UnionDeductionItem("D04", "TDS Q", "டி.டி.எஸ் வரிப் பிடித்தம்", "0.00", DeductionClass.D_TAX),
            UnionDeductionItem("D05", "Vetfen 600 Medicine", "கால்நடை மருந்து பிடித்தம்", "0.00", DeductionClass.A_GOODS),
            UnionDeductionItem("D06", "NLM Insurance", "தேசிய கால்நடை காப்பீடு", "0.00", DeductionClass.B_RECOVERIES),
            UnionDeductionItem("D07", "Ex Gratia", "கருணைத் தொகை பிடித்தம்", "0.00", DeductionClass.B_RECOVERIES),
            UnionDeductionItem("D08", "Kalaignar Fund", "கலைஞர் நிதி பிடித்தம்", "0.00", DeductionClass.B_RECOVERIES),
            UnionDeductionItem("D09", "Flag Day", "கொடி நாள் நிதி பிடித்தம்", "0.00", DeductionClass.B_RECOVERIES),
            UnionDeductionItem("D10", "Cattle Feed", "மாட்டுத் தீவனம் பிடித்தம்", "0.00", DeductionClass.A_GOODS),
            UnionDeductionItem("D11", "Mineral Mixture", "தாது உப்பு கலவை பிடித்தம்", "0.00", DeductionClass.A_GOODS),
            UnionDeductionItem("D12", "MPCS Incentive", "கூட்டுறவு சங்க ஊக்கத்தொகை பிடித்தம்", "0.00", DeductionClass.E_UNCLASSIFIED, isAddition = false),
            UnionDeductionItem("D13", "Semen FSS", "விந்து குச்சி கொள்முதல் பிடித்தம்", "0.00", DeductionClass.A_GOODS),
            UnionDeductionItem("D14", "N2 (Liquid Nitrogen)", "திரவ நைட்ரஜன் பிடித்தம்", "0.00", DeductionClass.A_GOODS)
        )
    }
}
