package dev.lirael;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Пять слотов снаряжения и инвентарь игрока. */
public class GearMenu extends AbstractContainerMenu {
    final Lirael lirael;

    /** Клиентская сторона. */
    public GearMenu(int id, Inventory inventory, RegistryFriendlyByteBuf data) {
        this(id, inventory, inventory.player.level().getEntity(data.readVarInt()) instanceof Lirael l ? l : null,
                new SimpleContainer(5));
    }

    /** Серверная сторона. */
    GearMenu(int id, Inventory inventory, Lirael lirael) {
        this(id, inventory, lirael, new Worn(lirael));
    }

    private GearMenu(int id, Inventory inventory, Lirael lirael, Container gear) {
        super(LiraelMod.GEAR_MENU.get(), id);
        this.lirael = lirael;
        for (int i = 0; i < 5; i++) {
            int slot = i;
            addSlot(new Slot(gear, i, 16, 30 + i * 20) {
                @Override public boolean mayPlace(ItemStack s) { return Gear.fits(slot, s) && !Gear.bound(s); }
                @Override public boolean mayPickup(Player p) { return !Gear.bound(getItem()); }
                @Override public int getMaxStackSize() { return 1; }
            });
        }
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col + row * 9 + 9, 48 + col * 18, 140 + row * 18));
        for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col, 48 + col * 18, 198));
    }

    @Override public void clicked(int id, int button, ClickType type, Player player) {
        if (id >= 0 && id < 5 && type == ClickType.PICKUP) {
            Slot slot = slots.get(id);
            ItemStack carried = getCarried();
            if (Gear.bound(slot.getItem()) && carried.getCount() == 1 && slot.mayPlace(carried)) {
                slot.set(carried.copy());
                setCarried(ItemStack.EMPTY);
                return;
            }
        }
        super.clicked(id, button, type, player);
    }

    @Override public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < 5) {
            if (!slot.mayPickup(player) || !moveItemStackTo(stack, 5, slots.size(), true)) return ItemStack.EMPTY;
        } else {
            for (int i = 0; i < 5; i++) {
                Slot gear = slots.get(i);
                if (gear.mayPlace(stack) && (!gear.hasItem() || Gear.bound(gear.getItem()))) {
                    gear.set(stack.split(1));
                    slot.setChanged();
                    break;
                }
            }
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        return copy;
    }

    @Override public boolean stillValid(Player player) {
        return lirael == null || lirael.isAlive() && player.distanceTo(lirael) < 16;
    }

    @Override public void removed(Player player) {
        super.removed(player);
        if (lirael != null && !player.level().isClientSide) Gear.refill(lirael);
    }

    /** То, что на ней надето, в виде контейнера. */
    private record Worn(Lirael l) implements Container {
        @Override public int getContainerSize() { return 5; }
        @Override public boolean isEmpty() { return false; }
        @Override public ItemStack getItem(int i) { return l.getItemBySlot(Gear.SLOTS[i]); }
        @Override public ItemStack removeItem(int i, int count) { return removeItemNoUpdate(i); }
        @Override public ItemStack removeItemNoUpdate(int i) {
            ItemStack now = getItem(i);
            l.setItemSlot(Gear.SLOTS[i], ItemStack.EMPTY);
            return now;
        }
        @Override public void setItem(int i, ItemStack s) { l.setItemSlot(Gear.SLOTS[i], s); }
        @Override public void setChanged() { }
        @Override public boolean stillValid(Player p) { return l.isAlive(); }
        @Override public void clearContent() { }
    }
}
