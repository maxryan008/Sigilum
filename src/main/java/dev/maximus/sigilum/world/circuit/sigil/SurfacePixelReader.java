package dev.maximus.sigilum.world.circuit.sigil;

import dev.maximus.sigilum.world.block.entity.RunestonePlateBlockEntity;
import dev.maximus.sigilum.world.circuit.CarvedVoxelGrid;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class SurfacePixelReader {
    private final ServerLevel level;
    private final Direction face;
    private final BlockPos originBlock;

    public SurfacePixelReader(ServerLevel level, Direction face, BlockPos originBlock) {
        this.level = level;
        this.face = face;
        this.originBlock = originBlock;
    }

    public ResourceLocation compoundAt(int surfaceX, int surfaceY) {
        int blockOffsetX = Math.floorDiv(surfaceX, CarvedVoxelGrid.SIZE);
        int blockOffsetY = Math.floorDiv(surfaceY, CarvedVoxelGrid.SIZE);

        int localX = Math.floorMod(surfaceX, CarvedVoxelGrid.SIZE);
        int localY = Math.floorMod(surfaceY, CarvedVoxelGrid.SIZE);

        BlockPos blockPos = this.blockAt(blockOffsetX, blockOffsetY);
        BlockEntity blockEntity = this.level.getBlockEntity(blockPos);

        if (!(blockEntity instanceof RunestonePlateBlockEntity plate)) {
            return null;
        }

        return plate.grid().visibleCompound(this.face, localX, localY);
    }

    public BlockPos blockAtSurfacePixel(int surfaceX, int surfaceY) {
        int blockOffsetX = Math.floorDiv(surfaceX, CarvedVoxelGrid.SIZE);
        int blockOffsetY = Math.floorDiv(surfaceY, CarvedVoxelGrid.SIZE);
        return this.blockAt(blockOffsetX, blockOffsetY);
    }

    private BlockPos blockAt(int blockOffsetX, int blockOffsetY) {
        return this.originBlock
                .relative(this.xAxis(), blockOffsetX)
                .relative(this.yAxis(), blockOffsetY);
    }

    private Direction xAxis() {
        return switch (this.face) {
            case UP, DOWN, SOUTH -> Direction.EAST;
            case NORTH -> Direction.WEST;
            case EAST -> Direction.NORTH;
            case WEST -> Direction.SOUTH;
        };
    }

    private Direction yAxis() {
        return switch (this.face) {
            case UP -> Direction.SOUTH;
            case DOWN -> Direction.NORTH;
            case NORTH, SOUTH, EAST, WEST -> Direction.DOWN;
        };
    }
}