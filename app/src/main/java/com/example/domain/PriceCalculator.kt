package com.example.domain

import java.math.BigDecimal
import java.math.BigInteger
import java.math.RoundingMode

/**
 * Exact integer-arithmetic (paise) price calculator.
 * Eliminates floating-point rounding drift completely.
 *
 * Formula for per-kg items:
 *   Price (paise) = (pricePerKgPaise * weightGrams) / 1000   (HALF_UP rounded to nearest paisa)
 *
 * Formula for per-piece items:
 *   Price (paise) = pricePerPiecePaise * quantity
 */
object PriceCalculator {

    val PRESET_WEIGHTS_GRAMS: List<Int> = listOf(100, 250, 500, 750, 1000, 2000)

    const val MIN_WEIGHT_GRAMS: Int = 10
    const val MAX_WEIGHT_GRAMS: Int = 50_000 // 50 kg per line item guard
    const val MIN_PIECE_QTY: Int = 1
    const val MAX_PIECE_QTY: Int = 500

    fun calculateWeightPricePaise(pricePerKgPaise: Long, weightGrams: Int): Long {
        require(pricePerKgPaise >= 0L) { "Price per kg cannot be negative" }
        require(weightGrams > 0) { "Weight in grams must be greater than zero" }
        require(weightGrams <= MAX_WEIGHT_GRAMS) { "Weight cannot exceed ${MAX_WEIGHT_GRAMS / 1000} kg per item" }

        val numerator = BigInteger.valueOf(pricePerKgPaise).multiply(BigInteger.valueOf(weightGrams.toLong()))
        val divisor = BigInteger.valueOf(1000L)
        val halfDivisor = BigInteger.valueOf(500L)
        // Exact HALF_UP integer division: (price * grams + 500) / 1000
        return numerator.add(halfDivisor).divide(divisor).longValueExact()
    }

    fun calculatePiecePricePaise(pricePerPiecePaise: Long, quantity: Int): Long {
        require(pricePerPiecePaise >= 0L) { "Price per piece cannot be negative" }
        require(quantity >= MIN_PIECE_QTY) { "Quantity must be at least $MIN_PIECE_QTY" }
        require(quantity <= MAX_PIECE_QTY) { "Quantity cannot exceed $MAX_PIECE_QTY per item" }

        return Math.multiplyExact(pricePerPiecePaise, quantity.toLong())
    }

    fun calculateLineTotalPaise(
        unitPricePaise: Long,
        pricingUnit: PricingUnit,
        quantityOrGrams: Int
    ): Long = when (pricingUnit) {
        PricingUnit.PER_KG -> calculateWeightPricePaise(unitPricePaise, quantityOrGrams)
        PricingUnit.PER_PIECE -> calculatePiecePricePaise(unitPricePaise, quantityOrGrams)
    }

    fun isValidCustomWeight(weightText: String): Int? {
        val trimmed = weightText.trim()
        if (trimmed.isEmpty()) return null
        val parsed = trimmed.toIntOrNull() ?: return null
        return if (parsed in MIN_WEIGHT_GRAMS..MAX_WEIGHT_GRAMS) parsed else null
    }

    fun isValidPieceQuantity(qty: Int): Boolean = qty in MIN_PIECE_QTY..MAX_PIECE_QTY

    /**
     * Converts integer rupee amount string (e.g. "20", "45.50") to exact paise without float math.
     */
    fun parseRupeesToPaise(input: String): Long? {
        val cleaned = input.trim().replace("₹", "").replace(",", "")
        if (cleaned.isEmpty()) return null
        return try {
            val bd = BigDecimal(cleaned)
            if (bd < BigDecimal.ZERO) return null
            bd.multiply(BigDecimal(100))
                .setScale(0, RoundingMode.HALF_UP)
                .longValueExact()
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Formats exact paise as Indian Rupees (e.g. 24500 -> "₹245", 32634 -> "₹326.34", 12540000 -> "₹1,25,400").
     */
    fun formatRupees(paise: Long): String {
        val negative = paise < 0L
        val absPaise = if (negative) Math.abs(paise) else paise
        val rupees = absPaise / 100L
        val remainingPaise = absPaise % 100L
        val grouped = formatIndianGrouping(rupees)
        val prefix = if (negative) "-₹" else "₹"
        return if (remainingPaise == 0L) {
            "$prefix$grouped"
        } else {
            val paiseStr = remainingPaise.toString().padStart(2, '0')
            "$prefix$grouped.$paiseStr"
        }
    }

    /**
     * Formats exact decimal INR string for UPI `am` parameter (e.g. 24500 -> "245.00").
     */
    fun formatAmountPlainDecimal(paise: Long): String {
        require(paise >= 0L) { "Amount cannot be negative" }
        val rupees = paise / 100L
        val rem = (paise % 100L).toString().padStart(2, '0')
        return "$rupees.$rem"
    }

    fun formatWeight(grams: Int, language: AppLanguage = AppLanguage.ENGLISH): String {
        return if (grams >= 1000 && grams % 1000 == 0) {
            val kg = grams / 1000
            if (language == AppLanguage.HINDI) "$kg किग्रा" else "$kg kg"
        } else if (grams >= 1000) {
            val bd = BigDecimal.valueOf(grams.toLong())
                .divide(BigDecimal.valueOf(1000L), 3, RoundingMode.UNNECESSARY)
                .stripTrailingZeros()
                .toPlainString()
            if (language == AppLanguage.HINDI) "$bd किग्रा" else "$bd kg"
        } else {
            if (language == AppLanguage.HINDI) "$grams ग्राम" else "$grams g"
        }
    }

    fun formatQuantityLabel(
        pricingUnit: PricingUnit,
        quantityOrGrams: Int,
        language: AppLanguage = AppLanguage.ENGLISH
    ): String = when (pricingUnit) {
        PricingUnit.PER_KG -> formatWeight(quantityOrGrams, language)
        PricingUnit.PER_PIECE -> if (language == AppLanguage.HINDI) {
            "$quantityOrGrams पीस"
        } else {
            if (quantityOrGrams == 1) "1 pc" else "$quantityOrGrams pcs"
        }
    }

    private fun formatIndianGrouping(value: Long): String {
        val raw = value.toString()
        if (raw.length <= 3) return raw
        val lastThree = raw.takeLast(3)
        val rest = raw.dropLast(3)
        val sb = StringBuilder()
        var idx = 0
        val firstChunkLen = if (rest.length % 2 == 0) 2 else 1
        while (idx < rest.length) {
            val take = if (idx == 0) firstChunkLen else 2
            if (idx > 0) sb.append(',')
            sb.append(rest.substring(idx, minOf(idx + take, rest.length)))
            idx += take
        }
        sb.append(',')
        sb.append(lastThree)
        return sb.toString()
    }
}
