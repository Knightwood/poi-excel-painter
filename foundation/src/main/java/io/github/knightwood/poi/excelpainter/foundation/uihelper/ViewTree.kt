package io.github.knightwood.poi.excelpainter.foundation.uihelper

import io.github.knightwood.poi.excelpainter.foundation.canvas.Canvas
import io.github.knightwood.poi.excelpainter.foundation.model.Px
import io.github.knightwood.poi.excelpainter.foundation.model.px
import io.github.knightwood.poi.excelpainter.foundation.view.FrameLayout
import io.github.knightwood.poi.excelpainter.foundation.view.LinearLayout
import io.github.knightwood.poi.excelpainter.foundation.view.View
import io.github.knightwood.poi.excelpainter.foundation.view.ViewGroup
import org.apache.poi.ss.util.CellAddress
import org.apache.poi.xssf.usermodel.XSSFSheet

class ViewTree(
    val sheet: XSSFSheet,
    val root: ViewTreeNode = ViewTreeNode(),
) {
    fun drawAt(
        start: CellAddress,
    ) {
        root.root.apply {
            this.onMeasure()
            this.onLayout(start)
            this.draw(sheet)
        }
    }
}

class ViewTreeNode(
    val root: ViewGroup = FrameLayout(),
)

/**
 * Row on the receiver [ViewTreeNode]
 *
 * 接收者 [ViewTreeNode] 是ViewTree的一个节点，其持有一个用于容纳子视图的 [ViewGroup]，
 * 此方法向 @receiver [ViewTreeNode.root] 添加一个横向排列子视图的[LinearLayout]，使其成为 @receiver [ViewTreeNode.root] 的子视图
 * 并以这个新添加的视图生成一个新的[ViewTreeNode]节点作用于 @param block，block中又可以调用[row]或[column]，向block传递的[ViewTreeNode]添加新的子视图，
 * 以此构建一颗多叉视图树（[ViewTreeNode.root]最终构成一棵树）
 *
 * @param gap the gap between views
 * @param id the id of the view
 * @param block the block to add view for the linear layout
 * @receiver the view node
 * @return the linear layout
 */
fun ViewTreeNode.row(
    gap: Px = 0.px,
    id: String? = null,
    block: ViewTreeNode.() -> Unit,
): LinearLayout {
    val view = LinearLayout(orientation = LinearLayout.Orientation.HORIZONTAL, gap = gap)
    view.setId(id)
    root.addView(view)
    ViewTreeNode(view).apply(block)
    return view
}

fun ViewTreeNode.column(
    gap: Px = 0.px,
    id: String? = null,
    block: ViewTreeNode.() -> Unit,
): LinearLayout {
    val view = LinearLayout(orientation = LinearLayout.Orientation.VERTICAL, gap = gap)
    view.setId(id)
    root.addView(view)
    ViewTreeNode(view).apply(block)
    return view
}

fun ViewTreeNode.canvas(
    requireSize: View.Size,
    id: String? = null,
    block: Canvas.() -> Unit,
): View {
    val view = object : View() {
        override fun onMeasure() {
            setMeasuredSize(requireSize.width, requireSize.height)
        }

        override fun Canvas.onDraw() {
            block()
        }
    }
    view.setId(id)
    root.addView(view)
    return view
}

/**
 * Converts the receiver [XSSFSheet] to a [ViewTree]
 *
 * @param block
 * @receiver
 * @return 返回一个包含了[FrameLayout]的View Tree根节点
 */
fun XSSFSheet.asViewTree(
    block: ViewTreeNode.() -> Unit,
): ViewTree {
    return ViewTree(this).also {
        it.root.apply(block)
    }
}

