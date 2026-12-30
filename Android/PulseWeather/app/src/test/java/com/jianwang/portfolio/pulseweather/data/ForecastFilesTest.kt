package com.jianwang.portfolio.pulseweather.data

import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ForecastFilesTest {
    @get:Rule val dir = TemporaryFolder()
    private val tokyo = Place(35.68, 139.75, "Tokyo")
    private val osaka = Place(34.69, 135.5, "Osaka")
    private fun data(at: Long) = WeatherBundle("Tokyo", 35.68, 139.75, 15.0, 7.0, 1, emptyList(), emptyList(), at)

    @Test fun lateWorkerAndStaleRequestCannotReplaceSelection() = runBlocking {
        val files = ForecastFiles(dir.root)
        val worker = files.begin(tokyo, background = true)
        val stale = files.begin(tokyo)
        val fresh = files.begin(tokyo)
        assertTrue(files.save(fresh, data(30)))
        assertFalse(files.save(worker, data(40)))
        assertFalse(files.save(stale, data(50)))
        assertEquals(30L, files.load(tokyo)?.fetchedAt)
        assertNull(files.load(osaka))
        File(dir.root, "weather_cache.json").writeText("broken")
        assertNull(files.load())
        assertTrue(files.load(tokyo)!!.fromCache)
    }
}
