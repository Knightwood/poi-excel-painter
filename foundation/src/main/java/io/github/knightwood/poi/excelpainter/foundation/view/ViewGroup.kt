package io.github.knightwood.poi.excelpainter.foundation.view

import io.github.knightwood.poi.excelpainter.foundation.canvas.Canvas
import io.github.knightwood.poi.excelpainter.foundation.model.Px
import io.github.knightwood.poi.excelpainter.foundation.model.px
import org.apache.poi.ss.util.CellAddress
import org.apache.poi.xssf.usermodel.XSSFSheet
import kotlin.getValue

abstract class ViewGroup : View() {
    private val _childs: MutableList<View> = mutableListOf()
    val childs: List<View> get() = _childs

    fun addView(view: View, lp: LayoutParams) {
        view.attachParent(this)
        view.setLayoutParams(lp)
        _childs.add(view)
    }

    fun addView(view: View) {
        view.attachParent(this)
        _childs.add(view)
    }

    fun addView(index: Int, view: View) {
        view.attachParent(this)
        _childs.add(index, view)
    }

    fun addView(index: Int, view: View, lp: ViewGroup.LayoutParams) {
        view.attachParent(this)
        view.setLayoutParams(lp)
        _childs.add(index, view)
    }

    override fun findViewById(id: String): View? {
        if (id == this.getId()) return this
        for (child in _childs) {
            if (child.getId() == id) {
                return child
            }
        }
        return null
    }

    protected fun measureChildren() {
        for (child in _childs) {
            child.onMeasure()
        }
    }

    override fun draw(sheet: XSSFSheet) {
        super.draw(sheet)
        for (view in this._childs) {
            view.draw(sheet)
        }
    }

    override fun Canvas.onDraw() {}
    override fun onLayout(pos: CellAddress) {
        throw NotImplementedError("onLayout not implemented")
    }

    /**
     * Layout params
     * 使用hashmap存储一个视图在父布局中的布局参数
     *
     * 每个ViewGroup的子类都要继承并实现ViewGroup.LayoutParams类，描述布局支持的布局参数。
     * 实现子类时需要：
     * 1. 添加一组布局参数调节方法将支持的参数放到attributes中
     * 2. 添加一组布局参数获取方法，从attributes中获取参数
     *
     * 每个视图类都有一个layoutParams变量，用于存储该视图在父布局支持的布局参数，比如指定视图在父布局中的外边距、id、款高度偏好等。
     * 父视图可以遍历子视图的layoutParams变量，从LayoutParams.attributes中获取每个子视图在父布局中的布局参数。
     *
     * 给视图设置布局参数时，需要调用视图的setLayoutParams方法或者applyLayoutParams。
     */
    open class LayoutParams {
        /**
         * The attributes of the LayoutParams.
         */
        val attributes: MutableMap<String, Any> = mutableMapOf()


        /**
         * Merges the attributes from the given LayoutParams into this LayoutParams.
         *
         * @param other
         */
        fun merge(other: LayoutParams) {
            this.attributes.putAll(other.attributes)
        }

        fun clear() {
            this.attributes.clear()
        }

        //<editor-fold desc="支持的基础布局属性">

        /**
         * set Margin of the view.
         *
         * @param left
         * @param top
         * @param right
         * @param bottom
         */
        fun margin(left: Px = 0.px, top: Px = 0.px, right: Px = 0.px, bottom: Px = 0.px) {
            attributes[AttrName.MARGIN] = Margin(left, top, right, bottom)
        }

        /**
         * Returns the margin
         *
         * @return the margin
         */
        fun getMargin(): Margin? {
            return attributes[AttrName.MARGIN] as? Margin
        }

        //</editor-fold>

        // 属性名称
        object AttrName {
            const val MARGIN = "margin"
        }
    }
}
