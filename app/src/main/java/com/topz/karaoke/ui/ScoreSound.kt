package com.topz.karaoke.ui

import android.content.Context
import android.media.MediaPlayer
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File

/** Sariling tunog para sa score screen. Kinokopya sa private storage ng app. */
object ScoreSound {
    private const val MAX_BYTES = 10 * 1024 * 1024
    private fun file(context: Context) = File(context.filesDir, "score_sound")

    fun remove(context: Context) {
        file(context).delete()
    }

    /** Ibinabalik ang pangalan ng file kapag tagumpay, o null kapag hindi mapatugtog o lampas 10 MB. */
    fun import(context: Context, uri: Uri): String? = runCatching {
        val temp = File(context.cacheDir, "score_sound_import")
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
        // Suriin muna kung mapapatugtog bago palitan ang dating tunog.
        open(temp).release()
        temp.copyTo(file(context), overwrite = true)
        temp.delete()
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
            if (it.moveToFirst()) it.getString(0) else null
        } ?: "Custom sound"
    }.getOrNull()

    /** Pinapatugtog ang na-import na tunog; null kung wala o hindi mabuksan. */
    fun play(context: Context): MediaPlayer? = runCatching {
        val sound = file(context)
        if (sound.exists()) open(sound).apply { start() } else null
    }.getOrNull()

    private fun open(sound: File): MediaPlayer {
        val player = MediaPlayer()
        try {
            player.setDataSource(sound.absolutePath)
            player.prepare()
        } catch (e: Exception) {
            player.release()
            throw e
        }
        return player
    }
}
