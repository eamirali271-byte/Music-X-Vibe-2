package com.musicxvibe.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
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

@Composable
fun CustomizationScreen(
    customization: CustomizationState,
    onUpdate: (CustomizationState) -> Unit,
    modifier: Modifier = Modifier
) {
    val presetColors = listOf(
        Color(0xFF0A0B0E),
        Color(0xFF14121D),
        Color(0xFF0D1924),
        Color(0xFF1B1216),
        Color(0xFF0E1A16)
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "شخصی‌سازی ظاهر و تعامل",
            color = Color.White,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        // Background color choices
        Text("رنگ پس‌زمینه", color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            presetColors.forEach { color ->
                val selected = customization.backgroundColor == color
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(color)
                        .border(
                            width = if (selected) 2.5.dp else 1.dp,
                            color = if (selected) Color.White else Color.White.copy(alpha = 0.3f),
                            shape = CircleShape
                        )
                        .clickable { onUpdate(customization.copy(backgroundColor = color)) }
                )
            }
        }

        // Blur intensity slider
        Text(
            text = "شدت محو شدن پس‌زمینه: ${customization.blurIntensityDp.toInt()}",
            color = Color.White,
            fontSize = 14.sp
        )
        Slider(
            value = customization.blurIntensityDp,
            onValueChange = { onUpdate(customization.copy(blurIntensityDp = it)) },
            valueRange = 0f..45f
        )

        // Corner radius slider for cards and sections
        Text(
            text = "گردی لبه‌ها: ${customization.cornerRadiusDp.toInt()}dp",
            color = Color.White,
            fontSize = 14.sp
        )
        Slider(
            value = customization.cornerRadiusDp,
            onValueChange = { onUpdate(customization.copy(cornerRadiusDp = it)) },
            valueRange = 4f..40f
        )

        // Smart unblur on touch toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "کاهش محو بودن هنگام لمس و اسکرول پشت کارت",
                color = Color.White,
                fontSize = 14.sp,
                modifier = Modifier.weight(1f)
            )
            Switch(
                checked = customization.unblurWhileTouching,
                onCheckedChange = { onUpdate(customization.copy(unblurWhileTouching = it)) }
            )
        }

        Spacer(modifier = Modifier.height(64.dp))
    }
}
