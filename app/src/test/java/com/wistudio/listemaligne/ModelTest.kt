package com.wistudio.listemaligne

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ModelTest {

    private fun item(
        id: Long,
        name: String,
        category: String = "Autre",
        quantity: Int = 1,
        unit: String = "pc",
        price: Double = 0.0,
        priority: Int = PRIORITY_NORMAL,
        checked: Boolean = false
    ) = ShoppingItem(id, name, quantity, unit, category, price, "", priority, checked)

    @Test
    fun `totals multiply quantity by unit price`() {
        val items = listOf(
            item(1, "Lait", price = 1.35),
            item(2, "Yaourts", quantity = 4, price = 0.45),
            item(3, "Pain", price = 1.80, checked = true)
        )
        assertEquals(4.95, totalPrice(items), 0.0001)
        assertEquals(3.15, remainingPrice(items), 0.0001)
    }

    @Test
    fun `progress percent is rounded down and zero when empty`() {
        assertEquals(0, progressPercent(emptyList()))
        assertEquals(66, progressPercent(listOf(item(1, "A", checked = true), item(2, "B", checked = true), item(3, "C"))))
        assertEquals(100, progressPercent(listOf(item(1, "A", checked = true))))
    }

    @Test
    fun `rayon sorting follows supermarket walk order then unchecked first`() {
        val items = listOf(
            item(1, "Lessive", category = "Maison & Entretien"),
            item(2, "Pommes", category = "Fruits & Légumes"),
            item(3, "Carottes", category = "Fruits & Légumes", checked = true)
        )
        val sorted = sortShoppingItems(items, SortMode.PAR_RAYON)
        assertEquals(listOf("Pommes", "Carottes", "Lessive"), sorted.map { it.name })
    }

    @Test
    fun `urgent sorting puts urgent items first`() {
        val items = listOf(
            item(1, "Riz", priority = PRIORITY_NORMAL),
            item(2, "Promo pâtes", priority = PRIORITY_URGENT)
        )
        val sorted = sortShoppingItems(items, SortMode.URGENTS)
        assertEquals("Promo pâtes", sorted.first().name)
    }

    @Test
    fun `search ignores case and accents`() {
        val items = listOf(
            item(1, "Café moulu", category = "Épicerie"),
            item(2, "Thé vert", category = "Boissons")
        )
        assertEquals(1, filterShoppingItems(items, "cafe", "Toutes", hideChecked = false).size)
        assertEquals(1, filterShoppingItems(items, "épicerie", "Toutes", hideChecked = false).size)
        assertEquals(0, filterShoppingItems(items, "cafe", "Boissons", hideChecked = false).size)
    }

    @Test
    fun `price input accepts comma and dot decimals`() {
        assertEquals(2.50, parsePriceInput("2,50"), 0.0001)
        assertEquals(2.50, parsePriceInput(" 2.50 "), 0.0001)
        assertEquals(0.0, parsePriceInput("gratuit !"), 0.0001)
        assertEquals(0.0, parsePriceInput(""), 0.0001)
    }

    @Test
    fun `price formatting uses French locale`() {
        assertEquals("3,60 €", formatPrice(3.6))
    }

    @Test
    fun `share text groups by rayon and adds the estimated total`() {
        val items = listOf(
            item(1, "Pommes", category = "Fruits & Légumes", quantity = 6, price = 0.60),
            item(2, "Lait", category = "Frais & Crèmerie", unit = "L")
        )
        val text = buildShareText(items)
        assertTrue(text.contains("Liste Maligne"))
        assertTrue(text.contains("🥦 Fruits & Légumes"))
        assertTrue(text.contains("Pommes — 6 pc"))
        assertTrue(text.contains("3,60 €"))
        assertTrue(text.indexOf("Fruits & Légumes") < text.indexOf("Frais & Crèmerie"))
    }

    @Test
    fun `sample items all use known categories`() {
        assertTrue(sampleItems().all { it.category in ALL_CATEGORIES })
        assertTrue(sampleItems().isNotEmpty())
    }
}
