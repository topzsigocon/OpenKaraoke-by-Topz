package com.topz.karaoke.data

import android.content.Context
import com.topz.karaoke.storage.FileKind

/** Nagse-save ng mga folder na pinili ng user. Null ang ibig sabihin ay default. */
class SettingsStore(context: Context) : SongPrefsStore {
    private val prefs = context.getSharedPreferences("openkaraoke", Context.MODE_PRIVATE)

    /** App language. English is the default for new installs. */
    fun getAppLanguage(): String = prefs.getString("app_language", "ENGLISH") ?: "ENGLISH"

    fun setAppLanguage(value: String) {
        prefs.edit().putString("app_language", value).apply()
    }

    fun getFolder(kind: FileKind): String? = prefs.getString("folder_" + kind.name, null)

    fun setFolder(kind: FileKind, path: String?) {
        val editor = prefs.edit()
        if (path == null) editor.remove("folder_" + kind.name) else editor.putString("folder_" + kind.name, path)
        editor.apply()
    }

    /** Napiling SoundFont (path). Null = gamitin ang default na kasama sa app. */
    fun getActiveSoundFont(): String? = prefs.getString("active_soundfont", null)

    fun setActiveSoundFont(path: String?) {
        val editor = prefs.edit()
        if (path == null) editor.remove("active_soundfont") else editor.putString("active_soundfont", path)
        editor.apply()
    }

    override fun load(songKey: String): SongPrefs? =
        SongPrefs.decode(prefs.getString("song:$songKey", null))

    override fun save(songKey: String, prefs: SongPrefs) {
        this.prefs.edit().putString("song:$songKey", prefs.encode()).apply()
    }

    /** Background video sa likod ng lyrics. */
    fun getVideoEnabled(): Boolean = prefs.getBoolean("video_enabled", true)

    fun setVideoEnabled(value: Boolean) {
        prefs.edit().putBoolean("video_enabled", value).apply()
    }

    /** Pagkaantala ng lyrics (ms) para tumugma sa narinig na tunog (latency ng audio output). */
    fun getLyricsOffsetMs(): Int = prefs.getInt("lyrics_offset_ms", 100)

    fun setLyricsOffsetMs(value: Int) {
        prefs.edit().putInt("lyrics_offset_ms", value).apply()
    }

    /** Mga antas ng mic (0.0 hanggang 1.0). Hindi sine-save kung naka-on ang mic, para laging naka-off pagbukas. */
    fun getMicVolume(): Float = prefs.getFloat("mic_volume", 0.8f)
    fun getMicReverb(): Float = prefs.getFloat("mic_reverb", 0.3f)
    fun getMicEcho(): Float = prefs.getFloat("mic_echo", 0.2f)

    fun setMicLevels(volume: Float, reverb: Float, echo: Float) {
        prefs.edit()
            .putFloat("mic_volume", volume)
            .putFloat("mic_reverb", reverb)
            .putFloat("mic_echo", echo)
            .apply()
    }

    // ---- Mga option ng Karaoke Mode (default = kasalukuyang ayos) ----
    fun getKaraokeLayout(): KaraokeLayout =
        KaraokeLayout.values().firstOrNull { it.name == prefs.getString("k_layout", null) } ?: KaraokeLayout.DEFAULT

    fun setKaraokeLayout(value: KaraokeLayout) {
        prefs.edit().putString("k_layout", value.name).apply()
    }

    fun getLyricsPosition(): LyricsPosition =
        LyricsPosition.values().firstOrNull { it.name == prefs.getString("k_position", null) } ?: LyricsPosition.CENTER

    fun setLyricsPosition(value: LyricsPosition) {
        prefs.edit().putString("k_position", value.name).apply()
    }

    fun getLyricsAlignment(): LyricsAlignment =
        LyricsAlignment.values().firstOrNull { it.name == prefs.getString("k_alignment", null) } ?: LyricsAlignment.CENTERED

    fun setLyricsAlignment(value: LyricsAlignment) {
        prefs.edit().putString("k_alignment", value.name).apply()
    }

    /** Pahinga (segundo) bago magsimula ang kanta sa Karaoke Mode. 0 = walang pahinga. */
    fun getIntroSeconds(): Int = prefs.getInt("intro_seconds", 3)

    fun setIntroSeconds(value: Int) {
        prefs.edit().putInt("intro_seconds", value).apply()
    }

    /** Kusang pumapasok sa Karaoke Mode kapag nagsimula ang kanta. Naka-off bilang default. */
    fun getAutoKaraoke(): Boolean = prefs.getBoolean("auto_karaoke", false)

    fun setAutoKaraoke(value: Boolean) {
        prefs.edit().putBoolean("auto_karaoke", value).apply()
    }

