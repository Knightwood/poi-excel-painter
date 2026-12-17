package io.github.knightwood.poi.excelpainter.foundation.utils

import org.apache.poi.ss.util.CellAddress
import org.apache.poi.ss.util.CellRangeAddress

/**
 * 通过传入单元格矩形区域的左上角地址和右下角地址创建一个 CellRangeAddress
 *
 * @param lt the left top cell address of cell range
 * @param rb the right bottom cell address of cell range
 * @return the cell range address
 */
fun CellRangeAddress(lt: CellAddress, rb: CellAddress): CellRangeAddress {
    return CellRangeAddress(lt.row, rb.row, lt.column, rb.column)
}

/**
 * 通过传入起始单元格和偏移行数、列数创建一个 CellRangeAddress
 *
 * @param start 起始单元格，区域的左上角位置
 * @param rowOffset 行数，不包括起始行
 * @param columnOffset 列数，不包括起始列
 *
 * @return the cell range address
 */
fun CellRangeAddress(start: CellAddress, rowOffset: Int, columnOffset: Int): CellRangeAddress {
    check(rowOffset >= 0)
    check(columnOffset >= 0)
    val range = CellRangeAddress(
        start.row,
        start.row + rowOffset,
        start.column,
        start.column + columnOffset,
    )
    return range
}

/**
 * 判断当前单元格区域是否包含指定的单元格地址
 *
 * @param cellAddress the cell address
 * @return `true` if the cellAddress in this CellRange, `false` otherwise
 */
operator fun CellRangeAddress.contains(cellAddress: CellAddress): Boolean {
    return cellAddress.row >= firstRow && cellAddress.row <= lastRow &&
            cellAddress.column >= firstColumn && cellAddress.column <= lastColumn
}

val CellRangeAddress.containRows
    get() = (lastRow - firstRow + 1)
val CellRangeAddress.containColumns
    get() = (lastColumn - firstColumn + 1)
