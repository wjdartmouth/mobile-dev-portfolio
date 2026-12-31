package com.jianwang.portfolio.ledgerlite.data

import androidx.room.Entity
import com.jianwang.portfolio.ledgerlite.R
import androidx.room.PrimaryKey

enum class ExpenseCategory(val label: String, val labelRes: Int) {
    FOOD("Food", R.string.cat_food),
    TRANSPORT("Transport", R.string.cat_transport),
    HOUSING("Housing", R.string.cat_housing),
    ENTERTAINMENT("Entertainment", R.string.cat_entertainment),
    HEALTH("Health", R.string.cat_health),
    SHOPPING("Shopping", R.string.cat_shopping),
    OTHER("Other", R.string.cat_other);
}

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey val id: String,
    val title: String,
    val amountCents: Long,
    val category: String,
    val note: String,
    val spentAt: Long,
    val createdAt: Long,
    @androidx.room.ColumnInfo(defaultValue = "'USD'") val currency: String = "USD"
)
