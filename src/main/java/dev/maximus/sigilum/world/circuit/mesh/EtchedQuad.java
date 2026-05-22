package dev.maximus.sigilum.world.circuit.mesh;

import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.joml.Vector3f;

public record EtchedQuad(
        Direction face,
        int gridX,
        int gridY,
        int voxelIndex,
        ResourceLocation compound,
        boolean paintable,
        Vector3f a,
        Vector3f b,
        Vector3f c,
        Vector3f d,
        float u0,
        float v0,
        float u1,
        float v1,
        int color
) {
}