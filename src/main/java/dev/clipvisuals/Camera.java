package dev.clipvisuals;

import net.minecraft.client.Minecraft;

/** Zoom and cinematic camera, done through vanilla options and restored afterwards. */
final class Camera {
    private static Integer savedFov;
    private static Boolean savedSmooth;

    static void tick(Minecraft mc) {
        boolean zoom = !ClipVisuals.hidden && ClipVisuals.zoomKey.isDown() && mc.gui.screen() == null;
        if (zoom) {
            if (savedFov == null) savedFov = mc.options.fov().get();
            // 30 is the lowest FOV the game accepts; step towards it for a smooth zoom
            mc.options.fov().set(Math.max(30, mc.options.fov().get() - 10));
        } else if (savedFov != null) {
            int next = Math.min(savedFov, mc.options.fov().get() + 10);
            mc.options.fov().set(next);
            if (next == savedFov) savedFov = null;
        }

        boolean smooth = !ClipVisuals.hidden && (Config.on(Feature.SMOOTH_CAMERA) || zoom);
        if (smooth) {
            if (savedSmooth == null) savedSmooth = mc.options.smoothCamera;
            mc.options.smoothCamera = true;
        } else if (savedSmooth != null) {
            mc.options.smoothCamera = savedSmooth;
            savedSmooth = null;
        }
    }
}
