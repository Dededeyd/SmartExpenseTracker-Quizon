package ph.edu.auf.quizonneldhyde.smartexpensetracker_quizon

import android.app.Application
import io.realm.kotlin.Realm
import io.realm.kotlin.RealmConfiguration
import ph.edu.auf.quizonneldhyde.smartexpensetracker_quizon.database.model.CategoryModel
import ph.edu.auf.quizonneldhyde.smartexpensetracker_quizon.database.model.ExpenseModel

class ExpenseTrackerApp : Application() {
    companion object {
        lateinit var realm: Realm
    }

    override fun onCreate() {
        super.onCreate()

        val config = RealmConfiguration.Builder(
            schema = setOf(CategoryModel::class, ExpenseModel::class)
        )
            .name("expense_tracker.realm")
            .schemaVersion(1)
            .deleteRealmIfMigrationNeeded()
            .build()

        realm = Realm.open(config)
    }

    override fun onTerminate() {
        super.onTerminate()
        realm.close()
    }
}