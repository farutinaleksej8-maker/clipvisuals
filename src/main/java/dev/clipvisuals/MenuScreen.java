package dev.clipvisuals;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** One button per feature. */
final class MenuScreen extends Screen {
    MenuScreen() {
        super(Component.literal("ClipVisuals"));
    }

    @Override
    protected void init() {
        Feature[] all = Feature.values();
        int columns = 3;
        int width = Math.min(150, (this.width - 16) / columns - 4);
        int left = (this.width - columns * (width + 4)) / 2;
        for (int i = 0; i < all.length; i++) {
            Feature f = all[i];
            addRenderableWidget(Button.builder(label(f), b -> {
                Config.toggle(f);
                b.setMessage(label(f));
            }).bounds(left + (i % columns) * (width + 4), 24 + (i / columns) * 22, width, 20).build());
        }
    }

    private static Component label(Feature f) {
        return Component.literal((Config.on(f) ? "§a✔ " : "§7✘ ") + f.title);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        g.centeredText(this.font, this.title, this.width / 2, 8, 0xFFFFFFFF);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
