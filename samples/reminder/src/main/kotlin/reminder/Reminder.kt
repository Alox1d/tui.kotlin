package reminder

import io.github.alox1d.dateparser.DateParser
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import tui.kotlin.Color
import tui.kotlin.Offset
import tui.kotlin.TuiManager
import tui.kotlin.control.Cursor
import tui.kotlin.core.component.Box
import java.time.Instant
import java.time.temporal.ChronoUnit
import kotlin.time.toKotlinInstant

fun main() {
    val tui = TuiManager()
    val result = runForm(generateSequence(::readlnOrNull), TimeZone.currentSystemDefault(), Instant::now) {
        tui.write(it)
        print(Cursor.moveTo(Offset(10, 1)) + "> ")
        System.out.flush()
    }
    println(result?.let { "Accepted: $it" } ?: "Cancelled")
}

private data class Preview(val title: String, val date: LocalDateTime)

internal fun runForm(
    lines: Sequence<String>,
    zone: TimeZone,
    now: () -> Instant,
    draw: (Box) -> Unit
): String? {
    val parser = DateParser()
    var preview: Preview? = null
    draw(form("", zone, null))
    for (line in lines) {
        if (line == ":q") return null
        if (line.isEmpty() && preview != null) {
            return "${preview.title} at ${preview.date} ($zone)"
        }

        // Keep terminal controls out of the widgets and leave room for wide characters.
        val input = line.takeIf { it.length <= 32 && it.none(Char::isISOControl) }?.trim()
        preview = input?.let { parser.preview(it, now(), zone) }
        draw(form(input, zone, preview))
    }
    return null
}

private fun DateParser.preview(input: String, now: Instant, zone: TimeZone): Preview? {
    val minute = now.truncatedTo(ChronoUnit.MINUTES).toKotlinInstant()
    val result = parseDetailed(input, minute, zone).singleOrNull() ?: return null
    if (!result.hasExplicitDate || !result.hasExplicitTime) return null
    if (result.match.recurrence != null || result.match.endInstant != null) return null

    // Only a complete suffix can be removed from the original title.
    val suffix = result.matchedRanges.singleOrNull() ?: return null
    if (suffix.last != input.lastIndex || suffix.first == 0) return null
    if (!input[suffix.first - 1].isWhitespace()) return null
    return Preview(input.take(suffix.first).trimEnd(), result.match.targetDate)
}

private fun form(input: String?, zone: TimeZone, preview: Preview?) = Box(8 to 76).apply {
    val accent = Color(111, 218, 206)
    border(charHorizontal = '-', charVertical = '|', fgColor = accent)
    text("Reminder preview  /  $zone", Offset(2, 3), singleLine = true, bold = true, fgColor = accent)
    val prompt = input?.let { "Input: $it" } ?: "Use at most 32 UTF-16 units and no control characters."
    text(prompt, Offset(3, 3), singleLine = true)
    if (preview == null) {
        text("Try: Pay rent tomorrow at 7pm", Offset(5, 3), singleLine = true)
        text("Enter a title, date and time or :q to quit.", Offset(7, 3), singleLine = true)
    } else {
        text("Title: ${preview.title}", Offset(5, 3), singleLine = true)
        text("When:  ${preview.date}", Offset(6, 3), singleLine = true, fgColor = accent)
        text("Press Enter to confirm, type a replacement line or :q to quit.", Offset(7, 3), singleLine = true)
    }
}
