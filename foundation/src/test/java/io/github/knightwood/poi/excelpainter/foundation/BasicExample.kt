package io.github.knightwood.poi.excelpainter.foundation

import io.github.knightwood.poi.excelpainter.foundation.canvas.Canvas
import io.github.knightwood.poi.excelpainter.foundation.view.LinearLayout
import io.github.knightwood.poi.excelpainter.foundation.view.View
import io.github.knightwood.poi.excelpainter.foundation.model.px
import io.github.knightwood.poi.excelpainter.foundation.view.Spacer
import org.apache.poi.ss.util.CellAddress

class BasicExample {
    val rootContainer = LinearLayout(
        LinearLayout.Orientation.VERTICAL,
        1.px,
    )

    class CustomView : View() {
        override fun onMeasure() {
            setMeasuredSize(3, 5)
        }

        override fun Canvas.onDraw() {
            write("Hello")
            move(1, 1)
            write("Hello")
            move(3, -1)
            write("Hello")
        }
    }


    fun run() {
        exampleFile {
            rootContainer.addView(CustomView(), LinearLayout.LayoutParams {
                margin(1.px, 2.px)
            })
            rootContainer.addView(CustomView())
            rootContainer.addView(Spacer(1.px, 2.px))
            rootContainer.addView(CustomView())
            rootContainer.onMeasure()
            rootContainer.onLayout(CellAddress(0, 0))
            rootContainer.draw(this)
        }
    }
}

fun main() {
    BasicExample().run()
}
