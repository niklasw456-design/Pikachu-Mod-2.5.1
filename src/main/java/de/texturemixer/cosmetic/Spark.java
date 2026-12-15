package de.texturemixer.cosmetic;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.texturemixer.MixerConfig;
import de.texturemixer.TextureMixerClient;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;

/**
 * Funkenhase (Cosmetic): ein kleiner animierter Hase auf deiner Schulter, nur für dich sichtbar und nur in der
 * Außenansicht (F5). Nachbau des Funkenhasen von Luca (MIT-Lizenz) für die Pikachu Mod; an/aus und Einstellungen
 * stehen im Reiter "Cosmetic" (MixerConfig.spark*).
 */
public final class Spark {
    private Spark() {
    }

    public static final Identifier SKIN = Identifier.fromNamespaceAndPath(TextureMixerClient.MOD_ID, "shoulder_skin");
    private static boolean textureReady;

    /** Meldet die Schulter-Ebene am Spieler-Renderer an. Einmal beim Start. */
    public static void init() {
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, renderer, helper, context) -> {
            if (entityType == EntityType.PLAYER) {
                helper.register(new ShoulderLayer((RenderLayerParent) renderer));
            }
        });
    }

    /** Zeichnet die 64 x 192 große Textur: sechs Farbstreifen mit leichtem Schachmuster. */
    private static void registerTexture(Minecraft mc) {
        int[] strips = {0xFFFFD52F, 0xFFFFEB9B, 0xFF253047, 0xFFE53935, 0xFFFFFFFF, 0xFF86532D};
        NativeImage img = new NativeImage(64, 192, false);
        for (int y = 0; y < 192; y++) {
            for (int x = 0; x < 64; x++) {
                int c = strips[y / 32];
                if (((x / 4) + (y / 4)) % 3 == 0) {
                    int r = Math.max(0, ((c >> 16) & 0xFF) - 5);
                    int g = Math.max(0, ((c >> 8) & 0xFF) - 5);
                    int b = Math.max(0, (c & 0xFF) - 5);
                    c = 0xFF000000 | (r << 16) | (g << 8) | b;
                }
                img.setPixel(x, y, c);
            }
        }
        mc.getTextureManager().register(SKIN, new DynamicTexture(() -> "Funkenhase shoulder", img));
    }

    /** Die Ebene am Spieler: sitzt auf der Schulter des eigenen Spielers (nicht bei anderen). */
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static final class ShoulderLayer extends RenderLayer {
        private final SparkModel model = new SparkModel();

        ShoulderLayer(RenderLayerParent parent) {
            super(parent);
        }

        @Override
        public void submit(PoseStack pose, SubmitNodeCollector collector, int light, EntityRenderState state,
                           float yRot, float xRot) {
            Minecraft mc = Minecraft.getInstance();
            MixerConfig c = MixerConfig.get();
            if (!c.sparkEnabled || mc.player == null || state.id != mc.player.getId()) return;
            if (state instanceof LivingEntityRenderState living && living.isInvisible) return;
            if (mc.player.isInvisible() || mc.player.isSleeping() || mc.options.getCameraType().isFirstPerson()) return;
            if (!textureReady) {
                registerTexture(mc);
                textureReady = true;
            }

            SparkState s = new SparkState();
            s.ageInTicks = c.sparkAnimations ? state.ageInTicks : 30f;
            s.left = c.sparkLeft;

            Model parent = (Model) getParentModel();
            ModelPart root = parent.root();
            ModelPart bodyPart = root.getChild("body");
            ModelPart arm = root.getChild(c.sparkLeft ? "left_arm" : "right_arm");

            pose.pushPose();
            root.translateAndRotate(pose);
            bodyPart.translateAndRotate(pose);
            pose.translate(((c.sparkLeft ? 5.0f : -5.0f) - arm.x) / 16.0, (arm.y - 2.0f) / 16.0, arm.z / 16.0);
            pose.translate((c.sparkLeft ? c.sparkSide : -c.sparkSide) / 16.0, -c.sparkHeight / 16.0, -c.sparkForward / 16.0);
            pose.mulPose(Axis.XP.rotation(arm.xRot * 0.12f));
            pose.mulPose(Axis.ZP.rotation(arm.zRot * 0.3f));
            float size = (float) c.sparkSize;
            pose.scale(size, size, size);
            collector.order(0).submitModel(model, s, pose, RenderTypes.entityCutoutNoCull(SKIN), light,
                    OverlayTexture.NO_OVERLAY, -1, null, 0, null);
            pose.popPose();
        }
    }
}
