package com.wistudio.listemaligne

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.Normalizer
import java.util.Locale

/** Priorities of a shopping item. */
const val PRIORITY_NORMAL = 0
const val PRIORITY_URGENT = 1
const val PRIORITY_LAST = 2 // "à acheter en dernier" (fresh/frozen goods)

/** Store aisles ("rayons"), in the order you walk through a supermarket. */
val ALL_CATEGORIES: List<String> = listOf(
    "Fruits & Légumes",
    "Boulangerie",
    "Épicerie",
    "Boissons",
    "Frais & Crèmerie",
    "Boucherie & Poisson",
    "Surgelés",
    "Hygiène & Beauté",
    "Maison & Entretien",
    "Autre"
)

val ALL_UNITS: List<String> = listOf(
    "pc", "kg", "g", "L", "cl", "paquet", "boîte", "sachet", "barquette", "bouteille", "tranche", "botte"
)

data class ShoppingItem(
    val id: Long,
    val name: String,
    val quantity: Int = 1,
    val unit: String = "pc",
    val category: String = "Autre",
    val price: Double = 0.0,
    val note: String = "",
    val priority: Int = PRIORITY_NORMAL,
    val checked: Boolean = false
) {
    val lineTotal: Double get() = price * quantity
}

enum class SortMode(val label: String) {
    PAR_RAYON("Par rayon"),
    NOM("Nom A → Z"),
    A_COCHER("À cocher d'abord"),
    URGENTS("Urgents d'abord")
}

fun categoryEmoji(category: String): String = when (category) {
    "Fruits & Légumes" -> "🥦"
    "Boulangerie" -> "🥐"
    "Épicerie" -> "🥫"
    "Boissons" -> "🥤"
    "Frais & Crèmerie" -> "🧀"
    "Boucherie & Poisson" -> "🥩"
    "Surgelés" -> "🧊"
    "Hygiène & Beauté" -> "🧴"
    "Maison & Entretien" -> "🏠"
    else -> "🛒"
}

fun categoryIndex(category: String): Int {
    val index = ALL_CATEGORIES.indexOf(category)
    return if (index < 0) ALL_CATEGORIES.lastIndex else index
}

fun priorityLabel(priority: Int): String = when (priority) {
    PRIORITY_URGENT -> "Urgent"
    PRIORITY_LAST -> "À acheter en dernier"
    else -> "Normal"
}

/** Lower-cases and strips accents so "cafe" finds "Café" and "legumes" finds "Légumes". */
fun normalizeForSearch(text: String): String {
    val decomposed = Normalizer.normalize(text, Normalizer.Form.NFD)
    return decomposed.replace(Regex("\\p{Mn}+"), "").lowercase(Locale.FRENCH)
}

fun filterShoppingItems(
    items: List<ShoppingItem>,
    query: String,
    category: String,
    hideChecked: Boolean
): List<ShoppingItem> {
    val normalizedQuery = normalizeForSearch(query.trim())
    return items.filter { item ->
        val matchesQuery = normalizedQuery.isEmpty() ||
            normalizeForSearch(item.name).contains(normalizedQuery) ||
            normalizeForSearch(item.note).contains(normalizedQuery) ||
            normalizeForSearch(item.category).contains(normalizedQuery)
        val matchesCategory = category == "Toutes" || item.category == category
        val matchesChecked = !hideChecked || !item.checked
        matchesQuery && matchesCategory && matchesChecked
    }
}

fun sortShoppingItems(items: List<ShoppingItem>, mode: SortMode): List<ShoppingItem> = when (mode) {
    // Keys are compared left to right; 0 always sorts before 1, hence the
    // urgent flag is mapped to 0/1 to put urgent items first inside an
    // otherwise ascending comparison.
    SortMode.PAR_RAYON -> items.sortedWith(
        compareBy<ShoppingItem>(
            { categoryIndex(it.category) },
            { it.checked },
            { if (it.priority == PRIORITY_URGENT) 0 else 1 },
            { it.name.lowercase(Locale.FRENCH) }
        )
    )
    SortMode.NOM -> items.sortedWith(
        compareBy<ShoppingItem>(
            { it.name.lowercase(Locale.FRENCH) },
            { categoryIndex(it.category) }
        )
    )
    SortMode.A_COCHER -> items.sortedWith(
        compareBy<ShoppingItem>(
            { it.checked },
            { if (it.priority == PRIORITY_URGENT) 0 else 1 },
            { it.name.lowercase(Locale.FRENCH) }
        )
    )
    SortMode.URGENTS -> items.sortedWith(
        compareBy<ShoppingItem>(
            { if (it.priority == PRIORITY_URGENT) 0 else 1 },
            { it.checked },
            { it.name.lowercase(Locale.FRENCH) }
        )
    )
}

fun totalPrice(items: List<ShoppingItem>): Double = items.sumOf { it.lineTotal }

fun remainingPrice(items: List<ShoppingItem>): Double =
    items.filter { !it.checked }.sumOf { it.lineTotal }