    // ---- Pag-customize (default = kasalukuyang ayos) ----
    private inline fun <reified T : Enum<T>> enumPref(key: String, default: T): T =
        enumValues<T>().firstOrNull { it.name == prefs.getString(key, null) } ?: default

    private fun putEnum(key: String, value: Enum<*>) {
        prefs.edit().putString(key, value.name).apply()
    }

    fun getLyricsSize(): LyricsSize = enumPref("lyrics_size", LyricsSize.MEDIUM)
    fun setLyricsSize(v: LyricsSize) = putEnum("lyrics_size", v)

    fun getHighlightColor(): HighlightColor = enumPref("highlight_color", HighlightColor.GOLD)
    fun setHighlightColor(v: HighlightColor) = putEnum("highlight_color", v)

    fun getLyricsCase(): LyricsCase = enumPref("lyrics_case", LyricsCase.ORIGINAL)
    fun setLyricsCase(v: LyricsCase) = putEnum("lyrics_case", v)

    /** Dilim ng takip sa video sa Karaoke Mode (0 hanggang 80). */
    fun getVideoDimPercent(): Int = prefs.getInt("video_dim_percent", 45)
    fun setVideoDimPercent(v: Int) {
        prefs.edit().putInt("video_dim_percent", v).apply()
    }

    fun getPerformanceMode(): PerformanceMode = enumPref("performance_mode", PerformanceMode.HIGH)
    fun setPerformanceMode(v: PerformanceMode) = putEnum("performance_mode", v)

    fun getMuteMelodyByDefault(): Boolean = prefs.getBoolean("mute_melody_default", false)
    fun setMuteMelodyByDefault(v: Boolean) {
        prefs.edit().putBoolean("mute_melody_default", v).apply()
    }

    fun getBubbleSize(): BubbleSize = enumPref("bubble_size", BubbleSize.MEDIUM)
    fun setBubbleSize(v: BubbleSize) = putEnum("bubble_size", v)

    fun getBubbleOpacityPercent(): Int = prefs.getInt("bubble_opacity", 100)
    fun setBubbleOpacityPercent(v: Int) {
        prefs.edit().putInt("bubble_opacity", v).apply()
    }

    fun getCompactControllerEnabled(): Boolean = prefs.getBoolean("compact_controller_enabled", false)
    fun setCompactControllerEnabled(v: Boolean) {
        prefs.edit().putBoolean("compact_controller_enabled", v).apply()
    }

    fun getCompactControllerOpacityPercent(): Int = prefs.getInt("compact_controller_opacity", 90)
    fun setCompactControllerOpacityPercent(v: Int) {
        prefs.edit().putInt("compact_controller_opacity", v.coerceIn(30, 100)).apply()
    }

    fun getCompactControllerWidthDp(): Int = prefs.getInt("compact_controller_width_dp", 460)
    fun setCompactControllerWidthDp(v: Int) {
        prefs.edit().putInt("compact_controller_width_dp", v.coerceIn(280, 620)).apply()
    }

    fun getCompactControllerHeightDp(): Int = prefs.getInt("compact_controller_height_dp", 280)
    fun setCompactControllerHeightDp(v: Int) {
        prefs.edit().putInt("compact_controller_height_dp", v.coerceIn(220, 460)).apply()
    }

    /** Last floating-controller top-left position, stored in dp for density-safe restoration. */
    fun getFloatingControllerXdp(): Float = prefs.getFloat("floating_controller_x_pos_dp", -1f)
    fun setFloatingControllerXdp(v: Float) {
        prefs.edit().putFloat("floating_controller_x_pos_dp", v).apply()
    }

    fun getFloatingControllerYdp(): Float = prefs.getFloat("floating_controller_y_pos_dp", -1f)
    fun setFloatingControllerYdp(v: Float) {
        prefs.edit().putFloat("floating_controller_y_pos_dp", v).apply()
    }

    /** Puwesto ng nakabukas na panel, hiwalay sa bubble. Negatibo = hindi pa nahihila. */
    fun getFloatingPanelXdp(): Float = prefs.getFloat("floating_panel_x_dp", -1f)
    fun setFloatingPanelXdp(v: Float) {
        prefs.edit().putFloat("floating_panel_x_dp", v).apply()
    }

    fun getFloatingPanelYdp(): Float = prefs.getFloat("floating_panel_y_dp", -1f)
    fun setFloatingPanelYdp(v: Float) {
        prefs.edit().putFloat("floating_panel_y_dp", v).apply()
    }

    fun getBubbleSide(): BubbleSide = enumPref("bubble_side", BubbleSide.RIGHT)
    fun setBubbleSide(v: BubbleSide) = putEnum("bubble_side", v)

