package com.jianwang.portfolio.ledgerlite.domain

import java.math.BigDecimal

object Money {
    private val input = Regex("""(?:[0-9]{1,9}|[0-9]{1,3}(?:,[0-9]{3}){1,2})(?:[.][0-9]{1,2})?""")

    fun minor(text: String, currency: String): Long? {
        val clean = text.trim()
        if (!input.matches(clean) || currency !in setOf("USD", "JPY")) return null
        val number = clean.replace(",", "").toBigDecimal()
        val digits = if (currency == "JPY") 0 else 2
        if (number.scale() > digits || number.signum() <= 0) return null
        return number.movePointRight(digits).longValueExact()
    }

    fun major(minor: Long, currency: String): BigDecimal =
        BigDecimal.valueOf(minor, if (currency == "JPY") 0 else 2)
}
