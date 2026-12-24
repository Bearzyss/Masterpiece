package com.ursine.mixin;

import com.ursine.Extras;
import com.ursine.Features;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class LookMixin {
    @Inject(method = "changeLookDirection", at = @At("HEAD"), cancellable = true)
    private void ursine$look(double dx, double dy, CallbackInfo ci) {
        if (Extras.freelooking && (Object) this == MinecraftClient.getInstance().player) {
            Extras.freeYaw += (float) dx * 0.15f;
            Extras.freePitch = Math.max(-90, Math.min(90, Extras.freePitch + (float) dy * 0.15f));
            ci.cancel();
        }
    }
}
