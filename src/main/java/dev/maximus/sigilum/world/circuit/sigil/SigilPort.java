package dev.maximus.sigilum.world.circuit.sigil;

import net.minecraft.resources.ResourceLocation;

public record SigilPort(
        int surfaceX,
        int surfaceY,
        ResourceLocation compound
) {
}