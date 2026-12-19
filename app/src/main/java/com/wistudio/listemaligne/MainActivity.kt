package com.wistudio.listemaligne

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ListeMaligneTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ListeMaligneApp()
                }
            }
        }
    }
}

private val LightScheme = lightColorScheme(
    primary = Color(0xFF6D28D9),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE29A),
    onPrimaryContainer = Color(0xFF3B1173),
    secondary = Color(0xFFFF6B4A),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE0D6),
    onSecondaryContainer = Color(0xFF7A2E14),
    tertiary = Color(0xFFFFC53D),
    onTertiary = Color(0xFF5C4300),
    tertiaryContainer = Color(0xFFD8F3DC),
    onTertiaryContainer = Color(0xFF14532D),
    background = Color(0xFFFFF7EA),
    onBackground = Color(0xFF2D1B4E),
    surface = Color.White,
    onSurface = Color(0xFF2D1B4E),
    surfaceVariant = Color(0xFFFFEFE0),
    onSurfaceVariant = Color(0xFF6B5B7A),
    error = Color(0xFFC81E1E)
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFFB79CFF),
    onPrimary = Color(0xFF2E1065),
    primaryContainer = Color(0xFF5B21B6),
    onPrimaryContainer = Color(0xFFFFE29A),
    secondary = Color(0xFFFFAB91),
    onSecondary = Color(0xFF7A2E14),
    secondaryContainer = Color(0xFF8A3B22),
    onSecondaryContainer = Color(0xFFFFE0D6),
    tertiary = Color(0xFFFFD166),
    onTertiary = Color(0xFF5C4300),
    tertiaryContainer = Color(0xFF1F6B3A),
    onTertiaryContainer = Color(0xFFD8F3DC),
    background = Color(0xFF1D1430),
    onBackground = Color(0xFFF3EAFf),
    surface = Color(0xFF2A1E42),
    onSurface = Color(0xFFF3EAFF),
    surfaceVariant = Color(0xFF3A2B55),
    onSurfaceVariant = Color(0xFFCDBFE8),
    error = Color(0xFFFFB4AB)
)

/** One joyful colour per supermarket aisle. */
private fun categoryColor(category: String): Color = when (category) {
    "Fruits & Légumes" -> Color(0xFF2FA84F)
    "Boulangerie" -> Color(0xFFE8A33D)
    "Épicerie" -> Color(0xFFFF6B4A)
    "Boissons" -> Color(0xFF29B6D8)
    "Frais & Crèmerie" -> Color(0xFFF2B705)
    "Boucherie & Poisson" -> Color(0xFFE94F64)
    "Surgelés" -> Color(0xFF7C6FF0)
    "Hygiène & Beauté" -> Color(0xFFF06595)
    "Maison & Entretien" -> Color(0xFF8A7CA8)
    else -> Color(0xFF78909C)
}

@Composable
private fun ListeMaligneTheme(content: @Composable () -> Unit) {
    val colorScheme = if (isSystemInDarkTheme()) DarkScheme else LightScheme
    MaterialTheme(colorScheme = colorScheme, content = content)
}

private fun shareList(context: Context, items: List<ShoppingItem>) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Liste Maligne")
        putExtra(Intent.EXTRA_TEXT, buildShareText(items))
    }
    context.startActivity(Intent.createChooser(intent, "Partager Liste Maligne"))
}

