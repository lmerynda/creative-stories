package com.lmerynda.creativestories

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        val chapters = loadChapters(this)
        val bookmarks = Bookmarks(this)
        setContent {
            // Opens straight onto the page the reader left, so bedtime starts where last night stopped.
            var open by remember { mutableStateOf(chapters.firstOrNull { it.id == bookmarks.lastChapter }) }
            val current = open
            if (current == null) {
                ContentsScreen(chapters, bookmarks) { open = it; bookmarks.lastChapter = it.id }
            } else {
                BackHandler { open = null; bookmarks.lastChapter = null }
                val next = chapters.getOrNull(chapters.indexOf(current) + 1)?.takeIf { it.book == current.book }
                ReaderScreen(
                    chapter = current,
                    next = next,
                    bookmarks = bookmarks,
                    onContents = { open = null; bookmarks.lastChapter = null },
                    onNext = { n -> open = n; bookmarks.lastChapter = n.id },
                )
            }
        }
    }
}
