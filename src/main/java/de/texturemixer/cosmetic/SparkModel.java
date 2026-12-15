package de.texturemixer.cosmetic;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * Das Modell des Funkenhasen (Idee und Maße von Luca, MIT-Lizenz): Körper, Bauch, Kopf mit Ohren, Augen, Nase und Mund,
 * zwei Füße, zwei Arme und der Blitz-Schwanz. Die Textur ist 64 x 192 und wird in Spark.registerTexture gezeichnet:
 * Streifen 0 gelb, 1 hell, 2 dunkel, 3 rot, 4 weiß, 5 braun (jeder Streifen 32 Pixel hoch).
 */
public final class SparkModel extends EntityModel<SparkState> {

    /** Umriss des Blitzes (x, y) in Pixeln im Koordinatensystem des Schwanzes. */
    private static final float[][] LIGHTNING = {
            {0f, 0f}, {1.1f, 0f}, {2.3f, -2.5f}, {0.8f, -3.0f}, {3.1f, -5.0f}, {1.6f, -5.8f},
            {5.4f, -9.2f}, {7.6f, -7.0f}, {4.1f, -4.0f}, {5.4f, -3.4f}, {2.4f, -1.4f}, {1.1f, 0.4f}};

    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart leftEar;
    private final ModelPart rightEar;
    private final ModelPart tail;
    private final ModelPart leftEye;
    private final ModelPart rightEye;
    private final ModelPart leftGlint;
    private final ModelPart rightGlint;

    public SparkModel() {
        this(create());
    }

    private SparkModel(ModelPart root) {
        super(root);
        body = root.getChild("body");
        head = body.getChild("head");
        leftEar = head.getChild("left_ear");
        rightEar = head.getChild("right_ear");
        tail = body.getChild("tail");
        leftEye = head.getChild("eye_l");
        rightEye = head.getChild("eye_r");
        leftGlint = leftEye.getChild("glint");
        rightGlint = rightEye.getChild("glint");
    }

    /** Ein Quader in Textur-Streifen "strip" (0 bis 5). */
    private static CubeListBuilder box(int strip, float x, float y, float z, float w, float h, float d) {
        return CubeListBuilder.create().texOffs(0, strip * 32 + 1).addBox(x, y, z, w, h, d);
    }

    private static boolean inside(float px, float py) {
        boolean in = false;
        int n = LIGHTNING.length;
        for (int i = 0, j = n - 1; i < n; j = i++) {
            float xi = LIGHTNING[i][0], yi = LIGHTNING[i][1], xj = LIGHTNING[j][0], yj = LIGHTNING[j][1];
            if ((yi > py) != (yj > py) && px < (xj - xi) * (py - yi) / (yj - yi) + xi) in = !in;
        }
        return in;
    }

    /**
     * Der Schwanz: das kleine Stück am Körper plus der Blitz. Den Blitz zeichne ich aus kleinen gelben Würfeln
     * (Raster 0,45 px, 0,9 px dick), die den Umriss füllen.
     */
    private static CubeListBuilder tailCubes() {
        CubeListBuilder b = box(5, -0.4f, -1.4f, -0.35f, 0.8f, 1.4f, 0.7f);
        float step = 0.45f;
        for (float y = -9.2f; y < 0.4f; y += step) {
            for (float x = 0f; x < 7.6f; x += step) {
                if (inside(x + step / 2f, y + step / 2f)) {
                    b.texOffs(0, 1).addBox(x, y, -0.45f, step, step, 0.9f);
                }
            }
        }
        return b;
    }

    private static ModelPart create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body", box(0, -3f, -7f, -2f, 6f, 7f, 4f), PartPose.ZERO);
        body.addOrReplaceChild("belly", box(1, -2f, -5.2f, -2.08f, 4f, 4f, 0.2f), PartPose.ZERO);
        for (int i : new int[]{-1, 1}) {
            body.addOrReplaceChild("foot" + i, box(0, -1.4f, -1.0f, -2.7f, 2.8f, 1.5f, 4.0f), PartPose.offset(i * 2f, 0f, 0f));
            body.addOrReplaceChild("arm" + i, box(0, -0.7f, 0f, -0.8f, 1.4f, 3.3f, 1.6f),
                    PartPose.offsetAndRotation(i * 2.8f, -6.0f, -1.0f, -0.28f, 0f, i * -0.16f));
        }

