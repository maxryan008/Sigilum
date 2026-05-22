package dev.maximus.sigilum.world.circuit;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;

import java.util.EnumMap;
import java.util.Map;

public final class EtchedSurface {
    private final Map<Direction, EtchedFace> faces = new EnumMap<>(Direction.class);

    public EtchedSurface() {
        for (Direction direction : Direction.values()) {
            this.faces.put(direction, new EtchedFace());
        }
    }

    public EtchedFace face(Direction direction) {
        return this.faces.get(direction);
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();

        for (Direction direction : Direction.values()) {
            tag.put(direction.getSerializedName(), this.face(direction).save());
        }

        return tag;
    }

    public void load(CompoundTag tag) {
        for (Direction direction : Direction.values()) {
            String key = direction.getSerializedName();

            if (tag.contains(key)) {
                this.face(direction).load(tag.getCompound(key));
            }
        }
    }
}