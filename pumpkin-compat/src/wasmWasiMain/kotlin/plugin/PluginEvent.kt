package plugin

import pumpkin.Event

/**
 * Java-compatible event wrapper over Pumpkin's v0.2 event resource.
 *
 * The generated v0.2 API exposes events as a borrowed resource. Java plugins
 * expect the v0.1-shaped mutable event objects, so this layer decodes the
 * resource, lets the listener mutate the record, and writes it back only for
 * blocking handlers.
 */
sealed class PluginEvent {
    internal abstract fun writeBack(event: Event.Event): Result<Unit>
    internal open fun cleanup() {}
    open var isCancelled: Boolean = false

    class PlayerJoinEvent(val value: Event.PlayerJoinEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var joinMessage
            get() = value.joinMessage
            set(newValue) { value.joinMessage = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerJoin(value)
        override fun cleanup() {
            value.player.close()
            value.joinMessage.close()
        }
    }

    class PlayerLeaveEvent(val value: Event.PlayerLeaveEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var leaveMessage
            get() = value.leaveMessage
            set(newValue) { value.leaveMessage = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerLeave(value)
        override fun cleanup() {
            value.player.close()
            value.leaveMessage.close()
        }
    }

    class PlayerTransferEvent(val value: Event.PlayerTransferEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var host
            get() = value.host
            set(newValue) { value.host = newValue }
        var port
            get() = value.port
            set(newValue) { value.port = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerTransfer(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerLoginEvent(val value: Event.PlayerLoginEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var kickMessage
            get() = value.kickMessage
            set(newValue) { value.kickMessage = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerLogin(value)
        override fun cleanup() {
            value.player.close()
            value.kickMessage.close()
        }
    }

    class PlayerChatEvent(val value: Event.PlayerChatEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var message
            get() = value.message
            set(newValue) { value.message = newValue }
        var recipients
            get() = value.recipients
            set(newValue) { value.recipients = newValue }
        var signature
            get() = value.signature
            set(newValue) { value.signature = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerChat(value)
        override fun cleanup() {
            value.player.close()
            value.recipients.forEach { it.close() }
        }
    }

    class PlayerCommandSendEvent(val value: Event.PlayerCommandSendEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var commands
            get() = value.commands
            set(newValue) { value.commands = newValue }
        var command
            get() = value.commands.firstOrNull() ?: ""
            set(newValue) { value.commands = listOf(newValue) }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerCommandSend(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerPermissionCheckEvent(val value: Event.PlayerPermissionCheckEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var permission
            get() = value.permission
            set(newValue) { value.permission = newValue }
        var permissionResult
            get() = value.permissionResult
            set(newValue) { value.permissionResult = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerPermissionCheck(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerMoveEvent(val value: Event.PlayerMoveEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var fromPosition
            get() = value.fromPosition
            set(newValue) { value.fromPosition = newValue }
        var toPosition
            get() = value.toPosition
            set(newValue) { value.toPosition = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerMove(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerTeleportEvent(val value: Event.PlayerTeleportEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var fromPosition
            get() = value.fromPosition
            set(newValue) { value.fromPosition = newValue }
        var toPosition
            get() = value.toPosition
            set(newValue) { value.toPosition = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerTeleport(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerChangeWorldEvent(val value: Event.PlayerChangeWorldEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var previousWorld
            get() = value.previousWorld
            set(newValue) { value.previousWorld = newValue }
        var newWorld
            get() = value.newWorld
            set(newValue) { value.newWorld = newValue }
        var position
            get() = value.position
            set(newValue) { value.position = newValue }
        var yaw
            get() = value.yaw
            set(newValue) { value.yaw = newValue }
        var pitch
            get() = value.pitch
            set(newValue) { value.pitch = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerChangeWorld(value)
        override fun cleanup() {
            value.player.close()
            value.previousWorld.close()
            value.newWorld.close()
        }
    }

    class PlayerRespawnEvent(val value: Event.PlayerRespawnEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var previousWorld
            get() = value.previousWorld
            set(newValue) { value.previousWorld = newValue }
        var respawnedWorld
            get() = value.respawnedWorld
            set(newValue) { value.respawnedWorld = newValue }
        var position
            get() = value.position
            set(newValue) { value.position = newValue }
        var yaw
            get() = value.yaw
            set(newValue) { value.yaw = newValue }
        var pitch
            get() = value.pitch
            set(newValue) { value.pitch = newValue }
        var alive
            get() = value.alive
            set(newValue) { value.alive = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerRespawn(value)
        override fun cleanup() {
            value.player.close()
            value.previousWorld.close()
            value.respawnedWorld.close()
        }
    }

    class PlayerExpChangeEvent(val value: Event.PlayerExpChangeEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var amount
            get() = value.amount
            set(newValue) { value.amount = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerExpChange(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerItemHeldEvent(val value: Event.PlayerItemHeldEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var previousSlot
            get() = value.previousSlot
            set(newValue) { value.previousSlot = newValue }
        var newSlot
            get() = value.newSlot
            set(newValue) { value.newSlot = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerItemHeld(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerChangedMainHandEvent(val value: Event.PlayerChangedMainHandEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var mainHand
            get() = value.mainHand
            set(newValue) { value.mainHand = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerChangedMainHand(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerGamemodeChangeEvent(val value: Event.PlayerGamemodeChangeEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var previousGamemode
            get() = value.previousGamemode
            set(newValue) { value.previousGamemode = newValue }
        var newGamemode
            get() = value.newGamemode
            set(newValue) { value.newGamemode = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerGamemodeChange(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerCustomPayloadEvent(val value: Event.PlayerCustomPayloadEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var channel
            get() = value.channel
            set(newValue) { value.channel = newValue }
        var `data`
            get() = value.`data`
            set(newValue) { value.`data` = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerCustomPayload(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerFishEvent(val value: Event.PlayerFishEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var caughtUuid
            get() = value.caughtUuid
            set(newValue) { value.caughtUuid = newValue }
        var caughtType
            get() = value.caughtType
            set(newValue) { value.caughtType = newValue }
        var hookUuid
            get() = value.hookUuid
            set(newValue) { value.hookUuid = newValue }
        var state
            get() = value.state
            set(newValue) { value.state = newValue }
        var hand
            get() = value.hand
            set(newValue) { value.hand = newValue }
        var expToDrop
            get() = value.expToDrop
            set(newValue) { value.expToDrop = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerFish(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerEggThrowEvent(val value: Event.PlayerEggThrowEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var eggUuid
            get() = value.eggUuid
            set(newValue) { value.eggUuid = newValue }
        var hatching
            get() = value.hatching
            set(newValue) { value.hatching = newValue }
        var numHatches
            get() = value.numHatches
            set(newValue) { value.numHatches = newValue }
        var hatchingType
            get() = value.hatchingType
            set(newValue) { value.hatchingType = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerEggThrow(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerInteractUnknownEntityEvent(val value: Event.PlayerInteractUnknownEntityEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var action
            get() = value.action
            set(newValue) { value.action = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerInteractUnknownEntity(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerInteractEntityEvent(val value: Event.PlayerInteractEntityEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var action
            get() = value.action
            set(newValue) { value.action = newValue }
        var sneaking
            get() = value.sneaking
            set(newValue) { value.sneaking = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerInteractEntity(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerInteractEvent(val value: Event.PlayerInteractEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var action
            get() = value.action
            set(newValue) { value.action = newValue }
        var clickedPos
            get() = value.clickedPos
            set(newValue) { value.clickedPos = newValue }
        var clickedFace
            get() = value.clickedFace
            set(newValue) { value.clickedFace = newValue }
        var hand
            get() = value.hand
            set(newValue) { value.hand = newValue }
        var block
            get() = value.block
            set(newValue) { value.block = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerInteract(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerToggleSneakEvent(val value: Event.PlayerToggleSneakEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var isSneaking
            get() = value.isSneaking
            set(newValue) { value.isSneaking = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerToggleSneak(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerToggleFlightEvent(val value: Event.PlayerToggleFlightEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var isFlying
            get() = value.isFlying
            set(newValue) { value.isFlying = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerToggleFlight(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerToggleSprintEvent(val value: Event.PlayerToggleSprintEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var isSprinting
            get() = value.isSprinting
            set(newValue) { value.isSprinting = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerToggleSprint(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class InventoryClickEvent(val value: Event.InventoryClickEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var windowType
            get() = value.windowType
            set(newValue) { value.windowType = newValue }
        var clickType
            get() = value.clickType
            set(newValue) { value.clickType = newValue }
        var slot
            get() = value.slot
            set(newValue) { value.slot = newValue }
        var rawSlot
            get() = value.rawSlot
            set(newValue) { value.rawSlot = newValue }
        var clickedItem
            get() = value.clickedItem
            set(newValue) { value.clickedItem = newValue }
        var cursor
            get() = value.cursor
            set(newValue) { value.cursor = newValue }
        var hotbarButton
            get() = value.hotbarButton
            set(newValue) { value.hotbarButton = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setInventoryClick(value)
        override fun cleanup() {
            value.player.close()
            value.clickedItem?.close()
            value.cursor?.close()
        }
    }

    class InventoryCloseEvent(val value: Event.InventoryCloseEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var windowType
            get() = value.windowType
            set(newValue) { value.windowType = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setInventoryClose(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class BlockRedstoneEvent(val value: Event.BlockRedstoneEvent) : PluginEvent() {
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var stateId
            get() = value.stateId
            set(newValue) { value.stateId = newValue }
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var oldCurrent
            get() = value.oldCurrent
            set(newValue) { value.oldCurrent = newValue }
        var newCurrent
            get() = value.newCurrent
            set(newValue) { value.newCurrent = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setBlockRedstone(value)
        override fun cleanup() {
            value.targetWorld.close()
        }
    }

    class BlockBreakEvent(val value: Event.BlockBreakEvent) : PluginEvent() {
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var block
            get() = value.block
            set(newValue) { value.block = newValue }
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var exp
            get() = value.exp
            set(newValue) { value.exp = newValue }
        var shouldDrop
            get() = value.shouldDrop
            set(newValue) { value.shouldDrop = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setBlockBreak(value)
        override fun cleanup() {
            value.targetWorld.close()
            value.player?.close()
        }
    }

    class BlockBurnEvent(val value: Event.BlockBurnEvent) : PluginEvent() {
        var ignitingBlock
            get() = value.ignitingBlock
            set(newValue) { value.ignitingBlock = newValue }
        var block
            get() = value.block
            set(newValue) { value.block = newValue }
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setBlockBurn(value)
        override fun cleanup() {
            value.targetWorld.close()
        }
    }

    class BlockDestroyEvent(val value: Event.BlockDestroyEvent) : PluginEvent() {
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var block
            get() = value.block
            set(newValue) { value.block = newValue }
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var shouldDrop
            get() = value.shouldDrop
            set(newValue) { value.shouldDrop = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setBlockDestroy(value)
        override fun cleanup() {
            value.targetWorld.close()
        }
    }

    class BlockCanBuildEvent(val value: Event.BlockCanBuildEvent) : PluginEvent() {
        var blockToBuild
            get() = value.blockToBuild
            set(newValue) { value.blockToBuild = newValue }
        var buildable
            get() = value.buildable
            set(newValue) { value.buildable = newValue }
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var block
            get() = value.block
            set(newValue) { value.block = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setBlockCanBuild(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class BlockGrowEvent(val value: Event.BlockGrowEvent) : PluginEvent() {
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var oldBlock
            get() = value.oldBlock
            set(newValue) { value.oldBlock = newValue }
        var oldStateId
            get() = value.oldStateId
            set(newValue) { value.oldStateId = newValue }
        var newBlock
            get() = value.newBlock
            set(newValue) { value.newBlock = newValue }
        var newStateId
            get() = value.newStateId
            set(newValue) { value.newStateId = newValue }
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setBlockGrow(value)
        override fun cleanup() {
            value.targetWorld.close()
        }
    }

    class BlockPlaceEvent(val value: Event.BlockPlaceEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var blockPlaced
            get() = value.blockPlaced
            set(newValue) { value.blockPlaced = newValue }
        var blockPlacedAgainst
            get() = value.blockPlacedAgainst
            set(newValue) { value.blockPlacedAgainst = newValue }
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var canBuild
            get() = value.canBuild
            set(newValue) { value.canBuild = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setBlockPlace(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class DialogClickActionEvent(val value: Event.DialogClickActionEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var id
            get() = value.id
            set(newValue) { value.id = newValue }
        var payload
            get() = value.payload
            set(newValue) { value.payload = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setDialogClickAction(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class DialogShowEvent(val value: Event.DialogShowEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var dialog
            get() = value.dialog
            set(newValue) { value.dialog = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setDialogShow(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class DialogClearEvent(val value: Event.DialogClearEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setDialogClear(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class BedrockFormResponseEvent(val value: Event.BedrockFormResponseEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var formId
            get() = value.formId
            set(newValue) { value.formId = newValue }
        var responseData
            get() = value.responseData
            set(newValue) { value.responseData = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setBedrockFormResponse(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class ServerCommandEvent(val value: Event.ServerCommandEvent) : PluginEvent() {
        var command
            get() = value.command
            set(newValue) { value.command = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setServerCommand(value)
    }

    class ServerListPingEvent(val value: Event.ServerListPingEvent) : PluginEvent() {
        var hostname
            get() = value.hostname
            set(newValue) { value.hostname = newValue }
        var address
            get() = value.address
            set(newValue) { value.address = newValue }
        var motd
            get() = value.motd
            set(newValue) { value.motd = newValue }
        var maxPlayers
            get() = value.maxPlayers
            set(newValue) { value.maxPlayers = newValue }
        var numPlayers
            get() = value.numPlayers
            set(newValue) { value.numPlayers = newValue }
        var favicon
            get() = value.favicon
            set(newValue) { value.favicon = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setServerListPing(value)
        override fun cleanup() {
            value.motd.close()
        }
    }

    class ServerLoadEvent(val value: Event.ServerLoadEvent) : PluginEvent() {
        var loadType
            get() = value.loadType
            set(newValue) { value.loadType = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setServerLoad(value)
    }

    class SpawnChangeEvent(val value: Event.SpawnChangeEvent) : PluginEvent() {
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var previousPosition
            get() = value.previousPosition
            set(newValue) { value.previousPosition = newValue }
        var previousYaw
            get() = value.previousYaw
            set(newValue) { value.previousYaw = newValue }
        var previousPitch
            get() = value.previousPitch
            set(newValue) { value.previousPitch = newValue }
        var newPosition
            get() = value.newPosition
            set(newValue) { value.newPosition = newValue }
        var newYaw
            get() = value.newYaw
            set(newValue) { value.newYaw = newValue }
        var newPitch
            get() = value.newPitch
            set(newValue) { value.newPitch = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setSpawnChange(value)
        override fun cleanup() {
            value.targetWorld.close()
        }
    }

    class ServerBroadcastEvent(val value: Event.ServerBroadcastEvent) : PluginEvent() {
        var message
            get() = value.message
            set(newValue) { value.message = newValue }
        var sender
            get() = value.sender
            set(newValue) { value.sender = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setServerBroadcast(value)
        override fun cleanup() {
            value.message.close()
            value.sender.close()
        }
    }

    class ServerTickStartEvent(val value: Event.ServerTickStartEvent) : PluginEvent() {
        var tick
            get() = value.tick
            set(newValue) { value.tick = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setServerTickStart(value)
    }

    class ServerTickEndEvent(val value: Event.ServerTickEndEvent) : PluginEvent() {
        var tick
            get() = value.tick
            set(newValue) { value.tick = newValue }
        var durationNanos
            get() = value.durationNanos
            set(newValue) { value.durationNanos = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setServerTickEnd(value)
    }

    class TabCompleteEvent(val value: Event.TabCompleteEvent) : PluginEvent() {
        var buffer
            get() = value.buffer
            set(newValue) { value.buffer = newValue }
        var completions
            get() = value.completions
            set(newValue) { value.completions = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setTabComplete(value)
    }

    class PluginEnableEvent(val value: Event.PluginEnableEvent) : PluginEvent() {
        var pluginName
            get() = value.pluginName
            set(newValue) { value.pluginName = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPluginEnable(value)
    }

    class PluginDisableEvent(val value: Event.PluginDisableEvent) : PluginEvent() {
        var pluginName
            get() = value.pluginName
            set(newValue) { value.pluginName = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPluginDisable(value)
    }

    class ServiceRegisterEvent(val value: Event.ServiceRegisterEvent) : PluginEvent() {
        var serviceName
            get() = value.serviceName
            set(newValue) { value.serviceName = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setServiceRegister(value)
    }

    class ServiceUnregisterEvent(val value: Event.ServiceUnregisterEvent) : PluginEvent() {
        var serviceName
            get() = value.serviceName
            set(newValue) { value.serviceName = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setServiceUnregister(value)
    }

    class PacketReceivedEvent(val value: Event.PacketReceivedEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var packet
            get() = value.packet
            set(newValue) { value.packet = newValue }
        var packetId
            get() = value.packetId
            set(newValue) { value.packetId = newValue }
        var rawPayload
            get() = value.rawPayload
            set(newValue) { value.rawPayload = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPacketReceived(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PacketSentEvent(val value: Event.PacketSentEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var packet
            get() = value.packet
            set(newValue) { value.packet = newValue }
        var packetId
            get() = value.packetId
            set(newValue) { value.packetId = newValue }
        var rawPayload
            get() = value.rawPayload
            set(newValue) { value.rawPayload = newValue }
        var extraPackets
            get() = value.extraPackets
            set(newValue) { value.extraPackets = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPacketSent(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class JavaConnectionPacketReceivedEvent(val value: Event.JavaConnectionPacketReceivedEvent) : PluginEvent() {
        var connectionId
            get() = value.connectionId
            set(newValue) { value.connectionId = newValue }
        var version
            get() = value.version
            set(newValue) { value.version = newValue }
        var state
            get() = value.state
            set(newValue) { value.state = newValue }
        var packetId
            get() = value.packetId
            set(newValue) { value.packetId = newValue }
        var rawPayload
            get() = value.rawPayload
            set(newValue) { value.rawPayload = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setJavaConnectionPacketReceived(value)
    }

    class JavaConnectionPacketSentEvent(val value: Event.JavaConnectionPacketSentEvent) : PluginEvent() {
        var connectionId
            get() = value.connectionId
            set(newValue) { value.connectionId = newValue }
        var version
            get() = value.version
            set(newValue) { value.version = newValue }
        var state
            get() = value.state
            set(newValue) { value.state = newValue }
        var packetId
            get() = value.packetId
            set(newValue) { value.packetId = newValue }
        var rawPayload
            get() = value.rawPayload
            set(newValue) { value.rawPayload = newValue }
        var extraPackets
            get() = value.extraPackets
            set(newValue) { value.extraPackets = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setJavaConnectionPacketSent(value)
    }

    class BedrockConnectionPacketReceivedEvent(val value: Event.BedrockConnectionPacketReceivedEvent) : PluginEvent() {
        var connectionId
            get() = value.connectionId
            set(newValue) { value.connectionId = newValue }
        var protocolVersion
            get() = value.protocolVersion
            set(newValue) { value.protocolVersion = newValue }
        var version
            get() = value.version
            set(newValue) { value.version = newValue }
        var packetId
            get() = value.packetId
            set(newValue) { value.packetId = newValue }
        var rawPayload
            get() = value.rawPayload
            set(newValue) { value.rawPayload = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setBedrockConnectionPacketReceived(value)
    }

    class BedrockConnectionPacketSentEvent(val value: Event.BedrockConnectionPacketSentEvent) : PluginEvent() {
        var connectionId
            get() = value.connectionId
            set(newValue) { value.connectionId = newValue }
        var protocolVersion
            get() = value.protocolVersion
            set(newValue) { value.protocolVersion = newValue }
        var version
            get() = value.version
            set(newValue) { value.version = newValue }
        var packetId
            get() = value.packetId
            set(newValue) { value.packetId = newValue }
        var rawPayload
            get() = value.rawPayload
            set(newValue) { value.rawPayload = newValue }
        var extraPackets
            get() = value.extraPackets
            set(newValue) { value.extraPackets = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setBedrockConnectionPacketSent(value)
    }

    class ChunkLoadEvent(val value: Event.ChunkLoadEvent) : PluginEvent() {
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var chunkX
            get() = value.chunkX
            set(newValue) { value.chunkX = newValue }
        var chunkZ
            get() = value.chunkZ
            set(newValue) { value.chunkZ = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setChunkLoad(value)
        override fun cleanup() {
            value.targetWorld.close()
        }
    }

    class ChunkSaveEvent(val value: Event.ChunkSaveEvent) : PluginEvent() {
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var chunkX
            get() = value.chunkX
            set(newValue) { value.chunkX = newValue }
        var chunkZ
            get() = value.chunkZ
            set(newValue) { value.chunkZ = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setChunkSave(value)
        override fun cleanup() {
            value.targetWorld.close()
        }
    }

    class ChunkSendEvent(val value: Event.ChunkSendEvent) : PluginEvent() {
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var chunkX
            get() = value.chunkX
            set(newValue) { value.chunkX = newValue }
        var chunkZ
            get() = value.chunkZ
            set(newValue) { value.chunkZ = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setChunkSend(value)
        override fun cleanup() {
            value.targetWorld.close()
        }
    }

    class EntityDamageEvent(val value: Event.EntityDamageEvent) : PluginEvent() {
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var damage
            get() = value.damage
            set(newValue) { value.damage = newValue }
        var damageType
            get() = value.damageType
            set(newValue) { value.damageType = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityDamage(value)
        override fun cleanup() {
            value.targetWorld.close()
        }
    }

    class EntityDeathEvent(val value: Event.EntityDeathEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var droppedExp
            get() = value.droppedExp
            set(newValue) { value.droppedExp = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityDeath(value)
    }

    class PlayerDeathEvent(val value: Event.PlayerDeathEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var deathMessage
            get() = value.deathMessage
            set(newValue) { value.deathMessage = newValue }
        var droppedExp
            get() = value.droppedExp
            set(newValue) { value.droppedExp = newValue }
        var keepInventory
            get() = value.keepInventory
            set(newValue) { value.keepInventory = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerDeath(value)
        override fun cleanup() {
            value.player.close()
            value.deathMessage.close()
        }
    }

    class EntitySpawnEvent(val value: Event.EntitySpawnEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var entityType
            get() = value.entityType
            set(newValue) { value.entityType = newValue }
        var position
            get() = value.position
            set(newValue) { value.position = newValue }
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntitySpawn(value)
        override fun cleanup() {
            value.targetWorld.close()
        }
    }

    class EntityCombustEvent(val value: Event.EntityCombustEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var durationSecs
            get() = value.durationSecs
            set(newValue) { value.durationSecs = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityCombust(value)
    }

    class EntityRegainHealthEvent(val value: Event.EntityRegainHealthEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var amount
            get() = value.amount
            set(newValue) { value.amount = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityRegainHealth(value)
    }

    class EntityAirChangeEvent(val value: Event.EntityAirChangeEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var amount
            get() = value.amount
            set(newValue) { value.amount = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityAirChange(value)
    }

    class EntityBreedEvent(val value: Event.EntityBreedEvent) : PluginEvent() {
        var fatherId
            get() = value.fatherId
            set(newValue) { value.fatherId = newValue }
        var motherId
            get() = value.motherId
            set(newValue) { value.motherId = newValue }
        var childId
            get() = value.childId
            set(newValue) { value.childId = newValue }
        var experience
            get() = value.experience
            set(newValue) { value.experience = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityBreed(value)
    }

    class EntityDismountEvent(val value: Event.EntityDismountEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var dismountedId
            get() = value.dismountedId
            set(newValue) { value.dismountedId = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityDismount(value)
    }

    class EntityDyeEvent(val value: Event.EntityDyeEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var color
            get() = value.color
            set(newValue) { value.color = newValue }
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityDye(value)
        override fun cleanup() {
            value.player?.close()
        }
    }

    class EntityEnterLoveModeEvent(val value: Event.EntityEnterLoveModeEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var humanEntityId
            get() = value.humanEntityId
            set(newValue) { value.humanEntityId = newValue }
        var ticksInLove
            get() = value.ticksInLove
            set(newValue) { value.ticksInLove = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityEnterLoveMode(value)
    }

    class EntityExplodeEvent(val value: Event.EntityExplodeEvent) : PluginEvent() {
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var position
            get() = value.position
            set(newValue) { value.position = newValue }
        var yieldRate
            get() = value.yieldRate
            set(newValue) { value.yieldRate = newValue }
        var affectedBlocks
            get() = value.affectedBlocks
            set(newValue) { value.affectedBlocks = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityExplode(value)
        override fun cleanup() {
            value.targetWorld.close()
        }
    }

    class EntityMountEvent(val value: Event.EntityMountEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var mountedId
            get() = value.mountedId
            set(newValue) { value.mountedId = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityMount(value)
    }

    class EntityPickupItemEvent(val value: Event.EntityPickupItemEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var itemName
            get() = value.itemName
            set(newValue) { value.itemName = newValue }
        var count
            get() = value.count
            set(newValue) { value.count = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityPickupItem(value)
    }

    class EntityPortalEvent(val value: Event.EntityPortalEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var portalPos
            get() = value.portalPos
            set(newValue) { value.portalPos = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityPortal(value)
    }

    class EntityResurrectEvent(val value: Event.EntityResurrectEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityResurrect(value)
    }

    class EntityShootBowEvent(val value: Event.EntityShootBowEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var weaponName
            get() = value.weaponName
            set(newValue) { value.weaponName = newValue }
        var force
            get() = value.force
            set(newValue) { value.force = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityShootBow(value)
    }

    class EntityTameEvent(val value: Event.EntityTameEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var owner
            get() = value.owner
            set(newValue) { value.owner = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityTame(value)
        override fun cleanup() {
            value.owner.close()
        }
    }

    class EntityTargetEvent(val value: Event.EntityTargetEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var targetId
            get() = value.targetId
            set(newValue) { value.targetId = newValue }
        var reason
            get() = value.reason
            set(newValue) { value.reason = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityTarget(value)
    }

    class EntityTeleportEvent(val value: Event.EntityTeleportEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var fromPosition
            get() = value.fromPosition
            set(newValue) { value.fromPosition = newValue }
        var toPosition
            get() = value.toPosition
            set(newValue) { value.toPosition = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityTeleport(value)
    }

    class EntityToggleGlideEvent(val value: Event.EntityToggleGlideEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var isGliding
            get() = value.isGliding
            set(newValue) { value.isGliding = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityToggleGlide(value)
    }

    class EntityTransformEvent(val value: Event.EntityTransformEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var newEntityId
            get() = value.newEntityId
            set(newValue) { value.newEntityId = newValue }
        var transformReason
            get() = value.transformReason
            set(newValue) { value.transformReason = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityTransform(value)
    }

    class PlayerItemConsumeEvent(val value: Event.PlayerItemConsumeEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var itemName
            get() = value.itemName
            set(newValue) { value.itemName = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerItemConsume(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerItemDamageEvent(val value: Event.PlayerItemDamageEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var itemName
            get() = value.itemName
            set(newValue) { value.itemName = newValue }
        var damage
            get() = value.damage
            set(newValue) { value.damage = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerItemDamage(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerDropItemEvent(val value: Event.PlayerDropItemEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var itemName
            get() = value.itemName
            set(newValue) { value.itemName = newValue }
        var count
            get() = value.count
            set(newValue) { value.count = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerDropItem(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerBedEnterEvent(val value: Event.PlayerBedEnterEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var bedPos
            get() = value.bedPos
            set(newValue) { value.bedPos = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerBedEnter(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerBedLeaveEvent(val value: Event.PlayerBedLeaveEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var bedPos
            get() = value.bedPos
            set(newValue) { value.bedPos = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerBedLeave(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerBucketEmptyEvent(val value: Event.PlayerBucketEmptyEvent) : PluginEvent() {
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var bucket
            get() = value.bucket
            set(newValue) { value.bucket = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerBucketEmpty(value)
        override fun cleanup() {
            value.targetWorld.close()
            value.player.close()
        }
    }

    class PlayerBucketFillEvent(val value: Event.PlayerBucketFillEvent) : PluginEvent() {
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var bucket
            get() = value.bucket
            set(newValue) { value.bucket = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerBucketFill(value)
        override fun cleanup() {
            value.targetWorld.close()
            value.player.close()
        }
    }

    class BlockDamageEvent(val value: Event.BlockDamageEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var instaBreak
            get() = value.instaBreak
            set(newValue) { value.instaBreak = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setBlockDamage(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class BlockIgniteEvent(val value: Event.BlockIgniteEvent) : PluginEvent() {
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setBlockIgnite(value)
    }

    class BlockFromToEvent(val value: Event.BlockFromToEvent) : PluginEvent() {
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var fromPos
            get() = value.fromPos
            set(newValue) { value.fromPos = newValue }
        var toPos
            get() = value.toPos
            set(newValue) { value.toPos = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setBlockFromTo(value)
        override fun cleanup() {
            value.targetWorld.close()
        }
    }

    class BlockFormEvent(val value: Event.BlockFormEvent) : PluginEvent() {
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setBlockForm(value)
        override fun cleanup() {
            value.targetWorld.close()
        }
    }

    class BlockFadeEvent(val value: Event.BlockFadeEvent) : PluginEvent() {
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setBlockFade(value)
        override fun cleanup() {
            value.targetWorld.close()
        }
    }

    class BlockDispenseEvent(val value: Event.BlockDispenseEvent) : PluginEvent() {
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var itemName
            get() = value.itemName
            set(newValue) { value.itemName = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setBlockDispense(value)
    }

    class BlockExplodeEvent(val value: Event.BlockExplodeEvent) : PluginEvent() {
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var yieldRate
            get() = value.yieldRate
            set(newValue) { value.yieldRate = newValue }
        var affectedBlocks
            get() = value.affectedBlocks
            set(newValue) { value.affectedBlocks = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setBlockExplode(value)
        override fun cleanup() {
            value.targetWorld.close()
        }
    }

    class BlockPhysicsEvent(val value: Event.BlockPhysicsEvent) : PluginEvent() {
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var changedPos
            get() = value.changedPos
            set(newValue) { value.changedPos = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setBlockPhysics(value)
        override fun cleanup() {
            value.targetWorld.close()
        }
    }

    class BlockPistonExtendEvent(val value: Event.BlockPistonExtendEvent) : PluginEvent() {
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var direction
            get() = value.direction
            set(newValue) { value.direction = newValue }
        var blocks
            get() = value.blocks
            set(newValue) { value.blocks = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setBlockPistonExtend(value)
        override fun cleanup() {
            value.targetWorld.close()
        }
    }

    class BlockPistonRetractEvent(val value: Event.BlockPistonRetractEvent) : PluginEvent() {
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var direction
            get() = value.direction
            set(newValue) { value.direction = newValue }
        var blocks
            get() = value.blocks
            set(newValue) { value.blocks = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setBlockPistonRetract(value)
        override fun cleanup() {
            value.targetWorld.close()
        }
    }

    class NotePlayEvent(val value: Event.NotePlayEvent) : PluginEvent() {
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var instrument
            get() = value.instrument
            set(newValue) { value.instrument = newValue }
        var note
            get() = value.note
            set(newValue) { value.note = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setNotePlay(value)
    }

    class SignChangeEvent(val value: Event.SignChangeEvent) : PluginEvent() {
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var lines
            get() = value.lines
            set(newValue) { value.lines = newValue }
        var isFrontText
            get() = value.isFrontText
            set(newValue) { value.isFrontText = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setSignChange(value)
        override fun cleanup() {
            value.targetWorld.close()
            value.player.close()
        }
    }

    class SpongeAbsorbEvent(val value: Event.SpongeAbsorbEvent) : PluginEvent() {
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setSpongeAbsorb(value)
        override fun cleanup() {
            value.targetWorld.close()
        }
    }

    class TntPrimeEvent(val value: Event.TntPrimeEvent) : PluginEvent() {
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var primeReason
            get() = value.primeReason
            set(newValue) { value.primeReason = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setTntPrime(value)
    }

    class WeatherChangeEvent(val value: Event.WeatherChangeEvent) : PluginEvent() {
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var toWeatherState
            get() = value.toWeatherState
            set(newValue) { value.toWeatherState = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setWeatherChange(value)
        override fun cleanup() {
            value.targetWorld.close()
        }
    }

    class ThunderChangeEvent(val value: Event.ThunderChangeEvent) : PluginEvent() {
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var toThunderState
            get() = value.toThunderState
            set(newValue) { value.toThunderState = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setThunderChange(value)
        override fun cleanup() {
            value.targetWorld.close()
        }
    }

    class WorldLoadEvent(val value: Event.WorldLoadEvent) : PluginEvent() {
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setWorldLoad(value)
        override fun cleanup() {
            value.targetWorld.close()
        }
    }

    class WorldUnloadEvent(val value: Event.WorldUnloadEvent) : PluginEvent() {
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setWorldUnload(value)
        override fun cleanup() {
            value.targetWorld.close()
        }
    }

    class AsyncStructureGenerateEvent(val value: Event.AsyncStructureGenerateEvent) : PluginEvent() {
        var worldName
            get() = value.worldName
            set(newValue) { value.worldName = newValue }
        var structureName
            get() = value.structureName
            set(newValue) { value.structureName = newValue }
        var pos
            get() = value.pos
            set(newValue) { value.pos = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setAsyncStructureGenerate(value)
    }

    class AsyncStructureSpawnEvent(val value: Event.AsyncStructureSpawnEvent) : PluginEvent() {
        var worldName
            get() = value.worldName
            set(newValue) { value.worldName = newValue }
        var structureName
            get() = value.structureName
            set(newValue) { value.structureName = newValue }
        var pos
            get() = value.pos
            set(newValue) { value.pos = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setAsyncStructureSpawn(value)
    }

    class ChunkPopulateEvent(val value: Event.ChunkPopulateEvent) : PluginEvent() {
        var chunkX
            get() = value.chunkX
            set(newValue) { value.chunkX = newValue }
        var chunkZ
            get() = value.chunkZ
            set(newValue) { value.chunkZ = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setChunkPopulate(value)
    }

    class ChunkUnloadEvent(val value: Event.ChunkUnloadEvent) : PluginEvent() {
        var chunkX
            get() = value.chunkX
            set(newValue) { value.chunkX = newValue }
        var chunkZ
            get() = value.chunkZ
            set(newValue) { value.chunkZ = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setChunkUnload(value)
    }

    class EntitiesLoadEvent(val value: Event.EntitiesLoadEvent) : PluginEvent() {
        var chunkX
            get() = value.chunkX
            set(newValue) { value.chunkX = newValue }
        var chunkZ
            get() = value.chunkZ
            set(newValue) { value.chunkZ = newValue }
        var entityCount
            get() = value.entityCount
            set(newValue) { value.entityCount = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntitiesLoad(value)
    }

    class EntitiesUnloadEvent(val value: Event.EntitiesUnloadEvent) : PluginEvent() {
        var chunkX
            get() = value.chunkX
            set(newValue) { value.chunkX = newValue }
        var chunkZ
            get() = value.chunkZ
            set(newValue) { value.chunkZ = newValue }
        var entityCount
            get() = value.entityCount
            set(newValue) { value.entityCount = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntitiesUnload(value)
    }

    class GenericGameEvent(val value: Event.GenericGameEvent) : PluginEvent() {
        var eventId
            get() = value.eventId
            set(newValue) { value.eventId = newValue }
        var pos
            get() = value.pos
            set(newValue) { value.pos = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setGenericGame(value)
    }

    class LootGenerateEvent(val value: Event.LootGenerateEvent) : PluginEvent() {
        var lootTable
            get() = value.lootTable
            set(newValue) { value.lootTable = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setLootGenerate(value)
    }

    class PortalCreateEvent(val value: Event.PortalCreateEvent) : PluginEvent() {
        var pos
            get() = value.pos
            set(newValue) { value.pos = newValue }
        var portalType
            get() = value.portalType
            set(newValue) { value.portalType = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPortalCreate(value)
    }

    class StructureGrowEvent(val value: Event.StructureGrowEvent) : PluginEvent() {
        var pos
            get() = value.pos
            set(newValue) { value.pos = newValue }
        var species
            get() = value.species
            set(newValue) { value.species = newValue }
        var boneMeal
            get() = value.boneMeal
            set(newValue) { value.boneMeal = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setStructureGrow(value)
    }

    class TimeSkipEvent(val value: Event.TimeSkipEvent) : PluginEvent() {
        var skipAmount
            get() = value.skipAmount
            set(newValue) { value.skipAmount = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setTimeSkip(value)
    }

    class WorldInitEvent(val value: Event.WorldInitEvent) : PluginEvent() {
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setWorldInit(value)
        override fun cleanup() {
            value.targetWorld.close()
        }
    }

    class WorldSaveEvent(val value: Event.WorldSaveEvent) : PluginEvent() {
        var worldName
            get() = value.worldName
            set(newValue) { value.worldName = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setWorldSave(value)
    }

    class InventoryOpenEvent(val value: Event.InventoryOpenEvent) : PluginEvent() {
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var windowType
            get() = value.windowType
            set(newValue) { value.windowType = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setInventoryOpen(value)
        override fun cleanup() {
            value.targetWorld.close()
            value.player.close()
        }
    }

    class InventoryDragEvent(val value: Event.InventoryDragEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setInventoryDrag(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class CraftItemEvent(val value: Event.CraftItemEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var recipeId
            get() = value.recipeId
            set(newValue) { value.recipeId = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setCraftItem(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class FurnaceSmeltEvent(val value: Event.FurnaceSmeltEvent) : PluginEvent() {
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var sourceItem
            get() = value.sourceItem
            set(newValue) { value.sourceItem = newValue }
        var resultItem
            get() = value.resultItem
            set(newValue) { value.resultItem = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setFurnaceSmelt(value)
    }

    class BrewEvent(val value: Event.BrewEvent) : PluginEvent() {
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var fuelLevel
            get() = value.fuelLevel
            set(newValue) { value.fuelLevel = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setBrew(value)
    }

    class BrewingStandFuelEvent(val value: Event.BrewingStandFuelEvent) : PluginEvent() {
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var fuelPower
            get() = value.fuelPower
            set(newValue) { value.fuelPower = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setBrewingStandFuel(value)
    }

    class FurnaceBurnEvent(val value: Event.FurnaceBurnEvent) : PluginEvent() {
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var fuelItem
            get() = value.fuelItem
            set(newValue) { value.fuelItem = newValue }
        var burnTime
            get() = value.burnTime
            set(newValue) { value.burnTime = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setFurnaceBurn(value)
    }

    class FurnaceExtractEvent(val value: Event.FurnaceExtractEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var itemId
            get() = value.itemId
            set(newValue) { value.itemId = newValue }
        var itemAmount
            get() = value.itemAmount
            set(newValue) { value.itemAmount = newValue }
        var expGained
            get() = value.expGained
            set(newValue) { value.expGained = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setFurnaceExtract(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class FurnaceStartSmeltEvent(val value: Event.FurnaceStartSmeltEvent) : PluginEvent() {
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var sourceItem
            get() = value.sourceItem
            set(newValue) { value.sourceItem = newValue }
        var cookingTime
            get() = value.cookingTime
            set(newValue) { value.cookingTime = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setFurnaceStartSmelt(value)
    }

    class HopperInventorySearchEvent(val value: Event.HopperInventorySearchEvent) : PluginEvent() {
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var searchPos
            get() = value.searchPos
            set(newValue) { value.searchPos = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setHopperInventorySearch(value)
    }

    class InventoryCreativeEvent(val value: Event.InventoryCreativeEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var slot
            get() = value.slot
            set(newValue) { value.slot = newValue }
        var itemId
            get() = value.itemId
            set(newValue) { value.itemId = newValue }
        var itemCount
            get() = value.itemCount
            set(newValue) { value.itemCount = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setInventoryCreative(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class InventoryInteractEvent(val value: Event.InventoryInteractEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setInventoryInteract(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class InventoryMoveItemEvent(val value: Event.InventoryMoveItemEvent) : PluginEvent() {
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var sourcePos
            get() = value.sourcePos
            set(newValue) { value.sourcePos = newValue }
        var targetPos
            get() = value.targetPos
            set(newValue) { value.targetPos = newValue }
        var itemId
            get() = value.itemId
            set(newValue) { value.itemId = newValue }
        var itemAmount
            get() = value.itemAmount
            set(newValue) { value.itemAmount = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setInventoryMoveItem(value)
        override fun cleanup() {
            value.targetWorld.close()
        }
    }

    class InventoryPickupItemEvent(val value: Event.InventoryPickupItemEvent) : PluginEvent() {
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var itemEntityId
            get() = value.itemEntityId
            set(newValue) { value.itemEntityId = newValue }
        var itemId
            get() = value.itemId
            set(newValue) { value.itemId = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setInventoryPickupItem(value)
    }

    class PrepareAnvilEvent(val value: Event.PrepareAnvilEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var renameText
            get() = value.renameText
            set(newValue) { value.renameText = newValue }
        var repairCost
            get() = value.repairCost
            set(newValue) { value.repairCost = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPrepareAnvil(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PrepareGrindstoneEvent(val value: Event.PrepareGrindstoneEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var resultItem
            get() = value.resultItem
            set(newValue) { value.resultItem = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPrepareGrindstone(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PrepareInventoryResultEvent(val value: Event.PrepareInventoryResultEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var resultItem
            get() = value.resultItem
            set(newValue) { value.resultItem = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPrepareInventoryResult(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PrepareItemCraftEvent(val value: Event.PrepareItemCraftEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var recipeId
            get() = value.recipeId
            set(newValue) { value.recipeId = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPrepareItemCraft(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PrepareSmithingEvent(val value: Event.PrepareSmithingEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var resultItem
            get() = value.resultItem
            set(newValue) { value.resultItem = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPrepareSmithing(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class SmithItemEvent(val value: Event.SmithItemEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var recipeId
            get() = value.recipeId
            set(newValue) { value.recipeId = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setSmithItem(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class TradeSelectEvent(val value: Event.TradeSelectEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var slotIndex
            get() = value.slotIndex
            set(newValue) { value.slotIndex = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setTradeSelect(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class VehicleBlockCollisionEvent(val value: Event.VehicleBlockCollisionEvent) : PluginEvent() {
        var vehicleId
            get() = value.vehicleId
            set(newValue) { value.vehicleId = newValue }
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setVehicleBlockCollision(value)
    }

    class VehicleCollisionEvent(val value: Event.VehicleCollisionEvent) : PluginEvent() {
        var vehicleId
            get() = value.vehicleId
            set(newValue) { value.vehicleId = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setVehicleCollision(value)
    }

    class VehicleCreateEvent(val value: Event.VehicleCreateEvent) : PluginEvent() {
        var vehicleId
            get() = value.vehicleId
            set(newValue) { value.vehicleId = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setVehicleCreate(value)
    }

    class VehicleDamageEvent(val value: Event.VehicleDamageEvent) : PluginEvent() {
        var vehicleId
            get() = value.vehicleId
            set(newValue) { value.vehicleId = newValue }
        var damage
            get() = value.damage
            set(newValue) { value.damage = newValue }
        var attackerId
            get() = value.attackerId
            set(newValue) { value.attackerId = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setVehicleDamage(value)
    }

    class VehicleDestroyEvent(val value: Event.VehicleDestroyEvent) : PluginEvent() {
        var vehicleId
            get() = value.vehicleId
            set(newValue) { value.vehicleId = newValue }
        var attackerId
            get() = value.attackerId
            set(newValue) { value.attackerId = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setVehicleDestroy(value)
    }

    class VehicleEnterEvent(val value: Event.VehicleEnterEvent) : PluginEvent() {
        var vehicleId
            get() = value.vehicleId
            set(newValue) { value.vehicleId = newValue }
        var enteredId
            get() = value.enteredId
            set(newValue) { value.enteredId = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setVehicleEnter(value)
    }

    class VehicleEntityCollisionEvent(val value: Event.VehicleEntityCollisionEvent) : PluginEvent() {
        var vehicleId
            get() = value.vehicleId
            set(newValue) { value.vehicleId = newValue }
        var collidedEntityId
            get() = value.collidedEntityId
            set(newValue) { value.collidedEntityId = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setVehicleEntityCollision(value)
    }

    class VehicleExitEvent(val value: Event.VehicleExitEvent) : PluginEvent() {
        var vehicleId
            get() = value.vehicleId
            set(newValue) { value.vehicleId = newValue }
        var exitedId
            get() = value.exitedId
            set(newValue) { value.exitedId = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setVehicleExit(value)
    }

    class VehicleMoveEvent(val value: Event.VehicleMoveEvent) : PluginEvent() {
        var vehicleId
            get() = value.vehicleId
            set(newValue) { value.vehicleId = newValue }
        var fromPosition
            get() = value.fromPosition
            set(newValue) { value.fromPosition = newValue }
        var toPosition
            get() = value.toPosition
            set(newValue) { value.toPosition = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setVehicleMove(value)
    }

    class VehicleUpdateEvent(val value: Event.VehicleUpdateEvent) : PluginEvent() {
        var vehicleId
            get() = value.vehicleId
            set(newValue) { value.vehicleId = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setVehicleUpdate(value)
    }

    class PrepareItemEnchantEvent(val value: Event.PrepareItemEnchantEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var item
            get() = value.item
            set(newValue) { value.item = newValue }
        var offers
            get() = value.offers
            set(newValue) { value.offers = newValue }
        var bookshelfCount
            get() = value.bookshelfCount
            set(newValue) { value.bookshelfCount = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPrepareItemEnchant(value)
        override fun cleanup() {
            value.player.close()
            value.item.close()
        }
    }

    class EnchantItemEvent(val value: Event.EnchantItemEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var item
            get() = value.item
            set(newValue) { value.item = newValue }
        var option
            get() = value.option
            set(newValue) { value.option = newValue }
        var cost
            get() = value.cost
            set(newValue) { value.cost = newValue }
        var enchantmentsToAdd
            get() = value.enchantmentsToAdd
            set(newValue) { value.enchantmentsToAdd = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEnchantItem(value)
        override fun cleanup() {
            value.player.close()
            value.item.close()
        }
    }

    class MapInitializeEvent(val value: Event.MapInitializeEvent) : PluginEvent() {
        var mapId
            get() = value.mapId
            set(newValue) { value.mapId = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setMapInitialize(value)
    }

    class HangingBreakEvent(val value: Event.HangingBreakEvent) : PluginEvent() {
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var removerEntityId
            get() = value.removerEntityId
            set(newValue) { value.removerEntityId = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setHangingBreak(value)
        override fun cleanup() {
            value.targetWorld.close()
        }
    }

    class HangingBreakByEntityEvent(val value: Event.HangingBreakByEntityEvent) : PluginEvent() {
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var removerEntityId
            get() = value.removerEntityId
            set(newValue) { value.removerEntityId = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setHangingBreakByEntity(value)
        override fun cleanup() {
            value.targetWorld.close()
        }
    }

    class HangingPlaceEvent(val value: Event.HangingPlaceEvent) : PluginEvent() {
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var blockFace
            get() = value.blockFace
            set(newValue) { value.blockFace = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setHangingPlace(value)
        override fun cleanup() {
            value.targetWorld.close()
            value.player?.close()
        }
    }

    class BellResonateEvent(val value: Event.BellResonateEvent) : PluginEvent() {
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setBellResonate(value)
        override fun cleanup() {
            value.targetWorld.close()
        }
    }

    class BellRingEvent(val value: Event.BellRingEvent) : PluginEvent() {
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var direction
            get() = value.direction
            set(newValue) { value.direction = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setBellRing(value)
        override fun cleanup() {
            value.targetWorld.close()
        }
    }

    class BlockBrushEvent(val value: Event.BlockBrushEvent) : PluginEvent() {
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var item
            get() = value.item
            set(newValue) { value.item = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setBlockBrush(value)
        override fun cleanup() {
            value.targetWorld.close()
            value.player.close()
            value.item.close()
        }
    }

    class BlockCookEvent(val value: Event.BlockCookEvent) : PluginEvent() {
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var source
            get() = value.source
            set(newValue) { value.source = newValue }
        var result
            get() = value.result
            set(newValue) { value.result = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setBlockCook(value)
        override fun cleanup() {
            value.targetWorld.close()
            value.source.close()
            value.result.close()
        }
    }

    class BlockDamageAbortEvent(val value: Event.BlockDamageAbortEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var itemInHand
            get() = value.itemInHand
            set(newValue) { value.itemInHand = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setBlockDamageAbort(value)
        override fun cleanup() {
            value.player.close()
            value.targetWorld.close()
            value.itemInHand.close()
        }
    }

    class BlockDispenseArmorEvent(val value: Event.BlockDispenseArmorEvent) : PluginEvent() {
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var targetEntityId
            get() = value.targetEntityId
            set(newValue) { value.targetEntityId = newValue }
        var item
            get() = value.item
            set(newValue) { value.item = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setBlockDispenseArmor(value)
        override fun cleanup() {
            value.targetWorld.close()
            value.item.close()
        }
    }

    class BlockDispenseLootEvent(val value: Event.BlockDispenseLootEvent) : PluginEvent() {
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var items
            get() = value.items
            set(newValue) { value.items = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setBlockDispenseLoot(value)
        override fun cleanup() {
            value.targetWorld.close()
            value.items.forEach { it.close() }
        }
    }

    class BlockDropItemEvent(val value: Event.BlockDropItemEvent) : PluginEvent() {
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var items
            get() = value.items
            set(newValue) { value.items = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setBlockDropItem(value)
        override fun cleanup() {
            value.targetWorld.close()
            value.player?.close()
            value.items.forEach { it.close() }
        }
    }

    class BlockExpEvent(val value: Event.BlockExpEvent) : PluginEvent() {
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var exp
            get() = value.exp
            set(newValue) { value.exp = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setBlockExp(value)
        override fun cleanup() {
            value.targetWorld.close()
        }
    }

    class BlockFertilizeEvent(val value: Event.BlockFertilizeEvent) : PluginEvent() {
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var changedBlocks
            get() = value.changedBlocks
            set(newValue) { value.changedBlocks = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setBlockFertilize(value)
        override fun cleanup() {
            value.targetWorld.close()
            value.player?.close()
        }
    }

    class BlockMultiPlaceEvent(val value: Event.BlockMultiPlaceEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var placedBlocks
            get() = value.placedBlocks
            set(newValue) { value.placedBlocks = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setBlockMultiPlace(value)
        override fun cleanup() {
            value.player.close()
            value.targetWorld.close()
        }
    }

    class BlockReceiveGameEvent(val value: Event.BlockReceiveGameEvent) : PluginEvent() {
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var gameEvent
            get() = value.gameEvent
            set(newValue) { value.gameEvent = newValue }
        var sourceEntityId
            get() = value.sourceEntityId
            set(newValue) { value.sourceEntityId = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setBlockReceiveGame(value)
        override fun cleanup() {
            value.targetWorld.close()
        }
    }

    class BlockShearEntityEvent(val value: Event.BlockShearEntityEvent) : PluginEvent() {
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var targetEntityId
            get() = value.targetEntityId
            set(newValue) { value.targetEntityId = newValue }
        var item
            get() = value.item
            set(newValue) { value.item = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setBlockShearEntity(value)
        override fun cleanup() {
            value.targetWorld.close()
            value.item.close()
        }
    }

    class BlockSpreadEvent(val value: Event.BlockSpreadEvent) : PluginEvent() {
        var sourcePos
            get() = value.sourcePos
            set(newValue) { value.sourcePos = newValue }
        var targetPos
            get() = value.targetPos
            set(newValue) { value.targetPos = newValue }
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var newStateId
            get() = value.newStateId
            set(newValue) { value.newStateId = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setBlockSpread(value)
        override fun cleanup() {
            value.targetWorld.close()
        }
    }

    class BrewingStartEvent(val value: Event.BrewingStartEvent) : PluginEvent() {
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var brewingTime
            get() = value.brewingTime
            set(newValue) { value.brewingTime = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setBrewingStart(value)
        override fun cleanup() {
            value.targetWorld.close()
        }
    }

    class CampfireStartEvent(val value: Event.CampfireStartEvent) : PluginEvent() {
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var item
            get() = value.item
            set(newValue) { value.item = newValue }
        var slot
            get() = value.slot
            set(newValue) { value.slot = newValue }
        var cookingTime
            get() = value.cookingTime
            set(newValue) { value.cookingTime = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setCampfireStart(value)
        override fun cleanup() {
            value.targetWorld.close()
            value.item.close()
        }
    }

    class CauldronLevelChangeEvent(val value: Event.CauldronLevelChangeEvent) : PluginEvent() {
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var oldLevel
            get() = value.oldLevel
            set(newValue) { value.oldLevel = newValue }
        var newLevel
            get() = value.newLevel
            set(newValue) { value.newLevel = newValue }
        var reason
            get() = value.reason
            set(newValue) { value.reason = newValue }
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setCauldronLevelChange(value)
        override fun cleanup() {
            value.targetWorld.close()
        }
    }

    class CrafterCraftEvent(val value: Event.CrafterCraftEvent) : PluginEvent() {
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var result
            get() = value.result
            set(newValue) { value.result = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setCrafterCraft(value)
        override fun cleanup() {
            value.targetWorld.close()
            value.result.close()
        }
    }

    class EntityBlockFormEvent(val value: Event.EntityBlockFormEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var newStateId
            get() = value.newStateId
            set(newValue) { value.newStateId = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityBlockForm(value)
        override fun cleanup() {
            value.targetWorld.close()
        }
    }

    class FluidLevelChangeEvent(val value: Event.FluidLevelChangeEvent) : PluginEvent() {
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var newStateId
            get() = value.newStateId
            set(newValue) { value.newStateId = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setFluidLevelChange(value)
        override fun cleanup() {
            value.targetWorld.close()
        }
    }

    class InventoryBlockStartEvent(val value: Event.InventoryBlockStartEvent) : PluginEvent() {
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setInventoryBlockStart(value)
        override fun cleanup() {
            value.targetWorld.close()
        }
    }

    class LeavesDecayEvent(val value: Event.LeavesDecayEvent) : PluginEvent() {
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setLeavesDecay(value)
        override fun cleanup() {
            value.targetWorld.close()
        }
    }

    class MoistureChangeEvent(val value: Event.MoistureChangeEvent) : PluginEvent() {
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var newMoisture
            get() = value.newMoisture
            set(newValue) { value.newMoisture = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setMoistureChange(value)
        override fun cleanup() {
            value.targetWorld.close()
        }
    }

    class SculkBloomEvent(val value: Event.SculkBloomEvent) : PluginEvent() {
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var charge
            get() = value.charge
            set(newValue) { value.charge = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setSculkBloom(value)
        override fun cleanup() {
            value.targetWorld.close()
        }
    }

    class VaultDisplayItemEvent(val value: Event.VaultDisplayItemEvent) : PluginEvent() {
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var item
            get() = value.item
            set(newValue) { value.item = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setVaultDisplayItem(value)
        override fun cleanup() {
            value.targetWorld.close()
            value.item.close()
        }
    }

    class CreatureSpawnEvent(val value: Event.CreatureSpawnEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var entityType
            get() = value.entityType
            set(newValue) { value.entityType = newValue }
        var position
            get() = value.position
            set(newValue) { value.position = newValue }
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var spawnReason
            get() = value.spawnReason
            set(newValue) { value.spawnReason = newValue }
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setCreatureSpawn(value)
        override fun cleanup() {
            value.targetWorld.close()
            value.player?.close()
        }
    }

    class EnderDragonChangePhaseEvent(val value: Event.EnderDragonChangePhaseEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var currentPhase
            get() = value.currentPhase
            set(newValue) { value.currentPhase = newValue }
        var newPhase
            get() = value.newPhase
            set(newValue) { value.newPhase = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEnderDragonChangePhase(value)
    }

    class EntityBreakDoorEvent(val value: Event.EntityBreakDoorEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityBreakDoor(value)
    }

    class EntityChangeBlockEvent(val value: Event.EntityChangeBlockEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var newBlock
            get() = value.newBlock
            set(newValue) { value.newBlock = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityChangeBlock(value)
    }

    class EntityDamageByBlockEvent(val value: Event.EntityDamageByBlockEvent) : PluginEvent() {
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var damagerPos
            get() = value.damagerPos
            set(newValue) { value.damagerPos = newValue }
        var damage
            get() = value.damage
            set(newValue) { value.damage = newValue }
        var cause
            get() = value.cause
            set(newValue) { value.cause = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityDamageByBlock(value)
        override fun cleanup() {
            value.targetWorld.close()
        }
    }

    class EntityDamageByEntityEvent(val value: Event.EntityDamageByEntityEvent) : PluginEvent() {
        var targetWorld
            get() = value.targetWorld
            set(newValue) { value.targetWorld = newValue }
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var damagerId
            get() = value.damagerId
            set(newValue) { value.damagerId = newValue }
        var shooterUuid
            get() = value.shooterUuid
            set(newValue) { value.shooterUuid = newValue }
        var damage
            get() = value.damage
            set(newValue) { value.damage = newValue }
        var cause
            get() = value.cause
            set(newValue) { value.cause = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityDamageByEntity(value)
        override fun cleanup() {
            value.targetWorld.close()
        }
    }

    class EntityDropItemEvent(val value: Event.EntityDropItemEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var itemName
            get() = value.itemName
            set(newValue) { value.itemName = newValue }
        var count
            get() = value.count
            set(newValue) { value.count = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityDropItem(value)
    }

    class EntityEnterBlockEvent(val value: Event.EntityEnterBlockEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityEnterBlock(value)
    }

    class EntityExhaustionEvent(val value: Event.EntityExhaustionEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var exhaustion
            get() = value.exhaustion
            set(newValue) { value.exhaustion = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityExhaustion(value)
    }

    class EntityInteractEvent(val value: Event.EntityInteractEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityInteract(value)
    }

    class EntityKnockbackEvent(val value: Event.EntityKnockbackEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var hitById
            get() = value.hitById
            set(newValue) { value.hitById = newValue }
        var knockback
            get() = value.knockback
            set(newValue) { value.knockback = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityKnockback(value)
    }

    class EntityPlaceEvent(val value: Event.EntityPlaceEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var blockName
            get() = value.blockName
            set(newValue) { value.blockName = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityPlace(value)
    }

    class EntityPoseChangeEvent(val value: Event.EntityPoseChangeEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var pose
            get() = value.pose
            set(newValue) { value.pose = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityPoseChange(value)
    }

    class EntityPotionEffectEvent(val value: Event.EntityPotionEffectEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var effectName
            get() = value.effectName
            set(newValue) { value.effectName = newValue }
        var duration
            get() = value.duration
            set(newValue) { value.duration = newValue }
        var amplifier
            get() = value.amplifier
            set(newValue) { value.amplifier = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityPotionEffect(value)
    }

    class EntitySpellCastEvent(val value: Event.EntitySpellCastEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var spell
            get() = value.spell
            set(newValue) { value.spell = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntitySpellCast(value)
    }

    class EntityTargetLivingEntityEvent(val value: Event.EntityTargetLivingEntityEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var targetId
            get() = value.targetId
            set(newValue) { value.targetId = newValue }
        var reason
            get() = value.reason
            set(newValue) { value.reason = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityTargetLivingEntity(value)
    }

    class EntityToggleSitEvent(val value: Event.EntityToggleSitEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var sitting
            get() = value.sitting
            set(newValue) { value.sitting = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityToggleSit(value)
    }

    class EntityToggleSwimEvent(val value: Event.EntityToggleSwimEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var isSwimming
            get() = value.isSwimming
            set(newValue) { value.isSwimming = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityToggleSwim(value)
    }

    class ExplosionPrimeEvent(val value: Event.ExplosionPrimeEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var radius
            get() = value.radius
            set(newValue) { value.radius = newValue }
        var fire
            get() = value.fire
            set(newValue) { value.fire = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setExplosionPrime(value)
    }

    class FireworkExplodeEvent(val value: Event.FireworkExplodeEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setFireworkExplode(value)
    }

    class FoodLevelChangeEvent(val value: Event.FoodLevelChangeEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var foodLevel
            get() = value.foodLevel
            set(newValue) { value.foodLevel = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setFoodLevelChange(value)
    }

    class ItemDespawnEvent(val value: Event.ItemDespawnEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setItemDespawn(value)
    }

    class ItemMergeEvent(val value: Event.ItemMergeEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var targetId
            get() = value.targetId
            set(newValue) { value.targetId = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setItemMerge(value)
    }

    class ItemSpawnEvent(val value: Event.ItemSpawnEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var position
            get() = value.position
            set(newValue) { value.position = newValue }
        var itemName
            get() = value.itemName
            set(newValue) { value.itemName = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setItemSpawn(value)
    }

    class PiglinBarterEvent(val value: Event.PiglinBarterEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var inputItem
            get() = value.inputItem
            set(newValue) { value.inputItem = newValue }
        var outcome
            get() = value.outcome
            set(newValue) { value.outcome = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPiglinBarter(value)
        override fun cleanup() {
            value.inputItem.close()
            value.outcome.forEach { it.close() }
        }
    }

    class ProjectileHitEvent(val value: Event.ProjectileHitEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var hitPosition
            get() = value.hitPosition
            set(newValue) { value.hitPosition = newValue }
        var hitEntityId
            get() = value.hitEntityId
            set(newValue) { value.hitEntityId = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setProjectileHit(value)
    }

    class ProjectileLaunchEvent(val value: Event.ProjectileLaunchEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var shooterId
            get() = value.shooterId
            set(newValue) { value.shooterId = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setProjectileLaunch(value)
    }

    class SheepDyeWoolEvent(val value: Event.SheepDyeWoolEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var dyeColor
            get() = value.dyeColor
            set(newValue) { value.dyeColor = newValue }
        var playerId
            get() = value.playerId
            set(newValue) { value.playerId = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setSheepDyeWool(value)
    }

    class SheepRegrowWoolEvent(val value: Event.SheepRegrowWoolEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setSheepRegrowWool(value)
    }

    class SlimeSplitEvent(val value: Event.SlimeSplitEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var count
            get() = value.count
            set(newValue) { value.count = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setSlimeSplit(value)
    }

    class StriderTemperatureChangeEvent(val value: Event.StriderTemperatureChangeEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var isShivering
            get() = value.isShivering
            set(newValue) { value.isShivering = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setStriderTemperatureChange(value)
    }

    class VillagerAcquireTradeEvent(val value: Event.VillagerAcquireTradeEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var recipeIndex
            get() = value.recipeIndex
            set(newValue) { value.recipeIndex = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setVillagerAcquireTrade(value)
    }

    class VillagerCareerChangeEvent(val value: Event.VillagerCareerChangeEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var profession
            get() = value.profession
            set(newValue) { value.profession = newValue }
        var reason
            get() = value.reason
            set(newValue) { value.reason = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setVillagerCareerChange(value)
    }

    class VillagerReplenishTradeEvent(val value: Event.VillagerReplenishTradeEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var restockQuantity
            get() = value.restockQuantity
            set(newValue) { value.restockQuantity = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setVillagerReplenishTrade(value)
    }

    class WardenAngerChangeEvent(val value: Event.WardenAngerChangeEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var targetId
            get() = value.targetId
            set(newValue) { value.targetId = newValue }
        var oldAnger
            get() = value.oldAnger
            set(newValue) { value.oldAnger = newValue }
        var newAnger
            get() = value.newAnger
            set(newValue) { value.newAnger = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setWardenAngerChange(value)
    }

    class AreaEffectCloudApplyEvent(val value: Event.AreaEffectCloudApplyEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var affectedEntities
            get() = value.affectedEntities
            set(newValue) { value.affectedEntities = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setAreaEffectCloudApply(value)
    }

    class ArrowBodyCountChangeEvent(val value: Event.ArrowBodyCountChangeEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var oldAmount
            get() = value.oldAmount
            set(newValue) { value.oldAmount = newValue }
        var newAmount
            get() = value.newAmount
            set(newValue) { value.newAmount = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setArrowBodyCountChange(value)
    }

    class BatToggleSleepEvent(val value: Event.BatToggleSleepEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var isAwake
            get() = value.isAwake
            set(newValue) { value.isAwake = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setBatToggleSleep(value)
    }

    class CreeperPowerEvent(val value: Event.CreeperPowerEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var lightningId
            get() = value.lightningId
            set(newValue) { value.lightningId = newValue }
        var cause
            get() = value.cause
            set(newValue) { value.cause = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setCreeperPower(value)
    }

    class EntityCombustByBlockEvent(val value: Event.EntityCombustByBlockEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var combuster
            get() = value.combuster
            set(newValue) { value.combuster = newValue }
        var duration
            get() = value.duration
            set(newValue) { value.duration = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityCombustByBlock(value)
    }

    class EntityCombustByEntityEvent(val value: Event.EntityCombustByEntityEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var combusterId
            get() = value.combusterId
            set(newValue) { value.combusterId = newValue }
        var duration
            get() = value.duration
            set(newValue) { value.duration = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityCombustByEntity(value)
    }

    class EntityKnockbackByEntityEvent(val value: Event.EntityKnockbackByEntityEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var hitById
            get() = value.hitById
            set(newValue) { value.hitById = newValue }
        var force
            get() = value.force
            set(newValue) { value.force = newValue }
        var x
            get() = value.x
            set(newValue) { value.x = newValue }
        var y
            get() = value.y
            set(newValue) { value.y = newValue }
        var z
            get() = value.z
            set(newValue) { value.z = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityKnockbackByEntity(value)
    }

    class EntityPortalEnterEvent(val value: Event.EntityPortalEnterEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var location
            get() = value.location
            set(newValue) { value.location = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityPortalEnter(value)
    }

    class EntityPortalExitEvent(val value: Event.EntityPortalExitEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var fromPos
            get() = value.fromPos
            set(newValue) { value.fromPos = newValue }
        var toPos
            get() = value.toPos
            set(newValue) { value.toPos = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityPortalExit(value)
    }

    class EntityRemoveEvent(val value: Event.EntityRemoveEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var cause
            get() = value.cause
            set(newValue) { value.cause = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityRemove(value)
    }

    class EntityTargetBlockEvent(val value: Event.EntityTargetBlockEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityTargetBlock(value)
    }

    class EntityUnleashEvent(val value: Event.EntityUnleashEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var reason
            get() = value.reason
            set(newValue) { value.reason = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setEntityUnleash(value)
    }

    class ExpBottleEvent(val value: Event.ExpBottleEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var experience
            get() = value.experience
            set(newValue) { value.experience = newValue }
        var location
            get() = value.location
            set(newValue) { value.location = newValue }
        var showEffect
            get() = value.showEffect
            set(newValue) { value.showEffect = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setExpBottle(value)
    }

    class HorseJumpEvent(val value: Event.HorseJumpEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var power
            get() = value.power
            set(newValue) { value.power = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setHorseJump(value)
    }

    class LingeringPotionSplashEvent(val value: Event.LingeringPotionSplashEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var location
            get() = value.location
            set(newValue) { value.location = newValue }
        var potionItem
            get() = value.potionItem
            set(newValue) { value.potionItem = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setLingeringPotionSplash(value)
    }

    class PigZapEvent(val value: Event.PigZapEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var lightningId
            get() = value.lightningId
            set(newValue) { value.lightningId = newValue }
        var pigZombieId
            get() = value.pigZombieId
            set(newValue) { value.pigZombieId = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPigZap(value)
    }

    class PigZombieAngerEvent(val value: Event.PigZombieAngerEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var targetId
            get() = value.targetId
            set(newValue) { value.targetId = newValue }
        var newAnger
            get() = value.newAnger
            set(newValue) { value.newAnger = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPigZombieAnger(value)
    }

    class PotionSplashEvent(val value: Event.PotionSplashEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var location
            get() = value.location
            set(newValue) { value.location = newValue }
        var potionItem
            get() = value.potionItem
            set(newValue) { value.potionItem = newValue }
        var affectedEntities
            get() = value.affectedEntities
            set(newValue) { value.affectedEntities = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPotionSplash(value)
    }

    class SpawnerSpawnEvent(val value: Event.SpawnerSpawnEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var spawnerPos
            get() = value.spawnerPos
            set(newValue) { value.spawnerPos = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setSpawnerSpawn(value)
    }

    class TrialSpawnerSpawnEvent(val value: Event.TrialSpawnerSpawnEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var spawnerPos
            get() = value.spawnerPos
            set(newValue) { value.spawnerPos = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setTrialSpawnerSpawn(value)
    }

    class VillagerReputationChangeEvent(val value: Event.VillagerReputationChangeEvent) : PluginEvent() {
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var targetId
            get() = value.targetId
            set(newValue) { value.targetId = newValue }
        var reputationChange
            get() = value.reputationChange
            set(newValue) { value.reputationChange = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setVillagerReputationChange(value)
    }

    class AsyncPlayerChatEvent(val value: Event.AsyncPlayerChatEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var message
            get() = value.message
            set(newValue) { value.message = newValue }
        var format
            get() = value.format
            set(newValue) { value.format = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setAsyncPlayerChat(value)
        override fun cleanup() {
            value.player.close()
            value.format.close()
        }
    }

    class AsyncPlayerPreLoginEvent(val value: Event.AsyncPlayerPreLoginEvent) : PluginEvent() {
        var playerName
            get() = value.playerName
            set(newValue) { value.playerName = newValue }
        var playerUuid
            get() = value.playerUuid
            set(newValue) { value.playerUuid = newValue }
        var ipAddress
            get() = value.ipAddress
            set(newValue) { value.ipAddress = newValue }
        var kickMessage
            get() = value.kickMessage
            set(newValue) { value.kickMessage = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setAsyncPlayerPreLogin(value)
        override fun cleanup() {
            value.kickMessage.close()
        }
    }

    class PlayerAdvancementDoneEvent(val value: Event.PlayerAdvancementDoneEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var advancementId
            get() = value.advancementId
            set(newValue) { value.advancementId = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerAdvancementDone(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerAnimationEvent(val value: Event.PlayerAnimationEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var animationType
            get() = value.animationType
            set(newValue) { value.animationType = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerAnimation(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerArmorStandManipulateEvent(val value: Event.PlayerArmorStandManipulateEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var armorStandId
            get() = value.armorStandId
            set(newValue) { value.armorStandId = newValue }
        var slot
            get() = value.slot
            set(newValue) { value.slot = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerArmorStandManipulate(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerBucketEntityEvent(val value: Event.PlayerBucketEntityEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var bucketItem
            get() = value.bucketItem
            set(newValue) { value.bucketItem = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerBucketEntity(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerChangedWorldEvent(val value: Event.PlayerChangedWorldEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var fromWorld
            get() = value.fromWorld
            set(newValue) { value.fromWorld = newValue }
        var toWorld
            get() = value.toWorld
            set(newValue) { value.toWorld = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerChangedWorld(value)
        override fun cleanup() {
            value.player.close()
            value.fromWorld.close()
            value.toWorld.close()
        }
    }

    class PlayerChannelEvent(val value: Event.PlayerChannelEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var channel
            get() = value.channel
            set(newValue) { value.channel = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerChannel(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerCommandPreprocessEvent(val value: Event.PlayerCommandPreprocessEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var command
            get() = value.command
            set(newValue) { value.command = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerCommandPreprocess(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerEditBookEvent(val value: Event.PlayerEditBookEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var slot
            get() = value.slot
            set(newValue) { value.slot = newValue }
        var pages
            get() = value.pages
            set(newValue) { value.pages = newValue }
        var title
            get() = value.title
            set(newValue) { value.title = newValue }
        var signing
            get() = value.signing
            set(newValue) { value.signing = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerEditBook(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerElytraBoostEvent(val value: Event.PlayerElytraBoostEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var fireworkId
            get() = value.fireworkId
            set(newValue) { value.fireworkId = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerElytraBoost(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerExpCooldownChangeEvent(val value: Event.PlayerExpCooldownChangeEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var newCooldown
            get() = value.newCooldown
            set(newValue) { value.newCooldown = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerExpCooldownChange(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerHarvestBlockEvent(val value: Event.PlayerHarvestBlockEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var harvestedItems
            get() = value.harvestedItems
            set(newValue) { value.harvestedItems = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerHarvestBlock(value)
        override fun cleanup() {
            value.player.close()
            value.harvestedItems.forEach { it.close() }
        }
    }

    class PlayerHideEntityEvent(val value: Event.PlayerHideEntityEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerHideEntity(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerItemBreakEvent(val value: Event.PlayerItemBreakEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var itemName
            get() = value.itemName
            set(newValue) { value.itemName = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerItemBreak(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerItemMendEvent(val value: Event.PlayerItemMendEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var itemName
            get() = value.itemName
            set(newValue) { value.itemName = newValue }
        var repairAmount
            get() = value.repairAmount
            set(newValue) { value.repairAmount = newValue }
        var expConsumed
            get() = value.expConsumed
            set(newValue) { value.expConsumed = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerItemMend(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerKickEvent(val value: Event.PlayerKickEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var reason
            get() = value.reason
            set(newValue) { value.reason = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerKick(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerLeashEntityEvent(val value: Event.PlayerLeashEntityEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var holderId
            get() = value.holderId
            set(newValue) { value.holderId = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerLeashEntity(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerLevelChangeEvent(val value: Event.PlayerLevelChangeEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var oldLevel
            get() = value.oldLevel
            set(newValue) { value.oldLevel = newValue }
        var newLevel
            get() = value.newLevel
            set(newValue) { value.newLevel = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerLevelChange(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerLocaleChangeEvent(val value: Event.PlayerLocaleChangeEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var newLocale
            get() = value.newLocale
            set(newValue) { value.newLocale = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerLocaleChange(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerNameEntityEvent(val value: Event.PlayerNameEntityEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var name
            get() = value.name
            set(newValue) { value.name = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerNameEntity(value)
        override fun cleanup() {
            value.player.close()
            value.name.close()
        }
    }

    class PlayerOpenSignEvent(val value: Event.PlayerOpenSignEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var isFront
            get() = value.isFront
            set(newValue) { value.isFront = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerOpenSign(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerPortalEvent(val value: Event.PlayerPortalEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var fromPos
            get() = value.fromPos
            set(newValue) { value.fromPos = newValue }
        var toPos
            get() = value.toPos
            set(newValue) { value.toPos = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerPortal(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerPreLoginEvent(val value: Event.PlayerPreLoginEvent) : PluginEvent() {
        var playerName
            get() = value.playerName
            set(newValue) { value.playerName = newValue }
        var playerUuid
            get() = value.playerUuid
            set(newValue) { value.playerUuid = newValue }
        var ipAddress
            get() = value.ipAddress
            set(newValue) { value.ipAddress = newValue }
        var kickMessage
            get() = value.kickMessage
            set(newValue) { value.kickMessage = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerPreLogin(value)
        override fun cleanup() {
            value.kickMessage.close()
        }
    }

    class PlayerRiptideEvent(val value: Event.PlayerRiptideEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var itemName
            get() = value.itemName
            set(newValue) { value.itemName = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerRiptide(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerShearEntityEvent(val value: Event.PlayerShearEntityEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var hand
            get() = value.hand
            set(newValue) { value.hand = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerShearEntity(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerShowEntityEvent(val value: Event.PlayerShowEntityEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerShowEntity(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerSpawnChangeEvent(val value: Event.PlayerSpawnChangeEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var newSpawn
            get() = value.newSpawn
            set(newValue) { value.newSpawn = newValue }
        var forced
            get() = value.forced
            set(newValue) { value.forced = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerSpawnChange(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerStatisticIncrementEvent(val value: Event.PlayerStatisticIncrementEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var statisticId
            get() = value.statisticId
            set(newValue) { value.statisticId = newValue }
        var amount
            get() = value.amount
            set(newValue) { value.amount = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerStatisticIncrement(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerSwapHandsEvent(val value: Event.PlayerSwapHandsEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerSwapHands(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerTakeLecternBookEvent(val value: Event.PlayerTakeLecternBookEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var blockPos
            get() = value.blockPos
            set(newValue) { value.blockPos = newValue }
        var book
            get() = value.book
            set(newValue) { value.book = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerTakeLecternBook(value)
        override fun cleanup() {
            value.player.close()
            value.book.close()
        }
    }

    class PlayerUnleashEntityEvent(val value: Event.PlayerUnleashEntityEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerUnleashEntity(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerVelocityEvent(val value: Event.PlayerVelocityEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var velocity
            get() = value.velocity
            set(newValue) { value.velocity = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerVelocity(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerInputEvent(val value: Event.PlayerInputEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var input
            get() = value.input
            set(newValue) { value.input = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerInput(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerInteractAtEntityEvent(val value: Event.PlayerInteractAtEntityEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var entityId
            get() = value.entityId
            set(newValue) { value.entityId = newValue }
        var clickedX
            get() = value.clickedX
            set(newValue) { value.clickedX = newValue }
        var clickedY
            get() = value.clickedY
            set(newValue) { value.clickedY = newValue }
        var clickedZ
            get() = value.clickedZ
            set(newValue) { value.clickedZ = newValue }
        var hand
            get() = value.hand
            set(newValue) { value.hand = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerInteractAtEntity(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerLinksSendEvent(val value: Event.PlayerLinksSendEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var links
            get() = value.links
            set(newValue) { value.links = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerLinksSend(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerPickupArrowEvent(val value: Event.PlayerPickupArrowEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var arrowId
            get() = value.arrowId
            set(newValue) { value.arrowId = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerPickupArrow(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerRecipeBookClickEvent(val value: Event.PlayerRecipeBookClickEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var recipeId
            get() = value.recipeId
            set(newValue) { value.recipeId = newValue }
        var makeAll
            get() = value.makeAll
            set(newValue) { value.makeAll = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerRecipeBookClick(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerRecipeBookSettingsChangeEvent(val value: Event.PlayerRecipeBookSettingsChangeEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var bookType
            get() = value.bookType
            set(newValue) { value.bookType = newValue }
        var isOpen
            get() = value.isOpen
            set(newValue) { value.isOpen = newValue }
        var isFiltering
            get() = value.isFiltering
            set(newValue) { value.isFiltering = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerRecipeBookSettingsChange(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerRecipeDiscoverEvent(val value: Event.PlayerRecipeDiscoverEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var recipeId
            get() = value.recipeId
            set(newValue) { value.recipeId = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerRecipeDiscover(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerRegisterChannelEvent(val value: Event.PlayerRegisterChannelEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var channel
            get() = value.channel
            set(newValue) { value.channel = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerRegisterChannel(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerResourcePackStatusEvent(val value: Event.PlayerResourcePackStatusEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var packId
            get() = value.packId
            set(newValue) { value.packId = newValue }
        var status
            get() = value.status
            set(newValue) { value.status = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerResourcePackStatus(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerSpawnLocationEvent(val value: Event.PlayerSpawnLocationEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var spawnPos
            get() = value.spawnPos
            set(newValue) { value.spawnPos = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerSpawnLocation(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class PlayerUnregisterChannelEvent(val value: Event.PlayerUnregisterChannelEvent) : PluginEvent() {
        var player
            get() = value.player
            set(newValue) { value.player = newValue }
        var channel
            get() = value.channel
            set(newValue) { value.channel = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setPlayerUnregisterChannel(value)
        override fun cleanup() {
            value.player.close()
        }
    }

    class RaidFinishEvent(val value: Event.RaidFinishEvent) : PluginEvent() {
        var victory
            get() = value.victory
            set(newValue) { value.victory = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setRaidFinish(value)
    }

    class RaidSpawnWaveEvent(val value: Event.RaidSpawnWaveEvent) : PluginEvent() {
        var wave
            get() = value.wave
            set(newValue) { value.wave = newValue }
        var pos
            get() = value.pos
            set(newValue) { value.pos = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setRaidSpawnWave(value)
    }

    class RaidStopEvent(val value: Event.RaidStopEvent) : PluginEvent() {
        var reason
            get() = value.reason
            set(newValue) { value.reason = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setRaidStop(value)
    }

    class RaidTriggerEvent(val value: Event.RaidTriggerEvent) : PluginEvent() {
        var pos
            get() = value.pos
            set(newValue) { value.pos = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setRaidTrigger(value)
    }

    class LightningStrikeEvent(val value: Event.LightningStrikeEvent) : PluginEvent() {
        var position
            get() = value.position
            set(newValue) { value.position = newValue }
        var isEffect
            get() = value.isEffect
            set(newValue) { value.isEffect = newValue }
        var cancelled
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override var isCancelled: Boolean
            get() = value.cancelled
            set(newValue) { value.cancelled = newValue }
        override fun writeBack(event: Event.Event): Result<Unit> = event.setLightningStrike(value)
    }

}
