package io.github.knightwood.poi.excelpainter.foundation.model

import io.github.knightwood.poi.excelpainter.foundation.utils.XSSFCellStyleCache
import org.apache.poi.xssf.usermodel.XSSFSheet
import org.apache.poi.xssf.usermodel.XSSFWorkbook

//<editor-fold desc="XSSFWorkbook资源">

/**
 * 缓存、提供与某个XSSFWorkbook关联的资源
 */
interface IXSSFWorkbookResProvider {
    val xssfWorkbook: XSSFWorkbook

    fun provideXssfWorkbook(xssfWorkbook: XSSFWorkbook): IXSSFWorkbookResProvider

    /**
     * 注册一个sheet到资源缓存管理,
     * 此方法还肩负着在没有任何地方调用[provideXssfWorkbook]时提供[xssfWorkbook]的作用
     *
     * @param sheet
     * @return the xssfworkbook res provider
     */
    fun register(sheet: XSSFSheet): IXSSFWorkbookResProvider

    fun getStyleCache(): XSSFCellStyleCache
}

class XSSFWorkbookResProviderImpl : IXSSFWorkbookResProvider {
    val xssfSheets: MutableMap<String, XSSFSheet> = mutableMapOf()
    private var _xssfWorkbook: XSSFWorkbook? = null
    override val xssfWorkbook: XSSFWorkbook
        get() {
            return _xssfWorkbook
                ?: xssfSheets.values.firstOrNull()?.workbook
                ?: throw IllegalStateException("no one call IXSSFWorkbookResProvider.register(), so XSSFWorkbook is null")
        }
    val xSSFCellStyleCache: XSSFCellStyleCache = XSSFCellStyleCache { xssfWorkbook }

    override fun provideXssfWorkbook(xssfWorkbook: XSSFWorkbook): IXSSFWorkbookResProvider {
        _xssfWorkbook = xssfWorkbook
        return this
    }

    override fun register(sheet: XSSFSheet): IXSSFWorkbookResProvider {
        xssfSheets[sheet.sheetName] = sheet
        return this
    }

    override fun getStyleCache(): XSSFCellStyleCache {
        return xSSFCellStyleCache
    }

}

//</editor-fold>
