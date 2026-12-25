package com.epictrump.app.ui.screens

import android.os.SystemClock
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalDensity
import com.epictrump.app.data.CatalogueCharacter
import com.epictrump.app.data.EpicTrumpCatalogue
import com.epictrump.app.domain.PreparationOrder
import com.epictrump.app.ui.EpicPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun PreparationPreviewScreen(cards: List<CatalogueCharacter>, onBack: () -> Unit, onDeckLocked: (List<CatalogueCharacter>) -> String?) {
    val initialDeck = remember(cards) { cards }
    var orderedCards by remember(cards) { mutableStateOf(initialDeck) }
    var orderNumbers by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var lockedCards by remember { mutableStateOf<List<CatalogueCharacter>?>(null) }
    var timerExpired by rememberSaveable { mutableStateOf(false) }
    var isLocking by remember { mutableStateOf(false) }
    var lockError by remember { mutableStateOf<String?>(null) }
    var ready by remember { mutableStateOf(false) }
    var draggingId by remember { mutableStateOf<String?>(null) }
    var dragDelta by remember { mutableStateOf(Offset.Zero) }
    var dragPointer by remember { mutableStateOf(Offset.Zero) }
    var dropIndex by remember { mutableIntStateOf(-1) }
    val gridState = rememberLazyGridState()
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val startAt = rememberSaveable { SystemClock.elapsedRealtime() }
    var secondsLeft by rememberSaveable { mutableIntStateOf(45) }

    val latestOnDeckLocked by rememberUpdatedState(onDeckLocked)
    fun attemptLock() {
        if (!timerExpired || lockedCards != null || isLocking) return
        isLocking = true
        try {
            val finalDeck = PreparationOrder.lock(orderedCards, orderNumbers, CatalogueCharacter::id)
            val failure = latestOnDeckLocked(finalDeck)
            if (failure == null) {
                lockedCards = finalDeck
                lockError = null
            } else {
                lockError = failure
            }
        } catch (failure: Exception) {
            lockError = "Could not lock this deck: " + (failure.message ?: "unknown validation error") + ". Retry or leave the preview."
        } finally {
            isLocking = false
        }
    }

    LaunchedEffect(startAt, timerExpired) {
        if (timerExpired) {
            if (lockedCards == null && lockError == null) attemptLock()
            return@LaunchedEffect
        }
        val deadline = startAt + 45_000L
        while (true) {
            val seconds = ((deadline - SystemClock.elapsedRealtime() + 999L) / 1000L).toInt().coerceAtLeast(0)
            secondsLeft = seconds
            if (seconds == 0) {
                timerExpired = true
                break
            }
            delay(200)
        }
    }

    val warning = secondsLeft <= 10
    Scaffold(containerColor = EpicPalette.Ink) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onBack) { Text("‹ Back", color = EpicPalette.Gold) }
                Column(Modifier.weight(1f)) {
                    Text(when { lockedCards != null -> "Deck locked"; timerExpired -> "Preparation ended"; else -> "Arrange your deck" }, color = EpicPalette.Parchment, fontWeight = FontWeight.SemiBold)
                    Text("PREVIEW ONLY • No match is running", color = EpicPalette.Muted, fontSize = 9.sp, letterSpacing = .6.sp)
                }
                Surface(color = if (warning) EpicPalette.Maroon else EpicPalette.Panel, shape = RoundedCornerShape(12.dp)) {
                    Text(
                        "00:" + secondsLeft.toString().padStart(2, '0'),
                        color = if (warning) EpicPalette.Warning else EpicPalette.Gold,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                    )
                }
            }
            Text(
                orderedCards.size.toString() + " cards • Tap to assign/remove a number • Drag numbered cards only; unnumbered cards keep their dealt order",
                color = EpicPalette.Muted,
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
            )
            Text("For the scripted demo, leave this order unchanged and choose POWER.", color = EpicPalette.Gold, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 18.dp, vertical = 2.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                state = gridState,
                modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(orderedCards, key = { it.id }) { character ->
                    val number = orderNumbers[character.id]
                    val activeDrag = draggingId == character.id
                    Surface(
                        color = EpicPalette.Panel,
                        shape = RoundedCornerShape(13.dp),
                        tonalElevation = if (activeDrag) 8.dp else 0.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .pointerInput(character.id, lockedCards, orderedCards, orderNumbers) {
                                detectDragGesturesAfterLongPress(
                                    onDragStart = { local ->
                                        if (!timerExpired && lockedCards == null && character.id in orderNumbers) {
                                            val info = gridState.layoutInfo.visibleItemsInfo.firstOrNull { it.key == character.id }
                                            draggingId = character.id
                                            dragDelta = Offset.Zero
                                            dragPointer = Offset(
                                                (info?.offset?.x ?: 0) + local.x,
                                                (info?.offset?.y ?: 0) + local.y
                                            )
                                            dropIndex = orderedCards.indexOfFirst { it.id == character.id }
                                        }
                                    },
                                    onDrag = { change, amount ->
                                        if (!timerExpired && lockedCards == null && draggingId != null) {
                                            change.consume()
                                            dragDelta += amount
                                            val point = dragPointer + dragDelta
                                            val infos = gridState.layoutInfo.visibleItemsInfo
                                            val target = infos.firstOrNull { info ->
                                                point.x >= info.offset.x && point.x <= info.offset.x + info.size.width &&
                                                    point.y >= info.offset.y && point.y <= info.offset.y + info.size.height
                                            }
                                            if (target != null) dropIndex = target.index
                                            val end = gridState.layoutInfo.viewportEndOffset
                                            if (point.y > end - with(density) { 68.dp.toPx() }) scope.launch { gridState.scroll { scrollBy(18f) } }
                                            if (point.y < with(density) { 68.dp.toPx() }) scope.launch { gridState.scroll { scrollBy(-18f) } }
                                        }
                                    },
                                    onDragEnd = {
                                        val from = orderedCards.indexOfFirst { it.id == draggingId }
                                        val to = dropIndex.coerceIn(0, (orderedCards.size - 1).coerceAtLeast(0))
                                        if (!timerExpired && lockedCards == null && from >= 0 && to >= 0) {
                                            val result = PreparationOrder.moveAndRenumber(
                                                orderedCards, orderNumbers, from, to, CatalogueCharacter::id
                                            )
                                            orderedCards = result.cards
                                            orderNumbers = result.orderNumbers
                                        }
                                        draggingId = null
                                        dragDelta = Offset.Zero
                                        dropIndex = -1
                                    },
                                    onDragCancel = {
                                        draggingId = null
                                        dragDelta = Offset.Zero
                                        dropIndex = -1
                                    }
                                )
                            }
                            .clickable(enabled = !timerExpired && lockedCards == null && draggingId == null) {
                                orderNumbers = PreparationOrder.assignNext(character.id, orderNumbers)
                            }
                    ) {
                        Column(Modifier.padding(8.dp)) {
                            Box {
                                CharacterArtwork(
                                    character.artworkAsset,
                                    character.name + " artwork",
                                    Modifier.fillMaxWidth().height(142.dp)
                                )
                                if (number != null) {
                                    Surface(color = EpicPalette.Gold, shape = RoundedCornerShape(50), modifier = Modifier.align(Alignment.TopEnd).padding(6.dp)) {
                                        Text(number.toString(), color = EpicPalette.Ink, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp))
                                    }
                                }
                            }
                            Text(character.name, color = EpicPalette.Parchment, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 7.dp))
                            Text(character.epic.label, color = EpicPalette.Gold, fontSize = 10.sp)
                            Text("Rank —", color = EpicPalette.Muted, fontSize = 10.sp)
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { ready = !ready }, enabled = !timerExpired && lockedCards == null) {
                    Text(if (ready) "Ready • waiting for timer" else "Ready", color = EpicPalette.Gold)
                }
                Spacer(Modifier.weight(1f))
                Text("Ready does not shorten 45 seconds", color = EpicPalette.Muted, fontSize = 10.sp)
            }
            lockError?.let { message ->
                Surface(color = EpicPalette.Maroon, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp)) {
                    Column(Modifier.padding(12.dp)) {
                        Text(message, color = EpicPalette.Parchment, fontSize = 12.sp)
                        Spacer(Modifier.height(6.dp))
                        Button(onClick = { attemptLock() }, enabled = !isLocking) {
                            Text(if (isLocking) "Retrying…" else "Retry deck lock")
                        }
                    }
                }
            }
            if (timerExpired && lockedCards == null && lockError == null) {
                Text(if (isLocking) "Locking deck…" else "Preparation time ended; waiting to lock.", color = EpicPalette.Gold, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp))
            }
            if (lockedCards != null) {
                Text("Final deck locked in numbered-first order. Preview only.", color = EpicPalette.Gold, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp))
            }
        }
    }
}






