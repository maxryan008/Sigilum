package dev.maximus.sigilum.api.action;

import dev.maximus.sigilum.api.mana.ManaSignal;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

import java.util.List;

public record ActionContext(
        ServerLevel level,
        BlockPos origin,
        ManaSignal signal,
        List<Entity> entityTargets,
        List<BlockPos> blockTargets
) {
}