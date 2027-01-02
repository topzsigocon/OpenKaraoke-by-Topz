package com.topz.karaoke.midi

/**
 * Pinagsasama ang magkakasunod na maiikling linya para hindi masyadong mabilis magpalit sa screen.
 * Hindi nagbabago ang oras ng bawat salita. Hindi pinagsasama kapag may mahabang pahinga sa pagitan.
 */
fun Lyrics.mergeShortLines(maxChars: Int = 40, maxGapMs: Long = 2000L): Lyrics {
    val merged = ArrayList<LyricLine>()
    for (next in lines) {
        val previous = merged.lastOrNull()
        if (previous != null &&
            previous.text.length + 1 + next.text.length <= maxChars &&
            next.startMs - previous.words.last().timeMs <= maxGapMs
        ) {
            val words = ArrayList(previous.words)
            val last = words.last()
            val spaced = last.text.lastOrNull()?.isWhitespace() == true ||
                next.words.first().text.firstOrNull()?.isWhitespace() == true
            if (!spaced) words[words.size - 1] = last.copy(text = last.text + " ")
            words.addAll(next.words)
            merged[merged.size - 1] = LyricLine(words)
        } else {
            merged.add(next)
        }
    }
    return copy(lines = merged)
}
