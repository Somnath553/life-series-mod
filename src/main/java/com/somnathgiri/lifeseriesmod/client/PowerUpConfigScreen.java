package com.somnathgiri.lifeseriesmod.client;

import com.somnathgiri.lifeseriesmod.network.ModNetwork;
import com.somnathgiri.lifeseriesmod.network.UpdatePowerUpConfigPacket;
import com.somnathgiri.lifeseriesmod.powerup.PowerUpConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.DoubleConsumer;
import java.util.function.Supplier;

/**
 * Tabbed in-game configuration GUI opened with H.
 * Tabs: Crystal | Weapons | Invisibility
 */
public class PowerUpConfigScreen extends Screen {
    private enum Tab {
        CRYSTAL("Crystal"),
        WEAPONS("Weapons"),
        INVISIBILITY("Invisibility");

        final String label;
        Tab(String label) { this.label = label; }
    }

    private final PowerUpConfig.ConfigData draft;
    private Tab activeTab = Tab.CRYSTAL;

    public PowerUpConfigScreen() {
        super(Component.literal("Power-Ups Config"));
        this.draft = PowerUpConfig.getClientSnapshot();
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int panelWidth = 236;
        int left = centerX - panelWidth / 2;
        int tabY = this.height / 2 - 64;
        int contentY = tabY + 28;

        // Top tab bar
        int tabWidth = (panelWidth - 8) / 3;
        Tab[] tabs = Tab.values();
        for (int i = 0; i < tabs.length; i++) {
            Tab tab = tabs[i];
            Button tabBtn = Button.builder(
                    Component.literal(tab.label),
                    b -> {
                        this.activeTab = tab;
                        this.rebuildWidgets();
                    })
                    .bounds(left + i * (tabWidth + 4), tabY, tabWidth, 20)
                    .build();
            tabBtn.active = (tab != this.activeTab);
            this.addRenderableWidget(tabBtn);
        }

        // Tab content
        switch (this.activeTab) {
            case CRYSTAL -> {
                this.addRenderableWidget(new FloatSlider(
                        left, contentY, panelWidth, 20,
                        draft.crystalMaxDamageHearts,
                        PowerUpConfig.MIN_DAMAGE_HEARTS,
                        PowerUpConfig.MAX_CRYSTAL_DAMAGE_HEARTS,
                        val -> draft.crystalMaxDamageHearts = PowerUpConfig.clampHalf((float) val, PowerUpConfig.MIN_DAMAGE_HEARTS, PowerUpConfig.MAX_CRYSTAL_DAMAGE_HEARTS),
                        () -> Component.literal("Max Entity Damage: " + formatHearts(draft.crystalMaxDamageHearts))
                ));

                this.addRenderableWidget(Button.builder(
                        terrainLabel(draft.crystalTerrainDamage),
                        button -> {
                            draft.crystalTerrainDamage = !draft.crystalTerrainDamage;
                            button.setMessage(terrainLabel(draft.crystalTerrainDamage));
                        })
                        .bounds(left, contentY + 24, panelWidth, 20)
                        .build()
                );

                this.addRenderableWidget(new FloatSlider(
                        left, contentY + 48, panelWidth, 20,
                        draft.crystalCooldownSeconds,
                        PowerUpConfig.MIN_COOLDOWN_SECONDS,
                        PowerUpConfig.MAX_COOLDOWN_SECONDS,
                        val -> draft.crystalCooldownSeconds = PowerUpConfig.clampInt((int) Math.round(val), PowerUpConfig.MIN_COOLDOWN_SECONDS, PowerUpConfig.MAX_COOLDOWN_SECONDS),
                        () -> Component.literal("Cooldown: " + draft.crystalCooldownSeconds + "s")
                ));
            }
            case WEAPONS -> {
                this.addRenderableWidget(new FloatSlider(
                        left, contentY, panelWidth, 20,
                        draft.swordDamageHearts,
                        PowerUpConfig.MIN_DAMAGE_HEARTS,
                        PowerUpConfig.MAX_WEAPON_DAMAGE_HEARTS,
                        val -> draft.swordDamageHearts = PowerUpConfig.clampHalf((float) val, PowerUpConfig.MIN_DAMAGE_HEARTS, PowerUpConfig.MAX_WEAPON_DAMAGE_HEARTS),
                        () -> Component.literal("Sword Damage: " + formatHearts(draft.swordDamageHearts))
                ));

                this.addRenderableWidget(new FloatSlider(
                        left, contentY + 24, panelWidth, 20,
                        draft.swordCooldownSeconds,
                        PowerUpConfig.MIN_COOLDOWN_SECONDS,
                        PowerUpConfig.MAX_COOLDOWN_SECONDS,
                        val -> draft.swordCooldownSeconds = PowerUpConfig.clampInt((int) Math.round(val), PowerUpConfig.MIN_COOLDOWN_SECONDS, PowerUpConfig.MAX_COOLDOWN_SECONDS),
                        () -> Component.literal("Sword Cooldown: " + draft.swordCooldownSeconds + "s")
                ));

                this.addRenderableWidget(new FloatSlider(
                        left, contentY + 48, panelWidth, 20,
                        draft.axeDamageHearts,
                        PowerUpConfig.MIN_DAMAGE_HEARTS,
                        PowerUpConfig.MAX_WEAPON_DAMAGE_HEARTS,
                        val -> draft.axeDamageHearts = PowerUpConfig.clampHalf((float) val, PowerUpConfig.MIN_DAMAGE_HEARTS, PowerUpConfig.MAX_WEAPON_DAMAGE_HEARTS),
                        () -> Component.literal("Axe Damage: " + formatHearts(draft.axeDamageHearts))
                ));

                this.addRenderableWidget(new FloatSlider(
                        left, contentY + 72, panelWidth, 20,
                        draft.axeCooldownSeconds,
                        PowerUpConfig.MIN_COOLDOWN_SECONDS,
                        PowerUpConfig.MAX_COOLDOWN_SECONDS,
                        val -> draft.axeCooldownSeconds = PowerUpConfig.clampInt((int) Math.round(val), PowerUpConfig.MIN_COOLDOWN_SECONDS, PowerUpConfig.MAX_COOLDOWN_SECONDS),
                        () -> Component.literal("Axe Cooldown: " + draft.axeCooldownSeconds + "s")
                ));
            }
            case INVISIBILITY -> {
                this.addRenderableWidget(new FloatSlider(
                        left, contentY, panelWidth, 20,
                        draft.invisDurationSeconds,
                        PowerUpConfig.MIN_DURATION_SECONDS,
                        PowerUpConfig.MAX_INVIS_DURATION_SECONDS,
                        val -> draft.invisDurationSeconds = PowerUpConfig.clampInt((int) Math.round(val), PowerUpConfig.MIN_DURATION_SECONDS, PowerUpConfig.MAX_INVIS_DURATION_SECONDS),
                        () -> Component.literal("Invis Duration: " + draft.invisDurationSeconds + "s")
                ));

                this.addRenderableWidget(new FloatSlider(
                        left, contentY + 24, panelWidth, 20,
                        draft.invisCooldownSeconds,
                        PowerUpConfig.MIN_COOLDOWN_SECONDS,
                        PowerUpConfig.MAX_COOLDOWN_SECONDS,
                        val -> draft.invisCooldownSeconds = PowerUpConfig.clampInt((int) Math.round(val), PowerUpConfig.MIN_COOLDOWN_SECONDS, PowerUpConfig.MAX_COOLDOWN_SECONDS),
                        () -> Component.literal("Invis Cooldown: " + draft.invisCooldownSeconds + "s")
                ));

                this.addRenderableWidget(new FloatSlider(
                        left, contentY + 48, panelWidth, 20,
                        draft.invisBonusDamageHearts,
                        PowerUpConfig.MIN_DAMAGE_HEARTS,
                        PowerUpConfig.MAX_INVIS_BONUS_DAMAGE_HEARTS,
                        val -> draft.invisBonusDamageHearts = PowerUpConfig.clampHalf((float) val, PowerUpConfig.MIN_DAMAGE_HEARTS, PowerUpConfig.MAX_INVIS_BONUS_DAMAGE_HEARTS),
                        () -> Component.literal("Ambush Bonus Damage: " + formatHearts(draft.invisBonusDamageHearts))
                ));

                this.addRenderableWidget(new FloatSlider(
                        left, contentY + 72, panelWidth, 20,
                        draft.invisPoisonDurationSeconds,
                        0,
                        PowerUpConfig.MAX_POISON_DURATION_SECONDS,
                        val -> draft.invisPoisonDurationSeconds = PowerUpConfig.clampInt((int) Math.round(val), 0, PowerUpConfig.MAX_POISON_DURATION_SECONDS),
                        () -> Component.literal("Poison Duration: " + draft.invisPoisonDurationSeconds + "s")
                ));
            }
        }

        // Bottom Save / Cancel buttons
        int btnY = contentY + 102;
        int halfBtn = (panelWidth - 8) / 2;
        this.addRenderableWidget(Button.builder(
                Component.literal("Save"),
                button -> {
                    ModNetwork.CHANNEL.sendToServer(new UpdatePowerUpConfigPacket(draft.copy()));
                    this.onClose();
                })
                .bounds(left, btnY, halfBtn, 20)
                .build()
        );

        this.addRenderableWidget(Button.builder(
                Component.literal("Cancel"),
                button -> this.onClose())
                .bounds(left + halfBtn + 8, btnY, halfBtn, 20)
                .build()
        );
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);

