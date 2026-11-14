package com.audit.rcgenerator.domain.model

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

/**
 * Utility functions for decimal currency and quantity arithmetic.
 * In cooperative audit reporting, floating-point is strictly prohibited.
 * All calculations use BigDecimal with scale 2 and RoundingMode.HALF_UP.
 */
object MoneyUtils {
    val ZERO: BigDecimal = BigDecimal("0.00").setScale(2, RoundingMode.HALF_UP)

    fun of(value: String?): BigDecimal {
        if (value.isNullOrBlank()) return ZERO
        return try {
            BigDecimal(value.replace(",", "").trim()).setScale(2, RoundingMode.HALF_UP)
        } catch (_: Exception) {
            ZERO
        }
    }

    fun of(value: Double): BigDecimal {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP)
    }

    fun of(value: Long): BigDecimal {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP)
    }

    /**
     * Checks if a string represents a valid decimal number.
     */
    fun isValidDecimal(value: String?): Boolean {
        if (value.isNullOrBlank()) return true
        return try {
            BigDecimal(value.replace(",", "").trim())
            true
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Formats BigDecimal with standard 2 decimal places and Indian comma grouping (or standard currency).
     * e.g., 36380328.40 -> 36,380,328.40
     */
    fun format(amount: BigDecimal?): String {
        val bd = amount ?: ZERO
        val symbols = DecimalFormatSymbols(Locale.US)
        val df = DecimalFormat("#,##0.00", symbols)
        return df.format(bd.setScale(2, RoundingMode.HALF_UP))
    }

    /**
     * Format quantity in litres (up to 2 decimals)
     */
    fun formatLitres(litres: BigDecimal?): String {
        val bd = litres ?: ZERO
        val symbols = DecimalFormatSymbols(Locale.US)
        val df = DecimalFormat("#,##0.00", symbols)
        return df.format(bd.setScale(2, RoundingMode.HALF_UP))
    }
}

