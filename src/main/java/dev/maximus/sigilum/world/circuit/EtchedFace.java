package dev.maximus.sigilum.world.circuit;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.resources.ResourceLocation;

public final class EtchedFace {
    public static final int SIZE = 16;
    public static final int PIXEL_COUNT = SIZE * SIZE;

    private final EtchedPixel[] pixels = new EtchedPixel[PIXEL_COUNT];

    public EtchedFace() {
        for (int i = 0; i < this.pixels.length; i++) {
            this.pixels[i] = new EtchedPixel();
        }
    }

    public EtchedPixel pixel(int x, int y) {
        return this.pixels[index(x, y)];
    }

    public boolean hasAnyMarks() {
        for (EtchedPixel pixel : this.pixels) {
            if (pixel.isEtched() || pixel.isPainted()) {
                return true;
            }
        }

        return false;
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();

        int[] depths = new int[PIXEL_COUNT];
        ListTag compounds = new ListTag();

        for (int i = 0; i < PIXEL_COUNT; i++) {
            EtchedPixel pixel = this.pixels[i];
            depths[i] = pixel.depth();
            compounds.add(StringTag.valueOf(pixel.compound() == null ? "" : pixel.compound().toString()));
        }

        tag.putIntArray("Depths", depths);
        tag.put("Compounds", compounds);

        return tag;
    }

    public void load(CompoundTag tag) {
        int[] depths = tag.getIntArray("Depths");
        ListTag compounds = tag.getList("Compounds", 8);

        for (int i = 0; i < PIXEL_COUNT; i++) {
            int depth = i < depths.length ? depths[i] : 0;
            ResourceLocation compound = null;

            if (i < compounds.size()) {
                String raw = compounds.getString(i);

                if (!raw.isBlank()) {
                    compound = ResourceLocation.tryParse(raw);
                }
            }

            this.pixels[i].set(depth, compound);
        }
    }

    private static int index(int x, int y) {
        return y * SIZE + x;
    }
}