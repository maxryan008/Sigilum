package dev.maximus.sigilum.world.circuit;

import net.minecraft.core.Direction;

public record GridHit(Direction face, int x, int y, int voxelIndex) {
}