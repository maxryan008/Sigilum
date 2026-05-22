package dev.maximus.sigilum.world.circuit.sigil;

import net.minecraft.resources.ResourceLocation;

public record SigilPattern(
        ResourceLocation id,
        int width,
        int height,
        String[] shell,
        String[] interior,
        String[] activationArea
) {
    public boolean isShell(int x, int y) {
        return this.shell[y].charAt(x) == '1';
    }

    public boolean isInterior(int x, int y) {
        return this.interior[y].charAt(x) == '1';
    }

    public boolean isActivationArea(int x, int y) {
        return this.activationArea[y].charAt(x) == '1';
    }
}