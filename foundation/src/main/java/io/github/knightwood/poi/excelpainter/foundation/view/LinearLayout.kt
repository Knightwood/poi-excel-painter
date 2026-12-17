package io.github.knightwood.poi.excelpainter.foundation.view

import com.github.knightwood.slf4j.kotlin.logFor
import io.github.knightwood.poi.excelpainter.foundation.model.Px
import io.github.knightwood.poi.excelpainter.foundation.model.px
import io.github.knightwood.poi.excelpainter.foundation.utils.move
import org.apache.poi.ss.util.CellAddress

/**
 * Linear layout for arranging child views in a single line (either horizontally or vertically).
 *
 * @constructor Creates a new LinearLayout
 * @property orientation The orientation of the layout (horizontal or vertical).
 * @property gap The gap between child views.
 */
class LinearLayout(
    val orientation: LinearLayout.Orientation,
    val gap: Px = 0.px,
) : ViewGroup() {
    private val logger = logFor("LinearLayout")

    enum class Orientation {
        HORIZONTAL,
        VERTICAL
    }

    /**
     * On measure
     * View的size不包含它自身的margin
     * ViewGroup的size根据布局方式不仅包含子视图的size，还包含子视图的margin
     */
    override fun onMeasure() {
        measureChildren()
        var width = 0
        var height = 0

        when (orientation) {
            Orientation.HORIZONTAL -> {
                // Measure children horizontally
                childs.forEach { child ->
                    val margin = child.getLayoutParams()?.getMargin()
                    val childSize = margin?.let { child.size.appendMargin(it) } ?: child.size
                    width += childSize.width
                    height = maxOf(height, childSize.height)
                }
                width += (gap.value * (childs.size - 1)).coerceAtLeast(0)
            }

            Orientation.VERTICAL -> {
                // Measure children vertically
                childs.forEach { child ->
                    val margin = child.getLayoutParams()?.getMargin()
                    val childSize = margin?.let { child.size.appendMargin(it) } ?: child.size
                    height += childSize.height
                    width = maxOf(width, childSize.width)
                }
                height += (gap.value * (childs.size - 1)).coerceAtLeast(0)
            }
        }
        setMeasuredSize(width, height)
    }

    /**
     * excel工作簿左上角为原点(0,0)，向右X轴，正向增大; 向下Y轴，正向增大; 所有视图都从原点向X，Y轴增大方向绘制。
     *
     * 每个视图都有可能设置margin，layout布局时会把子视图margin当作子视图的一部分，因此：
     * 1. 每个子视图的布局宽高等于自身实际宽高 + 自身margin尺寸
     * 2. 布局时按照子视图布局宽高计算每个视图的布局位置（子视图左上角布局坐标，偏移margin距离后得到真实绘制位置）
     * 2. 下一个子视图的布局位置 = 当前子视图布局位置 + 当前子视图布局宽度或高度
     * 3. 当前子视图真实绘制位置 = 当前子视图布局位置 偏移 当前子视图的margin距离
     * 4. layout函数传入的坐标对于View都是真实绘制位置; 对于ViewGroup都是开始布局位置（不偏移margin距离）
     *
     * @param pos 在布局位置上偏移margin距离后的视图真实绘制位置。
     */
    override fun onLayout(pos: CellAddress) {
        // 下一个子视图的布局位置，这个位置不一定是子视图的真实绘制位置：
        // 子视图有margin时，真实绘制位置要在此位置基础上向下或向右偏移margin距离
        // 子视图无margin时，真实绘制位置就是nextViewPos
        this.setLeftTopPosition(pos)
        var nextViewPos = this.position
        when (orientation) {
            Orientation.HORIZONTAL -> {
                childs.forEach { child ->
                    logger.debug("Layout child: {}, position: {}", child.getId(), nextViewPos)
                    child.getLayoutParams()?.getMargin()?.let { margin ->
                        // 给子视图设置去除了margin后的真实绘制位置
                        child.onLayout(nextViewPos.move(margin.getTop(), margin.getLeft()))
                        // 计算下一个子视图布局位置
                        // 当前子视图有设置margin，下一个子视图的布局位置使当前视图布局位置向右偏移当前视图带margin的宽度
                        val childWithMarginViewSize = child.size.appendMargin(margin)
                        nextViewPos = CellAddress(
                            nextViewPos.row,
                            nextViewPos.column + childWithMarginViewSize.width + gap.value
                        )
                    } ?: let {
                        // 如果当前子视图没有设置margin，nextViewPos就是下一个子视图的布局位置
                        child.onLayout(nextViewPos)
                        nextViewPos = CellAddress(
                            nextViewPos.row,
                            nextViewPos.column + child.size.width + gap.value
                        )
                    }
                }
            }

            Orientation.VERTICAL -> {
                childs.forEach { child ->
                    logger.debug("Layout child: {}, position: {}", child.getId(), nextViewPos)
                    child.getLayoutParams()?.getMargin()?.let { margin ->
                        // 给子视图设置去除了margin后的真实绘制位置
                        child.onLayout(nextViewPos.move(margin.getTop(), margin.getLeft()))
                        // 计算下一个子视图布局位置
                        // 当前子视图有设置margin，下一个子视图的布局位置使当前视图布局位置向下偏移当前视图带margin的高度
                        val childWithMarginViewSize = child.size.appendMargin(margin)
                        nextViewPos = CellAddress(
                            nextViewPos.row + childWithMarginViewSize.height + gap.value,
                            nextViewPos.column
                        )
                    } ?: let {
                        // 如果当前子视图没有设置margin，nextViewPos就是下一个子视图的布局位置
                        child.onLayout(nextViewPos)
                        nextViewPos = CellAddress(
                            nextViewPos.row + child.size.height + gap.value,
                            nextViewPos.column
                        )
                    }
                }
            }
        }
    }

    class LayoutParams : ViewGroup.LayoutParams() {
        companion object {
            operator fun invoke(action: LinearLayout.LayoutParams.() -> Unit): LinearLayout.LayoutParams {
                return LinearLayout.LayoutParams().apply(action)
            }
        }
    }
}
