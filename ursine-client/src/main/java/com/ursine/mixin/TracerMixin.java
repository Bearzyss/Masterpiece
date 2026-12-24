package com.ursine.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import com.ursine.Features;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.debug.DebugRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DebugRenderer.class)
public class TracerMixin {
    private static final double MAX_DISTANCE_SQUARED = 64.0 * 64.0;
    private static final int TRACER_COLOR = 0xFFFF552D;

    @Inject(method = "render", at = @At("TAIL"))
    private void ursine$tracers(
            MatrixStack matrices,
            net.minecraft.client.render.VertexConsumerProvider.Immediate consumers,
            double camX,
            double camY,
            double camZ,
            CallbackInfo ci
    ) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!Features.on("Tracers") || mc.world == null || mc.player == null) {
            return;
        }

        BufferBuilder buffer = Tessellator.getInstance().begin(
                VertexFormat.DrawMode.DEBUG_LINES,
                VertexFormats.POSITION_COLOR
        );
        var matrix = matrices.peek().getPositionMatrix();
        int lines = 0;

        for (PlayerEntity target : mc.world.getPlayers()) {
            if (target == mc.player || target.isRemoved()
                    || target.squaredDistanceTo(mc.player) > MAX_DISTANCE_SQUARED) {
                continue;
            }

            // The matrix is camera-relative here, so each line begins at the view origin.
            buffer.vertex(matrix, 0.0F, 0.0F, 0.0F).color(TRACER_COLOR);
            buffer.vertex(
                    matrix,
                    (float) (target.getX() - camX),
                    (float) (target.getY() + target.getHeight() * 0.5 - camY),
                    (float) (target.getZ() - camZ)
            ).color(TRACER_COLOR);
            lines++;
        }

        if (lines == 0) {
            return;
        }

        BuiltBuffer built = buffer.end();
        RenderSystem.disableDepthTest();
        try {
            RenderSystem.setShader(GameRenderer::getPositionColorProgram);
            BufferRenderer.drawWithGlobalProgram(built);
        } finally {
            RenderSystem.enableDepthTest();
        }
    }
}