        int centerX = this.width / 2;
        int panelTop = this.height / 2 - 92;
        int panelBottom = this.height / 2 + 94;
        int panelLeft = centerX - 132;
        int panelRight = centerX + 132;

        guiGraphics.fill(panelLeft, panelTop, panelRight, panelBottom, 0xCC111118);
        guiGraphics.fill(panelLeft, panelTop, panelRight, panelTop + 1, 0xFFDF42F5);
        guiGraphics.fill(panelLeft, panelBottom - 1, panelRight, panelBottom, 0x66DF42F5);

        guiGraphics.drawCenteredString(this.font, "Life Series Power-Ups Config", centerX, panelTop + 10, 0xFFFFFF);

        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static Component terrainLabel(boolean enabled) {
        return Component.literal("Crystal Terrain Damage: " + (enabled ? "ON" : "OFF"));
    }

    private static String formatHearts(float hearts) {
        if (hearts <= 0.0F) {
            return "0 (None)";
        }
        if (hearts == Math.floor(hearts)) {
            return ((int) hearts) + (hearts == 1.0F ? " Heart" : " Hearts");
        }
        return hearts + " Hearts";
    }

    private static class FloatSlider extends AbstractSliderButton {
        private final double min;
        private final double max;
        private final DoubleConsumer onChange;
        private final Supplier<Component> labelSupplier;

        public FloatSlider(int x, int y, int width, int height, double initial, double min, double max,
                           DoubleConsumer onChange, Supplier<Component> labelSupplier) {
            super(x, y, width, height, Component.empty(), max == min ? 0.0 : (initial - min) / (max - min));
            this.min = min;
            this.max = max;
            this.onChange = onChange;
            this.labelSupplier = labelSupplier;
            this.updateMessage();
        }

        @Override
        protected void updateMessage() {
            this.setMessage(this.labelSupplier.get());
        }

        @Override
        protected void applyValue() {
            double raw = this.min + this.value * (this.max - this.min);
            this.onChange.accept(raw);
        }
    }
}
