package dev.clipvisuals;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;

public final class ClipVisuals implements ClientModInitializer {
    /** true = the frame is clean: no HUD, no particles, no camera changes. */
    static boolean hidden;

    private static KeyMapping menuKey;
    private static KeyMapping hideKey;
    static KeyMapping zoomKey;

    @Override
    public void onInitializeClient() {
        Config.load();
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("clipvisuals", "main"));
        menuKey = register("key.clipvisuals.menu", InputConstants.KEY_RSHIFT, category);
        hideKey = register("key.clipvisuals.hide", InputConstants.KEY_H, category);
        zoomKey = register("key.clipvisuals.zoom", InputConstants.KEY_C, category);

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("clipvisuals", "hud"), Hud::draw);

        ClientTickEvents.END_CLIENT_TICK.register(ClipVisuals::tick);
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (level.isClientSide()) Effects.onAttack(entity);
            return InteractionResult.PASS;
        });
    }

    private static KeyMapping register(String name, int key, KeyMapping.Category category) {
        return KeyMappingHelper.registerKeyMapping(new KeyMapping(name, InputConstants.Type.KEYBOARD, key, category));
    }

    private static void tick(Minecraft mc) {
        while (hideKey.consumeClick()) hidden = !hidden;
        while (menuKey.consumeClick()) mc.gui.setScreen(new MenuScreen());
        Camera.tick(mc);
        Effects.tick(mc);
        Hud.tick(mc);
    }
}
