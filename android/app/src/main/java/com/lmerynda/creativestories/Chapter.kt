package com.lmerynda.creativestories

/** A chapter file, parsed once into the blocks the reader lays out. */
data class Chapter(val id: String, val book: String, val title: String, val subtitle: String?, val blocks: List<Block>)

sealed interface Block {
    /** A paragraph: plain and italic runs, in order. */
    data class Para(val runs: List<Run>) : Block
    /** A scene break (`***`). */
    data object SceneBreak : Block
}

data class Run(val text: String, val italic: Boolean)

/**
 * Chapter text format, one file per chapter:
 *
 *     % Book title
 *     # Chapter title
 *     ## Optional subtitle
 *
 *     Paragraphs separated by blank lines. *Italic* between single asterisks.
 *
 *     ***
 *
 * A line of three asterisks alone is a scene break. Lines inside one paragraph are joined with a space.
 */
object ChapterText {
    fun parse(id: String, text: String): Chapter {
        val lines = text.replace("\r\n", "\n").lines()
        val book = lines.firstOrNull { it.startsWith("% ") }?.removePrefix("% ")?.trim()
            ?: throw IllegalArgumentException("$id: missing '% Book title' line")
        val title = lines.firstOrNull { it.startsWith("# ") }?.removePrefix("# ")?.trim()
            ?: throw IllegalArgumentException("$id: missing '# Chapter title' line")
        val subtitle = lines.firstOrNull { it.startsWith("## ") }?.removePrefix("## ")?.trim()

        val blocks = mutableListOf<Block>()
        val pending = mutableListOf<String>()
        fun flush() {
            if (pending.isNotEmpty()) blocks += Block.Para(runs(pending.joinToString(" ")))
            pending.clear()
        }
        for (raw in lines) {
            val line = raw.trim()
            when {
                line.startsWith("% ") || line.startsWith("# ") || line.startsWith("## ") -> flush()
                line.isEmpty() -> flush()
                line == "***" -> { flush(); blocks += Block.SceneBreak }
                else -> pending += line
            }
        }
        flush()
        return Chapter(id, book, title, subtitle, blocks)
    }

    /** Splits on single asterisks; an unclosed asterisk is kept as a literal character. */
    fun runs(text: String): List<Run> {
        val out = mutableListOf<Run>()
        var i = 0
        val plain = StringBuilder()
        while (i < text.length) {
            val close = if (text[i] == '*') text.indexOf('*', i + 1) else -1
            if (close > i + 1) {
                if (plain.isNotEmpty()) { out += Run(plain.toString(), false); plain.clear() }
                out += Run(text.substring(i + 1, close), true)
                i = close + 1
            } else {
                plain.append(text[i]); i++
            }
        }
        if (plain.isNotEmpty()) out += Run(plain.toString(), false)
        return out
    }
}
