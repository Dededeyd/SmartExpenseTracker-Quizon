package ph.edu.auf.quizonneldhyde.smartexpensetracker_quizon.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete // <-- ADDED
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import ph.edu.auf.quizonneldhyde.smartexpensetracker_quizon.database.model.CategoryModel
import ph.edu.auf.quizonneldhyde.smartexpensetracker_quizon.repository.ExpenseRepository
import ph.edu.auf.quizonneldhyde.smartexpensetracker_quizon.ui.theme.components.AddCategoryDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryListScreen(
    repository: ExpenseRepository,
    onCategoryClick: (String) -> Unit
) {
    val categories by repository.getAllCategories().collectAsState(initial = emptyList())
    val overallTotal by repository.calculateOverallTotal().collectAsState(initial = 0.0)

    var showDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // --- ADDED ---
    // State to hold the category we want to delete.
    // When this is not null, the confirmation dialog will show.
    var categoryToDelete by remember { mutableStateOf<CategoryModel?>(null) }
    // ---

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Smart Expense Tracker") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Category")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            // Overall Total Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Overall Total",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "₱%.2f".format(overallTotal),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Categories List
            if (categories.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No categories yet.\nTap + to add one!",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories, key = { it._id.toHexString() }) { category ->
                        CategoryItem(
                            category = category,
                            total = repository.calculateCategoryTotal(category),
                            onClick = { onCategoryClick(category._id.toHexString()) },
                            // --- ADDED ---
                            // Pass a lambda to show the delete dialog
                            onDelete = { categoryToDelete = category }
                            // ---
                        )
                    }
                }
            }
        }
    }

    if (showDialog) {
        AddCategoryDialog(
            onDismiss = { showDialog = false },
            onConfirm = { name ->
                scope.launch {
                    repository.addCategory(name)
                    showDialog = false
                }
            }
        )
    }

    // --- ADDED ---
    // This is the confirmation dialog for deleting a category
    categoryToDelete?.let { category ->
        AlertDialog(
            onDismissRequest = { categoryToDelete = null },
            title = { Text(text = "Delete Category?") },
            text = { Text(text = "Are you sure you want to delete '${category.name}'? All ${category.expenses.size} of its expenses will be permanently deleted.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            repository.deleteCategory(category._id)
                        }
                        categoryToDelete = null
                    }
                ) {
                    Text(text = "Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { categoryToDelete = null }) {
                    Text(text = "Cancel")
                }
            }
        )
    }
    // ---
}

@Composable
fun CategoryItem(
    category: CategoryModel,
    total: Double,
    onClick: () -> Unit,
    onDelete: () -> Unit // <-- ADDED parameter
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) { // <-- ADDED weight
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${category.expenses.size} expense(s)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // --- ADDED ---
            // Group the total and delete button together
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = "₱%.2f".format(total),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Category",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
            // ---
        }
    }
}