package io.github.knightwood.poi.excelpainter.foundation.view

import io.github.knightwood.poi.excelpainter.foundation.canvas.Canvas
import io.github.knightwood.poi.excelpainter.foundation.model.Px

class Spacer(
    size: View.Size,
) : View() {

    constructor(width: Px, height: Px) : this(View.Size(width, height))

    init {
        setMeasuredSize(size)
    }

    override fun onMeasure() {

    }

    override fun Canvas.onDraw() {

    }
}
