package com.jianwang.portfolio.ledgerlite

import androidx.test.platform.app.InstrumentationRegistry
import com.jianwang.portfolio.ledgerlite.data.Expense
import kotlinx.coroutines.runBlocking
import org.junit.Test

class LedgerSeed {
    @Test fun seed() {
        val app = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as LedgerLiteApp
        val dao = app.database.expenses()
        val expenses = listOf("ランチ" to "FOOD", "地下鉄" to "TRANSPORT", "映画" to "ENTERTAINMENT", "文房具" to "SHOPPING")
        runBlocking {
            // Keep the six built-in USD samples, then add 74 newer expenses.
            kotlinx.coroutines.withTimeout(15000) {
                while (dao.count() < 6) kotlinx.coroutines.delay(100)
            }
            val now = System.currentTimeMillis()
            repeat(74) { i ->
                val (name, category) = expenses[i % expenses.size]
                dao.upsert(Expense("demo-$i", name, 350L + 15L * i, category, "", now - i * 60000L, now))
            }
            check(dao.count() == 80)
        }
    }
}
