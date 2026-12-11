package net.bittercat.plerocottage.machine.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class SpriteButton extends AbstractButton {
    private final ResourceLocation texture;
    private final int uOffset;
    private final int vOffset;
    private final int textureWidth;
    private final int textureHeight;
    private final int textureDifference;
    private final Runnable onPress;

    public SpriteButton(int x, int y, int width, int height, ResourceLocation texture,
                        int uOffset, int vOffset, int textureWidth, int textureHeight,
                        Component message, Runnable onPress) {
        this(x, y, width, height, texture, uOffset, vOffset, height, textureWidth, textureHeight, message, onPress);
    }

    public SpriteButton(int x, int y, int width, int height, ResourceLocation texture,
                        int uOffset, int vOffset, int textureDifference, int textureWidth, int textureHeight,
                        Component message, Runnable onPress) {
        super(x, y, width, height, message);
        this.texture = texture;
        this.uOffset = uOffset;
        this.vOffset = vOffset;
        this.textureDifference = textureDifference;
        this.textureWidth = textureWidth;
        this.textureHeight = textureHeight;
        this.onPress = onPress;
    }

    @Override
    public void onPress() {
        this.onPress.run();
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (!this.active) {
            return;
        }
        this.renderTexture(graphics, this.texture, this.getX(), this.getY(), this.uOffset, this.vOffset,
            this.textureDifference, this.getWidth(), this.getHeight(), this.textureWidth, this.textureHeight);
    }

    protected void renderTexture(GuiGraphics graphics, ResourceLocation texture, int x, int y, int u, int v,
                                 int textureDifference, int width, int height, int textureWidth, int textureHeight) {
        graphics.blit(texture, x, y, u, v, width, height, textureWidth, textureHeight);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, this.createNarrationMessage());
    }
}
