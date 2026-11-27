package com.example.myfirstapplication.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myfirstapplication.ui.util.updatedLabel

/** İnternet yokken gösterilen şerit: verinin ne zamandan kaldığını söyler */
@Composable
fun OfflineBanner(updatedAt: Long?, modifier: Modifier = Modifier) {
    val text = if (updatedAt != null) {
        "📡 Çevrimdışı · Son güncelleme ${updatedLabel(updatedAt)}"
    } else {
        "📡 Çevrimdışı · Kayıtlı veriler gösteriliyor"
    }
    Text(
        text,
        color = Color(0xFF3A2A00),
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFFFFD27A), RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp)
    )
}
