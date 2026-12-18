package com.example.domain

data class BillSplitResult(
    val subtotal: Double,
    val taxAmount: Double,
    val tipAmount: Double,
    val grandTotal: Double,
    val perPerson: Double,
    val tipPerPerson: Double,
    val peopleCount: Int
)

data class DiscountResult(
    val originalPrice: Double,
    val firstDiscountAmount: Double,
    val extraDiscountAmount: Double,
    val subtotalAfterDiscounts: Double,
    val taxAmount: Double,
    val finalPrice: Double,
    val totalSavings: Double,
    val effectiveDiscountPercent: Double
)

data class MarginResult(
    val costPrice: Double,
    val sellingPrice: Double,
    val grossProfit: Double,
    val marginPercent: Double,
    val markupPercent: Double,
    val revenueRatio: Double
)

object RetailCalculatorEngine {

    fun calculateBillSplit(
        billAmount: Double,
        tipPercent: Double,
        taxPercent: Double,
        people: Int
    ): BillSplitResult? {
        if (!billAmount.isFinite() || !tipPercent.isFinite() || !taxPercent.isFinite()) return null
        if (billAmount < 0.0 || tipPercent < 0.0 || taxPercent < 0.0 || people < 1) return null

        val taxAmount = billAmount * (taxPercent / 100.0)
        val tipAmount = billAmount * (tipPercent / 100.0)
        val grandTotal = billAmount + taxAmount + tipAmount
        val perPerson = grandTotal / people.toDouble()
        val tipPerPerson = tipAmount / people.toDouble()

        return BillSplitResult(
            subtotal = billAmount,
            taxAmount = taxAmount,
            tipAmount = tipAmount,
            grandTotal = grandTotal,
            perPerson = perPerson,
            tipPerPerson = tipPerPerson,
            peopleCount = people
        )
    }

    fun calculateDiscount(
        originalPrice: Double,
        discountPercent: Double,
        extraDiscountPercent: Double = 0.0,
        taxPercent: Double = 0.0
    ): DiscountResult? {
        if (!originalPrice.isFinite() || !discountPercent.isFinite() ||
            !extraDiscountPercent.isFinite() || !taxPercent.isFinite()
        ) return null
        if (originalPrice < 0.0 || discountPercent !in 0.0..100.0 ||
            extraDiscountPercent !in 0.0..100.0 || taxPercent < 0.0
        ) return null

        val firstSavings = originalPrice * (discountPercent / 100.0)
        val afterFirst = originalPrice - firstSavings
        val extraSavings = afterFirst * (extraDiscountPercent / 100.0)
        val subtotalAfterDiscounts = afterFirst - extraSavings
        val taxAmount = subtotalAfterDiscounts * (taxPercent / 100.0)
        val finalPrice = subtotalAfterDiscounts + taxAmount
        val totalSavings = firstSavings + extraSavings
        val effectiveDiscountPct = if (originalPrice > 0.0) {
            (totalSavings / originalPrice) * 100.0
        } else 0.0

        return DiscountResult(
            originalPrice = originalPrice,
            firstDiscountAmount = firstSavings,
            extraDiscountAmount = extraSavings,
            subtotalAfterDiscounts = subtotalAfterDiscounts,
            taxAmount = taxAmount,
            finalPrice = finalPrice,
            totalSavings = totalSavings,
            effectiveDiscountPercent = effectiveDiscountPct
        )
    }

    fun calculateMargin(
        costPrice: Double,
        sellingPrice: Double
    ): MarginResult? {
        if (!costPrice.isFinite() || !sellingPrice.isFinite()) return null
        if (costPrice <= 0.0 || sellingPrice <= 0.0) return null

        val profit = sellingPrice - costPrice
        val marginPct = (profit / sellingPrice) * 100.0
        val markupPct = (profit / costPrice) * 100.0
        val ratio = sellingPrice / costPrice

        return MarginResult(
            costPrice = costPrice,
            sellingPrice = sellingPrice,
            grossProfit = profit,
            marginPercent = marginPct,
            markupPercent = markupPct,
            revenueRatio = ratio
        )
    }

    fun calculateMarginFromTarget(
        costPrice: Double,
        targetMarginPercent: Double
    ): MarginResult? {
        if (!costPrice.isFinite() || !targetMarginPercent.isFinite()) return null
        if (costPrice <= 0.0 || targetMarginPercent >= 100.0 || targetMarginPercent < -1000.0) return null

        val sellingPrice = costPrice / (1.0 - (targetMarginPercent / 100.0))
        return calculateMargin(costPrice = costPrice, sellingPrice = sellingPrice)
    }
}
