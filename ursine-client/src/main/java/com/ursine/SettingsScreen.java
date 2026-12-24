package com.ursine;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.ParticlesMode;
import net.minecraft.text.Text;

public class SettingsScreen extends Screen {
    private final Screen parent;
    private int row, count;

    public SettingsScreen(Screen parent) {
        super(Text.literal("Ursine Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        row = height / 2 - 72;
        count = 0;
        cycle("Crosshair shape", "shape", 0, "Cross", "Dot", "Square");
        cycle("Crosshair size", "size", 1, "Small", "Medium", "Large");
        cycle("Crosshair color", "color", 1, "White", "Orange", "Green", "Blue");
        cycle("Crosshair outline", "outline", 0, "Off", "On");
        cycle("Time of day", "time", 0, "Day", "Sunset", "Night");
        cycle("Overlay color", "tint", 1, "White", "Orange", "Green", "Blue");
        cycle("Accent", "accent", 0, Features.ACCENTS);
        cycle("HUD background", "bg", 0, "Dark", "Faint", "None");
        button("Boost FPS", this::boost);
        button("Back", this::close);
    }

    private void cycle(String label, String key, int fallback, String... values) {
        int now = Features.get(key, fallback);
        button(label + ": " + values[now], () -> {
            Features.put(key, (now + 1) % values.length);
            Features.save();
            clearAndInit();
        });
    }

    private void button(String label, Runnable action) {
        addDrawableChild(new UrsineButton(width / 2 - 152 + count % 2 * 154, row + count / 2 * 24, 150, label, action));
        count++;
    }

    private void boost() {
        var o = client.options;
        o.getGraphicsMode().setValue(GraphicsMode.FAST);
        o.getCloudRenderMode().setValue(CloudRenderMode.OFF);
        o.getParticles().setValue(ParticlesMode.DECREASED);
        o.getEntityShadows().setValue(false);
        o.getViewDistance().setValue(8);
        o.getSimulationDistance().setValue(5);
        o.getBiomeBlendRadius().setValue(0);
        o.getEnableVsync().setValue(false);
        o.write();
        client.worldRenderer.reload();
    }

    @Override
    public void close() { client.setScreen(parent); }
}
