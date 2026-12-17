package io.github.knightwood.poi.excelpainter.foundation.canvas

import com.github.knightwood.slf4j.kotlin.logFor
import io.github.knightwood.poi.excelpainter.foundation.utils.CellRangeAddress
import io.github.knightwood.poi.excelpainter.foundation.utils.at
import io.github.knightwood.poi.excelpainter.foundation.utils.contains
import io.github.knightwood.poi.excelpainter.foundation.utils.move
import io.github.knightwood.poi.excelpainter.foundation.utils.safeMerge
import io.github.knightwood.poi.excelpainter.foundation.utils.toBigDecimal
import io.github.knightwood.poi.excelpainter.foundation.utils.write
import io.github.knightwood.poi.excelpainter.foundation.utils.writeNumber
import io.github.knightwood.poi.excelpainter.foundation.view.View
import org.apache.poi.ss.usermodel.Cell
import org.apache.poi.ss.util.CellAddress
import org.apache.poi.ss.util.CellRangeAddress
import org.apache.poi.xssf.usermodel.XSSFSheet
import java.math.RoundingMode

class Canvas(
    val view: View,
    val sheet: XSSFSheet,
) {
    private val logger = logFor("View:${view.getId()}")

    val resCacheProvider get() = view.resCacheProvider.register(sheet)

    // 左上角单元格地址
    val ltCursor: CellAddress get() = view.position

    // 右下角单元格地址
    val rbCursor: CellAddress = view.rbPosition

    // 视图的单元格范围
    val cellRange: CellRangeAddress = CellRangeAddress(ltCursor, rbCursor)

    //<editor-fold desc="游标位置">

    /**
     * 当前游标位置，代表可以选中单元格位置，[write]方法将写入该位置的单元格
     */
    var cursor: CellAddress = ltCursor

    //记录每一次的移动
    val backStack = mutableListOf<CellAddress>()

    //记录每一次的保存操作，用于多次move之后restore为保存状态
    val savedStack = mutableListOf<CellAddress>()

    /**
     * 回滚cursor到上一步
     */
    fun revoke() {
        cursor = runCatching { backStack.removeLast() }.getOrDefault(ltCursor)
    }

    fun clear() {
        backStack.clear()
    }

    /**
     * 保存当前cursor状态到栈。
     *
     * 与restore配合使用，可实现如下效果：
     * A时刻保存cellAddress-> 多次调用move方法修改当前cursor位置-> 调用restore()将cursor状态恢复到A时刻的状态
     *
     * 请直接使用[atomic]方法
     * 例如：
     * ```
     * save() //保存当前cursor状态，CellAddress(12,15)
     * move(1,1)
     * move(1,1)
     * restore() //恢复cursor状态，CellAddress(12,15)
     *
     * ```
     */
    fun save() {
        savedStack.add(cursor)
    }

    /**
     * 恢复cursor状态
     * 请直接使用[atomic]方法
     */
    fun restore() {
        cursor = runCatching { savedStack.removeLast() }.getOrDefault(ltCursor)
    }

    /**
     * 在操作前保存cursor状态，在操作完成后恢复cursor状态
     */
    fun atomic(block: Canvas.() -> Unit) {
        save()
        block()
        restore()
    }

    /**
     * 判断@receive传入游标是否在当前视图单元格区域范围内
     */
    fun CellAddress.isInCellRange(): Boolean {
        return this in cellRange
    }

    /**
     * 移动游标位置
     *
     * @param rowOffset the row offset
     * @param columnOffset the column offset
     * @return the canvas
     */
    fun move(rowOffset: Int, columnOffset: Int): Canvas {
        val current = cursor
        val newCursor = cursor.move(rowOffset, columnOffset)
        if (!newCursor.isInCellRange()) {
            logger.warn("Cursor out of range: $newCursor")
        }
        backStack.add(current)
        cursor = newCursor
        return this
    }
    //</editor-fold>


    //<editor-fold desc="单元格写入方法">
    /**
     * 向当前游标位置写入数据
     *
     * @param any
     */
    fun write(any: Any?) {
        sheet.at(cursor).write(data = any)
    }

    fun writeNumberScaled(number: Any?, scale: Int, roundingMode: RoundingMode = RoundingMode.HALF_UP) {
        try {
            val number = number.toBigDecimal().setScale(scale, roundingMode)
            sheet.at(cursor).writeNumber(data = number)
        } catch (e: Exception) {
            logger.error("无法写入该数字，尝试使用其他格式写入", e)
            sheet.at(cursor).write(number.toString())
        }
    }

    fun writeNumber(number: Any?) {
        sheet.at(cursor).writeNumber(data = number)
    }

    /**
     * 当前单元格
     */
    val currentCell: Cell get() = sheet.at(cursor)

    /**
     * 将[cursor]到[end]区域进行合并
     *
     * @param end 合并区域的右下角位置
     */
    fun safeMerge(end: CellAddress) {
        sheet.safeMerge(cursor, end)
    }

    //</editor-fold>
}
