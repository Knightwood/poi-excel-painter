package io.github.knightwood.poi.excelpainter.foundation.utils

import org.apache.poi.ss.util.CellAddress


fun CellAddress.move(rowOffset: Int = 0, columnOffset: Int = 0): CellAddress {
    return CellAddress(
        (row + rowOffset).coerceAtLeast(0),
        (column + columnOffset).coerceAtLeast(0)
    )
}
