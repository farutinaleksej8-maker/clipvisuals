package dev.clipvisuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** Particle effects that only this client sees. */
final class Effects {
    private static boolean wasOnGround = true;
    private static boolean gaveNightVision;
    private static LivingEntity lastHit;
    private static int lastHitAge;
    private static int age;

    static void onAttack(Entity target) {
        if (ClipVisuals.hidden) return;
        if (target instanceof LivingEntity living) {
            lastHit = living;
            lastHitAge = age;
        }
        if (!Config.on(Feature.HIT_PARTICLES)) return;
        for (int i = 0; i < 12; i++) {
            add(ParticleTypes.CRIT, target.getX(), target.getY() + target.getBbHeight() * 0.6, target.getZ(),
                    random(0.5), random(0.5), random(0.5));
        }
    }

    static void tick(Minecraft mc) {
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null) {
            lastHit = null;
            gaveNightVision = false;
            return;
        }
        age++;
        nightVision(p);

        boolean onGround = p.onGround();
        boolean jumped = wasOnGround && !onGround && p.getDeltaMovement().y > 0;
        wasOnGround = onGround;

        // Kill effect: the entity we hit recently has just died
        if (lastHit != null && (age - lastHitAge > 100)) lastHit = null;
        if (lastHit != null && lastHit.isDeadOrDying()) {
            if (!ClipVisuals.hidden && Config.on(Feature.KILL_EFFECT)) {
                for (int i = 0; i < 40; i++) {
                    add(ParticleTypes.END_ROD, lastHit.getX(), lastHit.getY() + 1, lastHit.getZ(),
                            random(0.3), random(0.4), random(0.3));
                }
            }
            lastHit = null;
        }

        if (ClipVisuals.hidden) return;
        boolean thirdPerson = !mc.options.getCameraType().isFirstPerson();

        if (jumped && Config.on(Feature.JUMP_CIRCLE)) {
            for (int i = 0; i < 32; i++) {
                double a = Math.PI * 2 * i / 32;
                add(ParticleTypes.END_ROD, p.getX() + Math.cos(a) * 0.4, p.getY() + 0.05, p.getZ() + Math.sin(a) * 0.4,
                        Math.cos(a) * 0.08, 0, Math.sin(a) * 0.08);
            }
        }
        boolean moving = p.getDeltaMovement().horizontalDistanceSqr() > 0.001;
        if (moving && Config.on(Feature.TRAIL)) {
            add(ParticleTypes.END_ROD, p.getX() + random(0.2), p.getY() + 0.1, p.getZ() + random(0.2), 0, 0.01, 0);
        }
        // Hat and aura would block the view in first person
        if (thirdPerson && Config.on(Feature.CHINA_HAT) && age % 2 == 0) {
            for (int ring = 0; ring < 3; ring++) {
                double radius = 0.55 - ring * 0.2;
                for (int i = 0; i < 12; i++) {
                    double a = Math.PI * 2 * i / 12;
                    add(ParticleTypes.ELECTRIC_SPARK, p.getX() + Math.cos(a) * radius,
                            p.getY() + p.getBbHeight() + 0.05 + ring * 0.12, p.getZ() + Math.sin(a) * radius, 0, 0, 0);
                }
            }
        }
        if (thirdPerson && Config.on(Feature.AURA)) {
            double a = age * 0.3;
            for (int side = 0; side < 2; side++) {
                double angle = a + side * Math.PI;
                add(ParticleTypes.END_ROD, p.getX() + Math.cos(angle) * 0.8,
                        p.getY() + 1 + Math.sin(a * 0.5) * 0.6, p.getZ() + Math.sin(angle) * 0.8, 0, 0, 0);
            }
        }
    }

    private static void nightVision(LocalPlayer p) {
        boolean wanted = !ClipVisuals.hidden && Config.on(Feature.FULLBRIGHT);
        if (wanted && (gaveNightVision || !p.hasEffect(MobEffects.NIGHT_VISION))) {
            p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false, false));
            gaveNightVision = true;
        } else if (!wanted && gaveNightVision) {
            p.removeEffect(MobEffects.NIGHT_VISION);
            gaveNightVision = false;
        }
    }

    private static void add(ParticleOptions type, double x, double y, double z, double vx, double vy, double vz) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) mc.level.addParticle(type, x, y, z, vx, vy, vz);
    }

    private static double random(double spread) {
        return (Math.random() - 0.5) * spread;
    }
}
