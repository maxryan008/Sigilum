package dev.maximus.sigilum.api.mana;

import net.minecraft.resources.ResourceLocation;

public record ManaAspect(
        ResourceLocation id,
        double instabilityModifier
) {
}