        PartDefinition head = body.addOrReplaceChild("head", box(0, -3.5f, -5.0f, -3.0f, 7f, 5.5f, 5.5f),
                PartPose.offset(0f, -6.7f, -0.3f));
        for (int i : new int[]{-1, 1}) {
            String s = i == -1 ? "r" : "l";
            PartDefinition eye = head.addOrReplaceChild("eye_" + s, box(2, -0.7f, -0.9f, -0.2f, 1.4f, 1.8f, 0.35f),
                    PartPose.offset(i * 1.75f, -2.8f, -3.13f));
            eye.addOrReplaceChild("glint", box(4, -0.35f, -0.65f, -0.24f, 0.55f, 0.55f, 0.2f), PartPose.ZERO);
            head.addOrReplaceChild("cheek" + i, box(3, -0.75f, -0.6f, -0.15f, 1.5f, 1.2f, 0.25f),
                    PartPose.offset(i * 2.6f, -1.0f, -3.13f));
            PartDefinition ear = head.addOrReplaceChild(i == -1 ? "right_ear" : "left_ear",
                    box(0, -0.72f, -5.5f, -0.48f, 1.44f, 5.5f, 0.96f),
                    PartPose.offsetAndRotation(i * 2.1f, -4.5f, 0f, -0.08f, 0f, i * 0.26f));
            ear.addOrReplaceChild("soft_sides", box(0, -0.9f, -4.85f, -0.34f, 1.8f, 4.35f, 0.68f), PartPose.ZERO);
            ear.addOrReplaceChild("tip", box(2, -0.76f, -6.3f, -0.46f, 1.52f, 1.05f, 0.92f), PartPose.ZERO);
            ear.addOrReplaceChild("tip_round", box(2, -0.64f, -6.85f, -0.39f, 1.28f, 0.6f, 0.78f), PartPose.ZERO);
            ear.addOrReplaceChild("tip_cap", box(2, -0.44f, -7.26f, -0.29f, 0.88f, 0.46f, 0.58f), PartPose.ZERO);
            ear.addOrReplaceChild("tip_end", box(2, -0.22f, -7.5f, -0.18f, 0.44f, 0.28f, 0.36f), PartPose.ZERO);
            ear.addOrReplaceChild("inside", box(1, -0.38f, -4.8f, -0.53f, 0.76f, 4.0f, 0.1f), PartPose.ZERO);
        }
        head.addOrReplaceChild("nose", box(2, -0.3f, -0.3f, -0.3f, 0.6f, 0.4f, 0.4f), PartPose.offset(0f, -1.5f, -3.1f));
        head.addOrReplaceChild("mouth", box(2, -0.55f, 0f, -0.1f, 1.1f, 0.18f, 0.18f), PartPose.offset(0f, -0.65f, -3.1f));

        body.addOrReplaceChild("tail", tailCubes(), PartPose.offset(0f, -2f, 3f));
        return LayerDefinition.create(mesh, 64, 192).bakeRoot();
    }

    @Override
    public void setupAnim(SparkState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;

        body.y = (float) Math.sin(t * 0.09f) * 0.1f;
        body.zRot = (float) Math.sin(t * 0.045f) * 0.015f;
        head.yRot = (float) Math.sin(t * 0.025f) * 0.14f;
        head.xRot = (float) Math.sin(t * 0.038f) * 0.055f;
        head.zRot = (float) Math.sin(t * 0.019f) * 0.07f;

        // Ohrenzucken alle 170 Ticks
        float m = t % 170f;
        float twitch = (m > 135f && m < 155f) ? (float) Math.sin((m - 135f) * Math.PI / 10.0) * 0.11f : 0f;
        leftEar.zRot += twitch;
        rightEar.xRot += twitch * 0.65f;

        // Schwanz wedelt, sitzt je nach Seite gespiegelt
        tail.yRot = (float) Math.sin(t * 0.08f) * 0.14f;
        tail.xScale = state.left ? 1f : -1f;
        tail.x = state.left ? 1.8f : -1.8f;

        // Blinzeln alle 97 Ticks
        float b = t % 97f;
        float lid = b < 5f ? Math.max(0.07f, Math.abs(b - 2.5f) / 2.5f) : 1f;
        leftEye.yScale = lid;
        rightEye.yScale = lid;
        boolean open = lid > 0.5f;
        leftGlint.visible = open;
        rightGlint.visible = open;
    }
}
