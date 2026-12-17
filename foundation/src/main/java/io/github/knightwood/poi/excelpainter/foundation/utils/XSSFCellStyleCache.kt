package io.github.knightwood.poi.excelpainter.foundation.utils

import org.apache.poi.ss.usermodel.BorderStyle
import org.apache.poi.ss.usermodel.FillPatternType
import org.apache.poi.ss.usermodel.HorizontalAlignment
import org.apache.poi.ss.usermodel.IndexedColors
import org.apache.poi.ss.usermodel.VerticalAlignment
import org.apache.poi.xssf.usermodel.DefaultIndexedColorMap
import org.apache.poi.xssf.usermodel.XSSFCellStyle
import org.apache.poi.xssf.usermodel.XSSFColor
import org.apache.poi.xssf.usermodel.XSSFFont
import org.apache.poi.xssf.usermodel.XSSFSheet
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.util.HashMap

/* ---------- 不可变规格对象，作为缓存 key ---------- */

/** 颜色：支持索引色（IndexedColors）与 RGB/ARGB 十六进制字符串 */
sealed interface ColorSpec {
    data class Indexed(val index: Short) : ColorSpec {
        constructor(colors: IndexedColors) : this(colors.index)
    }

    data class Rgb(val argb: String) : ColorSpec {
        init {
            val len = argb.removePrefix("#").length
            require(len == 6 || len == 8) { "ARG 必须为 RRGGBB 或 AARRGGBB，当前=$argb" }
        }
    }
}

/** 字体规格 */
data class FontSpec(
    val fontName: String? = null,
    val fontSize: Short? = null,          // 磅值，如 11
    val bold: Boolean = false,
    val italic: Boolean = false,
    val underline: Byte = 0,              // Font.U_NONE=0, U_SINGLE=1 ...
    val strikeout: Boolean = false,
    val color: ColorSpec? = null,
    val charset: Int? = null,
    val typeOffset: Short? = null,        // Font.SS_NONE / SUPERSCRIPT / SUBSCRIPT
)

/** 单元格样式规格 */
data class StyleSpec(
    val font: FontSpec? = null,
    // 填充
    val fillPattern: FillPatternType = FillPatternType.NO_FILL,
    val fillForegroundColor: ColorSpec? = null,
    val fillBackgroundColor: ColorSpec? = null,
    // 对齐
    val horizontalAlignment: HorizontalAlignment = HorizontalAlignment.GENERAL,
    val verticalAlignment: VerticalAlignment = VerticalAlignment.BOTTOM,
    val wrapText: Boolean = false,
    val indent: Short = 0,
    val rotation: Short = 0,
    val shrinkToFit: Boolean = false,
    // 边框
    val borderTop: BorderStyle = BorderStyle.NONE,
    val borderBottom: BorderStyle = BorderStyle.NONE,
    val borderLeft: BorderStyle = BorderStyle.NONE,
    val borderRight: BorderStyle = BorderStyle.NONE,
    val topBorderColor: ColorSpec? = null,
    val bottomBorderColor: ColorSpec? = null,
    val leftBorderColor: ColorSpec? = null,
    val rightBorderColor: ColorSpec? = null,
    // 数字格式
    val dataFormat: String? = null,
    // 其它
    val locked: Boolean = true,
    val hidden: Boolean = false,
    val quotePrefixed: Boolean = false,
)

/* ---------- 缓存器 ---------- */

/**
 * XSSFCellStyle 缓存器。
 *
 * 使用约定：
 *  - 返回的 XSSFCellStyle 是共享对象，**不要再修改它的属性**，否则会污染缓存；
 *  - 本类不做线程安全保证，因为 XSSFWorkbook 本身非线程安全，请单线程使用；
 *  - 模板中已有样式不会与缓存自动去重（无法反推 key），仅对本缓存器创建出的样式生效。
 *
 * 使用方式：
 * ```
 * val workbook = XSSFWorkbook()
 * val cache = XSSFCellStyleCache(workbook)
 * val sheet = workbook.createSheet("data")
 *
 * // 1) 定义表头样式
 * val headerStyle = cache.getOrCreate(
 *     StyleSpec(
 *         font = FontSpec(
 *             fontName = "微软雅黑",
 *             fontSize = 11,
 *             bold = true,
 *             color = ColorSpec.Indexed(IndexedColors.WHITE),
 *         ),
 *         fillPattern = FillPatternType.SOLID_FOREGROUND,
 *         fillForegroundColor = ColorSpec.Rgb("FF1F4E78"),   // 深蓝底
 *         horizontalAlignment = HorizontalAlignment.CENTER,
 *         verticalAlignment = VerticalAlignment.CENTER,
 *         borderBottom = BorderStyle.THIN,
 *         borderBottomColor = ColorSpec.Rgb("FFBFBFBF"),
 *     )
 * )
 *
 * // 2) 定义正文样式
 * val bodyStyle = cache.getOrCreate(
 *     StyleSpec(
 *         font = FontSpec(fontName = "微软雅黑", fontSize = 10),
 *         verticalAlignment = VerticalAlignment.CENTER,
 *         borderBottom = BorderStyle.HAIR,
 *         borderBottomColor = ColorSpec.Rgb("FFD9D9D9"),
 *         wrapText = true,
 *     )
 * )
 *
 * // 3) 定义金额格式样式
 * val moneyStyle = cache.getOrCreate(
 *     StyleSpec(
 *         font = FontSpec(fontName = "微软雅黑", fontSize = 10),
 *         horizontalAlignment = HorizontalAlignment.RIGHT,
 *         dataFormat = "#,##0.00",
 *     )
 * )
 *
 * // 4) 大规模写入——样式对象全程复用
 * val header = sheet.createRow(0)
 * for (c in 0..19) {
 *     header.createCell(c).apply {
 *         cellStyle = headerStyle
 *         setCellValue("列$c")
 *     }
 * }
 * for (r in 1..100_000) {
 *     val row = sheet.createRow(r)
 *     for (c in 0..19) {
 *         row.createCell(c).apply {
 *             cellStyle = if (c == 19) moneyStyle else bodyStyle
 *             setCellValue(r * (c + 1) / 100.0)
 *         }
 *     }
 * }
 *
 * println("styles=${cache.cachedStyleCount}, fonts=${cache.cachedFontCount}, hits=${cache.hits}, misses=${cache.misses}")
 * workbook.write(FileOutputStream("out.xlsx"))
 * ```
 */
