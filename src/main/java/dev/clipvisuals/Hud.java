package dev.clipvisuals;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;

final class Hud {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final ArrayDeque<Long> CLICKS = new ArrayDeque<>();
    private static boolean attackWasDown;
    private static float lastHealth;
    private static long hurtAt;
    private static int line;

    static void tick(Minecraft mc) {
        if (mc.player == null) return;
        float health = mc.player.getHealth();
        if (health < lastHealth) hurtAt = System.currentTimeMillis();
        lastHealth = health;
    }

    static void draw(GuiGraphicsExtractor g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || ClipVisuals.hidden || mc.gui.hud.isHidden()) return;

        long now = System.currentTimeMillis();
        countClicks(mc, now);
        int w = g.guiWidth();
        int h = g.guiHeight();
        int accent = Config.on(Feature.RAINBOW) ? rainbow(now) : 0xFF7FD4FF;

        screenEffects(g, p, w, h, now);

        line = 4;
        if (Config.on(Feature.WATERMARK)) text(g, "ClipVisuals", accent);
        if (Config.on(Feature.FPS)) text(g, "FPS: " + mc.getFps(), -1);
        if (Config.on(Feature.PING) && mc.getConnection() != null) {
            PlayerInfo info = mc.getConnection().getPlayerInfo(p.getUUID());
            if (info != null) text(g, "Ping: " + info.getLatency() + " ms", -1);
        }
        if (Config.on(Feature.COORDS)) {
            text(g, "XYZ: " + (int) Math.floor(p.getX()) + " " + (int) Math.floor(p.getY()) + " " + (int) Math.floor(p.getZ()), -1);
        }
        if (Config.on(Feature.DIRECTION)) text(g, "Facing: " + p.getDirection().getName(), -1);
        if (Config.on(Feature.SPEED)) {
            double speed = Math.hypot(p.getX() - p.xo, p.getZ() - p.zo) * 20;
            text(g, "Speed: " + Math.round(speed * 10) / 10.0 + " b/s", -1);
        }
        if (Config.on(Feature.CLOCK)) text(g, LocalTime.now().format(TIME), -1);
        if (Config.on(Feature.CPS)) text(g, "CPS: " + CLICKS.size(), -1);

