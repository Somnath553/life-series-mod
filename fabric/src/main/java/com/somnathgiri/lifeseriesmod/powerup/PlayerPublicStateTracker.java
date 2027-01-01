package com.somnathgiri.lifeseriesmod.powerup;

import org.jetbrains.annotations.Nullable;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Client-side tracker of other players' public power-up state:
 * - Current power-up (displayed by Health Vision)
 * - Full invisibility flag (used to hide model, armor, held items, and nametag)
 */
public final class PlayerPublicStateTracker {
    private static final Map<UUID, PowerUp> POWER_UPS = new ConcurrentHashMap<>();
    private static final Map<UUID, Boolean> INVISIBLE = new ConcurrentHashMap<>();

    private PlayerPublicStateTracker() {
    }

    public static void update(UUID uuid, @Nullable String powerUpId, boolean fullyInvisible) {
        PowerUp powerUp = PowerUp.byId(powerUpId);
        if (powerUp != null) {
            POWER_UPS.put(uuid, powerUp);
        } else {
            POWER_UPS.remove(uuid);
        }
        if (fullyInvisible) {
            INVISIBLE.put(uuid, Boolean.TRUE);
        } else {
            INVISIBLE.remove(uuid);
        }
    }

    @Nullable
    public static PowerUp getPowerUp(UUID uuid) {
        return POWER_UPS.get(uuid);
    }

    public static boolean isFullyInvisible(UUID uuid) {
        return Boolean.TRUE.equals(INVISIBLE.get(uuid));
    }

    public static void clear() {
        POWER_UPS.clear();
        INVISIBLE.clear();
    }
}
