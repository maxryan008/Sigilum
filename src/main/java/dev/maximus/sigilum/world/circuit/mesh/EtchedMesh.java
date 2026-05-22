package dev.maximus.sigilum.world.circuit.mesh;

import dev.maximus.sigilum.world.circuit.CarvedVoxelGrid;
import dev.maximus.sigilum.world.circuit.GridHit;
import dev.maximus.sigilum.world.circuit.pick.EtchedPickMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public final class EtchedMesh {
    private static final double EPSILON = 0.0000001D;

    private final List<EtchedQuad> quads;

    public EtchedMesh(List<EtchedQuad> quads) {
        this.quads = List.copyOf(quads);
    }

    public List<EtchedQuad> quads() {
        return this.quads;
    }

    public Optional<GridHit> pick(BlockPos blockPos, Vec3 worldStart, Vec3 worldEnd, EtchedPickMode mode) {
        Vec3 start = worldStart.subtract(blockPos.getX(), blockPos.getY(), blockPos.getZ());
        Vec3 end = worldEnd.subtract(blockPos.getX(), blockPos.getY(), blockPos.getZ());

        List<PickCandidate> candidates = new ArrayList<>();

        for (EtchedQuad quad : this.quads) {
            if (mode == EtchedPickMode.BRUSH && !quad.paintable()) {
                continue;
            }

            Optional<PickResult> result = rayQuad(start, end, quad);

            if (result.isEmpty()) {
                continue;
            }

            PickResult pick = result.get();
            GridHit hit = mode == EtchedPickMode.CHISEL
                    ? chiselHitFromPoint(pick.point(), quad.voxelIndex())
                    : brushHitFromQuad(quad);

            candidates.add(new PickCandidate(hit, pick.distance()));
        }

        return candidates.stream()
                .min(Comparator.comparingDouble(PickCandidate::distance))
                .map(PickCandidate::hit);
    }

    private static GridHit brushHitFromQuad(EtchedQuad quad) {
        int[] voxel = voxelFromIndex(quad.voxelIndex());
        int[] grid = gridForFace(quad.face(), voxel[0], voxel[1], voxel[2]);
        return new GridHit(quad.face(), grid[0], grid[1], quad.voxelIndex());
    }

    private static GridHit chiselHitFromPoint(Vec3 hit, int voxelIndex) {
        Direction nearestFace = nearestOuterFace(hit);

        double x = clamp(hit.x, 0.0D, 0.999999D);
        double y = clamp(hit.y, 0.0D, 0.999999D);
        double z = clamp(hit.z, 0.0D, 0.999999D);

        int px;
        int py;

        switch (nearestFace) {
            case UP -> {
                px = toPixel(x);
                py = toPixel(z);
            }
            case DOWN -> {
                px = toPixel(x);
                py = toPixel(1.0D - z);
            }
            case NORTH -> {
                px = toPixel(1.0D - x);
                py = toPixel(1.0D - y);
            }
            case SOUTH -> {
                px = toPixel(x);
                py = toPixel(1.0D - y);
            }
            case EAST -> {
                px = toPixel(1.0D - z);
                py = toPixel(1.0D - y);
            }
            case WEST -> {
                px = toPixel(z);
                py = toPixel(1.0D - y);
            }
            default -> throw new IllegalStateException("Unexpected direction: " + nearestFace);
        }

        return new GridHit(nearestFace, px, py, voxelIndex);
    }

    private static Direction nearestOuterFace(Vec3 hit) {
        double up = Math.abs(1.0D - hit.y);
        double down = Math.abs(hit.y);
        double north = Math.abs(hit.z);
        double south = Math.abs(1.0D - hit.z);
        double east = Math.abs(1.0D - hit.x);
        double west = Math.abs(hit.x);

        Direction best = Direction.UP;
        double bestDistance = up;

        if (down < bestDistance) {
            best = Direction.DOWN;
            bestDistance = down;
        }

        if (north < bestDistance) {
            best = Direction.NORTH;
            bestDistance = north;
        }

        if (south < bestDistance) {
            best = Direction.SOUTH;
            bestDistance = south;
        }

        if (east < bestDistance) {
            best = Direction.EAST;
            bestDistance = east;
        }

        if (west < bestDistance) {
            best = Direction.WEST;
        }

        return best;
    }

    private static Optional<PickResult> rayQuad(Vec3 start, Vec3 end, EtchedQuad quad) {
        Optional<PickResult> first = rayTriangle(start, end, quad.a(), quad.b(), quad.c());

        if (first.isPresent()) {
            return first;
        }

        return rayTriangle(start, end, quad.a(), quad.c(), quad.d());
    }

    private static Optional<PickResult> rayTriangle(Vec3 start, Vec3 end, Vector3f va, Vector3f vb, Vector3f vc) {
        Vec3 direction = end.subtract(start);
        Vec3 edge1 = vec(vb).subtract(vec(va));
        Vec3 edge2 = vec(vc).subtract(vec(va));

        Vec3 h = direction.cross(edge2);
        double determinant = edge1.dot(h);

        if (determinant > -EPSILON && determinant < EPSILON) {
            return Optional.empty();
        }

        double inverse = 1.0D / determinant;
        Vec3 s = start.subtract(vec(va));
        double u = inverse * s.dot(h);

        if (u < 0.0D || u > 1.0D) {
            return Optional.empty();
        }

        Vec3 q = s.cross(edge1);
        double v = inverse * direction.dot(q);

        if (v < 0.0D || u + v > 1.0D) {
            return Optional.empty();
        }

        double t = inverse * edge2.dot(q);

        if (t < 0.0D || t > 1.0D) {
            return Optional.empty();
        }

        Vec3 point = start.add(direction.scale(t));
        return Optional.of(new PickResult(t, point));
    }

    private static int[] gridForFace(Direction face, int x, int y, int z) {
        return switch (face) {
            case UP -> new int[]{x, z};
            case DOWN -> new int[]{x, 15 - z};
            case NORTH -> new int[]{15 - x, 15 - y};
            case SOUTH -> new int[]{x, 15 - y};
            case EAST -> new int[]{15 - z, 15 - y};
            case WEST -> new int[]{z, 15 - y};
        };
    }

    private static int[] voxelFromIndex(int index) {
        int y = index / (CarvedVoxelGrid.SIZE * CarvedVoxelGrid.SIZE);
        int rem = index % (CarvedVoxelGrid.SIZE * CarvedVoxelGrid.SIZE);
        int z = rem / CarvedVoxelGrid.SIZE;
        int x = rem % CarvedVoxelGrid.SIZE;
        return new int[]{x, y, z};
    }

    private static Vec3 vec(Vector3f vector) {
        return new Vec3(vector.x(), vector.y(), vector.z());
    }

    private static int toPixel(double value) {
        return Math.max(0, Math.min(15, (int) Math.floor(value * 16.0D)));
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private record PickCandidate(GridHit hit, double distance) {
    }

    private record PickResult(double distance, Vec3 point) {
    }
}