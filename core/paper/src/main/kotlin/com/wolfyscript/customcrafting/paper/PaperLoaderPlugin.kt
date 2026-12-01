package com.wolfyscript.customcrafting.paper

import com.wolfyscript.customcrafting.CustomCraftingBoostrap
import com.wolfyscript.customcrafting.core.data.DataManager
import com.wolfyscript.customcrafting.core.sentry.setupSentry
import com.wolfyscript.customcrafting.core.util.CUSTOMCRAFTING_NAMESPACE
import com.wolfyscript.customcrafting.core.util.ModuleImpl
import com.wolfyscript.scafall.identifier.Key
import com.wolfyscript.scafall.loader.ScafallLoader
import com.wolfyscript.scafall.loader.module.Module
import com.wolfyscript.scafall.platform.PlatformType
import org.bukkit.Bukkit
import org.bukkit.plugin.java.JavaPlugin
import java.io.File
import kotlin.reflect.full.findAnnotations
import com.wolfyscript.customcrafting.core.commands.CCCommands 
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents 
import net.minecraft.server.MinecraftServer

class PaperLoaderPlugin : JavaPlugin() {

    val boostrap = ScafallLoader.loadObject(
        CustomCraftingBoostrap::class.java,
        classLoader,
        CustomCraftingBoostrap.PATH_TO_INTERNAL_BOOTSTRAP
    )
    private val customCrafting: CustomCraftingPaper = boostrap.loadModule {
        CustomCraftingPaper(this, slF4JLogger)
    }

    init {
        setupSentry(
            Bukkit.getMinecraftVersion(),
            PlatformType.PAPER,
            File(dataFolder, "${Key.CUSTOMCRAFTING_NAMESPACE}/${DataManager.DATA_PATH}")
        ) { scope ->
            scope.setTag("bukkit.version", Bukkit.getVersion())
        }
    }

        override fun onLoad() {
        customCrafting.configurationManager.load()
        customCrafting.initServer(Bukkit.getServer())

        this.lifecycleManager.registerEventHandler(LifecycleEvents.COMMANDS) {
            CCCommands.registerCommands(MinecraftServer.getServer().commands.dispatcher)
        }
    }


    override fun onEnable() {
        customCrafting.server?.onLoad()
    }

    override fun onDisable() {
        customCrafting.server?.onUnload()
    }

}
