package com.ursine;

import net.minecraft.client.gui.screen.Screen;

import java.util.ArrayList;
import java.util.List;

public class ChatLogScreen extends ToolScreen {
    private static final List<String> LOG = new ArrayList<>();

    public ChatLogScreen(Screen parent) { super("Chat Log (click a message to copy it)", parent); }

    public static void add(String message) {
        LOG.add(0, message);
        if (LOG.size() > 50) LOG.remove(LOG.size() - 1);
    }

    @Override
    protected void init() {
        for (int i = 0; i < Math.min(LOG.size(), (height - 50) / 22); i++) {
            String message = LOG.get(i);
            addDrawableChild(new UrsineButton(width / 2 - 150, 30 + i * 22, 300,
                    textRenderer.trimToWidth(message, 285),
                    () -> client.keyboard.setClipboard(message)));
        }
    }
}
