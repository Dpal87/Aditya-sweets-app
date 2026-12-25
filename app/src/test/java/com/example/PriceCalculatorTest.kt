package com.example

import com.example.domain.AppLanguage
import com.example.domain.PriceCalculator
import com.example.domain.PricingUnit
import com.example.domain.ProductCatalogue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PriceCalculatorTest {

    @Test
    fun catalogue_containsExact14ProductsWithRequiredPrices() {
        val byId = ProductCatalogue.defaultProducts.associateBy { it.id }
        assertEquals(14, byId.size)

        // Namkeen & hot snacks
        assertEquals(2000L, byId["samosa"]?.pricePaise) // ₹20 / piece
        assertEquals(PricingUnit.PER_PIECE, byId["samosa"]?.unitEnum)
        assertEquals(20000L, byId["namakpare"]?.pricePaise) // ₹200 / kg
        assertEquals(20000L, byId["mitthi_namkeen"]?.pricePaise) // ₹200 / kg

        // Sweets
        assertEquals(98000L, byId["kaju_katli"]?.pricePaise) // ₹980 / kg
        assertEquals(52000L, byId["kalakand"]?.pricePaise) // ₹520 / kg
        assertEquals(52000L, byId["milk_cake"]?.pricePaise) // ₹520 / kg
        assertEquals(48000L, byId["rewari"]?.pricePaise) // ₹480 / kg
        assertEquals(48000L, byId["doda"]?.pricePaise) // ₹480 / kg
        assertEquals(52000L, byId["sada_barfi"]?.pricePaise) // ₹520 / kg
        assertEquals(44000L, byId["peda"]?.pricePaise) // ₹440 / kg
        assertEquals(32000L, byId["gulab_jamun"]?.pricePaise) // ₹320 / kg
        assertEquals(28000L, byId["white_rasgulla"]?.pricePaise) // ₹280 / kg
        assertEquals(20000L, byId["jalebi"]?.pricePaise) // ₹200 / kg
        assertEquals(4000L, byId["rasmalai"]?.pricePaise) // ₹40 / piece
        assertEquals(PricingUnit.PER_PIECE, byId["rasmalai"]?.unitEnum)
    }

    @Test
    fun weightCalculation_matchesPromptExamplesExactly() {
        // 250g Kaju Katli @ ₹980/kg = ₹245
        assertEquals(24500L, PriceCalculator.calculateWeightPricePaise(98000L, 250))
        // 500g Kalakand @ ₹520/kg = ₹260
        assertEquals(26000L, PriceCalculator.calculateWeightPricePaise(52000L, 500))
        // 750g Jalebi @ ₹200/kg = ₹150
        assertEquals(15000L, PriceCalculator.calculateWeightPricePaise(20000L, 750))
        // 250g Peda @ ₹440/kg = ₹110
        assertEquals(11000L, PriceCalculator.calculateWeightPricePaise(44000L, 250))
    }

    @Test
    fun pieceCalculation_matchesPromptExamplesExactly() {
        // 4 Samosas @ ₹20 = ₹80
        assertEquals(8000L, PriceCalculator.calculatePiecePricePaise(2000L, 4))
        // 5 Rasmalai @ ₹40 = ₹200
        assertEquals(20000L, PriceCalculator.calculatePiecePricePaise(4000L, 5))
    }

    @Test
    fun weightCalculation_allPresetWeightsForKajuKatli() {
        val expected = mapOf(
            100 to 9800L,
            250 to 24500L,
            500 to 49000L,
            750 to 73500L,
            1000 to 98000L,
            2000 to 196000L
        )
        expected.forEach { (grams, paise) ->
            assertEquals("Mismatch for ${grams}g", paise, PriceCalculator.calculateWeightPricePaise(98000L, grams))
        }
    }

    @Test
    fun weightCalculation_customWeightsHaveZeroFloatingPointDrift() {
        // 333g of ₹980/kg = 98000 * 333 / 1000 = 32634 paise = ₹326.34
        val paise = PriceCalculator.calculateWeightPricePaise(98000L, 333)
        assertEquals(32634L, paise)
        assertEquals("₹326.34", PriceCalculator.formatRupees(paise))

        // 125g of ₹200/kg = ₹25
        assertEquals(2500L, PriceCalculator.calculateWeightPricePaise(20000L, 125))
        assertEquals("₹25", PriceCalculator.formatRupees(2500L))

        // Repeated accumulation: 1000 × 1g of ₹980/kg = 1000 × 98 paise = ₹980 exact
        val summed = (1..1000).sumOf { PriceCalculator.calculateWeightPricePaise(98000L, 1) }
        assertEquals(98000L, summed)
    }

    @Test
    fun weightCalculation_halfUpRoundingBoundary() {
        // 1g of ₹501/kg (50100 paise) = 50.1 -> 50 paise
        assertEquals(50L, PriceCalculator.calculateWeightPricePaise(50100L, 1))
        // 500g of ₹1.01/kg (101 paise) = 50.5 -> HALF_UP rounds to 51 paise
        assertEquals(51L, PriceCalculator.calculateWeightPricePaise(101L, 500))
    }

    @Test(expected = IllegalArgumentException::class)
    fun weightCalculation_rejectsZeroWeight() {
        PriceCalculator.calculateWeightPricePaise(98000L, 0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun weightCalculation_rejectsNegativeWeight() {
        PriceCalculator.calculateWeightPricePaise(98000L, -250)
    }

    @Test(expected = IllegalArgumentException::class)
    fun weightCalculation_rejectsExcessiveWeight() {
        PriceCalculator.calculateWeightPricePaise(98000L, 50_001)
    }

    @Test(expected = IllegalArgumentException::class)
    fun pieceCalculation_rejectsZeroQuantity() {
        PriceCalculator.calculatePiecePricePaise(2000L, 0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun pieceCalculation_rejectsExcessiveQuantity() {
        PriceCalculator.calculatePiecePricePaise(2000L, 501)
    }

    @Test(expected = IllegalArgumentException::class)
    fun weightCalculation_rejectsNegativePrice() {
        PriceCalculator.calculateWeightPricePaise(-100L, 250)
    }

    @Test
    fun customWeightValidation_boundsCheck() {
        assertNull(PriceCalculator.isValidCustomWeight(""))
        assertNull(PriceCalculator.isValidCustomWeight("abc"))
        assertNull(PriceCalculator.isValidCustomWeight("9"))
        assertNotNull(PriceCalculator.isValidCustomWeight("10"))
        assertEquals(350, PriceCalculator.isValidCustomWeight(" 350 "))
        assertEquals(50000, PriceCalculator.isValidCustomWeight("50000"))
        assertNull(PriceCalculator.isValidCustomWeight("50001"))
    }

    @Test
    fun currencyAndWeightFormatting_indianLocale() {
        assertEquals("₹0", PriceCalculator.formatRupees(0L))
        assertEquals("₹245", PriceCalculator.formatRupees(24500L))
        assertEquals("₹9.80", PriceCalculator.formatRupees(980L))
        assertEquals("₹1,25,400", PriceCalculator.formatRupees(12540000L))
        assertEquals("245.00", PriceCalculator.formatAmountPlainDecimal(24500L))
        assertEquals("326.34", PriceCalculator.formatAmountPlainDecimal(32634L))

        assertEquals("250 g", PriceCalculator.formatWeight(250, AppLanguage.ENGLISH))
        assertEquals("250 ग्राम", PriceCalculator.formatWeight(250, AppLanguage.HINDI))
        assertEquals("1 kg", PriceCalculator.formatWeight(1000, AppLanguage.ENGLISH))
        assertEquals("2 किग्रा", PriceCalculator.formatWeight(2000, AppLanguage.HINDI))
        assertEquals("1.5 kg", PriceCalculator.formatWeight(1500, AppLanguage.ENGLISH))
        assertTrue(PriceCalculator.parseRupeesToPaise("₹520.50") == 52050L)
        assertNull(PriceCalculator.parseRupeesToPaise("-10"))
    }
}
