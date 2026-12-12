package com.musicxvibe.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Button
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.musicxvibe.app.model.CustomizationState
import com.musicxvibe.app.model.VibeVideoItem

@Composable
fun MusicXVibeScreen(
    videos: List<VibeVideoItem>,
    selectedVideo: VibeVideoItem?,
    customization: CustomizationState,
    onSelectVideo: (VibeVideoItem) -> Unit,
    onToggleMutedOnly: (Boolean) -> Unit,
    onPickVideoFromStorage: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Music X Vibe",
            color = Color.White,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "پخش ویدیوی شخصی‌سازی‌شده بدون صدا در کادر پخش هنگام اجرای موزیک",
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(customization.cornerRadiusDp.dp))
                .background(Color.White.copy(alpha = 0.08f))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "حالت بی‌صدا (فقط تصویر ویدیو)",
                color = Color.White,
                fontSize = 14.sp
            )
            Switch(
                checked = customization.vibeVideoMutedOnly,
                onCheckedChange = onToggleMutedOnly
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = onPickVideoFromStorage,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("انتخاب ویدیو از حافظه گوشی")
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(videos, key = { it.id }) { video ->
                val isSelected = selectedVideo?.id == video.id
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (isSelected) Color.White.copy(alpha = 0.18f)
                            else Color.White.copy(alpha = 0.06f)
                        )
                        .clickable { onSelectVideo(video) }
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = video.displayName,
                        color = Color.White,
                        fontSize = 14.sp
                    )
                    if (isSelected) {
                        Text(
                            text = "فعال",
                            color = Color(0xFF7CE8FF),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
