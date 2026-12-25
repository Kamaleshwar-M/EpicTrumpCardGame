package com.epictrump.app.domain

sealed interface HostAction {
    data class NormalAttributeCall(val attributeKey: String) : HostAction
    data object ClaimClash : HostAction
    data class ClashAttributeCall(val attributeKey: String) : HostAction
    data object RequestElimination : HostAction
}

data class HostCommand(
    val commandId: String,
    val expectedRevision: Long,
    val playerId: String,
    val action: HostAction
)

data class HostCommandReceipt(
    val commandId: String,
    val playerId: String,
    val accepted: Boolean,
    val revision: Long,
    val reason: String? = null,
    val duplicate: Boolean = false
)

/**
 * Transport-independent host command boundary.
 *
 * The synchronized process method is the linearization point: commands are validated and applied
 * one at a time against the latest authoritative session. A network adapter should feed commands
 * in the order it accepts them from its receive queue.
 */
class HostCommandProcessor(
    initialSession: GameSession,
    private val engine: GameEngine = GameEngine(),
    private val elapsedRealtimeMillis: () -> Long = ::monotonicNowMillis
) {
    private data class SeenCommand(val command: HostCommand, val receipt: HostCommandReceipt)

    private var current = initialSession
    private val seenCommands = mutableMapOf<String, SeenCommand>()

    @Synchronized
    fun snapshot(): GameSession = current

    @Synchronized
    fun process(command: HostCommand): HostCommandReceipt {
        expireIfDue(elapsedRealtimeMillis())
        if (command.commandId.isBlank()) {
            return HostCommandReceipt("", command.playerId, false, current.revision, "Command ID is required.")
        }
        if (command.playerId.isBlank()) {
            return HostCommandReceipt(command.commandId, "", false, current.revision, "Player ID is required.")
        }

        val previous = seenCommands[command.commandId]
        if (previous != null) {
            return if (previous.command == command) {
                previous.receipt.copy(revision = current.revision, duplicate = true)
            } else {
                HostCommandReceipt(command.commandId, command.playerId, false, current.revision, "Command ID was reused with different content.")
            }
        }

        val receipt = when {
            command.expectedRevision != current.revision ->
                HostCommandReceipt(command.commandId, command.playerId, false, current.revision, "Stale session revision.")
            else -> apply(command)
        }
        seenCommands[command.commandId] = SeenCommand(command, receipt)
        return receipt
    }

    private fun apply(command: HostCommand): HostCommandReceipt {
        val result = when (val action = command.action) {
            is HostAction.NormalAttributeCall -> engine.callNormal(current, command.playerId, action.attributeKey)
            HostAction.ClaimClash -> engine.claimClash(current, command.playerId)
            is HostAction.ClashAttributeCall -> engine.callClash(current, command.playerId, action.attributeKey)
            HostAction.RequestElimination -> engine.eliminatePlayer(current, command.playerId)
        }
        return when (result) {
            is EngineResult.Updated -> {
                current = result.session
                HostCommandReceipt(command.commandId, command.playerId, true, current.revision)
            }
            is EngineResult.Rejected ->
                HostCommandReceipt(command.commandId, command.playerId, false, current.revision, result.reason)
        }
    }

    /** Called by the host timer loop; synchronization makes expiry atomic with command processing. */
    @Synchronized
    fun processTimerTick(): GameSession {
        expireIfDue(elapsedRealtimeMillis())
        return current
    }

    private fun expireIfDue(nowElapsedMillis: Long) {
        val deadline = current.deadlineElapsedMillis ?: return
        if (nowElapsedMillis < deadline) return
        when (val result = engine.expireMatch(current, nowElapsedMillis)) {
            is EngineResult.Updated -> current = result.session
            is EngineResult.Rejected -> Unit
        }
    }
}
