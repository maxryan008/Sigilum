package dev.maximus.sigilum.world.circuit;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.resources.ResourceLocation;

public final class CarvedVoxelGrid {
    public static final int SIZE = 16;
    public static final int VOLUME = SIZE * SIZE * SIZE;

    private final boolean[] removed = new boolean[VOLUME];
    private final ResourceLocation[] compounds = new ResourceLocation[VOLUME];

    public boolean isRemoved(int x, int y, int z) {
        return this.removed[index(x, y, z)];
    }

    public ResourceLocation compound(int voxelIndex) {
        return this.compounds[voxelIndex];
    }

    public void setCompound(int voxelIndex, ResourceLocation compound) {
        this.compounds[voxelIndex] = compound;
    }

    public boolean carve(Direction face, int px, int py, int maxDepth) {
        int currentDepth = depth(face, px, py);

        if (currentDepth >= maxDepth) {
            return false;
        }

        int[] voxel = voxelFor(face, px, py, currentDepth);
        int index = index(voxel[0], voxel[1], voxel[2]);

        if (this.removed[index]) {
            return false;
        }

        this.removed[index] = true;
        this.compounds[index] = null;
        return true;
    }

    public boolean uncarve(Direction face, int px, int py) {
        int currentDepth = depth(face, px, py);

        if (currentDepth <= 0) {
            return false;
        }

        int[] voxel = voxelFor(face, px, py, currentDepth - 1);
        int index = index(voxel[0], voxel[1], voxel[2]);

        this.removed[index] = false;
        this.compounds[index] = null;
        return true;
    }

    public int depth(Direction face, int px, int py) {
        int depth = 0;

        for (int i = 0; i < SIZE; i++) {
            int[] voxel = voxelFor(face, px, py, i);

            if (!this.isRemoved(voxel[0], voxel[1], voxel[2])) {
                break;
            }

            depth++;
        }

        return depth;
    }

    public int visibleVoxelIndex(Direction face, int px, int py) {
        int depth = this.depth(face, px, py);
        int safeDepth = Math.min(depth, SIZE - 1);
        int[] voxel = voxelFor(face, px, py, safeDepth);
        return index(voxel[0], voxel[1], voxel[2]);
    }

    public ResourceLocation visibleCompound(Direction face, int px, int py) {
        return this.compound(this.visibleVoxelIndex(face, px, py));
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();

        byte[] removedBytes = new byte[VOLUME];
        ListTag compoundList = new ListTag();

        for (int i = 0; i < VOLUME; i++) {
            removedBytes[i] = (byte) (this.removed[i] ? 1 : 0);
            compoundList.add(StringTag.valueOf(this.compounds[i] == null ? "" : this.compounds[i].toString()));
        }

        tag.putByteArray("Removed", removedBytes);
        tag.put("Compounds", compoundList);

        return tag;
    }

    public void load(CompoundTag tag) {
        byte[] removedBytes = tag.getByteArray("Removed");
        ListTag compoundList = tag.getList("Compounds", 8);

        for (int i = 0; i < VOLUME; i++) {
            this.removed[i] = i < removedBytes.length && removedBytes[i] != 0;

            ResourceLocation compound = null;

            if (i < compoundList.size()) {
                String raw = compoundList.getString(i);

                if (!raw.isBlank()) {
                    compound = ResourceLocation.tryParse(raw);
                }
            }

            this.compounds[i] = compound;
        }
    }

    public static int index(int x, int y, int z) {
        return (y * SIZE * SIZE) + (z * SIZE) + x;
    }

    public static int[] voxelFor(Direction face, int px, int py, int depth) {
        return switch (face) {
            case UP -> new int[]{px, 15 - depth, py};
            case DOWN -> new int[]{px, depth, 15 - py};
            case NORTH -> new int[]{15 - px, 15 - py, depth};
            case SOUTH -> new int[]{px, 15 - py, 15 - depth};
            case EAST -> new int[]{15 - depth, 15 - py, 15 - px};
            case WEST -> new int[]{depth, 15 - py, px};
        };
    }

    public boolean clearCompound(int voxelIndex) {
        if (this.compounds[voxelIndex] == null) {
            return false;
        }

        this.compounds[voxelIndex] = null;
        return true;
    }

    public boolean restore(int voxelIndex) {
        if (!this.removed[voxelIndex]) {
            return false;
        }

        this.removed[voxelIndex] = false;
        this.compounds[voxelIndex] = null;
        return true;
    }
}