package com.musicxvibe.app.model

import android.net.Uri
import androidx.compose.ui.graphics.Color

enum class AppTab(val labelFa: String, val labelEn: String) {
    HOME("خانه", "Home"),
    LIBRARY("کتابخانه", "Library"),
    VIBE("Music X Vibe", "Music X Vibe"),
    EQUALIZER("اکولایزر", "Equalizer"),
    CUSTOMIZE("شخصی‌سازی", "Customize"),
    SETTINGS("تنظیمات", "Settings")
}

enum class LibraryCategory(val titleFa: String) {
    ALL_SONGS("همه آهنگ‌ها"),
    ALBUMS("آلبوم‌ها"),
    ARTISTS("هنرمندان"),
    FOLDERS("پوشه‌ها"),
    GENRES("سبک‌ها"),
    PLAYLISTS("پلی‌لیست‌ها"),
    FAVORITES("علاقه‌مندی‌ها"),
    QUEUE("صف پخش")
}

data class SongItem(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val folder: String,
    val genre: String,
    val durationMs: Long,
    val audioUri: Uri,
    val artworkUri: Uri? = null,
    val isFavorite: Boolean = false,
    val playCount: Int = 0,
    val dateAdded: Long = 0L
)

data class VibeVideoItem(
    val id: Long,
    val displayName: String,
    val videoUri: Uri,
    val isMuted: Boolean = true
)

data class CustomizationState(
    val backgroundColor: Color = Color(0xFF0A0B0E),
    val cardColor: Color = Color(0xCC1E2025),
    val accentColor: Color = Color(0xFFFFFFFF),
    val blurIntensityDp: Float = 22f,
    val unblurWhileTouching: Boolean = true,
    val reblurDelayMs: Long = 2600L,
    val cornerRadiusDp: Float = 28f,
    val borderWidthDp: Float = 1f,
    val showHomeSections: Set<String> = setOf("recent", "favorites", "playlists", "vibe_shortcut"),
    val vibeVideoMutedOnly: Boolean = true,
    val sleepTimerMinutes: Int? = null,
    val playbackSpeed: Float = 1.0f,
    val bassBoostStrength: Int = 350,
    val equalizerBands: List<Int> = listOf(200, 100, 0, 150, 250)
)
