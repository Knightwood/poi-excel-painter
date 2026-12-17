package io.github.knightwood.poi.excelpainter.foundation.view

import io.github.knightwood.poi.excelpainter.foundation.canvas.Canvas
import io.github.knightwood.poi.excelpainter.foundation.model.IXSSFWorkbookResProvider
import io.github.knightwood.poi.excelpainter.foundation.model.Px
import io.github.knightwood.poi.excelpainter.foundation.model.XSSFWorkbookResProviderImpl
import org.apache.poi.ss.util.CellAddress
import org.apache.poi.xssf.usermodel.XSSFSheet
import java.util.UUID

abstract class View {
    /**
     * 视图左上角位置
     */
    var position: CellAddress = CellAddress(0, 0)
        private set

    /**
     * 视图右下角位置
     */
    val rbPosition by lazy {
        if (!isMeasured) throw IllegalStateException("size is not initialized")
        CellAddress(position.row + size.height, position.column + size.width)
    }

    /**
     * 视图宽高 -不带外边距尺寸
     */
    lateinit var size: Size
        private set
    val isMeasured get() = ::size.isInitialized

    /**
     * 视图id
     */
    private var mID: String? = null

    var mParent: ViewGroup? = null
        private set

    /**
     * 根视图
     * 如果根视图为null，说明当前是无主的View
     */
    val root: ViewGroup? by lazy {
        (findRootViewGroup() ?: (this as? ViewGroup))
    }

    /**
     * 布局参数
     */
    private var mLayoutParams: ViewGroup.LayoutParams? = null

    /**
     * 获取视图id
     */
    fun getId(): String {
        if (mID == null) {
            setId(UUID.randomUUID().toString())
        }
        return mID ?: throw IllegalStateException("View ID is not set")
    }

    fun setId(id: String?) {
        if (id == null) return
        this.mID = id
    }

    private fun findRootViewGroup(): ViewGroup? {
        var parent = mParent
        while (parent != null) {
            parent = parent.mParent
        }
        return parent
    }

    /**
     * Res cache provider
     * 用于缓存和提供与当前XSSFWorkbook、所有XSSFSheet关联的资源
     *
     * 获取最顶层的根视图持有的实例，如果当前视图是根视图，则返回当前实例
     */
    protected var _resCacheProvider: IXSSFWorkbookResProvider? = null
        private set
        get() {
            return root?._resCacheProvider ?: let {
                if (field == null) {
                    field = XSSFWorkbookResProviderImpl()
                }
                field
            }
        }
    val resCacheProvider get() = _resCacheProvider!!
    internal fun attachParent(parent: ViewGroup) {
        this.mParent = parent
    }


    fun setLayoutParams(params: ViewGroup.LayoutParams) {
        val lp = this.mLayoutParams
        if (lp == null) {
            this.mLayoutParams = params
        } else {
            lp.clear()
            lp.merge(params)
        }
    }

    fun mergeLayoutParams(params: ViewGroup.LayoutParams) {
        val lp = this.mLayoutParams
        if (lp == null) {
            this.mLayoutParams = params
        } else {
            lp.merge(params)
        }
    }

    fun getLayoutParams(): ViewGroup.LayoutParams? {
        return this.mLayoutParams
    }


    protected fun setMeasuredSize(width: Int, height: Int) {
        this.size = View.Size(width, height)
    }

    protected fun setMeasuredSize(width: Px, height: Px) {
        this.size = View.Size(width, height)
    }

    protected fun setMeasuredSize(size: View.Size) {
        this.size = size
    }

    protected fun setLeftTopPosition(x: Int, y: Int) {
        this.position = CellAddress(x, y)
    }

    protected fun setLeftTopPosition(address: CellAddress) {
        this.position = address
    }

    //<editor-fold desc="视图核心方法">
    open fun findViewById(id: String): View? {
        return null
    }

    open fun draw(sheet: XSSFSheet) {
        Canvas(this, sheet).onDraw()
    }

    /**
     * 测量视图大小，必须调用[setMeasuredSize]方法设置视图尺寸
     */
    abstract fun onMeasure()

    abstract fun Canvas.onDraw()

    open fun onLayout(pos: CellAddress) {
        setLeftTopPosition(pos)
    }

    //</editor-fold>

    //<editor-fold desc="内部类">
    /**
     * Size
     * @property width 单元格数量
     * @property height 单元格数量
     */
    class Size(
        val width: Int,
        val height: Int,
    ) {

        init {
            require(width >= 0) { "width must be greater than or equal to 0" }
            require(height >= 0) { "height must be greater than or equal to 0" }
        }

        fun appendMargin(margin: View.Margin): Size {
            return Size(
                width = width + margin.l.value + margin.r.value,
                height = height + margin.t.value + margin.b.value
            )
        }

        fun reduceMargin(margin: View.Margin): Size {
            return Size(
                width = width - margin.l.value - margin.r.value,
                height = height - margin.t.value - margin.b.value
            )
        }

        fun isEmpty() = width == 0 || height == 0
        override fun toString(): String {
            return "Size(width=$width, height=$height)"
        }

        companion object {
            operator fun invoke(width: Px, height: Px) = Size(width.value, height.value)
        }
    }

    data class Margin(
        val l: Px,
        val t: Px,
        val r: Px,
        val b: Px,
    ) {
        init {
            require(l.value >= 0 && t.value >= 0 && r.value >= 0 && b.value >= 0) { "Margin values must be greater than or equal to 0" }
        }

        fun getLeft(): Int = l.value
        fun getTop(): Int = t.value
        fun getRight(): Int = r.value
        fun getBottom(): Int = b.value

        companion object {
            val empty =
                View.Margin(Px(0), Px(0), Px(0), Px(0))
        }
    }
    //</editor-fold>
}
