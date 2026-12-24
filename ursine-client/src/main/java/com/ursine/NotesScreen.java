package com.ursine;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.EditBoxWidget;
import net.minecraft.text.Text;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class NotesScreen extends ToolScreen {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("ursine-notes.txt");
    private EditBoxWidget box;

    public NotesScreen(Screen parent) { super("Notes (saved when you close)", parent); }

    @Override
    protected void init() {
        box = new EditBoxWidget(textRenderer, width / 2 - 140, 30, 280, height - 60,
                Text.literal("Type a note..."), Text.literal("Notes"));
        try {
            if (Files.exists(FILE)) box.setText(Files.readString(FILE));
        } catch (IOException e) {
            box.setText("");
        }
        addDrawableChild(box);
        setInitialFocus(box);
    }

    @Override
    public void removed() {
        try { Files.writeString(FILE, box.getText()); }
        catch (IOException ignored) { }
    }
}
