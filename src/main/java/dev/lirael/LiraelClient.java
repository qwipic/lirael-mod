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
        PartDefinition faceM = headM.addOrReplaceChild("face", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition right_armJ = right_armM.addOrReplaceChild("fore", CubeListBuilder.create(), PartPose.offset(-9.5f, 14.0f, 0f));
        PartDefinition left_armJ = left_armM.addOrReplaceChild("fore", CubeListBuilder.create(), PartPose.offset(2.5f, 14.0f, 0f));
        PartDefinition right_legJ = right_legM.addOrReplaceChild("shin", CubeListBuilder.create(), PartPose.offset(-1.5f, 22.0f, 0f));
        PartDefinition left_legJ = left_legM.addOrReplaceChild("shin", CubeListBuilder.create(), PartPose.offset(-0.5f, 22.0f, 0f));
        headM.addOrReplaceChild("c0", CubeListBuilder.create().texOffs(0, 0).addBox(-16.0f, -32.0f, -16.0f, 32, 32, 32), PartPose.ZERO);
        headM.addOrReplaceChild("c1", CubeListBuilder.create().texOffs(128, 0).addBox(-18.0f, -35.0f, -17.0f, 36, 7, 36), PartPose.ZERO);
        headM.addOrReplaceChild("c2", CubeListBuilder.create().texOffs(272, 0).addBox(-18.0f, -35.0f, -19.0f, 36, 44, 1), PartPose.ZERO);
        headM.addOrReplaceChild("c3", CubeListBuilder.create().texOffs(346, 0).addBox(16.0f, -22.0f, -9.0f, 16, 14, 1), PartPose.ZERO);
        headM.addOrReplaceChild("c4", CubeListBuilder.create().texOffs(380, 0).addBox(-32.0f, -22.0f, -9.0f, 16, 14, 1), PartPose.ZERO);
        headM.addOrReplaceChild("c5", CubeListBuilder.create().texOffs(414, 0).addBox(-13.0f, -3.0f, -9.0f, 26, 3, 1), PartPose.ZERO);
        headM.addOrReplaceChild("c6", CubeListBuilder.create().texOffs(468, 0).addBox(-2.0f, -3.0f, -10.0f, 4, 4, 1), PartPose.ZERO);
        headM.addOrReplaceChild("c7", CubeListBuilder.create().texOffs(478, 0).addBox(-1.0f, -2.0f, -11.0f, 2, 2, 1), PartPose.ZERO);
        faceM.addOrReplaceChild("c8", CubeListBuilder.create().texOffs(484, 0).addBox(-32.0f, -64.0f, -33.0f, 64, 64, 1), PartPose.ZERO);
        headM.addOrReplaceChild("c9", CubeListBuilder.create().texOffs(614, 0).addBox(-18.0f, -28.0f, -18.0f, 3, 44, 7), PartPose.ZERO);
        headM.addOrReplaceChild("c10", CubeListBuilder.create().texOffs(634, 0).addBox(-19.0f, -28.0f, -11.0f, 3, 30, 28), PartPose.ZERO);
        headM.addOrReplaceChild("c11", CubeListBuilder.create().texOffs(696, 0).addBox(15.0f, -28.0f, -18.0f, 3, 44, 7), PartPose.ZERO);
        headM.addOrReplaceChild("c12", CubeListBuilder.create().texOffs(716, 0).addBox(16.0f, -28.0f, -11.0f, 3, 30, 28), PartPose.ZERO);
        hairM.addOrReplaceChild("c13", CubeListBuilder.create().texOffs(778, 0).addBox(-17.0f, -30.0f, 15.0f, 34, 52, 5), PartPose.ZERO);
        hairM.addOrReplaceChild("c14", CubeListBuilder.create().texOffs(856, 0).addBox(-13.0f, 16.0f, 16.0f, 11, 20, 3), PartPose.ZERO);
        hairM.addOrReplaceChild("c15", CubeListBuilder.create().texOffs(884, 0).addBox(2.0f, 16.0f, 16.0f, 11, 18, 3), PartPose.ZERO);
        bodyM.addOrReplaceChild("c16", CubeListBuilder.create().texOffs(912, 0).addBox(-14.0f, 0.0f, -7.0f, 28, 18, 14), PartPose.ZERO);
        bodyM.addOrReplaceChild("c17", CubeListBuilder.create().texOffs(0, 65).addBox(-12.0f, 7.0f, -9.0f, 24, 9, 2), PartPose.ZERO);
        bodyM.addOrReplaceChild("c18", CubeListBuilder.create().texOffs(52, 65).addBox(-11.0f, 18.0f, -6.0f, 22, 20, 12), PartPose.ZERO);
        bodyM.addOrReplaceChild("c19", CubeListBuilder.create().texOffs(120, 65).addBox(-13.0f, 36.0f, -8.0f, 26, 6, 16), PartPose.ZERO);
        bodyM.addOrReplaceChild("c20", CubeListBuilder.create().texOffs(204, 65).addBox(-14.0f, 42.0f, -7.0f, 28, 6, 14), PartPose.ZERO);
        bodyM.addOrReplaceChild("c21", CubeListBuilder.create().texOffs(288, 65).addBox(-4.0f, 36.0f, -9.0f, 8, 8, 1), PartPose.ZERO);
        bodyM.addOrReplaceChild("c22", CubeListBuilder.create().texOffs(306, 65).addBox(-7.0f, -1.0f, -8.0f, 14, 3, 2), PartPose.ZERO);
        bodyM.addOrReplaceChild("c23", CubeListBuilder.create().texOffs(338, 65).addBox(-1.0f, 2.0f, -10.0f, 2, 7, 1), PartPose.ZERO);
        bodyM.addOrReplaceChild("c24", CubeListBuilder.create().texOffs(344, 65).addBox(-4.0f, 9.0f, -11.0f, 8, 8, 2), PartPose.ZERO);
        bodyM.addOrReplaceChild("c25", CubeListBuilder.create().texOffs(364, 65).addBox(-2.0f, 11.0f, -12.0f, 4, 4, 1), PartPose.ZERO);
        bodyM.addOrReplaceChild("c26", CubeListBuilder.create().texOffs(374, 65).addBox(-16.0f, 1.0f, 8.0f, 32, 66, 2), PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, 0.1f, 0.0f, 0.0f));
        bodyM.addOrReplaceChild("c27", CubeListBuilder.create().texOffs(442, 65).addBox(-6.0f, 0.0f, -9.0f, 13, 9, 18), PartPose.offsetAndRotation(-12.0f, -2.0f, 0.0f, 0.0f, 0.0f, 0.3f));
        bodyM.addOrReplaceChild("c28", CubeListBuilder.create().texOffs(504, 65).addBox(-6.0f, 0.0f, -9.0f, 13, 9, 18), PartPose.offsetAndRotation(18.0f, -2.0f, 0.0f, 0.0f, 0.0f, -0.3f));
        bodyM.addOrReplaceChild("c29", CubeListBuilder.create().texOffs(566, 65).addBox(-16.0f, -3.0f, -12.0f, 7, 14, 3), PartPose.ZERO);
        bodyM.addOrReplaceChild("c30", CubeListBuilder.create().texOffs(586, 65).addBox(-16.0f, 9.0f, -13.0f, 6, 13, 3), PartPose.ZERO);
        bodyM.addOrReplaceChild("c31", CubeListBuilder.create().texOffs(604, 65).addBox(-14.0f, 20.0f, -12.0f, 6, 13, 3), PartPose.ZERO);
        bodyM.addOrReplaceChild("c32", CubeListBuilder.create().texOffs(622, 65).addBox(-13.0f, 31.0f, -13.0f, 4, 11, 3), PartPose.ZERO);
        bodyM.addOrReplaceChild("c33", CubeListBuilder.create().texOffs(636, 65).addBox(9.0f, -3.0f, -12.0f, 7, 14, 3), PartPose.ZERO);
        bodyM.addOrReplaceChild("c34", CubeListBuilder.create().texOffs(656, 65).addBox(10.0f, 9.0f, -13.0f, 6, 13, 3), PartPose.ZERO);
        bodyM.addOrReplaceChild("c35", CubeListBuilder.create().texOffs(674, 65).addBox(8.0f, 20.0f, -12.0f, 6, 13, 3), PartPose.ZERO);
        bodyM.addOrReplaceChild("c36", CubeListBuilder.create().texOffs(692, 65).addBox(9.0f, 31.0f, -13.0f, 4, 11, 3), PartPose.ZERO);
        right_armM.addOrReplaceChild("c37", CubeListBuilder.create().texOffs(706, 65).addBox(-15.0f, -8.0f, -6.0f, 11, 22, 12), PartPose.ZERO);
        right_armJ.addOrReplaceChild("c38", CubeListBuilder.create().texOffs(752, 65).addBox(-4.5f, 0.0f, -5.0f, 9, 8, 10), PartPose.ZERO);
        right_armJ.addOrReplaceChild("c39", CubeListBuilder.create().texOffs(790, 65).addBox(-6.5f, 8.0f, -7.0f, 13, 12, 14), PartPose.ZERO);
        right_armJ.addOrReplaceChild("c40", CubeListBuilder.create().texOffs(844, 65).addBox(-7.5f, 16.0f, 0.0f, 15, 18, 8), PartPose.ZERO);
        right_armJ.addOrReplaceChild("c41", CubeListBuilder.create().texOffs(890, 65).addBox(-3.5f, 20.0f, -4.0f, 7, 10, 8), PartPose.ZERO);
        right_armJ.addOrReplaceChild("c42", CubeListBuilder.create().texOffs(920, 65).addBox(-2.5f, 30.0f, -4.0f, 5, 4, 7), PartPose.ZERO);
        left_armM.addOrReplaceChild("c43", CubeListBuilder.create().texOffs(944, 65).addBox(-3.0f, -8.0f, -6.0f, 11, 22, 12), PartPose.ZERO);
        left_armJ.addOrReplaceChild("c44", CubeListBuilder.create().texOffs(0, 133).addBox(-4.5f, 0.0f, -5.0f, 9, 8, 10), PartPose.ZERO);
        left_armJ.addOrReplaceChild("c45", CubeListBuilder.create().texOffs(38, 133).addBox(-6.5f, 8.0f, -7.0f, 13, 12, 14), PartPose.ZERO);
        left_armJ.addOrReplaceChild("c46", CubeListBuilder.create().texOffs(92, 133).addBox(-7.5f, 16.0f, 0.0f, 15, 18, 8), PartPose.ZERO);
        left_armJ.addOrReplaceChild("c47", CubeListBuilder.create().texOffs(138, 133).addBox(-3.5f, 20.0f, -4.0f, 7, 10, 8), PartPose.ZERO);
        left_armJ.addOrReplaceChild("c48", CubeListBuilder.create().texOffs(168, 133).addBox(-2.5f, 30.0f, -4.0f, 5, 4, 7), PartPose.ZERO);
        right_armJ.addOrReplaceChild("c49", CubeListBuilder.create().texOffs(192, 133).addBox(-2.5f, 27.0f, -5.0f, 3, 3, 2), PartPose.ZERO);
        right_legJ.addOrReplaceChild("c50b", CubeListBuilder.create().texOffs(202, 133).addBox(-6.5f, 0f, -6.0f, 13, 10, 12), PartPose.ZERO);
        right_legM.addOrReplaceChild("c50", CubeListBuilder.create().texOffs(202, 133).addBox(-8.0f, 0.0f, -6.0f, 13, 22, 12), PartPose.ZERO);
        right_legJ.addOrReplaceChild("c51", CubeListBuilder.create().texOffs(252, 133).addBox(-7.5f, 8.0f, -7.0f, 15, 18, 14), PartPose.ZERO);
        right_legJ.addOrReplaceChild("c52", CubeListBuilder.create().texOffs(310, 133).addBox(-7.5f, 8.0f, -8.0f, 15, 3, 16), PartPose.ZERO);
        left_legJ.addOrReplaceChild("c53b", CubeListBuilder.create().texOffs(372, 133).addBox(-5.5f, 0f, -6.0f, 13, 10, 12), PartPose.ZERO);
        left_legM.addOrReplaceChild("c53", CubeListBuilder.create().texOffs(372, 133).addBox(-6.0f, 0.0f, -6.0f, 13, 22, 12), PartPose.ZERO);
        left_legJ.addOrReplaceChild("c54", CubeListBuilder.create().texOffs(422, 133).addBox(-6.5f, 8.0f, -7.0f, 15, 18, 14), PartPose.ZERO);
        left_legJ.addOrReplaceChild("c55", CubeListBuilder.create().texOffs(480, 133).addBox(-6.5f, 8.0f, -8.0f, 15, 3, 16), PartPose.ZERO);
        right_legM.addOrReplaceChild("c56", CubeListBuilder.create().texOffs(542, 133).addBox(-13.0f, -2.0f, -10.0f, 22, 40, 2), PartPose.offsetAndRotation(0.0f, -2.0f, -8.0f, -0.07f, 0.0f, 0.0f));
        right_legM.addOrReplaceChild("c57", CubeListBuilder.create().texOffs(590, 133).addBox(-13.0f, -2.0f, 8.0f, 22, 40, 2), PartPose.offsetAndRotation(0.0f, -2.0f, 8.0f, 0.07f, 0.0f, 0.0f));
        left_legM.addOrReplaceChild("c58", CubeListBuilder.create().texOffs(638, 133).addBox(-9.0f, -2.0f, -10.0f, 22, 40, 2), PartPose.offsetAndRotation(0.0f, -2.0f, -8.0f, -0.07f, 0.0f, 0.0f));
        left_legM.addOrReplaceChild("c59", CubeListBuilder.create().texOffs(686, 133).addBox(-9.0f, -2.0f, 8.0f, 22, 40, 2), PartPose.offsetAndRotation(0.0f, -2.0f, 8.0f, 0.07f, 0.0f, 0.0f));
        right_legM.addOrReplaceChild("c60", CubeListBuilder.create().texOffs(734, 133).addBox(-13.0f, -1.0f, -8.0f, 2, 36, 16), PartPose.ZERO);
        left_legM.addOrReplaceChild("c61", CubeListBuilder.create().texOffs(770, 133).addBox(11.0f, -1.0f, -8.0f, 2, 36, 16), PartPose.ZERO);
            return LayerDefinition.create(mesh, 1024, 1024);
        });
    }

    @SubscribeEvent static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(LiraelMod.LIRAEL.get(), Renderer::new);
    }

    static class Model extends HumanoidModel<Lirael> {
        private final ModelPart hair;
        final ModelPart rightFore, leftFore, rightShin, leftShin;

        Model(ModelPart part) {
            super(part);
            // геометрия сделана вчетверо крупнее и уменьшается: так детализация в 4 раза выше
            for (ModelPart bone : new ModelPart[]{head, body, rightArm, leftArm, rightLeg, leftLeg}) {
                ModelPart m = bone.getChild("m");
                m.xScale = 0.25f; m.yScale = 0.25f; m.zScale = 0.25f;
            }
            head.getChild("m").xScale = 0.225f; head.getChild("m").yScale = 0.225f; head.getChild("m").zScale = 0.225f;
            hair = head.getChild("m").getChild("hair");
            ModelPart face = head.getChild("m").getChild("face");
            face.xScale = 0.5f; face.yScale = 0.5f; face.zScale = 0.5f;
            rightFore = rightArm.getChild("m").getChild("fore");
            leftFore = leftArm.getChild("m").getChild("fore");
            rightShin = rightLeg.getChild("m").getChild("shin");
            leftShin = leftLeg.getChild("m").getChild("shin");
        }

        @Override public void setupAnim(Lirael l, float a, float b, float c, float d, float f) {
            rightLeg.y = 12; leftLeg.y = 12;
            super.setupAnim(l, a, b, c, d, f);
            float breath = Mth.sin(c * 0.09f);
            rightFore.xRot = -0.12f - breath * 0.04f;
            leftFore.xRot = -0.12f - breath * 0.04f;
            rightShin.xRot = Math.max(0, Mth.sin(a * 0.6662f)) * b * 1.1f;
            leftShin.xRot = Math.max(0, -Mth.sin(a * 0.6662f)) * b * 1.1f;
            float f0 = c;
            float partial = f0 - l.tickCount;
            float time = f0;
            // дыхание и живые мелочи в покое
            head.zRot = Mth.sin(time * 0.045f) * 0.04f;
            rightArm.zRot += 0.04f;
            leftArm.zRot -= 0.04f;
            switch (l.emotion()) {
                case SAD -> head.xRot += 0.3f;
                case ANGRY -> head.xRot += 0.1f;
                case SHY -> head.zRot += 0.15f;
                case JOY -> head.zRot += Mth.sin(time * 0.2f) * 0.1f;
                case SLEEPY -> { head.xRot += 0.35f; head.zRot += 0.2f; }
                default -> { }
            }
            if (l.isAggressive() && l.pose() == null) {
                rightArm.xRot = -1.5f + head.xRot; rightArm.yRot = -0.1f + head.yRot;
                leftArm.xRot = -1.5f + head.xRot; leftArm.yRot = 0.5f + head.yRot;
            }
            float weight = l.animWeight(partial);
            if (l.shown != null && weight > 0) Rig.partner(this, l.shown, weight, l.animTime(partial));
            else if (b < 0.05f && !l.isAggressive()) {
                // раз в ~14 секунд: поправить волосы, потянуться или оглядеться
                int clock = l.tickCount + l.getId() * 53;
                Rig.idle(this, (clock / 280) % 3, clock % 280 + partial);
            }
            hat.copyFrom(head);
            // волосы покачиваются и отлетают при беге
            hair.xRot = -Math.max(head.xRot, 0) + b * 0.45f + Mth.sin(c * 0.07f) * 0.025f;
            hair.zRot = Mth.sin(c * 0.053f) * 0.03f - head.zRot * 0.5f;
        }

        @Override public void translateToHand(net.minecraft.world.entity.HumanoidArm side, PoseStack pose) {
            super.translateToHand(side, pose);
            ModelPart fore = side == net.minecraft.world.entity.HumanoidArm.RIGHT ? rightFore : leftFore;
            float x = side == net.minecraft.world.entity.HumanoidArm.RIGHT ? -9.5f / 64 : 2.5f / 64;
            pose.translate(x, 14f / 64, 0);
            pose.mulPose(com.mojang.math.Axis.XP.rotation(fore.xRot));
            pose.translate(-x, -14f / 64, 0);
        }
    }

    static class Renderer extends HumanoidMobRenderer<Lirael, Model> {
        Renderer(EntityRendererProvider.Context ctx) { super(ctx, new Model(ctx.bakeLayer(LAYER)), 0.5f);
            addLayer(new RenderLayer<Lirael, Model>(this) {
                @Override public void render(PoseStack pose, MultiBufferSource buffer, int light, Lirael l, float a,
                        float b, float partial, float age, float yaw, float pitch) {
                    if (l.isInvisible()) return;
                    getParentModel().renderToBuffer(pose, buffer.getBuffer(RenderType.eyes(texture("eyes_" + face(l)))),
                            light, OverlayTexture.NO_OVERLAY);
                }
            });
        }

        static String face(Lirael l) {
            if (l.emotion() == Emotion.NEUTRAL && (l.tickCount + l.getId() * 7) % 70 < 4) return "blink";
            return l.emotion().name().toLowerCase(java.util.Locale.ROOT);
        }

        static ResourceLocation texture(String name) {
            return ResourceLocation.fromNamespaceAndPath(LiraelMod.ID, "textures/entity/" + name + ".png");
        }

        @Override public ResourceLocation getTextureLocation(Lirael l) { return texture("face_" + face(l)); }
    }

    @SubscribeEvent static void setup(FMLClientSetupEvent e) {
        Lirael.openMenu = l -> Minecraft.getInstance().setScreen(new LiraelScreen(l));
    }
}
