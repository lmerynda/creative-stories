package com.lmerynda.creativestories

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.File

class ChapterTextTest {
    @Test fun headerLinesBecomeBookTitleAndSubtitle() {
        val c = ChapterText.parse("01", "% The Lamp on the Pier\n# Chapter One: The Keeper\n## A storm in November\n\nText.")
        assertEquals("The Lamp on the Pier", c.book)
        assertEquals("Chapter One: The Keeper", c.title)
        assertEquals("A storm in November", c.subtitle)
        assertEquals(listOf(Block.Para(listOf(Run("Text.", false)))), c.blocks)
    }

    @Test fun subtitleIsOptional() {
        assertNull(ChapterText.parse("01", "% B\n# T\n").subtitle)
    }

    @Test fun emptyBodyHasNoBlocks() {
        assertEquals(emptyList<Block>(), ChapterText.parse("01", "% B\n# T").blocks)
    }

    @Test fun missingHeaderFailsNamingTheFile() {
        val e = assertThrows(IllegalArgumentException::class.java) { ChapterText.parse("07", "# T\n\nText") }
        assertEquals("07: missing '% Book title' line", e.message)
    }

    @Test fun linesJoinIntoOneParagraphAndBlankLinesSplitThem() {
        val c = ChapterText.parse("01", "% B\n# T\n\nOne\ntwo.\n\n\nThree.\r\n")
        assertEquals(
            listOf(Block.Para(listOf(Run("One two.", false))), Block.Para(listOf(Run("Three.", false)))),
            c.blocks,
        )
    }

    @Test fun threeAsterisksAloneAreASceneBreak() {
        val c = ChapterText.parse("01", "% B\n# T\n\nA\n***\nB")
        assertEquals(listOf(Block.Para(listOf(Run("A", false))), Block.SceneBreak, Block.Para(listOf(Run("B", false)))), c.blocks)
    }

    @Test fun italicRunsSplitOutAndNonAsciiSurvives() {
        assertEquals(
            listOf(Run("The ", false), Run("lamp", true), Run(" — still lit, ", false), Run("Ilse’s", true), Run(" light.", false)),
            ChapterText.runs("The *lamp* — still lit, *Ilse’s* light."),
        )
    }

    @Test fun unclosedOrEmptyAsterisksStayLiteral() {
        assertEquals(listOf(Run("a * b", false)), ChapterText.runs("a * b"))
        assertEquals(listOf(Run("a ** b", false)), ChapterText.runs("a ** b"))
    }

    @Test fun sampleBookParses() = checkBooks(File("../../samples/books"), minBooks = 1)

    /** The books folder is not in git, so it may be empty; whatever is there must parse. */
    @Test fun everyLocalBookParses() = checkBooks(File("src/main/assets/books"), minBooks = 0)

    private fun checkBooks(dir: File, minBooks: Int) {
        val books = dir.listFiles { f -> f.isDirectory }.orEmpty()
        assert(books.size >= minBooks) { "fewer than $minBooks books in ${dir.absolutePath}" }
        val files = books.flatMap { b -> b.listFiles { f -> f.name.endsWith(".md") }.orEmpty().toList() }
        books.forEach { b ->
            val titles = b.listFiles { f -> f.name.endsWith(".md") }.orEmpty().map { ChapterText.parse(it.name, it.readText()).book }.toSet()
            assert(titles.size == 1) { "${b.name}: chapters disagree on the book title: $titles" }
        }
        books.forEach { b -> assert(b.listFiles { f -> f.name.endsWith(".md") }.orEmpty().isNotEmpty()) { "${b.name} has no chapters" } }
        files.forEach { f ->
            val c = ChapterText.parse(f.nameWithoutExtension, f.readText())
            assert(c.blocks.size > 5) { "${f.name} has only ${c.blocks.size} blocks" }
            c.blocks.filterIsInstance<Block.Para>().flatMap { it.runs }.forEach { r ->
                assert('*' !in r.text) { "${f.name}: stray asterisk in \"${r.text}\"" }
            }
        }
    }
}
