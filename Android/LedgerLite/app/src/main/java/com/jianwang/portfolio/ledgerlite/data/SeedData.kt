package com.jianwang.portfolio.ledgerlite.data

import android.content.Context
import com.jianwang.portfolio.ledgerlite.R
import java.util.UUID

object SeedData {
    suspend fun seedIfEmpty(context: Context, db: AppDatabase) {
        if (db.expenses().count() > 0) return
        val now = System.currentTimeMillis()
        val day = 86_400_000L
        listOf(
            Expense(UUID.randomUUID().toString(), context.getString(R.string.seed_grocery), 4850, "FOOD", "", now - day, now),
            Expense(UUID.randomUUID().toString(), context.getString(R.string.seed_metro), 2200, "TRANSPORT", "", now - 2 * day, now),
            Expense(UUID.randomUUID().toString(), context.getString(R.string.seed_rent), 85000, "HOUSING", context.getString(R.string.seed_rent_note), now - 3 * day, now),
            Expense(UUID.randomUUID().toString(), context.getString(R.string.seed_cinema), 1800, "ENTERTAINMENT", "", now - 4 * day, now),
            Expense(UUID.randomUUID().toString(), context.getString(R.string.seed_pharmacy), 1260, "HEALTH", "", now - 5 * day, now),
            Expense(UUID.randomUUID().toString(), context.getString(R.string.seed_headphones), 5999, "SHOPPING", "", now - 6 * day, now)
        ).forEach { db.expenses().upsert(it) }
    }
}