    /** "AUTO" o pangalan ng charset (hal. "windows-874"). */
    fun getLyricsEncoding(): String = prefs.getString("lyrics_encoding", "AUTO") ?: "AUTO"
    fun setLyricsEncoding(v: String) {
        prefs.edit().putString("lyrics_encoding", v).apply()
    }

    // ---- Mga dagdag na setting ----
    fun getLyricsOutline(): LyricsOutline = enumPref("lyrics_outline", LyricsOutline.MEDIUM)
    fun getLyricsFont(): com.topz.karaoke.data.LyricsFont = enumPref("lyrics_font", com.topz.karaoke.data.LyricsFont.DEFAULT)
    fun setLyricsFont(v: com.topz.karaoke.data.LyricsFont) = putEnum("lyrics_font", v)
    fun getLyricsLetterSpacing(): Float = prefs.getFloat("lyrics_letter_spacing", 0f)
    fun setLyricsLetterSpacing(v: Float) { prefs.edit().putFloat("lyrics_letter_spacing", v.coerceIn(-1f, 4f)).apply() }
    fun getLyricsVerticalOffset(): Int = prefs.getInt("lyrics_vertical_offset", 0).coerceIn(-120, 120)
    fun setLyricsVerticalOffset(v: Int) { prefs.edit().putInt("lyrics_vertical_offset", v).apply() }
    fun getCustomFontName(): String? = prefs.getString("custom_font_name", null)
    fun setCustomFontName(v: String) { prefs.edit().putString("custom_font_name", v).apply() }
    fun getMergeShortLines(): Boolean = prefs.getBoolean("merge_short_lines", true)
    fun setMergeShortLines(v: Boolean) { prefs.edit().putBoolean("merge_short_lines", v).apply() }
    fun getLyricsStroke(): LyricsStroke = enumPref("lyrics_stroke_width", LyricsStroke.OFF)
    fun setLyricsStroke(v: LyricsStroke) = putEnum("lyrics_stroke_width", v)
    fun getStrokeColor(): LyricsTextColor = enumPref("lyrics_stroke_color", LyricsTextColor.BLACK)
    fun setStrokeColor(v: LyricsTextColor) = putEnum("lyrics_stroke_color", v)
    fun getCustomStrokeHex(): String = prefs.getString("custom_stroke_hex", "") ?: ""
    fun setCustomStrokeHex(v: String) { prefs.edit().putString("custom_stroke_hex", v).apply() }
    fun getShowScore(): Boolean = prefs.getBoolean("show_score", true)
    fun setShowScore(v: Boolean) { prefs.edit().putBoolean("show_score", v).apply() }
    fun getScoreSoundName(): String = prefs.getString("score_sound_name", "") ?: ""
    fun setScoreSoundName(v: String) { prefs.edit().putString("score_sound_name", v).apply() }
    fun getSmoothLyrics(): Boolean = prefs.getBoolean("smooth_lyrics", true)
    fun setSmoothLyrics(v: Boolean) { prefs.edit().putBoolean("smooth_lyrics", v).apply() }
    fun getLyricsLineSpacing(): Int = prefs.getInt("lyrics_line_spacing", 0).coerceIn(0, 40)
    fun setLyricsLineSpacing(v: Int) { prefs.edit().putInt("lyrics_line_spacing", v.coerceIn(0, 40)).apply() }
    fun setLyricsOutline(v: LyricsOutline) = putEnum("lyrics_outline", v)
    fun getCurrentLyricsTextColor(): LyricsTextColor = enumPref("current_lyrics_text_color", LyricsTextColor.WHITE)
    fun setCurrentLyricsTextColor(v: LyricsTextColor) = putEnum("current_lyrics_text_color", v)
    fun getUpcomingLyricsTextColor(): LyricsTextColor = enumPref("upcoming_lyrics_text_color", LyricsTextColor.WHITE)
    fun setUpcomingLyricsTextColor(v: LyricsTextColor) = putEnum("upcoming_lyrics_text_color", v)
    fun getShadowColor(): LyricsTextColor = enumPref("lyrics_shadow_color", LyricsTextColor.BLACK)
    fun setShadowColor(v: LyricsTextColor) = putEnum("lyrics_shadow_color", v)
    // Custom HEX colors are optional overrides; empty means use the existing preset.
    fun getCustomHighlightHex(): String = prefs.getString("custom_highlight_hex", "") ?: ""
    fun setCustomHighlightHex(v: String) { prefs.edit().putString("custom_highlight_hex", v).apply() }
    fun getCustomCurrentHex(): String = prefs.getString("custom_current_hex", "") ?: ""
    fun setCustomCurrentHex(v: String) { prefs.edit().putString("custom_current_hex", v).apply() }
    fun getCustomUpcomingHex(): String = prefs.getString("custom_upcoming_hex", "") ?: ""
    fun setCustomUpcomingHex(v: String) { prefs.edit().putString("custom_upcoming_hex", v).apply() }
    fun getCustomShadowHex(): String = prefs.getString("custom_shadow_hex", "") ?: ""
    fun setCustomShadowHex(v: String) { prefs.edit().putString("custom_shadow_hex", v).apply() }
    fun getLyricsGlowEnabled(): Boolean = prefs.getBoolean("lyrics_glow_enabled", false)
    fun setLyricsGlowEnabled(v: Boolean) { prefs.edit().putBoolean("lyrics_glow_enabled", v).apply() }
    fun getLyricsGlowIntensity(): Float = prefs.getFloat("lyrics_glow_intensity", 16f).coerceIn(0f, 48f)
    fun setLyricsGlowIntensity(v: Float) { prefs.edit().putFloat("lyrics_glow_intensity", v.coerceIn(0f, 48f)).apply() }

