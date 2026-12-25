package com.epictrump.app.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.epictrump.app.MainActivity
import com.epictrump.app.domain.CharacterCard
import com.epictrump.app.domain.Epic
import com.epictrump.app.domain.GameSession
import com.epictrump.app.domain.GameMode
import com.epictrump.app.domain.Phase
import com.epictrump.app.domain.Player
import com.epictrump.app.domain.RoundRecord
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GameplayExitUiTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun gameplayHomeOpensConfirmationAndCancelDoesNotRequestExit() {
        var requests = 0
        compose.setContent {
            GameplayScreen(
                session = activeSession(),
                viewerPlayerId = "p1",
                onHome = { requests++; true },
                onCallAttribute = {}
            )
        }

        compose.onNodeWithText("⌂ Home").assertIsDisplayed().performClick()
        compose.onNodeWithText("Leave Game?").assertIsDisplayed()
        compose.onNodeWithText("Cancel").performClick()
        compose.onNodeWithText("ROUND 0").assertIsDisplayed()
        assertEquals(0, requests)
    }

    @Test
    fun gameplayConfirmRequestsExitExactlyOnce() {
        var requests = 0
        compose.setContent {
            GameplayScreen(
                session = activeSession(),
                viewerPlayerId = "p1",
                onHome = { requests++; true },
                onCallAttribute = {}
            )
        }

        compose.onNodeWithText("⌂ Home").performClick()
        compose.onNodeWithText("Leave Game?").assertIsDisplayed()
        compose.onNodeWithText("Leave Game").performClick()
        assertEquals(1, requests)
    }

    @Test
    fun androidBackOpensTheSameGameplayConfirmation() {
        compose.setContent {
            GameplayScreen(
                session = activeSession(),
                viewerPlayerId = "p1",
                onHome = { true },
                onCallAttribute = {}
            )
        }

        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.onNodeWithText("Leave Game?").assertIsDisplayed()
        compose.onNodeWithText("Cancel").performClick()
    }

    @Test
    fun clashAndActiveResultScreensExposeHomeAction() {
        var requests = 0
        compose.setContent {
            ClashScreen(
                session = clashSession(),
                viewerPlayerId = "p1",
                onClaim = {},
                onHome = { requests++; true },
                onChooseAttribute = {}
            )
        }
        compose.onNodeWithText("⌂ Home").assertIsDisplayed()

        compose.setContent {
            RoundResultScreen(
                record = roundRecord(),
                pendingPotCount = 0,
                cardsCollected = 2,
                nextCaller = "Player 1",
                onContinue = {},
                onHome = { requests++; true }
            )
        }
        compose.onNodeWithText("⌂ Home").assertIsDisplayed().performClick()
        compose.onNodeWithText("Leave Game?").assertIsDisplayed()
        assertEquals(1, requests)
    }

    @Test
    fun endlessModeShowsNoCountdown() {
        compose.setContent {
            GameplayScreen(
                session = activeSession().copy(gameMode = GameMode.ENDLESS_MODE),
                viewerPlayerId = "p1",
                onCallAttribute = {}
            )
        }
        compose.onNodeWithText("No time limit").assertIsDisplayed()
    }

    private fun activeSession(): GameSession {
        val players = listOf(
            Player("p1", "Player 1", cards("p1", 25)),
            Player("p2", "Player 2", cards("p2", 25))
        )
        return GameSession(
            sessionId = "ui-gameplay",
            configuredPlayerCount = 2,
            configuredDeckSize = 50,
            players = players,
            phase = Phase.NORMAL_CALL,
            callerId = "p1"
        )
    }

    private fun clashSession(): GameSession {
        val p1 = cards("p1", 24)
        val p2 = cards("p2", 24)
        val pot = listOf(card("pot-1"), card("pot-2"))
        return GameSession(
            sessionId = "ui-clash",
            configuredPlayerCount = 2,
            configuredDeckSize = 50,
            players = listOf(Player("p1", "Player 1", p1), Player("p2", "Player 2", p2)),
            phase = Phase.CLASH_WAITING,
            pendingPot = pot,
            clashParticipants = setOf("p1", "p2")
        )
    }

    private fun roundRecord(): RoundRecord {
        val revealed = mapOf("p1" to card("result-1"), "p2" to card("result-2"))
        return RoundRecord(1, "p1", "POWER", revealed, mapOf("p1" to 8, "p2" to 4), "p1", false)
    }

    private fun cards(owner: String, count: Int): List<CharacterCard> =
        (0 until count).map { card("$owner-$it") }

    private fun card(id: String) = CharacterCard(
        id = id,
        name = id,
        epic = Epic.RAMAYANA,
        artworkAsset = "cards/$id.webp",
        rank = 1,
        attributes = mapOf(
            "POWER" to 8,
            "SPEED" to 7,
            "WISDOM" to 6,
            "STRATEGY" to 5,
            "COURAGE" to 4,
            "DEVOTION" to 3
        )
    )
}
