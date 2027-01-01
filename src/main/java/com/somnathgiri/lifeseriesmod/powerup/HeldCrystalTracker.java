package com.somnathgiri.lifeseriesmod.powerup;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tracks which players are currently holding a crystal overhead on the client
 * so player rendering (including third-person and other players) raises both arms.
 * Maps owner UUID -> entity ID of the held crystal.
 */
public final class HeldCrystalTracker {
    private static final Map<UUID, Integer> HELD_BY_OWNER = new ConcurrentHashMap<>();

    private HeldCrystalTracker() {
    }

    public static void markHolding(UUID ownerUuid, int entityId) {
        HELD_BY_OWNER.put(ownerUuid, entityId);
    }

    public static void unmarkEntity(UUID ownerUuid, int entityId) {
        HELD_BY_OWNER.computeIfPresent(ownerUuid, (uuid, trackedId) -> trackedId == entityId ? null : trackedId);
    }

    public static boolean isHolding(UUID ownerUuid) {
        return HELD_BY_OWNER.containsKey(ownerUuid);
    }

    public static void clear() {
        HELD_BY_OWNER.clear();
    }
}
