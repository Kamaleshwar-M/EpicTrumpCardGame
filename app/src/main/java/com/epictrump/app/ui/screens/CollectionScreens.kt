package com.epictrump.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.epictrump.app.data.CatalogueCharacter
import com.epictrump.app.data.CollectionEpic
import com.epictrump.app.data.EpicTrumpCatalogue
import com.epictrump.app.ui.EpicPalette

@Composable
fun CardCollectionScreen(onBack: () -> Unit, onCharacter: (String) -> Unit) {
    var query by remember { mutableStateOf("") }
    var selectedEpic by remember { mutableStateOf<CollectionEpic?>(null) }
    val filtered = remember(query, selectedEpic) {
        EpicTrumpCatalogue.characters.filter { character ->
            (selectedEpic == null || character.epic == selectedEpic) &&
                character.name.contains(query.trim(), ignoreCase = true)
        }
    }

    Scaffold(containerColor = EpicPalette.Ink) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onBack) { Text("‹  Back", color = EpicPalette.Gold) }
                Text("Card Collection", color = EpicPalette.Parchment, fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
            }
            Text("100 CHARACTERS  •  50 RAMAYANA  •  50 MAHABHARATA", color = EpicPalette.Gold, fontSize = 10.sp, letterSpacing = 1.sp, modifier = Modifier.padding(horizontal = 20.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Search characters") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp)
            )
            Row(Modifier.padding(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = selectedEpic == null, onClick = { selectedEpic = null }, label = { Text("All") })
                CollectionEpic.values().forEach { epic ->
                    FilterChip(selected = selectedEpic == epic, onClick = { selectedEpic = epic }, label = { Text(epic.label) })
                }
            }
            if (filtered.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("No characters match these filters.", color = EpicPalette.Muted)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 142.dp),
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { character ->
                        CharacterTile(character) { onCharacter(character.id) }
                    }
                }
            }
        }
    }
}

@Composable
private fun CharacterTile(character: CatalogueCharacter, onClick: () -> Unit) {
    Surface(
        color = EpicPalette.Panel,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Column(Modifier.padding(9.dp)) {
            CharacterArtwork(
                assetPath = character.artworkAsset,
                label = character.name + " artwork",
                modifier = Modifier.fillMaxWidth().height(156.dp).clip(RoundedCornerShape(10.dp))
            )
            Text(character.name, color = EpicPalette.Parchment, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 9.dp))
            Text(character.epic.label.uppercase(), color = EpicPalette.Gold, fontSize = 9.sp, letterSpacing = .8.sp)
        }
    }
}

@Composable
fun CharacterDetailsScreen(cardId: String, onBack: () -> Unit) {
    val character = EpicTrumpCatalogue.characters.firstOrNull { it.id == cardId }
    Scaffold(containerColor = EpicPalette.Ink) { padding ->
        if (character == null) {
            Column(Modifier.fillMaxSize().padding(padding).padding(18.dp)) {
                TextButton(onClick = onBack) { Text("‹  Back", color = EpicPalette.Gold) }
                Text("Character not found", color = EpicPalette.Parchment)
            }
        } else {
            Column(Modifier.fillMaxSize().padding(padding).padding(18.dp)) {
                TextButton(onClick = onBack) { Text("‹  Back", color = EpicPalette.Gold) }
                CharacterArtwork(
                    character.artworkAsset,
                    character.name + " artwork",
                    Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(18.dp))
                )
                Spacer(Modifier.height(12.dp))
                Text(character.name, color = EpicPalette.Parchment, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                Text(character.epic.label, color = EpicPalette.Gold, fontSize = 13.sp)
                Text("Rank: not supplied", color = EpicPalette.Muted, modifier = Modifier.padding(top = 12.dp))
                Text("Attribute values: awaiting owner data", color = EpicPalette.Muted, fontSize = 12.sp)
                EpicTrumpCatalogue.attributeDefinitions.forEach { definition ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(definition.label, color = EpicPalette.Parchment)
                        Text("—", color = EpicPalette.Gold)
                    }
                }
            }
        }
    }
}
