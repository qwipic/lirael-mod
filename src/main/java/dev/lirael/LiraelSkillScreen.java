package dev.lirael;

import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

/** Древо навыков и улучшения способностей. */
public class LiraelSkillScreen extends LiraelBase {
    private final boolean upgrades;
    private static final int[] COLUMNS = {12, 154, 304};

    LiraelSkillScreen(Lirael l, boolean upgrades) {
        super(l);
        this.upgrades = upgrades;
    }

    private static ItemLike icon(Skill s) {
        return switch (s) {
            case FIRE -> Items.BLAZE_POWDER; case DOUBLE -> Items.ARROW; case HUNTER -> Items.WITHER_SKELETON_SKULL;
            case FROST -> Items.SNOWBALL; case REGEN -> Items.GLISTERING_MELON_SLICE; case DODGE -> Items.ENDER_PEARL;
            case FIREPROOF -> Items.MAGMA_CREAM; case WIND -> Items.PHANTOM_MEMBRANE; case TOUCH -> Items.HONEY_BOTTLE;
            case GUARD -> Items.SHIELD; case EYE -> Items.SPYGLASS; case GATHER -> Items.HOPPER;
        };
    }

    private boolean ready(Skill s) {
        return s.tier() == 0 || l.has(Skill.values()[s.ordinal() - 1]);
    }

    @Override void build() {
        if (upgrades) {
            for (Upgrade u : Upgrade.values()) {
                Btn plus = new Btn(1, u.ordinal(), 392, 40 + u.ordinal() * 32, 30, 20, "+", null,
                        () -> send("upgrade " + u.ordinal()));
                plus.color = () -> l.points() > 0 && l.rank(u) < Upgrade.MAX ? 0xFFFFE08A : 0xFF77677F;
                buttons.add(plus);
            }
        } else {
            for (Skill s : Skill.values()) {
                Btn node = new Btn(1, s.ordinal(), COLUMNS[s.branch()], 40 + s.tier() * 41, 124, 24, s.title, icon(s),
                        () -> send("skill " + s.ordinal()));
                node.color = () -> l.has(s) ? 0xFF8CF08C : ready(s) && l.points() >= s.cost() ? 0xFFFFE08A : 0xFF8A7A92;
                buttons.add(node);
            }
        }
        buttons.add(new Btn(0, 0, 186, 214, 68, 17, "◀ Назад", null, () -> minecraft.setScreen(new LiraelScreen(l))));
    }

    @Override void paint(GuiGraphics g, double mx, double my) {
        g.blit(tex("tree"), 0, 0, W, H, 0, 0, 880, 472, 880, 472);
        if (upgrades) {
            centered(g, "Очки: " + l.points(), 74, 19, 100, 0xFFFFE08A);
            centered(g, "УЛУЧШЕНИЯ", 220, 19, 100, 0xFFF6E9FF);
            centered(g, "Уровень " + l.liraelLevel(), 366, 19, 100, 0xFFF6E9FF);
            g.fill(8, 34, 432, 212, 0xF2201428);
            for (Upgrade u : Upgrade.values()) {
                int y = 40 + u.ordinal() * 32;
                g.fill(14, y - 4, 426, y + 25, 0x66503860);
                g.drawString(font, u.title, 22, y + 1, 0xFFF6E9FF, true);
                g.drawString(font, u.about, 22, y + 12, 0xFFB7A6C2, false);
                for (int i = 0; i < Upgrade.MAX; i++)
                    g.fill(230 + i * 15, y + 5, 242 + i * 15, y + 15, i < l.rank(u) ? 0xFFF06AA8 : 0xFF3A2846);
            }
            return;
        }
        for (int i = 0; i < 3; i++) centered(g, Skill.BRANCHES[i], 74 + i * 146, 19, 100, 0xFFF6E9FF);
        for (Skill s : Skill.values()) {
            if (s.tier() == 0) continue;
            int x = COLUMNS[s.branch()] + 61, y = 40 + s.tier() * 41;
            g.fill(x, y - 17, x + 2, y, l.has(s) ? 0xFFF0C060 : 0xFF5A4866);
        }
        for (Btn b : buttons) {
            if (b.group != 1) continue;
            Skill s = Skill.values()[(b.y - 40) / 41 + 4 * (b.x == COLUMNS[0] ? 0 : b.x == COLUMNS[1] ? 1 : 2)];
            b.tip = List.of(Component.literal("§d" + s.title), Component.literal(s.about),
                    Component.literal(l.has(s) ? "§aИзучено" : !ready(s) ? "§7Сначала изучи предыдущий навык"
                            : "§eСтоимость: " + s.cost()));
        }
        g.drawString(font, "Очки навыков: " + l.points(), 16, 218, 0xFFFFE08A, true);
    }
}
