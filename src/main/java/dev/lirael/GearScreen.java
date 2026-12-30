package dev.lirael;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class GearScreen extends AbstractContainerScreen<GearMenu> {
    public GearScreen(GearMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 256;
        imageHeight = 222;
    }

    @Override protected void renderBg(GuiGraphics g, float partial, int mx, int my) {
        int x = leftPos, y = topPos;
        g.fill(x - 2, y - 2, x + imageWidth + 2, y + imageHeight + 2, 0xFFB884CC);
        g.fill(x, y, x + imageWidth, y + imageHeight, 0xF8221628);
        g.fill(x + 6, y + 20, x + 250, y + 132, 0xFF180F1E);
        for (var slot : menu.slots) {
            g.fill(x + slot.x - 2, y + slot.y - 2, x + slot.x + 18, y + slot.y + 18, 0xFF8A6A92);
            g.fill(x + slot.x - 1, y + slot.y - 1, x + slot.x + 17, y + slot.y + 17, 0xFF3A2846);
        }
        Lirael l = menu.lirael;
        if (l == null) return;
        InventoryScreen.renderEntityInInventoryFollowsMouse(g, x + 40, y + 24, x + 104, y + 130, 44, 0.0625f, mx, my, l);
        int tier = Gear.tier(l.trophies());
        String[] lines = {
                "Ступень: " + Gear.TIER_NAMES[tier],
                "Трофеи боссов: " + l.trophies(),
                tier < 4 ? "До новой ступени: " + (Gear.TIER_AT[tier + 1] - l.trophies()) : "Высшая ступень!",
                "Выстрел: " + Math.round(l.shotDamage()),
                "По боссу: " + Math.round(l.shotDamage() + l.bonusAgainst(500, true)),
                "Броня: " + l.getArmorValue(),
                "Здоровье: " + (int) l.getMaxHealth()};
        for (int i = 0; i < lines.length; i++)
            g.drawString(font, lines[i], x + 112, y + 28 + i * 14, i == 0 ? 0xFFFF9AD0 : 0xFFEDE2F4, true);
    }

    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {
        g.drawCenteredString(font, "Снаряжение Лираэль", imageWidth / 2, 7, 0xFFF6E9FF);
    }

    @Override public void render(GuiGraphics g, int mx, int my, float partial) {
        super.render(g, mx, my, partial);
        renderTooltip(g, mx, my);
        for (int i = 0; i < 5; i++) {
            var slot = menu.slots.get(i);
            if (!slot.hasItem() && mx >= leftPos + slot.x && mx < leftPos + slot.x + 16
                    && my >= topPos + slot.y && my < topPos + slot.y + 16)
                g.renderTooltip(font, Component.literal(Gear.NAMES[i] + ": " + Gear.BUFFS[i]), mx, my);
        }
    }
}
