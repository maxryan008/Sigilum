package dev.maximus.sigilum.api.sigil;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

public record SigilContext(
        ServerLevel level,
        BlockPos pos
) {
}