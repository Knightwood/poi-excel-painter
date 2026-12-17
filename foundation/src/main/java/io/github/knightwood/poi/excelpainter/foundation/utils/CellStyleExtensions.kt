package io.github.knightwood.poi.excelpainter.foundation.utils

import org.apache.poi.ss.usermodel.BorderStyle
import org.apache.poi.ss.usermodel.IndexedColors
import org.apache.poi.ss.util.CellRangeAddress
import org.apache.poi.ss.util.RegionUtil
import org.apache.poi.xssf.usermodel.XSSFCellStyle
import org.apache.poi.xssf.usermodel.XSSFSheet

//<editor-fold desc="样式">

fun XSSFSheet.createStyle(modifyStyle: (XSSFCellStyle.() -> Unit)): XSSFCellStyle {
    val style = this.workbook.createCellStyle().apply(modifyStyle)
    return style
}

//</editor-fold>

//<editor-fold desc="设置边框">
enum class Borders {
    TOP, BOTTOM, LEFT, RIGHT,
}

/**
 * 使用RegionUtil对合并区域设置边框。
 * RegionUtil设置的样式不会覆盖原先样式。
 * @param region 合并区域
 * @param style 边框样式
 */
fun XSSFSheet.border(region: CellRangeAddress, style: BorderStyle = BorderStyle.THIN) {
    val sheet = this
    RegionUtil.setBorderTop(style, region, sheet);
    RegionUtil.setBorderBottom(style, region, sheet);
    RegionUtil.setBorderLeft(style, region, sheet);
    RegionUtil.setBorderRight(style, region, sheet);
}

fun XSSFSheet.borderColors(region: CellRangeAddress, color: Int) {
    val sheet = this
    RegionUtil.setTopBorderColor(color, region, sheet);
    RegionUtil.setBottomBorderColor(color, region, sheet);
    RegionUtil.setLeftBorderColor(color, region, sheet);
    RegionUtil.setRightBorderColor(color, region, sheet);
}


fun XSSFSheet.border(
    region: CellRangeAddress,
    style: BorderStyle,
    color: Int = IndexedColors.BLACK.index as Int,
    vararg borders: Borders,
) {
    val sheet = this
    for (border in borders) {
        when (border) {
            Borders.TOP -> {
                RegionUtil.setBorderTop(style, region, sheet)
                RegionUtil.setTopBorderColor(color, region, sheet)
            }

            Borders.BOTTOM -> {
                RegionUtil.setBorderBottom(style, region, sheet)
                RegionUtil.setBottomBorderColor(color, region, sheet)
            }

            Borders.LEFT -> {
                RegionUtil.setBorderLeft(style, region, sheet)
                RegionUtil.setLeftBorderColor(color, region, sheet)
            }

            Borders.RIGHT -> {
                RegionUtil.setBorderRight(style, region, sheet)
                RegionUtil.setRightBorderColor(color, region, sheet)
            }
        }
    }
}
//</editor-fold>
