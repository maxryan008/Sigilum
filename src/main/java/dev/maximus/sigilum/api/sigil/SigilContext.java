package dev.maximus.sigilum.api.sigil;

import dev.maximus.sigilum.world.circuit.sigil.SigilMatch;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

public record SigilContext(
        ServerLevel level,
        BlockPos pos,
        SigilMatch match,
        boolean reversed
) {
    public SigilContext(ServerLevel level, BlockPos pos) {
        this(level, pos, null, false);
    }
}