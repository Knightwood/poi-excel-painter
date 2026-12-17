package io.github.knightwood.poi.excelpainter.foundation

import com.github.knightwood.slf4j.kotlin.logFor
import io.github.knightwood.poi.excelpainter.foundation.model.px
import io.github.knightwood.poi.excelpainter.foundation.uihelper.asViewTree
import io.github.knightwood.poi.excelpainter.foundation.uihelper.canvas
import io.github.knightwood.poi.excelpainter.foundation.uihelper.column
import io.github.knightwood.poi.excelpainter.foundation.uihelper.row
import io.github.knightwood.poi.excelpainter.foundation.view.View
import org.apache.poi.ss.util.CellAddress

private val logger = logFor("DataDrawExample")
fun main() {
    exampleFile("DataDrawerExample") {
        this.asViewTree {
            column {
                row(id = "row1") {
                    repeat(5) {
                        canvas(requireSize = View.Size(1.px, 1.px), id = "row1-canvas:$it") {
                            write("Hello,$it")
                        }
                    }
                }
                row(id = "row2") {
                    repeat(2) {
                        canvas(requireSize = View.Size(1.px, 1.px), id = "row2-canvas:$it") {
                            write("world$it")
                        }
                    }
                }
                canvas(id = "row3-canvas", requireSize = View.Size(5.px, 5.px)) {
                    for (i in 0 until 5) {
                        write("ijk,$i")
                        move(1, 1)
                    }
                }
            }
        }.drawAt(CellAddress(0, 0))
    }
}
