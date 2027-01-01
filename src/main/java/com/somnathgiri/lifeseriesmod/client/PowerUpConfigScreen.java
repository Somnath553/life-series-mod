package com.somnathgiri.lifeseriesmod.client;

import com.somnathgiri.lifeseriesmod.network.ModNetwork;
import com.somnathgiri.lifeseriesmod.network.UpdatePowerUpConfigPacket;
import com.somnathgiri.lifeseriesmod.powerup.PowerUpConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * In-game configuration GUI opened with H.
 * Designed with clean sections so additional power-ups can be added easily later.
 */
public class PowerUpConfigScreen extends Screen {
    private float maxDamageHearts;
    private boolean terrainDamage;
    private int cooldownSeconds;

    public PowerUpConfigScreen() {
        super(Component.literal("Power-Ups Config"));
        this.maxDamageHearts = PowerUpConfig.getClientCrystalMaxDamageHearts();
        this.terrainDamage = PowerUpConfig.isClientCrystalTerrainDamage();
        this.cooldownSeconds = PowerUpConfig.getClientCrystalCooldownSeconds();
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int panelWidth = 220;
        int startY = this.height / 2 - 48;

        // Max Entity Damage slider (0.0 to 40.0 hearts, 0.5 step)
        this.addRenderableWidget(new DamageSlider(
                centerX - panelWidth / 2,
                startY,
                panelWidth,
                20,
                this.maxDamageHearts
        ));

        // Terrain Damage toggle button
        this.addRenderableWidget(Button.builder(
                terrainButtonLabel(this.terrainDamage),
                button -> {
                    this.terrainDamage = !this.terrainDamage;
                    button.setMessage(terrainButtonLabel(this.terrainDamage));
                })
                .bounds(centerX - panelWidth / 2, startY + 26, panelWidth, 20)
                .build()
        );

        // Cooldown slider (1 to 60 seconds)
        this.addRenderableWidget(new CooldownSlider(
                centerX - panelWidth / 2,
                startY + 52,
                panelWidth,
                20,
                this.cooldownSeconds
        ));

        // Save / Cancel buttons
        int halfBtn = (panelWidth - 8) / 2;
        this.addRenderableWidget(Button.builder(
                Component.literal("Save"),
                button -> {
                    ModNetwork.CHANNEL.sendToServer(new UpdatePowerUpConfigPacket(
                            this.maxDamageHearts,
                            this.terrainDamage,
                            this.cooldownSeconds
                    ));
                    this.onClose();
                })
                .bounds(centerX - panelWidth / 2, startY + 86, halfBtn, 20)
                .build()
        );

        this.addRenderableWidget(Button.builder(
                Component.literal("Cancel"),
                button -> this.onClose())
                .bounds(centerX - panelWidth / 2 + halfBtn + 8, startY + 86, halfBtn, 20)
                .build()
        );
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);

        int centerX = this.width / 2;
        int panelTop = this.height / 2 - 86;
        int panelBottom = this.height / 2 + 68;
        int panelLeft = centerX - 124;
        int panelRight = centerX + 124;

        // Subtle dark card panel
        guiGraphics.fill(panelLeft, panelTop, panelRight, panelBottom, 0xCC111118);
        guiGraphics.fill(panelLeft, panelTop, panelRight, panelTop + 1, 0xFFDF42F5);
        guiGraphics.fill(panelLeft, panelBottom - 1, panelRight, panelBottom, 0x66DF42F5);

        // Title & section heading
        guiGraphics.drawCenteredString(this.font, "Life Series Power-Ups Config", centerX, panelTop + 10, 0xFFFFFF);
        guiGraphics.drawCenteredString(this.font, "Crystal Throw", centerX, panelTop + 24, 0xDF80F5);

        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static Component terrainButtonLabel(boolean enabled) {
        return Component.literal("Crystal Terrain Damage: " + (enabled ? "ON" : "OFF"));
    }

    private static String formatHearts(float hearts) {
        if (hearts <= 0.0F) {
            return "0 (No Damage)";
        }
        if (hearts == Math.floor(hearts)) {
            return ((int) hearts) + (hearts == 1.0F ? " Heart" : " Hearts");
        }
        return hearts + " Hearts";
    }

    private class DamageSlider extends AbstractSliderButton {
        public DamageSlider(int x, int y, int width, int height, float initialHearts) {
            super(x, y, width, height, Component.empty(),
                    (initialHearts - PowerUpConfig.MIN_DAMAGE_HEARTS)
                            / (PowerUpConfig.MAX_DAMAGE_HEARTS - PowerUpConfig.MIN_DAMAGE_HEARTS));
            this.updateMessage();
        }

        @Override
        protected void updateMessage() {
            this.setMessage(Component.literal("Max Entity Damage: " + formatHearts(maxDamageHearts)));
        }

        @Override
        protected void applyValue() {
            float raw = PowerUpConfig.MIN_DAMAGE_HEARTS
                    + (float) this.value * (PowerUpConfig.MAX_DAMAGE_HEARTS - PowerUpConfig.MIN_DAMAGE_HEARTS);
            maxDamageHearts = PowerUpConfig.clampDamage(raw);
        }
    }

    private class CooldownSlider extends AbstractSliderButton {
        public CooldownSlider(int x, int y, int width, int height, int initialSeconds) {
            super(x, y, width, height, Component.empty(),
                    (initialSeconds - PowerUpConfig.MIN_COOLDOWN_SECONDS)
                            / (double) (PowerUpConfig.MAX_COOLDOWN_SECONDS - PowerUpConfig.MIN_COOLDOWN_SECONDS));
            this.updateMessage();
        }

        @Override
        protected void updateMessage() {
            this.setMessage(Component.literal("Cooldown: " + cooldownSeconds + "s"));
        }

        @Override
        protected void applyValue() {
            double raw = PowerUpConfig.MIN_COOLDOWN_SECONDS
                    + this.value * (PowerUpConfig.MAX_COOLDOWN_SECONDS - PowerUpConfig.MIN_COOLDOWN_SECONDS);
            cooldownSeconds = PowerUpConfig.clampCooldown((int) Math.round(raw));
        }
    }
}
