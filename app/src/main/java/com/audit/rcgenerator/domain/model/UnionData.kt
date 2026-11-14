package com.audit.rcgenerator.domain.model

import kotlinx.serialization.Serializable
import java.math.BigDecimal

enum class DeductionClass(val displayNameEn: String, val displayNameTa: String) {
    A_GOODS("Class A: Goods Supplied", "வகுப்பு A: வழங்கப்பட்ட பொருட்கள்"),
    B_RECOVERIES("Class B: Member Recoveries", "வகுப்பு B: உறுப்பினர் மீட்புகள்"),
    C_ADVANCE("Class C: Advance Recovery", "வகுப்பு C: ஒன்றிய முன்பணம் கழிவு"),
    D_TAX("Class D: Tax Deduction", "வகுப்பு D: வரிப் பிடித்தம் (TDS)"),
    E_UNCLASSIFIED("Class E: Unclassified / Incentive", "வகுப்பு E: இதர / ஊக்கத்தொகை")
}

@Serializable
data class UnionDeductionItem(
    val id: String,
    val nameEn: String,
    val nameTa: String,
    val amount: String = "0.00",
    val deductionClass: DeductionClass,
    val isAddition: Boolean = false, // true for addition e.g. MPCS incentive if added to bill
    val resoldToMembersAtCost: Boolean = false, // for Class A: creates Receipts 2d/2e & Payments 3b/3c
    val postsToRcDirectly: Boolean = false, // true if not already recorded in Day Book heads
    val customTargetLine: String? = null // optional override
) {
    fun amountBD(): BigDecimal = MoneyUtils.of(amount)
}

@Serializable
data class UnionAccountData(
    val openingReceivable: String = "0.00", // from Sundry Debtors opening
    val deductions: List<UnionDeductionItem> = emptyList(),
    val paymentsReceived: String = "0.00" // realization into bank
) {
    fun openingReceivableBD(): BigDecimal = MoneyUtils.of(openingReceivable)
    fun paymentsReceivedBD(): BigDecimal = MoneyUtils.of(paymentsReceived)

    /**
     * Total deductions (subtracting additions like MPCS incentive if positive addition)
     */
    fun totalDeductionsBD(): BigDecimal {
        var total = BigDecimal.ZERO
        for (item in deductions) {
            val amt = item.amountBD()
            if (item.isAddition) {
                total = total.subtract(amt)
            } else {
                total = total.add(amt)
            }
        }
        return total.setScale(2)
    }

    /**
     * Net bill = gross union sales - total deductions
     */
    fun netBillBD(grossUnionSales: BigDecimal): BigDecimal {
        return grossUnionSales.subtract(totalDeductionsBD()).setScale(2)
    }

    /**
     * Closing Union receivable = opening + net bill - payments received
     */
    fun closingReceivableBD(grossUnionSales: BigDecimal): BigDecimal {
        return openingReceivableBD()
            .add(netBillBD(grossUnionSales))
            .subtract(paymentsReceivedBD())
            .setScale(2)
    }
}
