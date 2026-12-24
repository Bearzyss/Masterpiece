package com.ursine;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.Arrays;
import java.util.List;

public class FeaturesScreen extends Screen {
    private static final int W = 300, H = 196;
    private static final String[] TABS = {"HUD", "Combat", "Visual", "Utility"};
    private static final String[][] GROUPS = {
            {"CPS", "FPS", "Ping", "Coordinates", "Direction", "Speed", "Clock", "Armor", "Potions",
                    "Keystrokes", "Reach", "Item Count", "Totem Pops"},
            {"Combo", "Target HUD", "Hit Color", "Hit Particles", "Attack Indicator", "Damage Numbers",
                    "Low Health", "Low Durability", "No Hurt Tilt"},
            {"Crosshair", "Block Overlay", "Fullbright", "Clear Water", "No Rain", "Time", "Trails",
                    "Cape", "Item Physics", "Slow Swing"},
            {"Toggle Sprint", "Zoom", "Freelook", "Chunk Borders", "Name Alerts"}};
    private static final String[] TOOLS = {"Settings", "Notes", "Calculator", "Chat Log"};
    private static int tab;
    private int px, py, grabX, grabY;
    private int dragging = -2; // -2 nothing, -1 the menu, otherwise a feature

    public FeaturesScreen() { super(Text.literal("Ursine Features")); }

    @Override
    protected void init() {
        px = Math.max(0, Math.min(Features.get("menu.x", width / 2 - W / 2), width - W));
        py = Math.max(0, Math.min(Features.get("menu.y", height / 2 - H / 2), height - H));
    }

    @Override
    public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {
        c.fill(0, 0, width, height, 0x70080705);
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private void card(DrawContext c, int x, int y, int w, String label, boolean hover) {
        c.fill(x + 1, y, x + w - 1, y + 15, hover ? 0xFF2E2A38 : 0xFF1C1A24);
        c.fill(x, y + 1, x + w, y + 14, hover ? 0xFF2E2A38 : 0xFF1C1A24);
        c.drawTextWithShadow(textRenderer, label, x + 6, y + 4, 0xFFEDE8EE);
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        Features.drawAll(c, true);
        c.getMatrices().push();
        c.getMatrices().translate(0, 0, 300); // keep the menu above HUD items
        int accent = Features.accent();
        c.fill(px, py, px + W, py + H, 0xF40E0D14);
        c.drawBorder(px, py, W, H, 0xFF2E2A38);
        c.fill(px, py, px + W, py + 2, accent);
        c.drawTextWithShadow(textRenderer, "URSINE", px + 8, py + 7, accent);
        c.drawTextWithShadow(textRenderer, "drag here | right-click HUD to recolor", px + 56, py + 7, 0xFF77707E);
        for (int i = 0; i < TABS.length; i++) {
            int x = px + 6 + i * 72;
            c.drawCenteredTextWithShadow(textRenderer, TABS[i], x + 36, py + 23, i == tab ? 0xFFFFFFFF : 0xFF8A8290);
            if (i == tab) c.fill(x + 18, py + 34, x + 54, py + 36, accent);
        }
        for (int i = 0; i < GROUPS[tab].length; i++) {
            int x = px + 6 + i % 2 * 146, y = py + 40 + i / 2 * 17;
            boolean on = Features.on(GROUPS[tab][i]);
            card(c, x, y, 142, GROUPS[tab][i], in(mouseX, mouseY, x, y, 142, 15));
            c.fill(x + 118, y + 4, x + 136, y + 11, on ? accent : 0xFF45404E);
            int knob = x + (on ? 129 : 118);
            c.fill(knob, y + 3, knob + 7, y + 12, 0xFFFFFFFF);
        }
        for (int i = 0; i < TOOLS.length; i++) {
            int x = px + 6 + i * 73;
            card(c, x, py + H - 20, 69, TOOLS[i], in(mouseX, mouseY, x, py + H - 20, 69, 15));
        }
        c.getMatrices().pop();
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (in(mx, my, px, py, W, H)) {
            if (button != 0) return true;
            if (my < py + 18) grab(-1, mx - px, my - py);
            for (int i = 0; i < TABS.length; i++) {
                if (in(mx, my, px + 6 + i * 72, py + 19, 72, 18)) tab = i;
            }
            for (int i = 0; i < GROUPS[tab].length; i++) {
                if (in(mx, my, px + 6 + i % 2 * 146, py + 40 + i / 2 * 17, 142, 15)) {
                    String feature = GROUPS[tab][i];
                    Features.toggle(feature);
                }
            }
            for (int i = 0; i < TOOLS.length; i++) {
                if (!in(mx, my, px + 6 + i * 73, py + H - 20, 69, 15)) continue;
                client.setScreen(switch (i) {
                    case 0 -> new SettingsScreen(this);
                    case 1 -> new NotesScreen(this);
                    case 2 -> new CalculatorScreen(this);
                    default -> new ChatLogScreen(this);
                });
            }
            return true;
        }
        List<String> names = Arrays.asList(Features.NAMES);
        for (String name : GROUPS[0].clone()) {
            if (hit(names.indexOf(name), mx, my, button)) return true;
        }
        return hit(names.indexOf("Combo"), mx, my, button) || hit(names.indexOf("Target HUD"), mx, my, button);
    }

    private boolean hit(int i, double mx, double my, int button) {
        int x = Features.x(i, width), y = Features.y(i, height);
        if (!Features.on(Features.NAMES[i]) || !in(mx, my, x, y, Features.SIZE[i][0], Features.SIZE[i][1])) return false;
        if (button == 1) {
            String key = Features.NAMES[i] + ".color";
            Features.put(key, (Features.get(key, 0) + 1) % Extras.COLORS.length);
            Features.save();
        } else {
            grab(i, mx - x, my - y);
        }
        return true;
    }

    private void grab(int what, double dx, double dy) {
        dragging = what;
        grabX = (int) dx;
        grabY = (int) dy;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        int x = (int) mx - grabX, y = (int) my - grabY;
        if (dragging == -1) {
            px = Math.max(0, Math.min(x, width - W));
            py = Math.max(0, Math.min(y, height - H));
            Features.put("menu.x", px);
            Features.put("menu.y", py);
        } else if (dragging >= 0) {
            Features.put(Features.NAMES[dragging] + ".x", x);
            Features.put(Features.NAMES[dragging] + ".y", y);
        }
        return dragging != -2;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = -2;
        Features.save();
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (key == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            close();
            return true;
        }
        return super.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() { return false; }
}
