package dev.lirael;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** На время взаимодействия показывает сцену сбоку, потом возвращает камеру. */
@EventBusSubscriber(modid = LiraelMod.ID, value = Dist.CLIENT)
public class LiraelCamera {
    private static CameraType before;
    private static float oldYaw, oldPitch, bodyYaw;

    @SubscribeEvent static void tick(ClientTickEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        var p = mc.player;
        if (p == null) { before = null; return; }
        Lirael partner = null;
        for (Lirael l : p.level().getEntitiesOfClass(Lirael.class, p.getBoundingBox().inflate(3),
                x -> p.getUUID().equals(x.getOwnerUUID()))) {
            Action a = l.pose();
            if (a != null && a != Action.SIT && a != Action.HANDS && a != Action.CAMPFIRE) partner = l;
        }
        boolean moving = p.input.up || p.input.down || p.input.left || p.input.right || p.input.jumping || p.hurtTime > 0;
        if (partner != null && !moving) {
            if (before == null) {
                before = mc.options.getCameraType();
                oldYaw = p.getYRot();
                oldPitch = p.getXRot();
                bodyYaw = (float) (Mth.atan2(partner.getZ() - p.getZ(), partner.getX() - p.getX()) * Mth.RAD_TO_DEG) - 90;
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                p.setYRot(bodyYaw + 80);
                p.setXRot(12);
            }
            p.yBodyRot = bodyYaw;
            p.yBodyRotO = bodyYaw;
        } else if (before != null) {
            mc.options.setCameraType(before);
            p.setYRot(oldYaw);
            p.setXRot(oldPitch);
            before = null;
        }
    }
}
