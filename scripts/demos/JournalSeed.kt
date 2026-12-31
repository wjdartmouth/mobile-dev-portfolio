package com.jianwang.portfolio.spotjournal

import androidx.test.platform.app.InstrumentationRegistry
import com.jianwang.portfolio.spotjournal.data.JournalEntry
import kotlinx.coroutines.runBlocking
import org.junit.Test

class JournalSeed {
    @Test fun seed() {
        val app = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as SpotJournalApp
        val places = listOf("隅田川の夕暮れ", "雨上がりの神楽坂", "上野公園の朝", "谷中の路地", "清澄庭園", "六義園の紅葉")
        val now = System.currentTimeMillis()
        runBlocking {
            repeat(80) { i ->
                val date = now - i * 86400000L
                app.database.journal().upsert(JournalEntry("demo-$i", places[i % places.size],
                    "", null, null, null, null, date, date))
            }
        }
    }
}