class XSSFCellStyleCache(
    workbookProvider: () -> XSSFWorkbook,
) {
    constructor(xssfSheet: XSSFSheet) : this({ xssfSheet.workbook })

    private val workbook: XSSFWorkbook = workbookProvider()

    private val fontCache = HashMap<FontSpec, XSSFFont>(64)
    private val styleCache = HashMap<StyleSpec, XSSFCellStyle>(128)
    private val formatCache = HashMap<String, Short>(16)

    private val dataFormat = workbook.createDataFormat()
    private val indexedColorMap = DefaultIndexedColorMap()

    /** 命中统计，便于观察去重效果 */
    var hits: Long = 0L
        private set
    var misses: Long = 0L
        private set

    val cachedStyleCount: Int get() = styleCache.size
    val cachedFontCount: Int get() = fontCache.size

    /** 主入口：按规格获取（或创建）样式 */
    fun getOrCreate(spec: StyleSpec): XSSFCellStyle {
        styleCache[spec]?.let {
            hits++
            return it
        }
        misses++
        val style = buildStyle(spec)
        styleCache[spec] = style
        return style
    }

    /** 便捷重载：仅指定字体 */
    fun getOrCreate(font: FontSpec): XSSFCellStyle = getOrCreate(StyleSpec(font = font))

    /* ---------- 内部构造 ---------- */

    private fun getOrCreateFont(spec: FontSpec): XSSFFont =
        fontCache.getOrPut(spec) { buildFont(spec) }

    private fun buildFont(spec: FontSpec): XSSFFont = workbook.createFont().apply {
        spec.fontName?.let { fontName = it }
        spec.fontSize?.let { fontHeightInPoints = it }
        if (spec.bold) bold = true
        if (spec.italic) italic = true
        if (spec.underline != 0.toByte()) underline = spec.underline
        if (spec.strikeout) strikeout = true
        spec.charset?.let { setCharSet(it) }
        spec.typeOffset?.let { typeOffset = it }
        applyColor(spec.color, { setColor(it) }, { setColor(it) })
    }

    private fun buildStyle(spec: StyleSpec): XSSFCellStyle = workbook.createCellStyle().apply {
        spec.font?.let { this.setFont(getOrCreateFont(it)) }

        fillPattern = spec.fillPattern
        applyColor(spec.fillForegroundColor, { setFillForegroundColor(it) }, { setFillForegroundColor(it) })
        applyColor(spec.fillBackgroundColor, { setFillBackgroundColor(it) }, { setFillBackgroundColor(it) })

        alignment = spec.horizontalAlignment
        verticalAlignment = spec.verticalAlignment
        wrapText = spec.wrapText
        indention = spec.indent
        rotation = spec.rotation
        shrinkToFit = spec.shrinkToFit

        borderTop = spec.borderTop
        borderBottom = spec.borderBottom
        borderLeft = spec.borderLeft
        borderRight = spec.borderRight
        applyColor(spec.topBorderColor, { setTopBorderColor(it) }, { setTopBorderColor(it) })
        applyColor(spec.bottomBorderColor, { setBottomBorderColor(it) }, { setBottomBorderColor(it) })
        applyColor(spec.leftBorderColor, { setLeftBorderColor(it) }, { setLeftBorderColor(it) })
        applyColor(spec.rightBorderColor, { setRightBorderColor(it) }, { setRightBorderColor(it) })

        spec.dataFormat?.let { setDataFormat(getOrCreateFormat(it)) }

        locked = spec.locked
        hidden = spec.hidden
        quotePrefixed = spec.quotePrefixed
    }

    private fun getOrCreateFormat(format: String): Short =
        formatCache.getOrPut(format) { dataFormat.getFormat(format) }

    /** 统一分派索引色 / RGB 色的 setter */
    private inline fun applyColor(
        color: ColorSpec?,
        indexedSetter: (Short) -> Unit,
        rgbSetter: (XSSFColor) -> Unit,
    ) {
        if (color == null) return
        when (color) {
            is ColorSpec.Indexed -> indexedSetter(color.index)
            is ColorSpec.Rgb -> rgbSetter(parseRgb(color.argb))
        }
    }

    private fun parseRgb(argb: String): XSSFColor {
        val hex = argb.removePrefix("#")
        val bytes = when (hex.length) {
            6 -> ByteArray(3) { hex.substring(it * 2, it * 2 + 2).toInt(16).toByte() }
            8 -> ByteArray(4) { hex.substring(it * 2, it * 2 + 2).toInt(16).toByte() }
            else -> throw IllegalArgumentException("非法颜色: $argb")
        }
        return XSSFColor(bytes, indexedColorMap)
    }
}
