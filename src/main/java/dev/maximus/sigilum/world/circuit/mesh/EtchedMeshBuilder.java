package dev.maximus.sigilum.world.circuit.mesh;

import dev.maximus.sigilum.Sigilum;
import dev.maximus.sigilum.content.SigilumCompounds;
import dev.maximus.sigilum.world.circuit.CarvedVoxelGrid;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

public final class EtchedMeshBuilder {
    private static final float PIXEL = 1.0F / 16.0F;

    private EtchedMeshBuilder() {
    }

    public static EtchedMesh build(CarvedVoxelGrid grid) {
        List<EtchedQuad> quads = new ArrayList<>();

        for (int y = 0; y < CarvedVoxelGrid.SIZE; y++) {
            for (int z = 0; z < CarvedVoxelGrid.SIZE; z++) {
                for (int x = 0; x < CarvedVoxelGrid.SIZE; x++) {
                    if (grid.isRemoved(x, y, z)) {
                        continue;
                    }

                    int voxelIndex = CarvedVoxelGrid.index(x, y, z);

                    for (Direction face : Direction.values()) {
                        int nx = x + face.getStepX();
                        int ny = y + face.getStepY();
                        int nz = z + face.getStepZ();

                        boolean outside = nx < 0 || ny < 0 || nz < 0
                                || nx >= CarvedVoxelGrid.SIZE
                                || ny >= CarvedVoxelGrid.SIZE
                                || nz >= CarvedVoxelGrid.SIZE;

                        boolean exposed = outside || grid.isRemoved(nx, ny, nz);

                        if (!exposed) {
                            continue;
                        }

                        //boolean paintable = !outside;
                        boolean paintable = true;
                        ResourceLocation compound = grid.compound(voxelIndex);

                        quads.add(faceQuad(face, x, y, z, voxelIndex, compound, paintable));
                    }
                }
            }
        }

        return new EtchedMesh(quads);
    }

    private static EtchedQuad faceQuad(
            Direction face,
            int x,
            int y,
            int z,
            int voxelIndex,
            ResourceLocation compound,
            boolean paintable
    ) {
        float minX = x * PIXEL;
        float minY = y * PIXEL;
        float minZ = z * PIXEL;
        float maxX = minX + PIXEL;
        float maxY = minY + PIXEL;
        float maxZ = minZ + PIXEL;

        Vector3f a;
        Vector3f b;
        Vector3f c;
        Vector3f d;

        switch (face) {
            case UP -> {
                a = new Vector3f(minX, maxY, minZ);
                b = new Vector3f(minX, maxY, maxZ);
                c = new Vector3f(maxX, maxY, maxZ);
                d = new Vector3f(maxX, maxY, minZ);
            }
            case DOWN -> {
                a = new Vector3f(minX, minY, maxZ);
                b = new Vector3f(minX, minY, minZ);
                c = new Vector3f(maxX, minY, minZ);
                d = new Vector3f(maxX, minY, maxZ);
            }
            case NORTH -> {
                a = new Vector3f(maxX, maxY, minZ);
                b = new Vector3f(maxX, minY, minZ);
                c = new Vector3f(minX, minY, minZ);
                d = new Vector3f(minX, maxY, minZ);
            }
            case SOUTH -> {
                a = new Vector3f(minX, maxY, maxZ);
                b = new Vector3f(minX, minY, maxZ);
                c = new Vector3f(maxX, minY, maxZ);
                d = new Vector3f(maxX, maxY, maxZ);
            }
            case EAST -> {
                a = new Vector3f(maxX, maxY, maxZ);
                b = new Vector3f(maxX, minY, maxZ);
                c = new Vector3f(maxX, minY, minZ);
                d = new Vector3f(maxX, maxY, minZ);
            }
            case WEST -> {
                a = new Vector3f(minX, maxY, minZ);
                b = new Vector3f(minX, minY, minZ);
                c = new Vector3f(minX, minY, maxZ);
                d = new Vector3f(minX, maxY, maxZ);
            }
            default -> throw new IllegalStateException("Unexpected face: " + face);
        }

        float[] uv = uvFor(face, minX, minY, minZ, maxX, maxY, maxZ);

        int[] grid = gridFor(face, x, y, z);

        return new EtchedQuad(
                face,
                grid[0],
                grid[1],
                voxelIndex,
                compound,
                paintable,
                a,
                b,
                c,
                d,
                uv[0],
                uv[1],
                uv[2],
                uv[3],
                colorFor(compound, paintable)
        );
    }

    private static int[] gridFor(Direction face, int x, int y, int z) {
        return switch (face) {
            case UP -> new int[]{x, z};
            case DOWN -> new int[]{x, 15 - z};
            case NORTH -> new int[]{15 - x, 15 - y};
            case SOUTH -> new int[]{x, 15 - y};
            case EAST -> new int[]{15 - z, 15 - y};
            case WEST -> new int[]{z, 15 - y};
        };
    }

    private static float[] uvFor(Direction face, float minX, float minY, float minZ, float maxX, float maxY, float maxZ) {
        return switch (face) {
            case UP -> new float[]{minX, minZ, maxX, maxZ};
            case DOWN -> new float[]{minX, (1.0F - maxZ), maxX, (1.0F - minZ)};
            case NORTH -> new float[]{(1.0F - maxX), (1.0F - maxY), (1.0F - minX), (1.0F - minY)};
            case SOUTH -> new float[]{minX, (1.0F - maxY), maxX, (1.0F - minY)};
            case EAST -> new float[]{(1.0F - maxZ), (1.0F - maxY), (1.0F - minZ), (1.0F - minY)};
            case WEST -> new float[]{minZ, (1.0F - maxY), maxZ, (1.0F - minY)};
        };
    }

    private static int colorFor(ResourceLocation compound, boolean paintable) {
        if (compound == null) {
            return 0xFFFFFFFF;
        }

        return SigilumCompounds.color(compound);
    }

    private static int argb(int a, int r, int g, int b) {
        return a << 24 | r << 16 | g << 8 | b;
    }
}