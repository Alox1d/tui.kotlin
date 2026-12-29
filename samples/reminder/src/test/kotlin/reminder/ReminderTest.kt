package reminder

import kotlinx.datetime.TimeZone
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class ReminderTest {
    private val zone = TimeZone.of("America/Los_Angeles")
    private val frames = mutableListOf<String>()

    private fun enter(vararg lines: String): String? =
        runForm(lines.asSequence(), zone, { Instant.parse("2027-01-01T01:00:37.081Z") }) {
            frames += it.getWidgets.toString()
        }

    @Test
    fun replacingTheLineConfirmsOnlyTheNewPreviewInTheSelectedZone() {
        val result = enter("Pay rent tomorrow at 7pm", "🎸 Jam tomorrow at 5pm", "")
        assertEquals("🎸 Jam at 2027-01-01T17:00 (America/Los_Angeles)", result)
        assertContains(frames.last(), "2027-01-01T17:00")
        assertContains(frames.last(), "America/Los_Angeles")
    }

    @Test
    fun incompleteEditDiscardsThePreviousPreview() {
        assertNull(enter("Pay rent tomorrow at 7pm", "Pay rent tomorrow at 7", ""))
        assertContains(frames.first { "Input: Pay rent tomorrow at 7pm" in it }, "19:00")
        val edited = frames.last { "Input: Pay rent tomorrow at 7" in it }
        assertFalse("When:" in edited)
        assertFalse("When:" in frames.last())
    }

    @Test
    fun confirmationUsesTheDisplayedTimeEvenIfMidnightPasses() {
        var calls = 0
        val result = runForm(sequenceOf("Call tomorrow at 7pm", ""), TimeZone.of("Asia/Tokyo"), {
            Instant.parse(if (calls++ == 0) "2027-01-01T14:59:59Z" else "2027-01-01T15:00:00Z")
        }) {}
        assertEquals("Call at 2027-01-02T19:00 (Asia/Tokyo)", result)
        assertEquals(1, calls)
    }

    @Test
    fun aMinutePrecisionClockDoesNotInheritSeconds() {
        assertEquals(
            "Звонок at 2027-01-01T19:00 (America/Los_Angeles)",
            enter("Звонок завтра в 19:00", "")
        )
    }

    @Test
    fun cancelAndEofNeverConfirm() {
        assertNull(enter("Pay rent tomorrow at 7pm", ":q"))
        assertNull(enter("Pay rent tomorrow at 7pm"))
    }

    @Test
    fun requiresATitleAndOneCompleteDateAndTimeAtTheEnd() {
        for (line in listOf(
            "tomorrow at 7pm", "Pay rent tomorrow", "Pay rent at 7pm",
            "Pay rent tomorrow at 7pm please", "Pay rent 03/04/2027 at 7pm",
            "Meet tomorrow 5pm to 7pm", "Run every Monday at 7pm", "Meet tomorrow at 28:00"
        )) {
            assertNull(enter(line, ""), line)
        }
    }

    @Test
    fun aLongerReplacementClearsThePreviewAndExplainsTheLimit() {
        val valid = "🎸 Guitar lesson tomorrow at 7pm"
        assertEquals(32, valid.length)
        assertNull(enter(valid, "🎸 Guitar lessons tomorrow at 7pm", ""))
        assertContains(frames[1], "When:")
        assertContains(frames[2], "32 UTF-16")
        assertFalse("When:" in frames[2])
    }

    @Test
    fun terminalControlsNeverReachTheWidgets() {
        assertNull(enter("\u001B[2JPay rent tomorrow at 7pm", ""))
        assertFalse(frames.any { "\u001B[2J" in it })
    }
}