        if (Config.on(Feature.ARMOR)) armor(g, p, w, h);
        if (Config.on(Feature.POTIONS)) potions(g, p, w);
        if (Config.on(Feature.KEYSTROKES)) keys(g, mc, h, accent);
        if (Config.on(Feature.TARGET_HUD)) target(g, mc, w, h, accent);
        if (Config.on(Feature.CROSSHAIR) && mc.options.getCameraType().isFirstPerson()) {
            int cx = w / 2;
            int cy = h / 2;
            g.fill(cx - 6, cy, cx - 2, cy + 1, accent);
            g.fill(cx + 3, cy, cx + 7, cy + 1, accent);
            g.fill(cx, cy - 6, cx + 1, cy - 2, accent);
            g.fill(cx, cy + 3, cx + 1, cy + 7, accent);
        }
    }

    private static void screenEffects(GuiGraphicsExtractor g, LocalPlayer p, int w, int h, long now) {
        if (Config.on(Feature.LOW_HP) && p.getHealth() <= 6) {
            int alpha = 40 + (int) (30 * Math.sin(now / 150.0));
            g.fillGradient(0, 0, w, h / 4, alpha << 24 | 0xFF0000, 0x00FF0000);
            g.fillGradient(0, h - h / 4, w, h, 0x00FF0000, alpha << 24 | 0xFF0000);
        }
        long since = now - hurtAt;
        if (Config.on(Feature.HURT_FLASH) && since < 300) {
            int alpha = (int) (70 * (1 - since / 300.0));
            g.fill(0, 0, w, h, alpha << 24 | 0xFF0000);
        }
        if (Config.on(Feature.CINEMA_BARS)) {
            g.fill(0, 0, w, h / 10, 0xFF000000);
            g.fill(0, h - h / 10, w, h, 0xFF000000);
        }
    }

    private static void armor(GuiGraphicsExtractor g, LocalPlayer p, int w, int h) {
        ItemStack[] stacks = {
                p.getItemBySlot(EquipmentSlot.HEAD), p.getItemBySlot(EquipmentSlot.CHEST),
                p.getItemBySlot(EquipmentSlot.LEGS), p.getItemBySlot(EquipmentSlot.FEET),
                p.getMainHandItem()
        };
        int y = h - 100;
        for (ItemStack stack : stacks) {
            if (stack.isEmpty()) continue;
            g.item(stack, w - 22, y);
            if (stack.isDamageableItem()) {
                String left = Integer.toString(stack.getMaxDamage() - stack.getDamageValue());
                g.text(Minecraft.getInstance().font, left, w - 26 - Minecraft.getInstance().font.width(left), y + 4, -1, true);
            }
            y += 18;
        }
    }

    private static void potions(GuiGraphicsExtractor g, LocalPlayer p, int w) {
        Minecraft mc = Minecraft.getInstance();
        int y = 40;
        for (MobEffectInstance effect : p.getActiveEffects()) {
            if (!effect.isVisible()) continue;
            int seconds = effect.getDuration() / 20;
            String time = effect.isInfiniteDuration() ? "∞" : String.format("%d:%02d", seconds / 60, seconds % 60);
            String label = effect.getEffect().value().getDisplayName().getString()
                    + " " + (effect.getAmplifier() + 1) + "  " + time;
            g.text(mc.font, label, w - 4 - mc.font.width(label), y, -1, true);
            y += 11;
        }
    }

    private static void keys(GuiGraphicsExtractor g, Minecraft mc, int h, int accent) {
        int y = h - 92;
        key(g, mc.options.keyUp, "W", 26, y, 20, accent);
        key(g, mc.options.keyLeft, "A", 4, y + 22, 20, accent);
        key(g, mc.options.keyDown, "S", 26, y + 22, 20, accent);
        key(g, mc.options.keyRight, "D", 48, y + 22, 20, accent);
        key(g, mc.options.keyAttack, "LMB", 4, y + 44, 31, accent);
        key(g, mc.options.keyUse, "RMB", 37, y + 44, 31, accent);
        key(g, mc.options.keyJump, "SPACE", 4, y + 66, 64, accent);
    }

    private static void key(GuiGraphicsExtractor g, KeyMapping key, String label, int x, int y, int width, int accent) {
        boolean down = key.isDown();
        g.fill(x, y, x + width, y + 20, down ? 0xCCFFFFFF : 0x66000000);
        g.centeredText(Minecraft.getInstance().font, label, x + width / 2, y + 6, down ? 0xFF000000 : accent);
    }

    private static void target(GuiGraphicsExtractor g, Minecraft mc, int w, int h, int accent) {
        // Only the entity already under the crosshair, so nothing is revealed through walls
        if (!(mc.hitResult instanceof EntityHitResult hit) || !(hit.getEntity() instanceof LivingEntity e)) return;
        if (e.isInvisible()) return;
        int x = w / 2 + 12;
        int y = h / 2 + 12;
        float part = Math.max(0, Math.min(1, e.getHealth() / e.getMaxHealth()));
        g.fill(x, y, x + 110, y + 30, 0x99000000);
        g.text(mc.font, e.getName().getString(), x + 4, y + 4, -1, true);
        g.text(mc.font, Math.round(e.getHealth() * 10) / 10.0 + " HP", x + 4, y + 14, -1, true);
        g.fill(x + 4, y + 25, x + 4 + (int) (102 * part), y + 28, accent);
    }

    private static void countClicks(Minecraft mc, long now) {
        boolean down = mc.options.keyAttack.isDown();
        if (down && !attackWasDown) CLICKS.add(now);
        attackWasDown = down;
        while (!CLICKS.isEmpty() && now - CLICKS.peekFirst() > 1000) CLICKS.removeFirst();
    }

    private static void text(GuiGraphicsExtractor g, String value, int color) {
        g.text(Minecraft.getInstance().font, value, 4, line, color, true);
        line += 11;
    }

    private static int rainbow(long now) {
        return 0xFF000000 | java.awt.Color.HSBtoRGB((now % 4000) / 4000f, 0.55f, 1f);
    }
}
