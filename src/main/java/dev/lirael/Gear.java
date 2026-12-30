package dev.lirael;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.enchantment.Enchantments;

/** Снаряжение: родной лунный комплект растёт вместе с трофеями, свои вещи можно положить поверх. */
public class Gear {
    static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
            EquipmentSlot.FEET, EquipmentSlot.MAINHAND};
    static final String[] NAMES = {"Лунный венец", "Лунный корсет", "Лунные поножи", "Лунные сапоги", "Лунный лук"};
    static final String[] BUFFS = {"+1.5 к урону", "+10 здоровья", "+5% скорости", "Не разбивается", "Сила выстрела"};
    static final int[] TIER_AT = {0, 2, 5, 9, 14};
    static final String[] TIER_NAMES = {"Ученица", "Охотница", "Гроза боссов", "Легенда", "Лунная владычица"};

    static int tier(int trophies) {
        int t = 0;
        for (int i = 1; i < TIER_AT.length; i++) if (trophies >= TIER_AT[i]) t = i;
        return t;
    }

    /** Родную вещь нельзя забрать, только заменить своей. */
    static boolean bound(ItemStack s) {
        return !s.isEmpty() && s.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getBoolean("lirael_bound");
    }

    static boolean fits(int slot, ItemStack s) {
        if (slot == 4) return s.getItem() instanceof ProjectileWeaponItem;
        return s.getItem() instanceof ArmorItem armor && armor.getEquipmentSlot() == SLOTS[slot];
    }

    static ItemStack make(Lirael l, int slot, int tier) {
        Item item = switch (slot) {
            case 0 -> tier == 0 ? Items.DIAMOND_HELMET : Items.NETHERITE_HELMET;
            case 1 -> tier == 0 ? Items.DIAMOND_CHESTPLATE : Items.NETHERITE_CHESTPLATE;
            case 2 -> tier == 0 ? Items.DIAMOND_LEGGINGS : Items.NETHERITE_LEGGINGS;
            case 3 -> tier == 0 ? Items.DIAMOND_BOOTS : Items.NETHERITE_BOOTS;
            default -> Items.BOW;
        };
        ItemStack s = new ItemStack(item);
        var enchantments = l.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        if (slot < 4) {
            s.enchant(enchantments.getOrThrow(Enchantments.PROTECTION), Math.min(4, 2 + tier));
        } else {
            s.enchant(enchantments.getOrThrow(Enchantments.POWER), new int[]{4, 5, 5, 6, 7}[tier]);
            if (tier >= 2) s.enchant(enchantments.getOrThrow(Enchantments.PUNCH), 1);
        }
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("lirael_bound", true);
        s.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        s.set(DataComponents.CUSTOM_NAME, Component.literal("§d" + NAMES[slot]));
        return s;
    }

    /** Заполняет пустые слоты и обновляет родные вещи под текущую ступень. */
    static void refill(Lirael l) {
        int tier = tier(l.trophies());
        for (int i = 0; i < SLOTS.length; i++) {
            ItemStack now = l.getItemBySlot(SLOTS[i]);
            boolean plain = i == 4 && now.is(Items.BOW) && !now.isEnchanted() && !now.has(DataComponents.CUSTOM_NAME);
            if (!now.isEmpty() && !bound(now) && !plain) continue;
            ItemStack wanted = make(l, i, tier);
            if (!ItemStack.matches(now, wanted)) l.setItemSlot(SLOTS[i], wanted);
        }
    }

    /** Луки из модов (Archers и другие) усиливают выстрел своим уроном. */
    static double bowBonus(ItemStack bow) {
        double[] value = {0};
        bow.forEachModifier(EquipmentSlot.MAINHAND, (attribute, modifier) -> {
            if (attribute.getRegisteredName().startsWith("ranged_weapon:damage")) value[0] += modifier.amount();
        });
        return Math.max(0, value[0] - 6);
    }
}
