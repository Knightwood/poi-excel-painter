package io.github.knightwood.poi.excelpainter.foundation.model

/**
 * Px
 * 1px = 1单元格
 *
 * @constructor Creates a new Px
 * @property value
 */
@JvmInline
value class Px(val value: Int)

val Int.px get() = Px(this)
