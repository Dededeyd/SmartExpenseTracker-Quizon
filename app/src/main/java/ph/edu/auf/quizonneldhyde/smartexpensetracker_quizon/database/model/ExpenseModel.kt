package ph.edu.auf.quizonneldhyde.smartexpensetracker_quizon.database.model

import io.realm.kotlin.types.RealmObject
import io.realm.kotlin.types.annotations.PrimaryKey
import org.mongodb.kbson.ObjectId

class ExpenseModel : RealmObject {
    @PrimaryKey
    var _id: ObjectId = ObjectId()
    var title: String = ""
    var amount: Double = 0.0
    var date: Long = System.currentTimeMillis()
}