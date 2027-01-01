package com.topz.karaoke.ui

import android.content.Context
import android.graphics.Typeface
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontFamily
import java.io.File

/** Font na in-import ng user. Kinokopya sa private storage ng app para hindi mawala. */
object CustomLyricsFont {
    var family by mutableStateOf<FontFamily?>(null)
        private set

    private const val MAX_BYTES = 20 * 1024 * 1024
    private fun file(context: Context) = File(context.filesDir, "custom_lyrics_font")

    fun load(context: Context) {
        family = read(file(context))
    }

    /** Ibinabalik ang pangalan ng file kapag tagumpay, o null kapag hindi valid na TTF/OTF. */
    fun import(context: Context, uri: Uri): String? = runCatching {
        val temp = File(context.cacheDir, "font_import")
        context.contentResolver.openInputStream(uri)!!.use { input ->
            temp.outputStream().use { out ->
                val buffer = ByteArray(8192)
                var total = 0
                while (true) {
                    val n = input.read(buffer)
                    if (n < 0) break
                    total += n
                    require(total <= MAX_BYTES)
                    out.write(buffer, 0, n)
                }
            }
        }
        // Suriin muna bago palitan ang dating font.
        requireNotNull(read(temp))
        temp.copyTo(file(context), overwrite = true)
        temp.delete()
        load(context)
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
            if (it.moveToFirst()) it.getString(0) else null
        } ?: "Custom font"
    }.getOrNull()

    private fun read(file: File): FontFamily? = runCatching {
        val head = ByteArray(4)
        file.inputStream().use { require(it.read(head) == 4) }
        // Pirma ng TrueType, OpenType, at TrueType Collection
        val magic = head.joinToString("") { "%02x".format(it) }
        require(magic in listOf("00010000", "4f54544f", "74727565", "74746366"))
        FontFamily(Typeface.createFromFile(file))
    }.getOrNull()
}
