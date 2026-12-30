package dev.lirael;

import java.util.List;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

/** Реплики Лираэль чуть ниже середины экрана. */
@EventBusSubscriber(modid = LiraelMod.ID, value = Dist.CLIENT)
public class LiraelSubtitles {
    private static String text;
    private static long start;

    static void show(String line) {
        text = line;
        start = Util.getMillis();
    }

    @SubscribeEvent static void render(RenderGuiEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        if (text == null || text.isEmpty() || mc.options.hideGui) return;
        long age = Util.getMillis() - start, life = 2600 + text.length() * 60L;
        if (age > life) {
            text = null;
            return;
        }
        float alpha = Mth.clamp(Math.min(age / 180f, (life - age) / 450f), 0, 1);
        int a = Math.max(8, (int) (alpha * 255));
        GuiGraphics g = e.getGuiGraphics();
        Font font = mc.font;
        int max = Math.min(280, g.guiWidth() - 40);
        List<FormattedCharSequence> full = font.split(Component.literal(text), max);
        List<FormattedCharSequence> typed = font.split(
                Component.literal(text.substring(0, (int) Math.min(text.length(), age / 26))), max);
        int width = font.width("❤ Лираэль") + 20;
        for (var line : full) width = Math.max(width, font.width(line) + 18);
        int x = (g.guiWidth() - width) / 2;
        int y = (int) (g.guiHeight() * 0.62f + (1 - alpha) * 6);
        int height = full.size() * 11 + 19;
        g.fill(x, y, x + width, y + height, (int) (alpha * 185) << 24 | 0x1C1026);
        int edge = (int) (alpha * 230) << 24 | 0xB884CC;
        g.fill(x, y - 1, x + width, y, edge);
        g.fill(x, y + height, x + width, y + height + 1, edge);
        g.fill(x - 1, y, x, y + height, edge);
        g.fill(x + width, y, x + width + 1, y + height, edge);
        g.drawCenteredString(font, "❤ Лираэль", g.guiWidth() / 2, y + 4, a << 24 | 0xFF8CC0);
        for (int i = 0; i < typed.size(); i++)
            g.drawString(font, typed.get(i), x + 9, y + 16 + i * 11, a << 24 | 0xF6EEFF, true);
    }
}
