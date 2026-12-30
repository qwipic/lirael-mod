package dev.lirael;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

/** Главное окно: персонаж и характеристики, нежности, управление. */
public class LiraelScreen extends LiraelBase {
    private static final String[] TABS = {"Нежности", "Вместе", "Общение"};
    private static final String[] TITLES = {"ТАКТИЛЬНОСТЬ", "ВМЕСТЕ", "ОБЩЕНИЕ"};
    private static final Action[][] PAGES = {
            {Action.PAT, Action.HUG, Action.LONGHUG, Action.CHEEK, Action.FOREHEAD, Action.EARS, Action.LEAN},
            {Action.TREAT, Action.HANDS, Action.BRUSH, Action.MASSAGE, Action.DANCE, Action.HIGHFIVE, Action.WAVE, Action.SIT},
            {Action.PRAISE, Action.COMPLIMENT, Action.CALM, Action.TALK, Action.ASK, Action.ABOUT, Action.JOKE, Action.TEASE}};
    private static int tab;
    private final float[] shownBars = new float[6];

    LiraelScreen(Lirael l) { super(l); }

    private static ItemLike icon(Action a) {
        return switch (a) {
            case PAT -> Items.FEATHER; case HUG -> Items.PINK_DYE; case LONGHUG -> Items.PINK_WOOL;
            case CHEEK -> Items.PINK_PETALS; case FOREHEAD -> Items.AMETHYST_SHARD; case EARS -> Items.RABBIT_FOOT;
            case LEAN -> Items.PINK_TULIP; case TREAT -> Items.COOKIE; case HANDS -> Items.LEAD; case BRUSH -> Items.BRUSH;
            case MASSAGE -> Items.LEATHER; case DANCE -> Items.MUSIC_DISC_CAT; case HIGHFIVE -> Items.SLIME_BALL;
            case WAVE -> Items.PAINTING; case SIT -> Items.OAK_STAIRS; case PRAISE -> Items.GOLD_NUGGET;
            case COMPLIMENT -> Items.POPPY; case CALM -> Items.LILY_OF_THE_VALLEY; case TALK -> Items.WRITABLE_BOOK;
            case ASK -> Items.COMPASS; case ABOUT -> Items.BOOK; case JOKE -> Items.CAKE; case TEASE -> Items.SWEET_BERRIES;
            case FOLLOW -> Items.LEATHER_BOOTS; case STAY -> Items.ARMOR_STAND; case ATTACK -> Items.IRON_SWORD;
            case INVENTORY -> Items.CHEST; case SPECIAL -> Items.DIAMOND; case CAMPFIRE -> Items.CAMPFIRE;
        };
    }

    private void act(int group, int order, int x, int y, int w, int h, Action a) {
        buttons.add(new Btn(group, order, x, y, w, h, a.title, icon(a), () -> {
            onClose();
            send(a.key());
        }));
    }

    private void page() {
        buttons.removeIf(b -> b.group == 1);
        for (int i = 0; i < PAGES[tab].length; i++) act(1, i, 152, 50 + i * 19, 136, 17, PAGES[tab][i]);
    }

    @Override void build() {
        for (int i = 0; i < TABS.length; i++) {
            int index = i;
            Btn b = new Btn(0, i, 152 + i * 46, 33, 44, 14, TABS[i], null, () -> {
                tab = index;
                page();
            });
            b.color = () -> tab == index ? 0xFFFF9AD0 : 0xFFB9A8C4;
            buttons.add(b);
        }
        Action[] control = {Action.FOLLOW, Action.STAY, Action.ATTACK};
        for (int i = 0; i < control.length; i++) act(2, i, 302, 36 + i * 19, 128, 17, control[i]);
        buttons.add(new Btn(2, 3, 302, 93, 128, 17, "Снаряжение", Items.NETHERITE_CHESTPLATE, () -> {
            onClose();
            send("gear");
        }));
        act(2, 4, 302, 112, 128, 17, Action.INVENTORY);
        buttons.add(new Btn(2, 5, 302, 131, 128, 17, "Древо навыков", Items.OAK_SAPLING,
                () -> minecraft.setScreen(new LiraelSkillScreen(l, false))));
        buttons.add(new Btn(2, 6, 302, 150, 128, 17, "Улучшения", Items.ANVIL,
                () -> minecraft.setScreen(new LiraelSkillScreen(l, true))));
        act(2, 7, 302, 178, 128, 19, Action.SPECIAL);
        act(2, 8, 302, 200, 128, 20, Action.CAMPFIRE);
        page();
    }

    private float smooth(int i, float value) {
        shownBars[i] += (value - shownBars[i]) * Math.min(1, delta * 6);
        return shownBars[i];
    }

    @Override void paint(GuiGraphics g, double mx, double my) {
        g.blit(tex("menu"), 0, 0, W, H, 0, 0, 880, 472, 880, 472);
        centered(g, TITLES[tab], 220, 21, 100, 0xFFF6E9FF);
        centered(g, "УПРАВЛЕНИЕ", 366, 21, 100, 0xFFF6E9FF);

        int level = l.liraelLevel(), need = 20 + level * 15;
        g.drawString(font, "Ур." + level + " ★" + l.trophies(), 14, 145, 0xFFFFD98A, true);
        String xp = l.liraelXp() + "/" + need;
        g.drawString(font, xp, 135 - font.width(xp), 145, 0xFFD9CCE4, true);
        bar(g, 14, 155, 120, smooth(0, l.liraelXp() / (float) need), 0xFFA45CE0);
        stat(g, "❤ Здоровье", (int) l.getHealth() + "/" + (int) l.getMaxHealth(), 163,
                smooth(1, l.getHealth() / l.getMaxHealth()), 0xFFD8383C);
        stat(g, "♥ Доверие", l.trust() + "%", 179, smooth(2, l.trust() / 100f), 0xFFF06AA8);
        g.drawString(font, "Настроение: " + l.emotion().title, 14, 195, 0xFFD9CCE4, true);
        g.drawString(font, "Сытость: " + l.satiety() + "%", 14, 205, l.satiety() < 25 ? 0xFFFF8A70 : 0xFFD9CCE4, true);
        g.drawString(font, "Энергия: " + l.energy() + "%", 14, 215, l.energy() < 20 ? 0xFFFF8A70 : 0xFFD9CCE4, true);

        int a = l.affinity();
        String[] roman = {"I", "II", "III", "IV", "V"};
        centered(g, "Привязанность: " + roman[a] + " (" + Lirael.AFFINITY_NAMES[a] + ")", 220, 204, 136, 0xFFE7C6FF);
        int from = Lirael.AFFINITY[a], to = a + 1 < Lirael.AFFINITY.length ? Lirael.AFFINITY[a + 1] : from;
        g.drawString(font, "❤", 154, 215, 0xFFC070F0, true);
        bar(g, 166, 217, 120, smooth(3, to == from ? 1 : (l.bond() - from) / (float) (to - from)), 0xFFB45CE8);
    }

    private void stat(GuiGraphics g, String name, String value, int y, float part, int color) {
        g.drawString(font, name, 14, y, 0xFFD9CCE4, true);
        g.drawString(font, value, 135 - font.width(value), y, 0xFFFFFFFF, true);
        bar(g, 14, y + 9, 120, part, color);
    }

    @Override void overlay(GuiGraphics g, int mx, int my) {
        InventoryScreen.renderEntityInInventoryFollowsMouse(g,
                left + (int) (14 * scale), top + (int) (14 * scale), left + (int) (134 * scale), top + (int) (138 * scale),
                (int) (54 * scale), 0.0625f, mx, my, l);
    }
}
