package io.github.knightwood.poi.excelpainter.foundation

import io.github.knightwood.poi.excelpainter.foundation.utils.getOrPutSheet
import org.apache.poi.xssf.usermodel.XSSFSheet
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.File
import java.io.FileInputStream

fun exampleFile(name: String = "example", action: XSSFSheet.() -> Unit) {
    val dir = File(System.getProperty("user.home"), "Desktop")
    val file = File(dir, "$name.xlsx")

    val xssfWorkbook: XSSFWorkbook =
        runCatching { XSSFWorkbook(FileInputStream(file)) }.getOrDefault(XSSFWorkbook())
    val sheet: XSSFSheet = xssfWorkbook.getOrPutSheet(0)
    action(sheet)
    file.outputStream().use { outputStream ->
        xssfWorkbook.write(outputStream)
    }
    xssfWorkbook.close()
}

