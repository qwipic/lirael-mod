package dev.lirael;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntSupplier;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/** Общая часть окон: масштаб, появление, плавные кнопки. Координаты внутри окна 440 x 236. */
abstract class LiraelBase extends Screen {
    static final int W = 440, H = 236;
    private static final ResourceLocation BUTTON = tex("button");
    final Lirael l;
    float scale = 1, delta;
    int left, top;
    final List<Btn> buttons = new ArrayList<>();
    private final long opened = Util.getMillis();
    private long last = opened;

    LiraelBase(Lirael l) {
        super(Component.literal("Лираэль"));
        this.l = l;
    }

    static ResourceLocation tex(String name) {
        return ResourceLocation.fromNamespaceAndPath(LiraelMod.ID, "textures/gui/" + name + ".png");
    }

    class Btn {
        final int x, y, w, h, group;
        final String label;
        final ItemStack icon;
        final Runnable action;
        final long born;
        IntSupplier color = () -> 0xFFF3E8FF;
        List<Component> tip;
        float hover;
        long pressed;

        Btn(int group, int order, int x, int y, int w, int h, String label, ItemLike icon, Runnable action) {
            this.group = group; this.x = x; this.y = y; this.w = w; this.h = h; this.label = label;
            this.icon = icon == null ? ItemStack.EMPTY : new ItemStack(icon);
            this.action = action;
            this.born = Util.getMillis() + order * 28L;
        }

        boolean inside(double mx, double my) { return mx >= x && my >= y && mx < x + w && my < y + h; }

        void draw(GuiGraphics g, double mx, double my) {
            float a = Mth.clamp((Util.getMillis() - born) / 220f, 0, 1);
            if (a <= 0) return;
            float slide = (1 - a) * (1 - a) * (1 - a) * 20;
            hover += ((inside(mx, my) ? 1 : 0) - hover) * Math.min(1, delta * 14);
            boolean down = Util.getMillis() - pressed < 140;
            g.pose().pushPose();
            g.pose().translate(x + slide, y - hover * 0.6f, 0);
            RenderSystem.enableBlend();
            g.setColor(1, 1, 1, a);
            g.blit(BUTTON, 0, 0, w, h, 0, down ? 80 : 0, 272, 40, 272, 120);
            if (!down && hover > 0.02f) {
                g.setColor(1, 1, 1, hover * a);
                g.blit(BUTTON, 0, 0, w, h, 0, 40, 272, 40, 272, 120);
            }
            g.setColor(1, 1, 1, 1);
            int text = 6;
            if (!icon.isEmpty()) {
                g.renderItem(icon, (int) (4 + hover * 2), (h - 16) / 2);
                text = 23;
            }
            if (!label.isEmpty()) {
                float fit = Math.min(1, (w - text - 5) / (float) font.width(label));
                g.pose().pushPose();
                g.pose().translate(icon.isEmpty() ? (w - font.width(label) * fit) / 2 : text + hover * 2, h / 2f - 4 * fit, 0);
                g.pose().scale(fit, fit, 1);
                g.drawString(font, label, 0, 0, color.getAsInt(), true);
                g.pose().popPose();
            }
            g.pose().popPose();
        }
    }

    abstract void build();
    abstract void paint(GuiGraphics g, double mx, double my);
    void overlay(GuiGraphics g, int mx, int my) { }

    @Override protected void init() {
        buttons.clear();
        build();
    }

    void send(String command) {
        minecraft.player.connection.sendCommand("lirael " + command);
    }

    @Override public void render(GuiGraphics g, int mx, int my, float partial) {
        super.render(g, mx, my, partial);
        long now = Util.getMillis();
        delta = (now - last) / 1000f;
        last = now;
        float t = 1 - Mth.clamp((now - opened) / 260f, 0, 1);
        float ease = 1 - t * t * t;
        scale = Math.min(Math.min((width - 8f) / W, (height - 8f) / H), 1.6f) * (0.9f + 0.1f * ease);
        left = (int) ((width - W * scale) / 2);
        top = (int) ((height - H * scale) / 2 + (1 - ease) * 14);
        double lx = (mx - left) / scale, ly = (my - top) / scale;
        g.pose().pushPose();
        g.pose().translate(left, top, 0);
        g.pose().scale(scale, scale, 1);
        paint(g, lx, ly);
        for (Btn b : buttons) b.draw(g, lx, ly);
        g.pose().popPose();
        overlay(g, mx, my);
        for (Btn b : buttons)
            if (b.tip != null && b.inside(lx, ly)) g.renderComponentTooltip(font, b.tip, mx, my);
    }

    @Override public boolean mouseClicked(double mx, double my, int button) {
        double lx = (mx - left) / scale, ly = (my - top) / scale;
        if (button == 0) {
            for (Btn b : buttons) {
                if (!b.inside(lx, ly)) continue;
                b.pressed = Util.getMillis();
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.2f));
                b.action.run();
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    void centered(GuiGraphics g, String text, int cx, int y, int max, int color) {
        float fit = Math.min(1, max / (float) font.width(text));
        g.pose().pushPose();
        g.pose().translate(cx - font.width(text) * fit / 2, y, 0);
        g.pose().scale(fit, fit, 1);
        g.drawString(font, text, 0, 0, color, true);
        g.pose().popPose();
    }

    void bar(GuiGraphics g, int x, int y, int w, float part, int color) {
        g.fill(x - 1, y - 1, x + w + 1, y + 6, 0xFF8A6A92);
        g.fill(x, y, x + w, y + 5, 0xFF150D1A);
        int filled = (int) (w * Mth.clamp(part, 0, 1));
        g.fill(x, y, x + filled, y + 5, color);
        g.fill(x, y, x + filled, y + 1, 0x66FFFFFF);
        for (int i = 1; i < 10; i++) g.fill(x + w * i / 10, y, x + w * i / 10 + 1, y + 5, 0x55000000);
    }

    @Override public void tick() {
        if (!l.isAlive() || minecraft.player == null || minecraft.player.distanceTo(l) > 16) onClose();
    }

    @Override public boolean isPauseScreen() { return false; }
}
