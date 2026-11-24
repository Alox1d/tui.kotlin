package tui.kotlin.core.component

import tui.kotlin.Arrangement
import tui.kotlin.Offset
import tui.kotlin.RawContent
import tui.kotlin.exception.BorderException
import tui.kotlin.control.Cursor
import tui.kotlin.style.CharStyle
import tui.kotlin.Color

internal class Border(

    val charBorder: Char,

    val charHorizontal: Char,

    val charVertical: Char,

    val charTopLeft: Char,

    val charTopRight: Char,

    val charBottomLeft: Char,

    val charBottomRight: Char,

    val fgColor: Color,

    val bgColor: Color,

    val dimension: Pair<Int, Int>
) {

    private val cursorNav = Cursor

    fun buildBorder(arrangement: Arrangement): RawContent {

        val charStyle = CharStyle()

        return RawContent().apply {
            charStyle.apply {
                add(fgColor(fgColor))
                add(bgColor(bgColor))
            }
            when (arrangement) {

                Arrangement.FULL -> {
                    add(buildBorderLine())
                    add(addLeftSide())
                    add(addRightSide())
                }

                Arrangement.VERTICAL -> {
                    add(buildVerticalLine())
                    add(addLeftSide())
                    add(addRightSide())
                }

                Arrangement.HORIZONTAL -> {
                    add(buildHorizontalLine())
                    add(addTopSide())
                    add(addBottomSide())
                }

                Arrangement.RIGHT -> {
                    add(buildRightLine())
                    add(addRightSide())
                }

                Arrangement.LEFT -> {
                    add(buildLeftLine())
                    add(addLeftSide())
                }

                Arrangement.TOP -> {
                    add(buildTopLine())
                    add(addTopSide())
                }

                Arrangement.BOTTOM -> {
                    add(buildBottomLine())
                    add(addBottomSide())
                }

                else -> throw BorderException("apalah coba")
            }
            add(charStyle.resetStyle())
        }
    }

/**
 * border builder method
 */
    private fun buildBorderLine(): RawContent {
        return RawContent().apply {
            add(buildHorizontalLine().content)
            add(buildVerticalLine().content)
        }
    }

    private fun buildHorizontalLine(): RawContent {

        val horizontalLine = charHorizontal.toString().repeat(dimension.second)

        return RawContent().apply {
            add(cursorNav.moveTo(Offset(1, 1)))
            add(horizontalLine)
            add(cursorNav.moveTo(Offset(dimension.first, 1)))
            add(horizontalLine)
        }
    }

    private fun buildTopLine(): RawContent {

        val horizontalLine = charHorizontal.toString().repeat(dimension.second)

        return RawContent().apply {
            add(cursorNav.moveTo(Offset(1, 1)))
            add(horizontalLine)
        }
    }

    private fun buildBottomLine(): RawContent {

        val horizontalLine = charHorizontal.toString().repeat(dimension.second)

        return RawContent().apply {
            add(cursorNav.moveTo(Offset(dimension.first, 1)))
            add(horizontalLine)
        }
    }

    private fun buildVerticalLine(): RawContent {

        val rawContent = RawContent()

        return try {
            var tmpRowsLoc = dimension.first
            do {
                rawContent.apply {
                    cursorNav.apply {
                        add(moveTo(Offset(tmpRowsLoc, 1)).plus(charVertical))
                        add(moveTo(Offset(tmpRowsLoc, dimension.second)).plus(charVertical))
                    }
                }
                tmpRowsLoc--
            } while (!tmpRowsLoc.equals(0))
            rawContent
        } catch (exception: BorderException) {
            println("")
            throw exception
        }
    }

    private fun buildLeftLine(): RawContent {

        val rawContent = RawContent()

        return try {
            var tmpRowsLoc = dimension.first
            do {
                rawContent.add(
                    cursorNav.moveTo(Offset(tmpRowsLoc, 1)).plus(charVertical)
                )
                tmpRowsLoc--
            } while (!tmpRowsLoc.equals(0))
            rawContent
        } catch (exception: BorderException) {
            println("")
            throw exception
        }
    }

    private fun buildRightLine(): RawContent {

        val rawContent = RawContent()

        return try {
            var tmpRowsLoc = dimension.first
            do {
                rawContent.add(
                    cursorNav.moveTo(Offset(tmpRowsLoc, dimension.second)).plus(charVertical)
                )
                tmpRowsLoc--
            } while (!tmpRowsLoc.equals(0))
            rawContent
        } catch (exception: BorderException) {
            println("")
            throw exception
        }
    }

/**
 * side char border
 */
    private fun addLeftSide(): RawContent {
        return RawContent().apply {
            add(cursorNav.moveTo(Offset(1, 1)))
            add(charTopLeft)
            add(cursorNav.moveTo(Offset(dimension.first, 1)))
            add(charBottomLeft)
        }
    }

    private fun addRightSide(): RawContent {
        return RawContent().apply {
            add(cursorNav.moveTo(Offset(1, dimension.second)))
            add(charTopRight)
            add(cursorNav.moveTo(Offset(dimension.first, dimension.second)))
            add(charBottomRight)
        }
    }

    private fun addTopSide(): RawContent {
        return RawContent().apply {
            add(cursorNav.moveTo(Offset(1, 1)))
            add(charTopLeft)
            add(cursorNav.moveTo(Offset(1, dimension.second)))
            add(charTopRight)
        }
    }

    private fun addBottomSide(): RawContent {
        return RawContent().apply {
            add(cursorNav.moveTo(Offset(dimension.first, 1)))
            add(charBottomLeft)
            add(cursorNav.moveTo(Offset(dimension.first, dimension.second)))
            add(charBottomRight)
        }
    }
}
