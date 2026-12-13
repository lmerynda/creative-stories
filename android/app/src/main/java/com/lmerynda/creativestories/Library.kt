package com.lmerynda.creativestories

import android.content.Context

/**
 * Every book shipped in assets/books: one folder per book, one .md file per chapter.
 * Books are listed in folder-name order and chapters in file-name order within each book.
 */
fun loadChapters(context: Context): List<Chapter> =
    context.assets.list("books").orEmpty().sorted().flatMap { folder ->
        context.assets.list("books/$folder").orEmpty().filter { it.endsWith(".md") }.sorted().map { name ->
            val text = context.assets.open("books/$folder/$name").bufferedReader(Charsets.UTF_8).use { it.readText() }
            ChapterText.parse("$folder/${name.removeSuffix(".md")}", text)
        }
    }

/** Where the reader left off, and how big they like the text. Kept across launches. */
class Bookmarks(context: Context) {
    private val prefs = context.getSharedPreferences("bookmarks", Context.MODE_PRIVATE)

    var lastChapter: String?
        get() = prefs.getString("last", null)
        set(value) = prefs.edit().putString("last", value).apply()

    var textSize: Float
        get() = prefs.getFloat("textSize", 19f)
        set(value) = prefs.edit().putFloat("textSize", value).apply()

    fun position(chapter: String): Pair<Int, Int> =
        prefs.getInt("$chapter.item", 0) to prefs.getInt("$chapter.offset", 0)

    fun save(chapter: String, item: Int, offset: Int) =
        prefs.edit().putInt("$chapter.item", item).putInt("$chapter.offset", offset).apply()
}
