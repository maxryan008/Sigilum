package dev.maximus.sigilum.world.circuit;

import net.minecraft.resources.ResourceLocation;

public final class EtchedPixel {
    public static final int MAX_DEPTH = 4;

    private int depth;
    private ResourceLocation compound;

    public EtchedPixel() {
        this.depth = 0;
        this.compound = null;
    }

    public int depth() {
        return this.depth;
    }

    public ResourceLocation compound() {
        return this.compound;
    }

    public boolean isEtched() {
        return this.depth > 0;
    }

    public boolean isPainted() {
        return this.compound != null;
    }

    public void deepen() {
        this.depth = Math.min(MAX_DEPTH, this.depth + 1);
    }

    public void shallow() {
        this.depth = Math.max(0, this.depth - 1);

        if (this.depth == 0) {
            this.compound = null;
        }
    }

    public void paint(ResourceLocation compound) {
        if (this.depth > 0) {
            this.compound = compound;
        }
    }

    public void clearPaint() {
        this.compound = null;
    }

    public void clear() {
        this.depth = 0;
        this.compound = null;
    }

    public void set(int depth, ResourceLocation compound) {
        this.depth = Math.max(0, Math.min(MAX_DEPTH, depth));
        this.compound = this.depth == 0 ? null : compound;
    }
}