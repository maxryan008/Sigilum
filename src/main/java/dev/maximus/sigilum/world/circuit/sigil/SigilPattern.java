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
    public boolean isShell(int x, int y, SigilRotation rotation) {
        int[] original = rotateToOriginal(x, y, rotation);
        return this.shell[original[1]].charAt(original[0]) == '1';
    }

    public boolean isInterior(int x, int y, SigilRotation rotation) {
        int[] original = rotateToOriginal(x, y, rotation);
        return this.interior[original[1]].charAt(original[0]) == '1';
    }

    public boolean isActivationArea(int x, int y, SigilRotation rotation) {
        int[] original = rotateToOriginal(x, y, rotation);
        return this.activationArea[original[1]].charAt(original[0]) == '1';
    }

    private int[] rotateToOriginal(int x, int y, SigilRotation rotation) {
        if (this.width != this.height) {
            throw new IllegalStateException("Rotated sigil patterns currently require square masks.");
        }

        int max = this.width - 1;

        return switch (rotation) {
            case NONE -> new int[]{x, y};
            case CLOCKWISE_90 -> new int[]{y, max - x};
            case CLOCKWISE_180 -> new int[]{max - x, max - y};
            case CLOCKWISE_270 -> new int[]{max - y, x};
        };
    }
}