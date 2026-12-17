package io.github.knightwood.poi.excelpainter.foundation.utils

import org.apache.poi.ss.usermodel.*
import org.apache.poi.ss.util.CellAddress
import org.apache.poi.ss.util.CellRangeAddress
import org.apache.poi.xssf.usermodel.XSSFSheet
import org.slf4j.LoggerFactory
import java.lang.IllegalArgumentException
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

private val logger = LoggerFactory.getLogger("XSSFSheetExtensions")

//<editor-fold desc="获取单位格">
/**
 * 获取单元格，如果不存在则创建
 */
fun XSSFSheet.at(cellAddress: CellAddress): Cell {
    return at(cellAddress.row, cellAddress.column)
}

/**
 * 获取单元格，如果不存在则创建
 * 行列索引从0开始
 *
 * @param row 行索引
 * @param column 列索引
 */
fun XSSFSheet.at(row: Int, column: Int): Cell {
    var rowRef = this.getRow(row)
    if (rowRef == null) {
        rowRef = this.createRow(row)
    }
    var cell = rowRef.getCell(column)
    if (cell == null) {
        cell = rowRef.createCell(column)
    }
    return cell
}

/**
 * 从[XSSFSheet]中获取指定位置单元格，如不存在，返回null
 *
 * @param row
 * @param column
 * @return the cell
 */
fun XSSFSheet.getCellNullable(row: Int, column: Int): Cell? {
    val rowRef = this.getRow(row) ?: return null
    val cell = rowRef.getCell(column)
    return cell
}

//</editor-fold>

//<editor-fold desc="向单元格写入">


/**
 * 向某个单元格写入数据
 *
 * 合并单元格后，写入数据应该写入合并区域的起始单元格
 */
fun Cell.write(data: Any?) {
    if (data == null) {
        return
    }
    val cell: Cell = this
    when (data) {
        is Boolean -> cell.setCellValue(data)
        is Number -> cell.setCellValue(data.toDouble())
        is Date -> cell.setCellValue(data)
        is LocalDateTime -> cell.setCellValue(data)
        is LocalDate -> cell.setCellValue(data)
        is Calendar -> cell.setCellValue(data)
        is String -> cell.setCellValue(data)
        is RichTextString -> cell.setCellValue(data)
        else -> throw IllegalArgumentException("Unsupported data type: ${data::class.java.name}")
    }
}

/**
 * 向单元格写入数字
 *
 * 不做 NaN/Infinite 预检，POI 内部 XSSFCell.setCellValue(double) 已检查并抛 IllegalArgumentException。
 *
 * Excel 数值精度只有 15~16 位有效数字（double）。
 * 如果 Long 超过 2^53 ≈ 9e15 或 BigDecimal 小数位很多，转 double 会丢精度。这类数据如果要精确表达，必须存文本。
 * ```
 * cell.setCellValue(data.toString())   // 用文本方式保存
 * ```
 *
 * ps:
 *
 * 1. 合并单元格后，写入数据应该写入合并区域的起始单元格
 * 2. 如果你希望 Excel 显示时固定保留 scale 位小数，可以设置数据格式
 * 例如：0.0000 对应 scale=4
 *    val dataFormat = sheet.workbook.createDataFormat()
 *    val style = this.cellStyle ?: sheet.workbook.createCellStyle()
 *    style.dataFormat = dataFormat.getFormat("0." + "0".repeat(scale))
 *    this.cellStyle = style
 *
 * @param data
 * @throws IllegalArgumentException
 */
fun Cell.writeNumber(data: Any?) {
    if (data == null) return

    val value: Double = when (data) {
        // 最常见类型放最前，减少 instanceof 比较次数
        is Double -> data
        // Int/Long 显式分支 跳过 Number 接口的虚方法调用链（intValue()→cast→double），比走 Number.toDouble() 略快
        is Int -> data.toDouble()
        is Long -> data.toDouble()
        // Float/Short/Byte/BigDecimal/BigInteger 等统一走 Number 兜底
        is Number -> data.toDouble()
        // 字符串解析：用 toDoubleOrNull 而非 try/catch
        // 正常路径无异常栈构建开销（异常路径反而更慢，但业务里字符串转数字失败率通常很低）
        is String -> data.toDoubleOrNull()
            ?: throw IllegalArgumentException("Cannot parse number from String: \"$data\"")

        else -> throw IllegalArgumentException(
            "Unsupported number type: ${data::class.java.name}"
        )
    }

    // NaN / Infinite 由 POI 的 setCellValue 内部校验抛异常，这里不重复检查
    setCellValue(value)
}

//</editor-fold>

//<editor-fold desc="合并单元格">

/**
 * 合并单元格
 * @param start 起始单元格 格式为A1
 * @param end 结束单元格 格式为B1
 *
 * @return index of this region, or -1 if not added
 */
fun XSSFSheet.safeMerge(start: String, end: String): Int {
    val range = CellRangeAddress.valueOf("$start:$end")
    if (range.numberOfCells > 1) {
        return this.addMergedRegion(range)
    }
    return -1
}

/**
 *  合并单元格
 *  @param range 格式为A1:B2
 */
fun XSSFSheet.safeMerge(range: String): Int {
    val range = CellRangeAddress.valueOf(range)
    if (range.numberOfCells > 1) {
        return this.addMergedRegion(range)
    }
    return -1
}

/**
 *  合并单元格
 *  @param start 起始单元格，合并区域的左上角位置
 *  @param end 结束单元格，合并区域的右下角位置
 */
fun XSSFSheet.safeMerge(start: CellAddress, end: CellAddress): Int {
    val range = CellRangeAddress(start,end)
    if (range.numberOfCells > 1) {
        return this.addMergedRegion(range)
    }
    return -1
}

/**
 *  合并单元格
 *  @param start 起始单元格，合并区域的左上角位置
 *  @param rowOffset 合并的行数，不包括起始行
 *  @param columnOffset 合并的列数，不包括起始列
 */
fun XSSFSheet.safeMerge(start: CellAddress, rowOffset: Int, columnOffset: Int): Int {
    check(rowOffset >= 0)
    check(columnOffset >= 0)
    // 合并区域单元格数量必须大于等于2
    val range = CellRangeAddress(start, rowOffset, columnOffset)
    if (range.numberOfCells > 1) {
        return this.addMergedRegion(range)
    }
    return -1
}
//</editor-fold>


//<editor-fold desc="遍历所有单元格">
/**
 * ```
 * val style = workbook.createCellStyle()
 * sheet.forEachCell { cell ->
 *     if (cell.cellStyle == null) {
 *         cell.cellStyle = style
 *     }
 * }
 * ```
 */
fun XSSFSheet.forEachCell(action: (cell: Cell) -> Unit) {
    for (row in this) {
        for (cell in row) {
            action(cell)
        }
    }
}
//</editor-fold>
