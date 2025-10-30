package ph.edu.auf.quizonneldhyde.smartexpensetracker_quizon.repository

import io.realm.kotlin.Realm
import io.realm.kotlin.ext.query
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.mongodb.kbson.ObjectId
import ph.edu.auf.quizonneldhyde.smartexpensetracker_quizon.ExpenseTrackerApp
import ph.edu.auf.quizonneldhyde.smartexpensetracker_quizon.database.model.CategoryModel
import ph.edu.auf.quizonneldhyde.smartexpensetracker_quizon.database.model.ExpenseModel

class ExpenseRepository(private val realm: Realm = ExpenseTrackerApp.realm) {

    fun getAllCategories(): Flow<List<CategoryModel>> {
        return realm.query<CategoryModel>().asFlow().map { it.list }
    }

    suspend fun addCategory(name: String) {
        realm.write {
            copyToRealm(CategoryModel().apply {
                this.name = name
            })
        }
    }

    fun getCategoryById(id: ObjectId): CategoryModel? {
        return realm.query<CategoryModel>("_id == $0", id).first().find()
    }

    suspend fun addExpense(categoryId: ObjectId, title: String, amount: Double, date: Long) {
        realm.write {
            val category = query<CategoryModel>("_id == $0", categoryId).first().find()
            category?.let {
                val expense = ExpenseModel().apply {
                    this.title = title
                    this.amount = amount
                    this.date = date
                }
                it.expenses.add(expense)
            }
        }
    }

    suspend fun updateExpense(expenseId: ObjectId, title: String, amount: Double, date: Long) {
        realm.write {
            val expense = query<ExpenseModel>("_id == $0", expenseId).first().find()
            expense?.let {
                it.title = title
                it.amount = amount
                it.date = date
            }
        }
    }

    suspend fun deleteExpense(categoryId: ObjectId, expenseId: ObjectId) {
        realm.write {
            val category = query<CategoryModel>("_id == $0", categoryId).first().find()
            category?.let {
                val expense = it.expenses.find { exp -> exp._id == expenseId }
                expense?.let { exp ->
                    it.expenses.remove(exp)
                    delete(exp)
                }
            }
        }
    }

    suspend fun deleteCategory(categoryId: ObjectId) {
        realm.write {
            val category = query<CategoryModel>("_id == $0", categoryId).first().find()

            category?.let {
                delete(it.expenses)
                delete(it)
            }
        }
    }

    fun calculateCategoryTotal(category: CategoryModel): Double {
        return category.expenses.sumOf { it.amount }
    }

    fun calculateOverallTotal(): Flow<Double> {
        return getAllCategories().map { categories ->
            categories.sumOf { category ->
                category.expenses.sumOf { it.amount }
            }
        }
    }
}