private fun motivationalPhrase(percent: Int, itemCount: Int): String = when {
    itemCount == 0 -> "Un panier vide n'attend que tes trésors 🧺"
    percent >= 100 -> "Panier plein, mission accomplie ! 🎉"
    percent >= 66 -> "Encore un petit effort, champion des rayons !"
    percent >= 33 -> "Ça sent bon, le panier se remplit !"
    percent > 0 -> "Bonne pioche, continue comme ça !"
    else -> "À toi de jouer, fin limier des courses !"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ListeMaligneApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var items by remember { mutableStateOf(ShoppingStore.load(context)) }
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Toutes") }
    var hideChecked by remember { mutableStateOf(false) }
    var sortMode by remember { mutableStateOf(SortMode.PAR_RAYON) }

    var showForm by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<ShoppingItem?>(null) }
    var confirmClearChecked by remember { mutableStateOf(false) }
    var confirmClearAll by remember { mutableStateOf(false) }
    var menuExpanded by remember { mutableStateOf(false) }

    fun persist(updated: List<ShoppingItem>) {
        items = updated
        ShoppingStore.save(context, updated)
    }

    fun showUndoSnackbar(message: String, restore: () -> Unit) {
        scope.launch {
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = "Annuler",
                duration = SnackbarDuration.Long
            )
            if (result == SnackbarResult.ActionPerformed) {
                restore()
            }
        }
    }

    fun deleteItem(item: ShoppingItem) {
        val index = items.indexOfFirst { it.id == item.id }
        if (index < 0) return
        persist(items.filterNot { it.id == item.id })
        showUndoSnackbar("« ${item.name} » supprimé") {
            val restored = items.toMutableList()
            restored.add(index.coerceAtMost(restored.size), item)
            persist(restored)
        }
    }

    val filtered = remember(items, query, selectedCategory, hideChecked, sortMode) {
        sortShoppingItems(
            filterShoppingItems(items, query, selectedCategory, hideChecked),
            sortMode
        )
    }
    val percent = progressPercent(items)
    val checkedCount = items.count { it.checked }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFFFE29A),
                    titleContentColor = Color(0xFF3B1173),
                    actionIconContentColor = Color(0xFF3B1173)
                ),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ShoppingCart,
                                contentDescription = null,
                                tint = Color(0xFF6D28D9),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Liste Maligne",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { shareList(context, items) },
                        enabled = items.isNotEmpty()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = "Partager la liste"
                        )
                    }
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(
                            imageVector = Icons.Filled.MoreVert,
                            contentDescription = "Plus d'options"
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        Text(
                            text = "Trier la liste",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 4.dp)
                        )
                        SortMode.values().forEach { mode ->
                            DropdownMenuItem(
                                text = { Text(mode.label) },
                                leadingIcon = {
                                    if (sortMode == mode) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                },
                                onClick = {
                                    sortMode = mode
                                    menuExpanded = false
                                }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("Masquer les articles cochés") },
                            leadingIcon = {
                                if (hideChecked) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            },
                            onClick = {
                                hideChecked = !hideChecked
                                menuExpanded = false
                            }
                        )
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = { Text("Ajouter des exemples") },
                            onClick = {
                                menuExpanded = false
                                val now = System.currentTimeMillis()
                                persist(
                                    items + sampleItems().mapIndexed { index, sample ->
                                        sample.copy(id = now + index)
                                    }
                                )
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Tout cocher") },
                            onClick = {
                                menuExpanded = false
                                persist(items.map { it.copy(checked = true) })
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Tout décocher") },
                            onClick = {
                                menuExpanded = false
                                persist(items.map { it.copy(checked = false) })
                            }
                        )
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = { Text("Effacer les articles cochés") },
                            enabled = checkedCount > 0,
                            onClick = {
                                menuExpanded = false
                                confirmClearChecked = true
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Vider la liste") },
                            enabled = items.isNotEmpty(),
                            onClick = {
                                menuExpanded = false
                                confirmClearAll = true
                            }
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    editingItem = null
                    showForm = true
                },
                containerColor = Color(0xFFFF6B4A),
                contentColor = Color.White,
                shape = RoundedCornerShape(28.dp),
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Ajouter", fontWeight = FontWeight.Bold) }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            ProgressCard(items = items, percent = percent)

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                placeholder = { Text("Rechercher un article…") },
                leadingIcon = {
                    Icon(Icons.Filled.Search, contentDescription = "Rechercher")
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "Effacer la recherche")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(28.dp)
            )

            if (items.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier.padding(top = 8.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
                ) {
                    // Only aisles actually present in the list (plus the current
                    // selection if it has just become empty): far fewer chips.
                    val presentCategories =
                        ALL_CATEGORIES.filter { cat -> items.any { it.category == cat } } +
                            items.map { it.category }.distinct().filter { it !in ALL_CATEGORIES }
                    val categoryChoices = listOf("Toutes") + presentCategories +
                        if (selectedCategory != "Toutes" && selectedCategory !in presentCategories) {
                            listOf(selectedCategory)
                        } else {
                            emptyList()
                        }
                    items(categoryChoices, key = { it }) { category ->
                        val label = if (category == "Toutes") {
                            "Toutes"
                        } else {
                            "${categoryEmoji(category)} $category"
                        }
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                            label = { Text(label) }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            when {
                items.isEmpty() -> EmptyListState(
                    onAdd = {
                        editingItem = null
                        showForm = true
                    },
                    onExamples = {
                        val now = System.currentTimeMillis()
                        persist(
                            sampleItems().mapIndexed { index, sample ->
                                sample.copy(id = now + index)
                            }
                        )
                    }
                )

                filtered.isEmpty() -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFE0D6)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "🔍",
                            fontSize = 46.sp,
                            modifier = Modifier.graphicsLayer { rotationZ = -8f }
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Rien à afficher ici… pour l'instant !",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Aucun article ne correspond à la recherche ou au filtre.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = {
                        query = ""
                        selectedCategory = "Toutes"
                        hideChecked = false
                    }) {
                        Text("Réinitialiser les filtres")
                    }
                }

                else -> {
                    val groupedByRayon = sortMode == SortMode.PAR_RAYON
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 4.dp,
                            bottom = 96.dp
                        ),
                        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp)
                    ) {
                        if (groupedByRayon) {
                            val categoriesInOrder =
                                ALL_CATEGORIES.filter { cat -> filtered.any { it.category == cat } } +
                                    filtered.map { it.category }.distinct()
                                        .filter { it !in ALL_CATEGORIES }
                            for (category in categoriesInOrder) {
                                val groupItems = filtered.filter { it.category == category }
                                item(key = "header-$category") {
                                    CategoryHeader(category = category, count = groupItems.size)
                                }
                                items(groupItems, key = { it.id }) { item ->
                                    ShoppingItemRow(
                                        item = item,
                                        onCheckedChange = { checked ->
                                            persist(
                                                items.map {
                                                    if (it.id == item.id) it.copy(checked = checked) else it
                                                }
                                            )
                                        },
                                        onQuantityChange = { newItem ->
                                            persist(
                                                items.map {
                                                    if (it.id == item.id) newItem else it
                                                }
                                            )
                                        },
                                        onEdit = {
                                            editingItem = item
                                            showForm = true
                                        },
                                        onDelete = { deleteItem(item) }
                                    )
                                }
                            }
                        } else {
                            items(filtered, key = { it.id }) { item ->
                                ShoppingItemRow(
                                    item = item,
                                    onCheckedChange = { checked ->
                                        persist(
                                            items.map {
                                                if (it.id == item.id) it.copy(checked = checked) else it
                                            }
                                        )
                                    },
                                    onQuantityChange = { newItem ->
                                        persist(
                                            items.map {
                                                if (it.id == item.id) newItem else it
                                            }
                                        )
                                    },
                                    onEdit = {
                                        editingItem = item
                                        showForm = true
                                    },
                                    onDelete = { deleteItem(item) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        ItemFormDialog(
            initial = editingItem,
            onDismiss = { showForm = false },
            onSave = { draft ->
                val currentEditing = editingItem
                if (currentEditing == null) {
                    persist(items + draft.copy(id = System.currentTimeMillis()))
                } else {
                    persist(
                        items.map {
                            if (it.id == currentEditing.id) {
                                draft.copy(id = currentEditing.id, checked = currentEditing.checked)
                            } else {
                                it
                            }
                        }
                    )
                }
                showForm = false
            }
        )
    }

    if (confirmClearChecked) {
        ConfirmDialog(
            title = "Effacer les cochés ?",
            message = "$checkedCount article(s) déjà mis dans le panier seront retirés de la liste.",
            confirmLabel = "Effacer",
            destructive = true,
            onDismiss = { confirmClearChecked = false },
            onConfirm = {
                val removed = items.filter { it.checked }
                persist(items.filterNot { it.checked })
                confirmClearChecked = false
                showUndoSnackbar("${removed.size} article(s) effacé(s)") {
                    persist(items + removed)
                }
            }
        )
    }

    if (confirmClearAll) {
        ConfirmDialog(
            title = "Vider la liste ?",
            message = "Tous les articles seront supprimés. Cette liste était bien rangée, dommage !",
            confirmLabel = "Tout vider",
            destructive = true,
            onDismiss = { confirmClearAll = false },
            onConfirm = {
                val removed = items
                persist(emptyList())
                confirmClearAll = false
                showUndoSnackbar("Liste vidée") {
                    persist(removed)
                }
            }
        )
    }
}

@Composable
private fun ProgressCard(items: List<ShoppingItem>, percent: Int) {
    val checkedCount = items.count { it.checked }
    val remaining = items.size - checkedCount
    val remainingTotal = remainingPrice(items)
    val overallTotal = totalPrice(items)

    Card(
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "$percent %",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = motivationalPhrase(percent, items.size),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(9.dp))
            LinearProgressIndicator(
                progress = percent / 100f,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "$checkedCount/${items.size} cochés · $remaining restants",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.weight(1f))
                if (overallTotal > 0.0) {
                    Text(
                        text = "Reste ≈ ${formatPrice(remainingTotal)}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryHeader(category: String, count: Int) {
    val color = categoryColor(category)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = categoryEmoji(category), fontSize = 19.sp)
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = category,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = if (count == 1) "1 article" else "$count articles",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun CompactCheckbox(
    checked: Boolean,
    uncheckedColor: Color,
    onCheckedChange: (Boolean) -> Unit
) {
    val checkColor = Color(0xFF1FA36B)
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .toggleable(value = checked, role = Role.Checkbox) { onCheckedChange(it) },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(if (checked) checkColor else Color.Transparent)
                .border(
                    width = 2.dp,
                    color = if (checked) checkColor else uncheckedColor,
                    shape = RoundedCornerShape(7.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun ShoppingItemRow(
    item: ShoppingItem,
    onCheckedChange: (Boolean) -> Unit,
    onQuantityChange: (ShoppingItem) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val aisleColor = categoryColor(item.category)
    Card(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (item.checked) {
                MaterialTheme.colorScheme.surfaceVariant
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onEdit() }
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(34.dp)
                    .clip(RoundedCornerShape(50))
                    .background(aisleColor.copy(alpha = if (item.checked) 0.3f else 0.7f))
            )
            Spacer(modifier = Modifier.width(2.dp))
            CompactCheckbox(
                checked = item.checked,
                uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant,
                onCheckedChange = onCheckedChange
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        text = item.name,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        textDecoration = if (item.checked) TextDecoration.LineThrough else null,
                        color = if (item.checked) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        maxLines = 2
                    )
                    if (item.price > 0.0) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = formatPrice(item.lineTotal),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Row(
                    modifier = Modifier.padding(top = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = quantityLabel(item),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = categoryEmoji(item.category), fontSize = 13.sp)
                    if (item.priority == PRIORITY_URGENT) {
                        Spacer(modifier = Modifier.width(6.dp))
                        PriorityBadge(text = "🔥 Urgent", container = Color(0xFFFFE3CC), content = Color(0xFF8A3D00))
                    }
                    if (item.priority == PRIORITY_LAST) {
                        Spacer(modifier = Modifier.width(6.dp))
                        PriorityBadge(text = "❄️ En dernier", container = Color(0xFFD6EEFF), content = Color(0xFF0B4A6F))
                    }
                    if (item.note.isNotBlank()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "• ${item.note}",
                            style = MaterialTheme.typography.bodySmall,
                            fontStyle = FontStyle.Italic,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                }
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .clickable(enabled = item.quantity > 1) {
                            onQuantityChange(item.copy(quantity = item.quantity - 1))
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Remove,
                        contentDescription = "Diminuer la quantité",
                        modifier = Modifier.size(18.dp),
                        tint = if (item.quantity > 1) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        }
                    )
                }
                Text(
                    text = item.quantity.toString(),
                    modifier = Modifier.width(20.dp),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold
                )
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .clickable {
                            onQuantityChange(item.copy(quantity = (item.quantity + 1).coerceAtMost(99)))
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Augmenter la quantité",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .clickable { onDelete() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Supprimer ${item.name}",
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
@Composable
private fun PriorityBadge(text: String, container: Color, content: Color) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = content,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(container)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    )
}

@Composable
private fun EmptyListState(onAdd: () -> Unit, onExamples: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(124.dp)
                .clip(CircleShape)
                .background(Color(0xFFFFC53D)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "🧺",
                fontSize = 68.sp,
                modifier = Modifier.graphicsLayer { rotationZ = -8f }
            )
        }
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = "Ton premier trésor t'attend !",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Ajoute un article ou pars d'un exemple, et laisse la malice faire le reste : rayons triés, budget estimé, zéro oubli.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(22.dp))
        Button(
            onClick = onAdd,
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6B4A))
        ) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Ajouter un article", fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(10.dp))
        TextButton(onClick = onExamples) {
            Text("Voir des exemples")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ItemFormDialog(
    initial: ShoppingItem?,
    onDismiss: () -> Unit,
    onSave: (ShoppingItem) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var quantityText by remember { mutableStateOf((initial?.quantity ?: 1).toString()) }
    var unit by remember { mutableStateOf(initial?.unit ?: "pc") }
    var category by remember { mutableStateOf(initial?.category ?: "Épicerie") }
    var priceText by remember {
        mutableStateOf(
            if (initial != null && initial.price > 0.0) {
                initial.price.toString().replace(".", ",")
            } else {
                ""
            }
        )
    }
    var note by remember { mutableStateOf(initial?.note ?: "") }
    var priority by remember { mutableStateOf(initial?.priority ?: PRIORITY_NORMAL) }
    var showError by remember { mutableStateOf(false) }

    fun currentQuantity(): Int = quantityText.toIntOrNull()?.coerceIn(1, 99) ?: 1

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial == null) "Ajouter un trésor ✨" else "Modifier l'article ✏️",
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 540.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (it.isNotBlank()) showError = false
                    },
                    label = { Text("Nom de l'article *") },
                    placeholder = { Text("Lait, pain complet, café…") },
                    isError = showError && name.isBlank(),
                    supportingText = {
                        if (showError && name.isBlank()) {
                            Text("Donne un nom à ton article 😉")
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(onClick = {
                        val q = (currentQuantity() - 1).coerceAtLeast(1)
                        quantityText = q.toString()
                    }) {
                        Icon(Icons.Filled.Remove, contentDescription = "Diminuer")
                    }
                    OutlinedTextField(
                        value = quantityText,
                        onValueChange = { value ->
                            quantityText = value.filter { it.isDigit() }.take(2)
                        },
                        label = { Text("Quantité") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = {
                        val q = (currentQuantity() + 1).coerceAtMost(99)
                        quantityText = q.toString()
                    }) {
                        Icon(Icons.Filled.Add, contentDescription = "Augmenter")
                    }
                }

                Text(
                    text = "Unité",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(top = 10.dp, bottom = 6.dp)
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
                ) {
                    ALL_UNITS.forEach { option ->
                        FilterChip(
                            selected = unit == option,
                            onClick = { unit = option },
                            label = { Text(option) }
                        )
                    }
                }

                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it },
                    label = { Text("Prix estimé (€) — optionnel") },
                    placeholder = { Text("1,35") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                )

                Text(
                    text = "Rayon du supermarché",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(top = 14.dp, bottom = 6.dp)
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
                ) {
                    ALL_CATEGORIES.forEach { option ->
                        FilterChip(
                            selected = category == option,
                            onClick = { category = option },
                            label = { Text("${categoryEmoji(option)} $option") }
                        )
                    }
                }

                Text(
                    text = "Priorité",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(top = 14.dp, bottom = 6.dp)
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = priority == PRIORITY_NORMAL,
                        onClick = { priority = PRIORITY_NORMAL },
                        label = { Text("Normal") }
                    )
                    FilterChip(
                        selected = priority == PRIORITY_URGENT,
                        onClick = { priority = PRIORITY_URGENT },
                        label = { Text("🔥 Urgent") }
                    )
                    FilterChip(
                        selected = priority == PRIORITY_LAST,
                        onClick = { priority = PRIORITY_LAST },
                        label = { Text("❄️ À acheter en dernier") }
                    )
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note — optionnel") },
                    placeholder = { Text("Marque, taille, en promo…") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank()) {
                        showError = true
                    } else {
                        onSave(
                            ShoppingItem(
                                id = initial?.id ?: 0L,
                                name = name.trim(),
                                quantity = currentQuantity(),
                                unit = unit,
                                category = category,
                                price = parsePriceInput(priceText),
                                note = note.trim(),
                                priority = priority,
                                checked = initial?.checked ?: false
                            )
                        )
                    }
                }
            ) {
                Text(if (initial == null) "Ajouter à la liste" else "Enregistrer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}

@Composable
private fun ConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    destructive: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = if (destructive) {
                    ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                } else {
                    ButtonDefaults.buttonColors()
                }
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}
