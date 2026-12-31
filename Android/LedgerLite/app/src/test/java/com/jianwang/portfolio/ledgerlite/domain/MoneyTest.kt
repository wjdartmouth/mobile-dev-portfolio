package com.jianwang.portfolio.ledgerlite.domain

import org.junit.Assert.*
import org.junit.Test

class MoneyTest {
    @Test fun precisionAndBounds() {
        assertEquals(115L, Money.minor("1.15", "USD"))
        assertEquals("0.30", (Money.major(10, "USD") + Money.major(20, "USD")).toPlainString())
        assertEquals(1234L, Money.minor("1,234", "JPY"))
        assertNull(Money.minor("1.0", "JPY"))
        for (input in listOf("0", "-1", "1.234", "2,34", "1e3", "1000000000", ".")) {
            assertNull(Money.minor(input, "USD"))
        }
    }
}
