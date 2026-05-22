package dev.maximus.sigilum.mana;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerPlayer;

public final class SigilumPlayerManaEvents {
    private SigilumPlayerManaEvents() {
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                PlayerManaManager.tick(player);
            }
        });
    }
}