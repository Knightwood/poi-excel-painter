package io.github.knightwood.poi.excelpainter.foundation.utils

import java.math.BigDecimal
import java.math.BigInteger

fun Any?.toBigDecimal(): BigDecimal {
    val bd = when (val data = this) {
        is BigDecimal -> data
        is String -> BigDecimal(data)
        is Double -> BigDecimal(data)
        is Long -> BigDecimal(data)
        is Int -> BigDecimal(data)
        is Float -> BigDecimal(data.toDouble())
        is BigInteger -> BigDecimal(data)
        is CharArray -> BigDecimal(data)
        is Number -> BigDecimal(data.toString())
        else -> BigDecimal(data.toString())
    }
    return bd
}
