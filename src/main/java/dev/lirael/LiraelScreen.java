package dev.lirael;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;

public class LiraelScreen extends Screen {
    private static final int WIDTH = 344, HEIGHT = 208;
    private final Lirael l;
    private int left, top;

    LiraelScreen(Lirael l) {
        super(Component.literal("Лираэль"));
        this.l = l;
    }

    @Override protected void init() {
        left = (width - WIDTH) / 2;
        top = (height - HEIGHT) / 2;
        Action[] order = {Action.HUG, Action.LONGHUG, Action.PAT, Action.FOREHEAD, Action.HANDS, Action.HIGHFIVE,
                Action.DANCE, Action.WAVE, Action.COMPLIMENT, Action.TEASE, Action.SIT, Action.FOLLOW};
        for (int i = 0; i < order.length; i++) {
            Action a = order[i];
            addRenderableWidget(Button.builder(Component.literal(a.title), b -> {
                onClose();
                minecraft.player.connection.sendCommand("lirael " + a.name().toLowerCase(java.util.Locale.ROOT));
            }).bounds(left + 118 + (i % 2) * 110, top + 30 + (i / 2) * 24, 106, 20).build());
        }
    }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float partial) {
        super.renderBackground(g, mx, my, partial);
        g.fill(left - 2, top - 2, left + WIDTH + 2, top + HEIGHT + 2, 0xFFB48CDE);
        g.fillGradient(left, top, left + WIDTH, top + HEIGHT, 0xF0221A30, 0xF0100C18);
        g.fillGradient(left + 8, top + 8, left + 108, top + HEIGHT - 8, 0xFF3A2A52, 0xFF191224);
    }

    @Override public void render(GuiGraphics g, int mx, int my, float partial) {
        super.render(g, mx, my, partial);
        InventoryScreen.renderEntityInInventoryFollowsMouse(g, left + 8, top + 8, left + 108, top + 180,
                72, 0.0625f, mx, my, l);
        g.drawCenteredString(font, "Лираэль, она " + l.emotion().title, left + 228, top + 12, 0xFFE7C6FF);
        g.drawCenteredString(font, "Уровень " + l.liraelLevel(), left + 58, top + 185, 0xFFFFD77A);
        bar(g, left + 118, top + 178, l.liraelXp() / (float) (20 + l.liraelLevel() * 15), 0xFF7CD67C, "Опыт");
        bar(g, left + 228, top + 178, Math.min(1, l.bond() / 500f), 0xFFFF7FA8, "Привязанность " + l.bond());
        bar(g, left + 118, top + 196, l.getHealth() / l.getMaxHealth(), 0xFFE05050, null);
    }

    private void bar(GuiGraphics g, int x, int y, float part, int color, String label) {
        g.fill(x, y, x + 106, y + 6, 0xFF000000);
        g.fill(x + 1, y + 1, x + 1 + (int) (104 * Math.max(0, Math.min(1, part))), y + 5, color);
        if (label != null) g.drawString(font, label, x, y - 9, 0xFFD0C8E0, false);
    }

    @Override public boolean isPauseScreen() { return false; }
}
