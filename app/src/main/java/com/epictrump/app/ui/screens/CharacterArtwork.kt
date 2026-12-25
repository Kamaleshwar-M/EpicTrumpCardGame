package com.epictrump.app.ui.screens

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.epictrump.app.ui.EpicPalette

@Composable
fun CharacterArtwork(assetPath: String, label: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val bitmap = produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, assetPath) {
        value = withContext(Dispatchers.IO) {
            runCatching { context.assets.open(assetPath).use { BitmapFactory.decodeStream(it)?.asImageBitmap() } }.getOrNull()
        }
    }
    if (bitmap.value != null) {
        Image(
            bitmap = bitmap.value!!,
            contentDescription = label,
            modifier = modifier,
            contentScale = ContentScale.Crop
        )
    } else {
        Box(
            modifier.background(EpicPalette.Panel).border(1.dp, EpicPalette.Gold.copy(alpha = .65f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("✦", color = EpicPalette.Gold, fontSize = 30.sp)
                Text("ARTWORK", color = EpicPalette.Muted, fontSize = 9.sp, letterSpacing = 1.5.sp)
                Text("PLACEHOLDER", color = EpicPalette.Muted, fontSize = 8.sp, letterSpacing = 1.sp)
            }
        }
    }
}
