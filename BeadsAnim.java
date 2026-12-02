package com.prayerbeads;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** Клиентское состояние и отрисовка анимации чёток в первом лице. */
public final class BeadsAnim {
    /** Насколько чётки «раскручены»: 0 = лежат в руке, 1 = крутятся на полной скорости. */
    private static float spin, prevSpin;
    /** Угол вращения вокруг длинной оси чёток, градусы. */
    private static float phase, prevPhase;
    private static int clickCooldown;

    private BeadsAnim() {}

    /** Рука, в которой чётки «работают»: основная, а если она пуста - левая (вторая). */
    public static Hand activeHand(PlayerEntity p) {
        if (p.getMainHandStack().isOf(PrayerBeadsMod.PRAYER_BEADS)) return Hand.MAIN_HAND;
        if (p.getOffHandStack().isOf(PrayerBeadsMod.PRAYER_BEADS) && p.getMainHandStack().isEmpty()) return Hand.OFF_HAND;
        return null;
    }

    /** Вызывается каждый тик клиента: ПКМ зажата + чётки в руке = крутим. */
    public static void tick(MinecraftClient mc) {
        prevSpin = spin;
        prevPhase = phase;
        boolean on = mc.player != null && mc.currentScreen == null
                && mc.options.useKey.isPressed() && activeHand(mc.player) != null;
        spin = MathHelper.clamp(spin + (on ? 0.12f : -0.08f), 0f, 1f);
        phase += 26f * spin; // скорость вращения плавно растёт и затухает вместе со spin

        if (on && spin > 0.7f && --clickCooldown <= 0) {
            float pitch = 1.5f + mc.player.getRandom().nextFloat() * 0.3f;
            mc.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.BLOCK_AMETHYST_BLOCK_HIT, pitch, 0.35f));
            clickCooldown = 3 + mc.player.getRandom().nextInt(3);
        }
        if (!on && spin <= 0f) clickCooldown = 0;
    }

    private static float smooth(float x) { return x * x * (3f - 2f * x); }

    /** Шаг 1: начало отрисовки - push и смещение от замаха (как у обычного предмета). */
    public static void begin(MatrixStack m, Arm arm, float swingProgress) {
        int s = arm == Arm.RIGHT ? 1 : -1;
        float sq = MathHelper.sqrt(swingProgress);
        m.push();
        m.translate(s * (-0.4f * MathHelper.sin(sq * (float) Math.PI)),
                0.2f * MathHelper.sin(sq * (float) (Math.PI * 2)),
                -0.2f * MathHelper.sin(swingProgress * (float) Math.PI));
    }

    /** Шаг 2 (после applyEquipOffset/applySwingOffset из миксина): поза, кручение, рисование и pop. */
    public static void finish(AbstractClientPlayerEntity player, Hand hand, Arm arm, float tickDelta, ItemStack stack,
                              MatrixStack m, VertexConsumerProvider vcp, int light) {
        MinecraftClient mc = MinecraftClient.getInstance();
        float p = smooth(MathHelper.lerp(tickDelta, prevSpin, spin));
        float ph = MathHelper.lerp(tickDelta, prevPhase, phase);
        float rad = (float) Math.toRadians(ph);
        boolean right = arm == Arm.RIGHT;
        int s = right ? 1 : -1;

        // чётки поднимаются ближе к центру экрана
        m.translate(s * (-0.05f - 0.20f * p), 0.12f + 0.22f * p, 0.12f * p);
        // наклон и лёгкое покачивание кисти
        m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-10f - 25f * p));
        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(s * (8f + 12f * p) + MathHelper.sin(rad * 0.5f) * 10f * p));
        // кручение вокруг длинной оси чёток
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(ph));
        m.scale(0.55f, 0.55f, 0.55f);

        mc.getItemRenderer().renderItem(player, stack,
                right ? ModelTransformationMode.FIRST_PERSON_RIGHT_HAND : ModelTransformationMode.FIRST_PERSON_LEFT_HAND,
                !right, m, vcp, player.getWorld(), light, OverlayTexture.DEFAULT_UV,
                player.getId() + hand.ordinal());
        m.pop();
    }
}
