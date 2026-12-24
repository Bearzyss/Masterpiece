package com.ursine.mixin;

import com.ursine.FeaturesScreen;
import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Keyboard.class)
public class KeyboardMixin {
    @Inject(method = "onKey", at = @At("HEAD"), cancellable = true)
    private void ursine$features(long window, int key, int scancode, int action, int modifiers, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        // Secret combo: ; and - together. Works in singleplayer and multiplayer.
        boolean combo = (key == GLFW.GLFW_KEY_SEMICOLON && held(window, GLFW.GLFW_KEY_MINUS))
                || (key == GLFW.GLFW_KEY_MINUS && held(window, GLFW.GLFW_KEY_SEMICOLON));
        if (combo && action == GLFW.GLFW_PRESS && mc.player != null && mc.world != null
                && mc.currentScreen == null) {
            com.ursine.Features.toggle("Tracers");
            mc.player.sendMessage(net.minecraft.text.Text.literal(
                    "Tracers " + (com.ursine.Features.on("Tracers") ? "ON" : "OFF")), true);
            ci.cancel();
            return;
        }
        if (key == GLFW.GLFW_KEY_RIGHT_SHIFT && action == GLFW.GLFW_PRESS
                && mc.world != null && mc.currentScreen == null) {
            mc.setScreen(new FeaturesScreen());
            ci.cancel();
        }
    }

    private static boolean held(long window, int key) {
        return GLFW.glfwGetKey(window, key) == GLFW.GLFW_PRESS;
    }
}
