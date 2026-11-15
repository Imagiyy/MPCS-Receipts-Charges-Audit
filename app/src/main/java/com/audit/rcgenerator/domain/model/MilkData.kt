package com.audit.rcgenerator.domain.model

import kotlinx.serialization.Serializable
import java.math.BigDecimal
import java.math.RoundingMode

@Serializable
data class MilkData(
    val purchaseLitres: String = "0.00",
    val purchaseAmount: String = "0.00",
    val localSaleLitres: String = "0.00",
    val localSaleAmount: String = "0.00",
    val unionSaleLitres: String = "0.00",
    val unionSaleGrossAmount: String = "0.00",
    val freeMilkLitres: String = "0.00",
    val freeMilkAmount: String = "0.00",
    val manualShortageRate: String? = null,   // if null, uses average purchase rate
    val manualShortageAmount: String? = null // if provided, overrides calculated value
) {
    fun purchaseLitresBD(): BigDecimal = MoneyUtils.of(purchaseLitres)
    fun purchaseAmountBD(): BigDecimal = MoneyUtils.of(purchaseAmount)
    fun localSaleLitresBD(): BigDecimal = MoneyUtils.of(localSaleLitres)
    fun localSaleAmountBD(): BigDecimal = MoneyUtils.of(localSaleAmount)
    fun unionSaleLitresBD(): BigDecimal = MoneyUtils.of(unionSaleLitres)
    fun unionSaleGrossAmountBD(): BigDecimal = MoneyUtils.of(unionSaleGrossAmount)
    fun freeMilkLitresBD(): BigDecimal = MoneyUtils.of(freeMilkLitres)
    fun freeMilkAmountBD(): BigDecimal = MoneyUtils.of(freeMilkAmount)

    /**
     * Average purchase rate = purchase amount / purchase litres
     */
    fun averagePurchaseRate(): BigDecimal {
        val litres = purchaseLitresBD()
        return if (litres.compareTo(BigDecimal.ZERO) > 0) {
            purchaseAmountBD().divide(litres, 4, RoundingMode.HALF_UP)
        } else {
            BigDecimal.ZERO
        }
    }

    /**
     * Local sale rate per litre = local sale amount / local sale litres
     */
    fun localSaleRate(): BigDecimal {
        val litres = localSaleLitresBD()
        return if (litres.compareTo(BigDecimal.ZERO) > 0) {
            localSaleAmountBD().divide(litres, 4, RoundingMode.HALF_UP)
        } else {
            BigDecimal.ZERO
        }
    }

    /**
     * Total milk accounted for (sales + free milk)
     */
    fun totalDisposalLitresBD(): BigDecimal {
        return localSaleLitresBD()
            .add(unionSaleLitresBD())
            .add(freeMilkLitresBD())
    }

    /**
     * Milk balance in litres = purchase - (local + union + free)
     * Positive = shortage (பற்றாக்குறை)
     * Negative = excess (உபரி)
     */
    fun shortageOrExcessLitresBD(): BigDecimal {
        return purchaseLitresBD().subtract(totalDisposalLitresBD())
    }

    fun isShortage(): Boolean = shortageOrExcessLitresBD().compareTo(BigDecimal.ZERO) >= 0

    /**
     * Applicable shortage valuation rate
     * Calculated by local sale per litre rate (fallback: average purchase rate; manual override allowed)
     */
    fun effectiveShortageRate(): BigDecimal {
        val manual = manualShortageRate?.let { MoneyUtils.of(it) }
        return if (manual != null && manual.compareTo(BigDecimal.ZERO) > 0) {
            manual
        } else {
            val localRate = localSaleRate()
            if (localRate.compareTo(BigDecimal.ZERO) > 0) {
                localRate
            } else {
                averagePurchaseRate()
            }
        }
    }

    /**
     * Shortage or excess valuation amount
     */
    fun shortageOrExcessAmountBD(): BigDecimal {
        val manualAmt = manualShortageAmount?.let { MoneyUtils.of(it) }
        if (manualAmt != null && manualAmt.compareTo(BigDecimal.ZERO) > 0) {
            return manualAmt
        }
        val litres = shortageOrExcessLitresBD().abs()
        val rate = effectiveShortageRate()
        return litres.multiply(rate).setScale(2, RoundingMode.HALF_UP)
    }
}
