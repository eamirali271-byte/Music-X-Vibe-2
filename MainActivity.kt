package com.musicxvibe.app

import android.Manifest
import android.content.Context
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MovieFilter
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.musicxvibe.app.data.MediaStoreScanner
import com.musicxvibe.app.model.AppTab
import com.musicxvibe.app.model.CustomizationState
import com.musicxvibe.app.model.SongItem
import com.musicxvibe.app.model.VibeVideoItem
import com.musicxvibe.app.ui.components.CenteredPlayerCard
import com.musicxvibe.app.ui.screens.CustomizationScreen
import com.musicxvibe.app.ui.screens.MusicXVibeScreen
import com.musicxvibe.app.ui.theme.SmartBackdropContainer
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MusicXVibeAppRoot()
        }
    }
}

@Composable
fun MusicXVibeAppRoot() {
    val context = LocalContext.current
    val audioManager = remember {
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    }

    var customization by remember { mutableStateOf(CustomizationState()) }
    var currentTab by remember { mutableStateOf(AppTab.HOME) }
    var songs by remember { mutableStateOf<List<SongItem>>(emptyList()) }
    var videos by remember { mutableStateOf<List<VibeVideoItem>>(emptyList()) }
    var selectedVideo by remember { mutableStateOf<VibeVideoItem?>(null) }

    var currentSong by remember { mutableStateOf<SongItem?>(null) }
    var isPlayerCardVisible by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(false) }
    var positionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(1L) }
    var isTemporarilyUnblurred by remember { mutableStateOf(false) }
    var touchTriggerCounter by remember { mutableIntStateOf(0) }

    val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
    var volumeFraction by remember {
        mutableFloatStateOf(
            audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / maxVolume.toFloat()
        )
    }

    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            repeatMode = Player.REPEAT_MODE_ALL
        }
    }

    LaunchedEffect(Unit) {
        songs = MediaStoreScanner.scanSongs(context.contentResolver)
        videos = MediaStoreScanner.scanVideos(context.contentResolver)
        if (selectedVideo == null && videos.isNotEmpty()) {
            selectedVideo = videos.first()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        songs = MediaStoreScanner.scanSongs(context.contentResolver)
        videos = MediaStoreScanner.scanVideos(context.contentResolver)
        if (selectedVideo == null && videos.isNotEmpty()) {
            selectedVideo = videos.first()
        }
    }

    LaunchedEffect(Unit) {
        val perms = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(
                Manifest.permission.READ_MEDIA_AUDIO,
                Manifest.permission.READ_MEDIA_VIDEO,
                Manifest.permission.POST_NOTIFICATIONS
            )
        } else {
            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        permissionLauncher.launch(perms)
    }

    // Re-blur after delay once user stops touching behind the centered card
    LaunchedEffect(isTemporarilyUnblurred, touchTriggerCounter) {
        if (isTemporarilyUnblurred) {
            delay(customization.reblurDelayMs)
            isTemporarilyUnblurred = false
        }
    }

    // Poll playback progress while playing
    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            positionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
            durationMs = exoPlayer.duration.coerceAtLeast(1L)
            delay(400L)
        }
    }

    fun playSong(song: SongItem) {
        currentSong = song
        isPlayerCardVisible = true
        exoPlayer.setMediaItem(MediaItem.fromUri(song.audioUri))
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
        isPlaying = true
        durationMs = song.durationMs.coerceAtLeast(1L)
    }

    fun playAdjacent(delta: Int) {
        if (songs.isEmpty()) return
        val idx = songs.indexOfFirst { it.id == currentSong?.id }.coerceAtLeast(0)
        val nextIdx = (idx + delta + songs.size) % songs.size
        playSong(songs[nextIdx])
    }

    Scaffold(
        containerColor = customization.backgroundColor,
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF111318)) {
                val tabs = listOf(
                    AppTab.HOME to Icons.Rounded.Home,
                    AppTab.LIBRARY to Icons.Rounded.LibraryMusic,
                    AppTab.VIBE to Icons.Rounded.MovieFilter,
                    AppTab.EQUALIZER to Icons.Rounded.Equalizer,
                    AppTab.CUSTOMIZE to Icons.Rounded.Palette,
                    AppTab.SETTINGS to Icons.Rounded.Settings
                )
                tabs.forEach { (tab, icon) ->
                    NavigationBarItem(
                        selected = currentTab == tab,
                        onClick = { currentTab = tab },
                        icon = { Icon(imageVector = icon, contentDescription = tab.labelFa) },
                        label = { Text(text = tab.labelFa, fontSize = 10.sp, maxLines = 1) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .pointerInput(isPlayerCardVisible) {
                    detectTapGestures(
                        onPress = {
                            if (isPlayerCardVisible) {
                                isTemporarilyUnblurred = true
                                touchTriggerCounter++
                            }
                        }
                    )
                }
        ) {
            val activeBlur = if (isPlayerCardVisible) customization.blurIntensityDp else 0f

            SmartBackdropContainer(
                baseBlurDp = activeBlur,
                isTemporarilyUnblurred = isTemporarilyUnblurred,
                unblurWhileTouching = customization.unblurWhileTouching,
                modifier = Modifier.fillMaxSize()
            ) {
                when (currentTab) {
                    AppTab.HOME, AppTab.LIBRARY -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item {
                                Text(
                                    text = if (currentTab == AppTab.HOME) "Music X Vibe • خانه" else "کتابخانه موسیقی",
                                    color = Color.White,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(vertical = 6.dp)
                                )
                            }
                            if (songs.isEmpty()) {
                                item {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            text = "آهنگی یافت نشد یا مجوز دسترسی به فایل‌های صوتی داده نشده است.",
                                            color = Color.White.copy(alpha = 0.7f)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Button(onClick = {
                                            songs = MediaStoreScanner.scanSongs(context.contentResolver)
                                        }) {
                                            Text("اسکن مجدد")
                                        }
                                    }
                                }
                            } else {
                                items(songs, key = { it.id }) { song ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Color.White.copy(alpha = 0.07f))
                                            .clickable { playSong(song) }
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = song.title,
                                                color = Color.White,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Text(
                                                text = "${song.artist} • ${song.album}",
                                                color = Color.White.copy(alpha = 0.65f),
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    AppTab.VIBE -> {
                        MusicXVibeScreen(
                            videos = videos,
                            selectedVideo = selectedVideo,
                            customization = customization,
                            onSelectVideo = { selectedVideo = it },
                            onToggleMutedOnly = { muted ->
                                customization = customization.copy(vibeVideoMutedOnly = muted)
                            },
                            onPickVideoFromStorage = {
                                videos = MediaStoreScanner.scanVideos(context.contentResolver)
                            }
                        )
                    }

                    AppTab.EQUALIZER -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "اکولایزر و سرعت پخش",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "سرعت پخش: ${String.format("%.2fx", customization.playbackSpeed)}",
                                color = Color.White
                            )
                            Slider(
                                value = customization.playbackSpeed,
                                onValueChange = { speed ->
                                    customization = customization.copy(playbackSpeed = speed)
                                    exoPlayer.setPlaybackSpeed(speed)
                                },
                                valueRange = 0.5f..2.0f
                            )
                        }
                    }

                    AppTab.CUSTOMIZE -> {
                        CustomizationScreen(
                            customization = customization,
                            onUpdate = { customization = it }
                        )
                    }

                    AppTab.SETTINGS -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "تنظیمات برنامه",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "تعداد آهنگ‌های پیدا شده: ${songs.size}",
                                color = Color.White.copy(alpha = 0.8f)
                            )
                            Text(
                                text = "تعداد ویدیوهای Music X Vibe: ${videos.size}",
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }

            // Fixed centered player card right above the bottom navigation bar
            CenteredPlayerCard(
                visible = isPlayerCardVisible,
                song = currentSong,
                isPlaying = isPlaying,
                positionMs = positionMs,
                durationMs = durationMs,
                volumeFraction = volumeFraction,
                isVibeMode = currentTab == AppTab.VIBE,
                activeVibeVideo = selectedVideo,
                customization = customization,
                onTogglePlayPause = {
                    if (exoPlayer.isPlaying) {
                        exoPlayer.pause()
                        isPlaying = false
                    } else {
                        exoPlayer.play()
                        isPlaying = true
                    }
                },
                onPrevious = { playAdjacent(-1) },
                onNext = { playAdjacent(1) },
                onSeek = { targetMs ->
                    exoPlayer.seekTo(targetMs)
                    positionMs = targetMs
                },
                onVolumeChange = { newVol ->
                    volumeFraction = newVol
                    val targetIndex = (newVol * maxVolume).toInt().coerceIn(0, maxVolume)
                    audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, targetIndex, 0)
                },
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = 12.dp)
            )
        }
    }
}
