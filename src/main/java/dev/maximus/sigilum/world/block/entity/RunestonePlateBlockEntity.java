package dev.maximus.sigilum.world.block.entity;

import dev.maximus.sigilum.api.sigil.CircuitSigilBehaviour;
import dev.maximus.sigilum.content.SigilumBlockEntities;
import dev.maximus.sigilum.content.SigilumSigils;
import dev.maximus.sigilum.world.circuit.CarvedVoxelGrid;
import dev.maximus.sigilum.world.circuit.GridHit;
import dev.maximus.sigilum.world.circuit.ManaCircuitExecutor;
import dev.maximus.sigilum.world.circuit.mesh.EtchedMesh;
import dev.maximus.sigilum.world.circuit.mesh.EtchedMeshBuilder;
import dev.maximus.sigilum.world.circuit.pick.EtchedPickMode;
import dev.maximus.sigilum.world.circuit.sigil.SigilMatch;
import dev.maximus.sigilum.world.circuit.sigil.SigilRecognizer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;

public final class RunestonePlateBlockEntity extends BlockEntity {
    private static final double PICK_RANGE = 6.0D;

    private final CarvedVoxelGrid grid = new CarvedVoxelGrid();
    private final Map<GlowKey, ManaGlow> manaGlows = new HashMap<>();

    private EtchedMesh cachedMesh = EtchedMeshBuilder.build(this.grid);

    public RunestonePlateBlockEntity(BlockPos pos, BlockState blockState) {
        super(SigilumBlockEntities.RUNESTONE_PLATE, pos, blockState);
    }

    private static Direction xAxis(Direction face) {
        return switch (face) {
            case UP, DOWN, SOUTH -> Direction.EAST;
            case NORTH -> Direction.WEST;
            case EAST -> Direction.NORTH;
            case WEST -> Direction.SOUTH;
        };
    }

    private static Direction yAxis(Direction face) {
        return switch (face) {
            case UP -> Direction.SOUTH;
            case DOWN -> Direction.NORTH;
            case NORTH, SOUTH, EAST, WEST -> Direction.DOWN;
        };
    }

    public CarvedVoxelGrid grid() {
        return this.grid;
    }

    public EtchedMesh mesh() {
        return this.cachedMesh;
    }

    public Optional<GridHit> pick(Player player, EtchedPickMode mode) {
        Vec3 start = player.getEyePosition();
        Vec3 end = start.add(player.getLookAngle().scale(PICK_RANGE));
        return this.cachedMesh.pick(this.worldPosition, start, end, mode);
    }

    public boolean deepen(GridHit hit, int maxToolDepth) {
        boolean changed = this.grid.carve(hit.face(), hit.x(), hit.y(), maxToolDepth);

        if (changed) {
            this.syncGeometryChanged();
        }

        return changed;
    }

    public boolean shallow(GridHit hit) {
        boolean changed = this.grid.uncarve(hit.face(), hit.x(), hit.y());

        if (changed) {
            this.syncGeometryChanged();
        }

        return changed;
    }

    public boolean paint(GridHit hit, ResourceLocation compound) {
        this.grid.setCompound(hit.voxelIndex(), compound);
        this.syncGeometryChanged();
        return true;
    }

    public boolean wash(GridHit hit) {
        boolean changed = this.grid.clearCompound(hit.voxelIndex());

        if (changed) {
            this.syncGeometryChanged();
        }

        return changed;
    }

    public boolean replaceVoxel(GridHit hit) {
        boolean changed = this.grid.restore(hit.voxelIndex());

        if (changed) {
            this.syncGeometryChanged();
        }

        return changed;
    }

    public boolean activateSigil(ServerPlayer player, GridHit hit) {
        if (!(this.level instanceof ServerLevel serverLevel)) {
            return false;
        }

        for (CircuitSigilBehaviour behaviour : SigilumSigils.CIRCUIT) {
            if (!behaviour.isManaSource()) {
                continue;
            }

            Optional<SigilMatch> match = SigilRecognizer.findAt(
                    serverLevel,
                    this.worldPosition,
                    hit,
                    behaviour.pattern()
            );

            if (match.isPresent()) {
                return ManaCircuitExecutor.activate(serverLevel, player, match.get(), behaviour);
            }
        }

        return false;
    }

