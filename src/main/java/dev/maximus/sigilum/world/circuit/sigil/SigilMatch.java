package dev.maximus.sigilum.world.circuit.sigil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

import java.util.List;

public record SigilMatch(
        BlockPos originBlock,
        Direction face,
        int topLeftX,
        int topLeftY,
        List<SigilPort> ports
) {
}