package com.phoneuse.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SseParserTest {
    private fun feedAll(parser: SseParser, vararg lines: String) = lines.mapNotNull { parser.feed(it) }

    @Test fun eventAndDataEmitOnBlankLine() {
        val events = feedAll(SseParser(), "event: a", "data: {\"x\":1}", "")
        assertEquals(listOf(SseEvent("a", "{\"x\":1}")), events)
    }

    @Test fun multipleDataLinesJoinedWithNewline() {
        val events = feedAll(SseParser(), "event: a", "data: one", "data: two", "")
        assertEquals(listOf(SseEvent("a", "one\ntwo")), events)
    }

    @Test fun commentsAreIgnored() {
        val p = SseParser()
        assertNull(p.feed(": keep-alive"))
        assertEquals(listOf(SseEvent("a", "d")), feedAll(p, "event: a", ": hi", "data: d", ""))
    }

    @Test fun laterEventFieldReplacesTypeWithoutDispatching() {
        val p = SseParser()
        assertNull(p.feed("event: a"))
        assertNull(p.feed("data: one"))
        assertNull(p.feed("event: b"))
        assertNull(p.feed("data: two"))
        assertEquals(SseEvent("b", "one\ntwo"), p.feed(""))
    }

    @Test fun emptyEventFieldResetsTypeWithoutDispatching() {
        val p = SseParser()
        assertNull(p.feed("event: a"))
        assertNull(p.feed("data: one"))
        assertNull(p.feed("event:"))
        assertEquals(SseEvent(null, "one"), p.feed(""))
    }

    @Test fun blankLineWithoutDataEmitsNothingAndResetClears() {
        val p = SseParser()
        assertNull(p.feed(""))
        p.feed("event: a")
        p.reset()
        assertNull(p.feed(""))
    }
}