    public void addManaGlow(Direction face, int x, int y, int color, double strength, int lifetimeTicks) {
        long expiresAt = this.currentGameTime() + lifetimeTicks;

        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                int xx = x + dx;
                int yy = y + dy;

                if (xx < 0 || yy < 0 || xx >= CarvedVoxelGrid.SIZE || yy >= CarvedVoxelGrid.SIZE) {
                    continue;
                }

                double falloff = Math.max(0.2D, strength - (Math.abs(dx) + Math.abs(dy)) * 0.25D);
                this.manaGlows.put(new GlowKey(face, xx, yy), new ManaGlow(color, falloff, expiresAt));
            }
        }

        this.removeExpiredGlows();
        this.syncVisualChanged();
    }

    public void addSigilGlow(SigilMatch match, int color, double strength, int lifetimeTicks) {
        if (this.level == null) {
            return;
        }

        long expiresAt = this.currentGameTime() + lifetimeTicks;

        for (int y = 0; y < match.height(); y++) {
            for (int x = 0; x < match.width(); x++) {
                int surfaceX = match.topLeftX() + x;
                int surfaceY = match.topLeftY() + y;

                int blockOffsetX = Math.floorDiv(surfaceX, CarvedVoxelGrid.SIZE);
                int blockOffsetY = Math.floorDiv(surfaceY, CarvedVoxelGrid.SIZE);

                int localX = Math.floorMod(surfaceX, CarvedVoxelGrid.SIZE);
                int localY = Math.floorMod(surfaceY, CarvedVoxelGrid.SIZE);

                BlockPos targetPos = match.originBlock()
                        .relative(xAxis(match.face()), blockOffsetX)
                        .relative(yAxis(match.face()), blockOffsetY);

                if (this.level.getBlockEntity(targetPos) instanceof RunestonePlateBlockEntity plate) {
                    plate.manaGlows.put(
                            new GlowKey(match.face(), localX, localY),
                            new ManaGlow(color, strength, expiresAt)
                    );

                    plate.syncVisualChanged();
                }
            }
        }
    }

    public ManaGlow glowForSurface(Direction face, int x, int y) {
        this.removeExpiredGlows();
        return this.manaGlows.get(new GlowKey(face, x, y));
    }

    public void tickGlow() {
        this.removeExpiredGlows();
    }

    private void removeExpiredGlows() {
        long now = this.currentGameTime();

        Iterator<Map.Entry<GlowKey, ManaGlow>> iterator = this.manaGlows.entrySet().iterator();

        while (iterator.hasNext()) {
            Map.Entry<GlowKey, ManaGlow> entry = iterator.next();

            if (entry.getValue().expiresAt <= now) {
                iterator.remove();
            }
        }
    }

    private long currentGameTime() {
        return this.level == null ? 0L : this.level.getGameTime();
    }

    private void syncGeometryChanged() {
        this.cachedMesh = EtchedMeshBuilder.build(this.grid);
        this.syncVisualChanged();
    }

    private void syncVisualChanged() {
        this.setChanged();

        if (this.level != null) {
            BlockState state = this.getBlockState();
            this.level.sendBlockUpdated(this.worldPosition, state, state, 3);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("CarvedGrid", this.grid.save());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);

        if (tag.contains("CarvedGrid")) {
            this.grid.load(tag.getCompound("CarvedGrid"));
        }

        this.manaGlows.clear();

        if (tag.contains("ManaGlows")) {
            ListTag glowList = tag.getList("ManaGlows", 10);

            for (int i = 0; i < glowList.size(); i++) {
                CompoundTag glowTag = glowList.getCompound(i);

                Direction face = Direction.from3DDataValue(glowTag.getInt("Face"));
                int x = glowTag.getInt("X");
                int y = glowTag.getInt("Y");

                this.manaGlows.put(
                        new GlowKey(face, x, y),
                        new ManaGlow(
                                glowTag.getInt("Color"),
                                glowTag.getDouble("Strength"),
                                glowTag.getLong("ExpiresAt")
                        )
                );
            }
        }

        this.cachedMesh = EtchedMeshBuilder.build(this.grid);
        this.removeExpiredGlows();
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        this.removeExpiredGlows();

        CompoundTag tag = super.getUpdateTag(registries);
        tag.put("CarvedGrid", this.grid.save());

        ListTag glowList = new ListTag();

        for (Map.Entry<GlowKey, ManaGlow> entry : this.manaGlows.entrySet()) {
            GlowKey key = entry.getKey();
            ManaGlow glow = entry.getValue();

            CompoundTag glowTag = new CompoundTag();
            glowTag.putInt("Face", key.face().get3DDataValue());
            glowTag.putInt("X", key.x());
            glowTag.putInt("Y", key.y());
            glowTag.putInt("Color", glow.color);
            glowTag.putDouble("Strength", glow.strength);
            glowTag.putLong("ExpiresAt", glow.expiresAt);
            glowList.add(glowTag);
        }

        tag.put("ManaGlows", glowList);

        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    public static final class ManaGlow {
        private final int color;
        private final double strength;
        private final long expiresAt;

        private ManaGlow(int color, double strength, long expiresAt) {
            this.color = color;
            this.strength = strength;
            this.expiresAt = expiresAt;
        }

        public int color() {
            return this.color;
        }

        public double strength() {
            return this.strength;
        }
    }

    private record GlowKey(Direction face, int x, int y) {
    }
}