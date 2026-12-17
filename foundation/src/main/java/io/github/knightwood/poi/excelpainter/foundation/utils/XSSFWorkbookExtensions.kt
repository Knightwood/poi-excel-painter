package io.github.knightwood.poi.excelpainter.foundation.utils

import org.apache.poi.xssf.usermodel.XSSFSheet
import org.apache.poi.xssf.usermodel.XSSFWorkbook


fun XSSFWorkbook.getOrPutSheet(name: String): XSSFSheet {
    val xssfWorkbook = this
    var sheet: XSSFSheet? = xssfWorkbook.getSheet(name)
    if (sheet == null) {
        sheet = xssfWorkbook.createSheet(name)
    }
    return sheet
}

fun XSSFWorkbook.getOrPutSheet(index: Int): XSSFSheet {
    val xssfWorkbook = this
    var sheet: XSSFSheet? = xssfWorkbook.getSheet("sheet${index + 1}")
    if (sheet == null) {
        sheet = xssfWorkbook.createSheet("sheet${index + 1}")
    }
    return sheet
}
