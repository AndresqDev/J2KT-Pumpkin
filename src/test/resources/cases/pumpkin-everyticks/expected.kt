package example

import plugin.PluginContext
import plugin.PluginMetadata
import plugin.PumpkinCompatPlugin
import pumpkin.Text.TextComponent

open class EveryTaskPlugin : PumpkinCompatPlugin() {
    override fun metadata(): PluginMetadata {
        return PluginMetadata("t", "1", listOf(), "", listOf(), listOf())
    }

    override fun onLoad(context: PluginContext): Result<Unit> = runCatching {
        tasks.afterTicks((20).toULong(), { server -> server.broadcastMessage(TextComponent.text("once"), TextComponent.text("")) })
        compatTasks.everyTicks((0).toULong(), (20).toULong(), { server -> server.broadcastMessage(TextComponent.text("tick"), TextComponent.text("")) })
        return@runCatching Unit
    }

}
