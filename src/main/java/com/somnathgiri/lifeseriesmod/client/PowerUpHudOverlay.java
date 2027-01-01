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

        int iconSize = 16;
        int x = screenWidth / 2 - iconSize / 2;
        int y = screenHeight - 40;

        int cooldown = PlayerPowerUpData.getClientCooldownTicks();
        int maxCooldown = Math.max(1, PlayerPowerUpData.getClientMaxCooldownTicks());
        boolean holding = PlayerPowerUpData.isClientHoldingCrystal();
        int invisTicks = PlayerPowerUpData.getClientInvisTicks();

        guiGraphics.fill(x - 1, y - 1, x + iconSize + 1, y + iconSize + 1, 0x66000000);

        float time = mc.level != null ? (mc.level.getGameTime() + partialTick) : 0.0F;
        if (holding) {
            float pulse = (float) (0.5 + 0.5 * Math.sin(time * 0.25));
            int alpha = (int) (140 + 115 * pulse);
            drawBorder(guiGraphics, x - 2, y - 2, iconSize + 4, iconSize + 4, (alpha << 24) | 0xDF42F5);
        } else if (invisTicks > 0) {
            float pulse = (float) (0.5 + 0.5 * Math.sin(time * 0.3));
            int alpha = (int) (140 + 115 * pulse);
            drawBorder(guiGraphics, x - 2, y - 2, iconSize + 4, iconSize + 4, (alpha << 24) | 0x55FFFF);
        } else if (powerUp.isPassive() || cooldown <= 0) {
            drawBorder(guiGraphics, x - 1, y - 1, iconSize + 2, iconSize + 2, 0xAA55FF55);
        }

        ItemStack stack = new ItemStack(powerUp.getIconItem());
        guiGraphics.renderItem(stack, x, y);

        Font font = mc.font;
        if (invisTicks > 0) {
            // Show active invisibility seconds remaining in cyan
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(0.0F, 0.0F, 200.0F);
            String text = String.valueOf((int) Math.ceil(invisTicks / 20.0));
            int textX = x + (iconSize - font.width(text)) / 2;
            int textY = y + (iconSize - font.lineHeight) / 2 + 1;
            guiGraphics.drawString(font, text, textX, textY, 0x55FFFF, true);
            guiGraphics.pose().popPose();
        } else if (!powerUp.isPassive() && cooldown > 0) {
            float fraction = Math.min(1.0F, cooldown / (float) maxCooldown);
            int overlayHeight = (int) Math.ceil(iconSize * fraction);
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(0.0F, 0.0F, 200.0F);
            guiGraphics.fill(x, y + (iconSize - overlayHeight), x + iconSize, y + iconSize, 0xB0000000);

            String text = String.valueOf((int) Math.ceil(cooldown / 20.0));
            int textX = x + (iconSize - font.width(text)) / 2;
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