    fun getCurrentLyricsScale(): Float = prefs.getFloat("current_lyrics_scale", 1f).coerceIn(0.6f, 1.6f)
    fun setCurrentLyricsScale(v: Float) { prefs.edit().putFloat("current_lyrics_scale", v.coerceIn(0.6f, 1.6f)).apply() }
    fun getUpcomingLyricsScale(): Float = prefs.getFloat("upcoming_lyrics_scale", 0.6f).coerceIn(0.3f, 1.2f)
    fun setUpcomingLyricsScale(v: Float) { prefs.edit().putFloat("upcoming_lyrics_scale", v.coerceIn(0.3f, 1.2f)).apply() }
    fun getUpcomingLyricsOpacity(): Float = prefs.getFloat("upcoming_lyrics_opacity", 0.75f).coerceIn(0.2f, 1f)
    fun setUpcomingLyricsOpacity(v: Float) { prefs.edit().putFloat("upcoming_lyrics_opacity", v.coerceIn(0.2f, 1f)).apply() }

    fun getRepeatMode(): RepeatMode = enumPref("repeat_mode", RepeatMode.OFF)
    fun setRepeatMode(v: RepeatMode) = putEnum("repeat_mode", v)

    fun getOrientationLock(): OrientationLock = enumPref("orientation_lock", OrientationLock.AUTO)
    fun setOrientationLock(v: OrientationLock) = putEnum("orientation_lock", v)

    fun getSongSort(): SongSort = enumPref("song_sort", SongSort.NUMBER)
    fun setSongSort(v: SongSort) = putEnum("song_sort", v)

    fun getShowQueueIndicator(): Boolean = prefs.getBoolean("show_queue_indicator", true)
    fun setShowQueueIndicator(v: Boolean) {
        prefs.edit().putBoolean("show_queue_indicator", v).apply()
    }

    fun getShowTopTitle(): Boolean = prefs.getBoolean("show_top_title", true)
    fun setShowTopTitle(v: Boolean) {
        prefs.edit().putBoolean("show_top_title", v).apply()
    }

    fun getTopTitleNumber(): Boolean = prefs.getBoolean("top_title_number", false)
    fun setTopTitleNumber(v: Boolean) {
        prefs.edit().putBoolean("top_title_number", v).apply()
    }

    fun getCountdownDots(): Boolean = prefs.getBoolean("countdown_dots", false)
    fun setCountdownDots(v: Boolean) {
        prefs.edit().putBoolean("countdown_dots", v).apply()
    }

    fun getAutoPlayFavorites(): Boolean = prefs.getBoolean("auto_play_favorites", false)
    fun setAutoPlayFavorites(v: Boolean) {
        prefs.edit().putBoolean("auto_play_favorites", v).apply()
    }

    fun getKeypadHaptics(): Boolean = prefs.getBoolean("keypad_haptics", false)
    fun setKeypadHaptics(v: Boolean) {
        prefs.edit().putBoolean("keypad_haptics", v).apply()
    }

    fun getPadNumbers(): Boolean = prefs.getBoolean("pad_numbers", true)
    fun setPadNumbers(v: Boolean) {
        prefs.edit().putBoolean("pad_numbers", v).apply()
    }

    fun getKeypadAutoDigits(): Int = prefs.getInt("keypad_auto_digits", 0)
    fun setKeypadAutoDigits(v: Int) {
        prefs.edit().putInt("keypad_auto_digits", v).apply()
    }

    fun getBubbleFadeSeconds(): Int = prefs.getInt("bubble_fade_seconds", 0)
    fun setBubbleFadeSeconds(v: Int) {
        prefs.edit().putInt("bubble_fade_seconds", v).apply()
    }

    fun getMasterGainDb(): Float = prefs.getFloat("master_gain_db", -4f)
    fun setMasterGainDb(v: Float) {
        prefs.edit().putFloat("master_gain_db", v).apply()
    }
}
