package ph.edu.auf.quizonneldhyde.smartexpensetracker_quizon

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import ph.edu.auf.quizonneldhyde.smartexpensetracker_quizon.repository.ExpenseRepository
import ph.edu.auf.quizonneldhyde.smartexpensetracker_quizon.ui.screens.CategoryDetailScreen
import ph.edu.auf.quizonneldhyde.smartexpensetracker_quizon.ui.screens.CategoryListScreen
import ph.edu.auf.quizonneldhyde.smartexpensetracker_quizon.ui.theme.SmartExpenseTrackerQuizonTheme
import org.mongodb.kbson.ObjectId

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = ExpenseRepository()

        setContent {
            SmartExpenseTrackerQuizonTheme {
                val navController = rememberNavController()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "categories",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("categories") {
                            CategoryListScreen(
                                repository = repository,
                                onCategoryClick = { categoryId ->
                                    navController.navigate("category_detail/$categoryId")
                                }
                            )
                        }

                        composable("category_detail/{categoryId}") { backStackEntry ->
                            val categoryId = backStackEntry.arguments?.getString("categoryId")
                            categoryId?.let {
                                CategoryDetailScreen(
                                    categoryId = ObjectId(it),
                                    repository = repository,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}