package dev.lirael;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = LiraelMod.ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class LiraelClient {
    static final ModelLayerLocation LAYER = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(LiraelMod.ID, "lirael"), "main");

    @SubscribeEvent static void layers(EntityRenderersEvent.RegisterLayerDefinitions e) {
        e.registerLayerDefinition(LAYER, () -> {
            MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0);
            PartDefinition r = mesh.getRoot();
            r.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
            PartDefinition headM = r.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0.0f, 0.0f, 0.0f))
                    .addOrReplaceChild("m", CubeListBuilder.create(), PartPose.ZERO);
            PartDefinition bodyM = r.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.0f, 0.0f, 0.0f))
                    .addOrReplaceChild("m", CubeListBuilder.create(), PartPose.ZERO);
            PartDefinition right_armM = r.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5.0f, 2.5f, 0.0f))
                    .addOrReplaceChild("m", CubeListBuilder.create(), PartPose.ZERO);
            PartDefinition left_armM = r.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5.0f, 2.5f, 0.0f))
                    .addOrReplaceChild("m", CubeListBuilder.create(), PartPose.ZERO);
            PartDefinition right_legM = r.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9f, 12.0f, 0.0f))
                    .addOrReplaceChild("m", CubeListBuilder.create(), PartPose.ZERO);
            PartDefinition left_legM = r.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9f, 12.0f, 0.0f))
                    .addOrReplaceChild("m", CubeListBuilder.create(), PartPose.ZERO);
            PartDefinition hairM = headM.addOrReplaceChild("hair", CubeListBuilder.create(), PartPose.ZERO);
            PartDefinition right_armJ = right_armM.addOrReplaceChild("fore", CubeListBuilder.create(), PartPose.offset(-2.0f, 32.0f, 0f));
            PartDefinition left_armJ = left_armM.addOrReplaceChild("fore", CubeListBuilder.create(), PartPose.offset(2.0f, 32.0f, 0f));
            PartDefinition right_legJ = right_legM.addOrReplaceChild("shin", CubeListBuilder.create(), PartPose.offset(0.0f, 48.0f, 0f));
            PartDefinition left_legJ = left_legM.addOrReplaceChild("shin", CubeListBuilder.create(), PartPose.offset(0.0f, 48.0f, 0f));
            PartDefinition earRP = headM.addOrReplaceChild("earR", CubeListBuilder.create(), PartPose.offset(-32.0f, -32.0f, -2.4f));
            PartDefinition earLP = headM.addOrReplaceChild("earL", CubeListBuilder.create(), PartPose.offset(32.0f, -32.0f, -2.4f));
            PartDefinition braidRP = bodyM.addOrReplaceChild("braidR", CubeListBuilder.create(), PartPose.offset(-16.0f, 0.0f, -18.4f));
            PartDefinition braidLP = bodyM.addOrReplaceChild("braidL", CubeListBuilder.create(), PartPose.offset(16.0f, 0.0f, -18.4f));
            PartDefinition wingP = bodyM.addOrReplaceChild("wing", CubeListBuilder.create(), PartPose.offset(32.8f, 0.0f, 18.4f));
            PartDefinition quiverP = bodyM.addOrReplaceChild("quiver", CubeListBuilder.create(), PartPose.offset(-15.2f, 34.0f, 42.4f));
            PartDefinition skirtRP = right_legM.addOrReplaceChild("skirtR", CubeListBuilder.create(), PartPose.offset(0.0f, -22.400000000000006f, 0.0f));
            PartDefinition skirtLP = left_legM.addOrReplaceChild("skirtL", CubeListBuilder.create(), PartPose.offset(0.0f, -22.400000000000006f, 0.0f));
            headM.addOrReplaceChild("c0", CubeListBuilder.create().texOffs(0, 0).addBox(-32.0f, -64.0f, -32.0f, 64, 64, 64), PartPose.ZERO);
            headM.addOrReplaceChild("c1", CubeListBuilder.create().texOffs(257, 0).addBox(-32.0f, -65.0f, -35.0f, 65, 28, 3), PartPose.ZERO);
            headM.addOrReplaceChild("c2", CubeListBuilder.create().texOffs(394, 0).addBox(-34.0f, -56.0f, -36.0f, 9, 56, 4), PartPose.ZERO);
            headM.addOrReplaceChild("c3", CubeListBuilder.create().texOffs(421, 0).addBox(23.0f, -56.0f, -36.0f, 10, 56, 4), PartPose.ZERO);
            headM.addOrReplaceChild("c4", CubeListBuilder.create().texOffs(450, 0).addBox(15.0f, -58.0f, -38.0f, 19, 11, 3), PartPose.ZERO);
            earRP.addOrReplaceChild("c5", CubeListBuilder.create().texOffs(495, 0).addBox(-19.0f, -19.0f, -2.6f, 19, 34, 5), PartPose.ZERO);
            earLP.addOrReplaceChild("c6", CubeListBuilder.create().texOffs(544, 0).addBox(0.0f, -19.0f, -2.6f, 20, 34, 5), PartPose.ZERO);
            hairM.addOrReplaceChild("c7", CubeListBuilder.create().texOffs(595, 0).addBox(-33.0f, 0.0f, 25.0f, 66, 62, 8), PartPose.ZERO);
            bodyM.addOrReplaceChild("c8", CubeListBuilder.create().texOffs(744, 0).addBox(-30.0f, 0.0f, -16.0f, 60, 96, 32), PartPose.ZERO);
            braidRP.addOrReplaceChild("c9", CubeListBuilder.create().texOffs(929, 0).addBox(-8.0f, 0.0f, -2.6000000000000014f, 16, 69, 5), PartPose.ZERO);
            braidLP.addOrReplaceChild("c10", CubeListBuilder.create().texOffs(972, 0).addBox(-8.0f, 0.0f, -2.6000000000000014f, 16, 69, 5), PartPose.ZERO);
            bodyM.addOrReplaceChild("c11", CubeListBuilder.create().texOffs(0, 129).addBox(-6.0f, 12.0f, -24.0f, 14, 14, 8), PartPose.ZERO);
            bodyM.addOrReplaceChild("c12", CubeListBuilder.create().texOffs(45, 129).addBox(18.0f, 69.0f, -29.0f, 18, 24, 8), PartPose.ZERO);
            wingP.addOrReplaceChild("c13", CubeListBuilder.create().texOffs(98, 129).addBox(0.20000000000000284f, -11.0f, -1.3999999999999986f, 35, 25, 3), PartPose.ZERO);
            right_armM.addOrReplaceChild("c14", CubeListBuilder.create().texOffs(175, 129).addBox(-14.0f, -16.0f, -16.0f, 24, 48, 32), PartPose.ZERO);
            right_armJ.addOrReplaceChild("c15", CubeListBuilder.create().texOffs(288, 129).addBox(-12.0f, 0.0f, -16.0f, 24, 50, 32), PartPose.ZERO);
            left_armM.addOrReplaceChild("c16", CubeListBuilder.create().texOffs(401, 129).addBox(-10.0f, -16.0f, -16.0f, 24, 48, 32), PartPose.ZERO);
            left_armJ.addOrReplaceChild("c17", CubeListBuilder.create().texOffs(514, 129).addBox(-12.0f, 0.0f, -16.0f, 24, 50, 32), PartPose.ZERO);
            right_legM.addOrReplaceChild("c18", CubeListBuilder.create().texOffs(627, 129).addBox(-15.8f, 0.0f, -16.0f, 31, 48, 32), PartPose.ZERO);
            right_legJ.addOrReplaceChild("c19", CubeListBuilder.create().texOffs(754, 129).addBox(-15.8f, 0.0f, -16.0f, 31, 48, 32), PartPose.ZERO);
            right_legJ.addOrReplaceChild("c20", CubeListBuilder.create().texOffs(881, 129).addBox(-16.8f, 7.0f, -18.0f, 34, 41, 36), PartPose.ZERO);
            left_legM.addOrReplaceChild("c21", CubeListBuilder.create().texOffs(0, 212).addBox(-15.2f, 0.0f, -16.0f, 31, 48, 32), PartPose.ZERO);
            left_legJ.addOrReplaceChild("c22", CubeListBuilder.create().texOffs(127, 212).addBox(-15.2f, 0.0f, -16.0f, 31, 48, 32), PartPose.ZERO);
            left_legJ.addOrReplaceChild("c23", CubeListBuilder.create().texOffs(254, 212).addBox(-16.2f, 7.0f, -18.0f, 34, 41, 36), PartPose.ZERO);
            skirtRP.addOrReplaceChild("c24", CubeListBuilder.create().texOffs(395, 212).addBox(-18.8f, 0.4000000000000057f, -22.0f, 34, 43, 44), PartPose.ZERO);
            skirtLP.addOrReplaceChild("c25", CubeListBuilder.create().texOffs(552, 212).addBox(-15.2f, 0.4000000000000057f, -22.0f, 34, 43, 44), PartPose.ZERO);
            quiverP.addOrReplaceChild("c26", CubeListBuilder.create().texOffs(709, 212).addBox(-11.0f, -42.0f, 34.0f, 22, 85, 16), PartPose.offsetAndRotation(0.0f, 0.0f, -42.4f, 0f, 0f, -0.536f));
            quiverP.addOrReplaceChild("c27", CubeListBuilder.create().texOffs(786, 212).addBox(-20.0f, -75.0f, 38.0f, 40, 34, 1), PartPose.offsetAndRotation(0.0f, 0.0f, -42.4f, 0f, 0f, -0.536f));
            quiverP.addOrReplaceChild("c28", CubeListBuilder.create().texOffs(869, 212).addBox(-20.0f, -75.0f, 46.0f, 40, 34, 1), PartPose.offsetAndRotation(0.0f, 0.0f, -42.4f, 0f, 0f, -0.536f));
            return LayerDefinition.create(mesh, 1024, 512);
        });
    }

    @SubscribeEvent static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(LiraelMod.LIRAEL.get(), Renderer::new);
    }

    static class Model extends HumanoidModel<Lirael> {
        final ModelPart hair;
        final ModelPart earR, earL, wing, quiver, braidR, braidL, skirtR, skirtL;
        float lean, sway;
        final ModelPart rightFore, leftFore, rightShin, leftShin;

        Model(ModelPart part) {
            super(part);
            // геометрия в 8 раз крупнее и уменьшается: 8 текселей на пиксель Minecraft
            for (ModelPart bone : new ModelPart[]{head, body, rightArm, leftArm, rightLeg, leftLeg}) {
                ModelPart m = bone.getChild("m");
                m.xScale = 0.125f; m.yScale = 0.125f; m.zScale = 0.125f;
            }
            hair = head.getChild("m").getChild("hair");
            earR = head.getChild("m").getChild("earR");
            earL = head.getChild("m").getChild("earL");
            wing = body.getChild("m").getChild("wing");
            quiver = body.getChild("m").getChild("quiver");
            braidR = body.getChild("m").getChild("braidR");
            braidL = body.getChild("m").getChild("braidL");
            skirtR = rightLeg.getChild("m").getChild("skirtR");
            skirtL = leftLeg.getChild("m").getChild("skirtL");
            rightFore = rightArm.getChild("m").getChild("fore");
            leftFore = leftArm.getChild("m").getChild("fore");
            rightShin = rightLeg.getChild("m").getChild("shin");
            leftShin = leftLeg.getChild("m").getChild("shin");
        }

        @Override public void setupAnim(Lirael l, float a, float b, float c, float d, float f) {
            // сбрасываем всё, что двигаем сами
            head.x = 0; head.z = 0; body.x = 0; body.z = 0; body.zRot = 0; head.zRot = 0;
            rightLeg.y = 12; leftLeg.y = 12; rightLeg.zRot = 0; leftLeg.zRot = 0;
            lean = 0; sway = 0;
            super.setupAnim(l, a, b, c, d, f);
            Rig.live(this, l, a, b, c);
            hat.copyFrom(head);
        }

        @Override public void translateToHand(net.minecraft.world.entity.HumanoidArm side, PoseStack pose) {
            super.translateToHand(side, pose);
            ModelPart fore = side == net.minecraft.world.entity.HumanoidArm.RIGHT ? rightFore : leftFore;
            float x = side == net.minecraft.world.entity.HumanoidArm.RIGHT ? -0.25f / 16 : 0.25f / 16;
            pose.translate(x, 4f / 16, 0);
            pose.mulPose(com.mojang.math.Axis.XP.rotation(fore.xRot));
            pose.translate(-x, -4f / 16, 0);
        }
    }

    /** Кружится при новом уровне и в танце. */
    static float spin(Lirael l, float partial) {
        float u = 0;
        if (l.live.evType == Live.LEVEL && l.live.evAge < 44) u = (l.live.evAge + partial - 10) / 24f;
        else if (l.pose() == Action.DANCE) {
            float t = l.animTime(partial) % 100;
            if (t > 70) u = (t - 70) / 22f;
        }
        u = Mth.clamp(u, 0, 1);
        return u >= 1 ? 0 : u * u * (3 - 2 * u) * 360;
    }

    static class Renderer extends HumanoidMobRenderer<Lirael, Model> {
        Renderer(EntityRendererProvider.Context ctx) { super(ctx, new Model(ctx.bakeLayer(LAYER)), 0.5f);
            addLayer(new RenderLayer<Lirael, Model>(this) {
                @Override public void render(PoseStack pose, MultiBufferSource buffer, int light, Lirael l, float a,
                        float b, float partial, float age, float yaw, float pitch) {
                    if (l.isInvisible()) return;
                    getParentModel().renderToBuffer(pose, buffer.getBuffer(RenderType.eyes(texture("eyes_" + Face.pick(l)))),
                            light, OverlayTexture.NO_OVERLAY);
                }
            });
        }

        static ResourceLocation texture(String name) {
            return ResourceLocation.fromNamespaceAndPath(LiraelMod.ID, "textures/entity/" + name + ".png");
        }

        @Override public void render(Lirael l, float yaw, float partial, PoseStack pose, MultiBufferSource buffer, int light) {
            pose.pushPose();
            pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(spin(l, partial)));
            super.render(l, yaw, partial, pose, buffer, light);
            pose.popPose();
        }

        @Override public ResourceLocation getTextureLocation(Lirael l) { return texture("face_" + Face.pick(l)); }
    }

    @SubscribeEvent static void screens(net.neoforged.neoforge.client.event.RegisterMenuScreensEvent e) {
        e.register(LiraelMod.GEAR_MENU.get(), GearScreen::new);
    }

    @SubscribeEvent static void setup(FMLClientSetupEvent e) {
        Lirael.openMenu = l -> Minecraft.getInstance().setScreen(new LiraelScreen(l));
        Lirael.onLine = l -> {
            var player = Minecraft.getInstance().player;
            if (player != null && player.getUUID().equals(l.getOwnerUUID())) LiraelSubtitles.show(l.line());
        };
    }
}
