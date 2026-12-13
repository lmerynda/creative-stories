package com.lmerynda.creativestories

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextIndent
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Box as Layer

// Low-glare night palette: warm grey ink on near-black, no pure white anywhere.
private val Page = Color(0xFF0B0A09)
private val Ink = Color(0xFFCFC3AE)
private val Dim = Color(0xFF8A7F6E)
private val Ember = Color(0xFFD9A25A)
private val Bar = Color(0xF0141210)

@Composable
fun ContentsScreen(chapters: List<Chapter>, bookmarks: Bookmarks, onOpen: (Chapter) -> Unit) {
    LazyColumn(
        Modifier.fillMaxSize().background(Page).windowInsetsPadding(WindowInsets.safeDrawing),
        contentPadding = PaddingValues(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Text("CREATIVE STORIES", color = Dim, fontSize = 12.sp, letterSpacing = 0.3.em, modifier = Modifier.padding(top = 24.dp))
        }
        if (chapters.isEmpty()) item {
            Text("No books yet. Add a book folder to assets/books and rebuild.", color = Dim, fontFamily = FontFamily.Serif,
                fontSize = 18.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 48.dp).testTag("empty-library"))
        }
        chapters.groupBy { it.book }.forEach { (book, list) ->
            item {
                // "Series – Title" sets the series as a small line above the title, so the title never breaks mid-name.
                val series = book.substringBefore(" – ", "")
                val title = book.substringAfter(" – ")
                Column(Modifier.padding(top = 48.dp, bottom = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    if (series.isNotEmpty()) Text(series, color = Ember, fontFamily = FontFamily.Serif, fontSize = 17.sp,
                        letterSpacing = 0.12.em, modifier = Modifier.padding(bottom = 6.dp))
                    Text(title, color = Ink, fontFamily = FontFamily.Serif, fontSize = 32.sp, textAlign = TextAlign.Center)
                }
            }
            items(list, key = { it.id }) { chapter ->
                val started = bookmarks.position(chapter.id) != (0 to 0)
                Column(
                    Modifier.fillMaxWidth().widthIn(max = 560.dp).clickable { onOpen(chapter) }
                        .padding(vertical = 18.dp).testTag("chapter-${chapter.id}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(chapter.title, color = Ink, fontFamily = FontFamily.Serif, fontSize = 21.sp, textAlign = TextAlign.Center)
                    chapter.subtitle?.let {
                        Text(it, color = Dim, fontFamily = FontFamily.Serif, fontStyle = FontStyle.Italic, fontSize = 16.sp,
                            textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp))
                    }
                    if (started) Text("continue reading", color = Ember, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp))
                }
            }
        }
    }
}