fun progressPercent(items: List<ShoppingItem>): Int {
    if (items.isEmpty()) return 0
    return (items.count { it.checked } * 100.0 / items.size).toInt()
}

fun formatPrice(value: Double): String = String.format(Locale.FRANCE, "%.2f €", value)

/** Parses a price typed by the user, accepting both "2,50" and "2.50". */
fun parsePriceInput(text: String): Double =
    text.trim().replace(" ", "").replace(",", ".").toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0

fun quantityLabel(item: ShoppingItem): String = "${item.quantity} ${item.unit}".trim()

/** Plain-text version of the list, used by the Android share sheet. */
fun buildShareText(items: List<ShoppingItem>): String {
    val builder = StringBuilder()
    builder.append("🛒 Liste Maligne")
    if (items.isEmpty()) {
        builder.append("\n\nLa liste est vide.")
        return builder.toString()
    }
    val categoriesInOrder = ALL_CATEGORIES.filter { cat -> items.any { it.category == cat } } +
        items.map { it.category }.distinct().filter { it !in ALL_CATEGORIES }
    for (category in categoriesInOrder) {
        builder.append("\n\n${categoryEmoji(category)} $category")
        items.filter { it.category == category }
            .sortedBy { it.name.lowercase(Locale.FRENCH) }
            .forEach { item ->
                val box = if (item.checked) "☑" else "☐"
                builder.append("\n$box ${item.name} — ${quantityLabel(item)}")
                if (item.priority == PRIORITY_URGENT) builder.append(" 🔥 urgent")
                if (item.priority == PRIORITY_LAST) builder.append(" ❄️ à acheter en dernier")
                if (item.note.isNotBlank()) builder.append(" (${item.note})")
                if (item.price > 0.0) builder.append(" ≈ ${formatPrice(item.lineTotal)}")
            }
    }
    val total = totalPrice(items)
    if (total > 0.0) {
        builder.append("\n\n💶 Total estimé : ${formatPrice(total)}")
    }
    return builder.toString()
}

/** Demo items shown the very first time the app is opened. */
fun sampleItems(): List<ShoppingItem> = listOf(
    ShoppingItem(1, "Tomates cerises", 1, "barquette", "Fruits & Légumes", 2.40, "Bien mûres"),
    ShoppingItem(2, "Pain complet", 1, "pc", "Boulangerie", 1.80),
    ShoppingItem(3, "Pâtes spaghetti", 1, "paquet", "Épicerie", 1.20, "Promo demain", PRIORITY_URGENT),
    ShoppingItem(4, "Jus d'orange", 1, "bouteille", "Boissons", 2.10),
    ShoppingItem(5, "Lait entier", 1, "L", "Frais & Crèmerie", 1.35, "", PRIORITY_LAST),
    ShoppingItem(6, "Yaourts nature", 4, "pc", "Frais & Crèmerie", 0.45, "", PRIORITY_LAST),
    ShoppingItem(7, "Gel douche", 1, "pc", "Hygiène & Beauté", 3.20),
    ShoppingItem(8, "Lessive liquide", 1, "bouteille", "Maison & Entretien", 6.90, "", PRIORITY_NORMAL, checked = true)
)

/**
 * Local persistence through SharedPreferences + JSON (built into Android).
 * No account, no server: the list never leaves the phone unless the user
 * explicitly shares it.
 */
object ShoppingStore {
    private const val PREFS_NAME = "liste_maligne"
    private const val KEY_ITEMS = "items_v1"

    fun load(context: Context): List<ShoppingItem> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_ITEMS, null) ?: return sampleItems()
        return try {
            fromJson(raw)
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun save(context: Context, items: List<ShoppingItem>) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_ITEMS, toJson(items)).apply()
    }

    fun toJson(items: List<ShoppingItem>): String {
        val array = JSONArray()
        for (item in items) {
            array.put(
                JSONObject()
                    .put("id", item.id)
                    .put("name", item.name)
                    .put("quantity", item.quantity)
                    .put("unit", item.unit)
                    .put("category", item.category)
                    .put("price", item.price)
                    .put("note", item.note)
                    .put("priority", item.priority)
                    .put("checked", item.checked)
            )
        }
        return array.toString()
    }

    fun fromJson(raw: String): List<ShoppingItem> {
        val array = JSONArray(raw)
        val result = mutableListOf<ShoppingItem>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            result.add(
                ShoppingItem(
                    id = obj.optLong("id", i.toLong()),
                    name = obj.optString("name", "Article"),
                    quantity = obj.optInt("quantity", 1).coerceIn(1, 999),
                    unit = obj.optString("unit", "pc"),
                    category = obj.optString("category", "Autre"),
                    price = obj.optDouble("price", 0.0),
                    note = obj.optString("note", ""),
                    priority = obj.optInt("priority", PRIORITY_NORMAL),
                    checked = obj.optBoolean("checked", false)
                )
            )
        }
        return result
    }
}
