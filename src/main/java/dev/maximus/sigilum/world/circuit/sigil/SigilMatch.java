package dev.maximus.sigilum.world.circuit.sigil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public record SigilMatch(
        ResourceLocation sigilId,
        BlockPos originBlock,
        Direction face,
        int topLeftX,
        int topLeftY,
        int width,
        int height,
        SigilRotation rotation,
        List<SigilPort> ports
) {
}