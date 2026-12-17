package io.github.knightwood.poi.excelpainter.foundation.view

import org.apache.poi.ss.util.CellAddress

class FrameLayout : ViewGroup() {

    override fun onMeasure() {
        measureChildren()
        var width = 0
        var height = 0
        for (child in childs) {
            width = maxOf(width, child.size.width)
            height = maxOf(height, child.size.height)
        }
        setMeasuredSize(Size(width, height))
    }

    override fun onLayout(pos: CellAddress) {
        for (child in childs) {
            child.onLayout(pos)
        }
    }

    class LayoutParams : ViewGroup.LayoutParams() {
        companion object {
            operator fun invoke(action: FrameLayout.LayoutParams.() -> Unit): FrameLayout.LayoutParams {
                return FrameLayout.LayoutParams().apply(action)
            }
        }
    }
}