@Composable
fun ReaderScreen(
    chapter: Chapter,
    next: Chapter?,
    bookmarks: Bookmarks,
    onContents: () -> Unit,
    onNext: (Chapter) -> Unit,
) = key(chapter.id) {
    val (startItem, startOffset) = remember { bookmarks.position(chapter.id) }
    val list = rememberLazyListState(startItem, startOffset)
    var size by remember { mutableFloatStateOf(bookmarks.textSize) }
    var controls by remember { mutableStateOf(false) }

    LaunchedEffect(list) {
        snapshotFlow { list.firstVisibleItemIndex to list.firstVisibleItemScrollOffset }
            .collect { (i, o) -> bookmarks.save(chapter.id, i, o) }
    }
    // Item 0 is the title page; the last item is the chapter's end.
    val progress by remember {
        derivedStateOf {
            val total = list.layoutInfo.totalItemsCount
            val lastSeen = list.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            if (total <= 1) 0f else (lastSeen.toFloat() / (total - 1)).coerceIn(0f, 1f)
        }
    }

    val body = TextStyle(
        color = Ink, fontFamily = FontFamily.Serif, fontSize = size.sp, lineHeight = 1.62.em,
        textIndent = TextIndent(firstLine = 1.4.em), hyphens = Hyphens.Auto, lineBreak = LineBreak.Paragraph,
    )

    Layer(Modifier.fillMaxSize().background(Page)) {
        LazyColumn(
            state = list,
            modifier = Modifier.fillMaxSize()
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { controls = !controls }
                .testTag("reader"),
            contentPadding = PaddingValues(start = 28.dp, end = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item {
                Column(
                    Modifier.fillMaxWidth().statusBarsPadding().padding(top = 120.dp, bottom = 72.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(chapter.book.uppercase(), color = Dim, fontSize = 12.sp, letterSpacing = 0.3.em)
                    Spacer(Modifier.height(28.dp))
                    Text(chapter.title, color = Ink, fontFamily = FontFamily.Serif, fontSize = (size * 1.55f).sp,
                        lineHeight = 1.25.em, textAlign = TextAlign.Center)
                    chapter.subtitle?.let {
                        Spacer(Modifier.height(14.dp))
                        Text(it, color = Dim, fontFamily = FontFamily.Serif, fontStyle = FontStyle.Italic,
                            fontSize = (size * 0.95f).sp, textAlign = TextAlign.Center)
                    }
                    Spacer(Modifier.height(28.dp))
                    Text("✦", color = Ember, fontSize = 14.sp)
                }
            }
            itemsIndexed(chapter.blocks) { index, block ->
                val first = index == 0 || chapter.blocks[index - 1] == Block.SceneBreak
                Box(Modifier.widthIn(max = 620.dp).fillMaxWidth()) {
                    when (block) {
                        Block.SceneBreak -> Text("✦   ✦   ✦", color = Dim, fontSize = 12.sp, textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 26.dp))
                        is Block.Para -> Text(
                            buildAnnotatedString {
                                block.runs.forEach { run ->
                                    if (run.italic) { pushStyle(SpanStyle(fontStyle = FontStyle.Italic)); append(run.text); pop() }
                                    else append(run.text)
                                }
                            },
                            // The opening paragraph of a scene starts flush, as books set it.
                            style = if (first) body.copy(textIndent = TextIndent.None) else body,
                            modifier = Modifier.padding(bottom = (size * 0.45f).dp),
                        )
                    }
                }
            }
            item {
                Column(
                    Modifier.fillMaxWidth().navigationBarsPadding().padding(top = 56.dp, bottom = 160.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("✦", color = Ember, fontSize = 14.sp)
                    Spacer(Modifier.height(18.dp))
                    Text("End of ${chapter.title.substringBefore(":").lowercase()}", color = Dim,
                        fontFamily = FontFamily.Serif, fontStyle = FontStyle.Italic, fontSize = 16.sp)
                    Spacer(Modifier.height(36.dp))
                    if (next != null) {
                        Text("Next: ${next.title}", color = Ember, fontFamily = FontFamily.Serif, fontSize = 18.sp,
                            modifier = Modifier.clickable { onNext(next) }.padding(12.dp))
                    } else {
                        Text("More soon. Sleep well.", color = Dim, fontFamily = FontFamily.Serif, fontSize = 16.sp)
                    }
                }
            }
        }

        // Text fades out under the system bars instead of running through the clock and icons.
        Column(Modifier.align(Alignment.TopStart).fillMaxWidth()) {
            Box(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).background(Page))
            // A hair-thin progress line just under the status bar; the only thing on screen while reading.
            Box(Modifier.fillMaxWidth(progress).height(2.dp).background(Ember.copy(alpha = 0.55f)))
            Box(Modifier.fillMaxWidth().height(28.dp).background(Brush.verticalGradient(listOf(Page, Color.Transparent))))
        }
        Column(Modifier.align(Alignment.BottomStart).fillMaxWidth()) {
            Box(Modifier.fillMaxWidth().height(28.dp).background(Brush.verticalGradient(listOf(Color.Transparent, Page))))
            Box(Modifier.fillMaxWidth().windowInsetsBottomHeight(WindowInsets.navigationBars).background(Page))
        }

        AnimatedVisibility(controls, enter = fadeIn(), exit = fadeOut(), modifier = Modifier.align(Alignment.TopCenter)) {
            Row(
                Modifier.fillMaxWidth().background(Bar).statusBarsPadding().padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("‹ Contents", color = Ink, fontSize = 16.sp, modifier = Modifier.clickable(onClick = onContents).padding(12.dp))
                Spacer(Modifier.weight(1f))
                Text("${(progress * 100).toInt()}%", color = Dim, fontSize = 14.sp)
            }
        }
        AnimatedVisibility(controls, enter = fadeIn(), exit = fadeOut(), modifier = Modifier.align(Alignment.BottomCenter)) {
            Row(
                Modifier.fillMaxWidth().background(Bar).navigationBarsPadding().padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("A−", color = Ink, fontFamily = FontFamily.Serif, fontSize = 17.sp,
                    modifier = Modifier.clickable { size = (size - 1f).coerceAtLeast(14f); bookmarks.textSize = size }.padding(18.dp).testTag("smaller"))
                Text("${size.toInt()}", color = Dim, fontSize = 14.sp)
                Text("A+", color = Ink, fontFamily = FontFamily.Serif, fontSize = 23.sp,
                    modifier = Modifier.clickable { size = (size + 1f).coerceAtMost(30f); bookmarks.textSize = size }.padding(18.dp).testTag("larger"))
            }
        }
    }
}
