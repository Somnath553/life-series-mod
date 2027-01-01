package com.somnathgiri.lifeseriesmod.client;

import com.somnathgiri.lifeseriesmod.powerup.PlayerPowerUpData;
import com.somnathgiri.lifeseriesmod.powerup.PowerUp;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

/**
 * Renders the active power-up icon right between the health bar and hunger bar.
 * Shows:
 *   - Ready: full brightness power-up icon (End Crystal for Crystal Throw)
 *   - Holding: bright icon with a pulsing magenta frame
 *   - Cooldown: dimmed icon with vertical cooldown overlay and remaining seconds
 */
public class PowerUpHudOverlay implements IGuiOverlay {

    @Override
    public void render(ForgeGui gui, GuiGraphics guiGraphics, float partialTick, int screenWidth, int screenHeight) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.player.isSpectator()) {
            return;
        }

        PowerUp powerUp = PlayerPowerUpData.getClientPowerUp();
        if (powerUp == null) {
            return;
        }

        // Exact center gap between health bar (left) and hunger bar (right) above the hotbar
        int iconSize = 16;
        int x = screenWidth / 2 - iconSize / 2;
        int y = screenHeight - 40;

        int cooldown = PlayerPowerUpData.getClientCooldownTicks();
        int maxCooldown = Math.max(1, PlayerPowerUpData.getClientMaxCooldownTicks());
        boolean holding = PlayerPowerUpData.isClientHoldingCrystal();

        // Subtle dark backdrop so the icon reads cleanly on any background
        guiGraphics.fill(x - 1, y - 1, x + iconSize + 1, y + iconSize + 1, 0x66000000);

        if (holding) {
            // Pulsing magenta/purple highlight border while holding the crystal overhead
            float pulse = (float) (0.5 + 0.5 * Math.sin(mc.level != null ? (mc.level.getGameTime() + partialTick) * 0.25 : 0.0));
            int alpha = (int) (140 + 115 * pulse);
            int borderColor = (alpha << 24) | 0xDF42F5;
            drawBorder(guiGraphics, x - 2, y - 2, iconSize + 4, iconSize + 4, borderColor);
        } else if (cooldown <= 0) {
            // Subtle crisp ready border
            drawBorder(guiGraphics, x - 1, y - 1, iconSize + 2, iconSize + 2, 0xAA55FF55);
        }

        // Render the crisp item icon (End Crystal for Crystal Throw)
        ItemStack stack = new ItemStack(powerUp.getIconItem());
        guiGraphics.renderItem(stack, x, y);

        if (cooldown > 0) {
            // Draw vertical dark cooldown sweep overlay above the icon
            float fraction = Math.min(1.0F, cooldown / (float) maxCooldown);
            int overlayHeight = (int) Math.ceil(iconSize * fraction);
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(0.0F, 0.0F, 200.0F);
            guiGraphics.fill(x, y + (iconSize - overlayHeight), x + iconSize, y + iconSize, 0xB0000000);

            // Draw remaining seconds centered over the icon
            Font font = mc.font;
            String text = String.valueOf((int) Math.ceil(cooldown / 20.0));
            int textWidth = font.width(text);
            int textX = x + (iconSize - textWidth) / 2;
            int textY = y + (iconSize - font.lineHeight) / 2 + 1;
            guiGraphics.drawString(font, text, textX, textY, 0xFFFFFF, true);
            guiGraphics.pose().popPose();
        }
    }

    private static void drawBorder(GuiGraphics g, int x, int y, int width, int height, int color) {
        g.fill(x, y, x + width, y + 1, color);
        g.fill(x, y + height - 1, x + width, y + height, color);
        g.fill(x, y + 1, x + 1, y + height - 1, color);
        g.fill(x + width - 1, y + 1, x + width, y + height - 1, color);
    }
}
