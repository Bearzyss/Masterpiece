package com.ursine;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Shared dark backdrop, heading and way back for the small tools. */
public abstract class ToolScreen extends Screen {
    private final Screen parent;

    protected ToolScreen(String name, Screen parent) {
        super(Text.literal(name));
        this.parent = parent;
    }

    @Override
    public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {
        c.fill(0, 0, width, height, 0xD00E0D14);
        c.drawCenteredTextWithShadow(textRenderer, title, width / 2, 14, Features.accent());
    }

    @Override
    public void close() { client.setScreen(parent); }

    @Override
    public boolean shouldPause() { return false; }
}
