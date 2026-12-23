package net.spaceeye.vmod

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.Screen
import net.spaceeye.vmod.config.AbstractConfigBuilder
import net.spaceeye.vmod.forge.ForgeConfigBuilder

// Upstream splits this with @ExpectPlatform. This branch is Forge only, so it can be called directly
object PlatformUtils {
    @JvmStatic
    fun getConfigBuilder(name: String): AbstractConfigBuilder = ForgeConfigBuilder(name)

    @JvmStatic
    fun initScreen(screen: Screen) {
        val minecraft = Minecraft.getInstance()
        screen.init(minecraft, minecraft.window.guiScaledWidth, minecraft.window.guiScaledHeight)
    }

    @JvmStatic
    fun renderScreen(screen: Screen, stack: PoseStack, mouseX: Int, mouseY: Int, delta: Float) {
        screen.render(stack, mouseX, mouseY, delta)
    }
}
