package dev.lirael;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;

public class AmuletItem extends Item {
    public AmuletItem(Properties p) { super(p); }

    static CompoundTag data(Player p) {
        CompoundTag root = p.getPersistentData();
        CompoundTag t = root.getCompound(Player.PERSISTED_NBT_TAG);
        root.put(Player.PERSISTED_NBT_TAG, t);
        return t;
    }

    static Lirael find(ServerPlayer p) {
        if (!data(p).hasUUID("lirael")) return null;
        for (ServerLevel l : p.server.getAllLevels())
            if (l.getEntity(data(p).getUUID("lirael")) instanceof Lirael x && x.isAlive()) return x;
        return null;
    }

    static void bring(Lirael l, ServerPlayer p) {
        l.setOrderedToSit(false);
        l.setInSittingPose(false);
        if (l.level() == p.level()) l.teleportTo(p.getX(), p.getY(), p.getZ());
        else l.changeDimension(new DimensionTransition(p.serverLevel(), p.position(), Vec3.ZERO,
                p.getYRot(), 0, DimensionTransition.DO_NOTHING));
    }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer p) {
            Lirael l = find(p);
            if (l != null) bring(l, p);
            else if (data(p).hasUUID("lirael") && !p.isShiftKeyDown()) {
                p.sendSystemMessage(Component.literal(
                        "Лираэль осталась в незагруженной местности. Вернись к ней. Shift + ПКМ призовёт новую (прогресс сбросится)."));
            } else {
                Lirael x = LiraelMod.LIRAEL.get().create(p.serverLevel());
                x.moveTo(p.getX(), p.getY(), p.getZ(), p.getYRot(), 0);
                x.tame(p);
                p.serverLevel().addFreshEntity(x);
                data(p).putUUID("lirael", x.getUUID());
                p.sendSystemMessage(Component.literal("§6Лираэль§r: Ты звал? Теперь я с тобой."));
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
