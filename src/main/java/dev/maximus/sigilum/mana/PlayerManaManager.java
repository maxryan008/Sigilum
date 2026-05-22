package dev.maximus.sigilum.mana;

import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class PlayerManaManager {
    private static final Map<UUID, PlayerManaData> DATA = new HashMap<>();

    private PlayerManaManager() {
    }

    public static PlayerManaData get(ServerPlayer player) {
        return DATA.computeIfAbsent(player.getUUID(), uuid -> new PlayerManaData());
    }

    public static boolean consume(ServerPlayer player, double amount) {
        return get(player).consume(amount);
    }

    public static void tick(ServerPlayer player) {
        get(player).tickRegen();
    }
}