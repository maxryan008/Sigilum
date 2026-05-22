package dev.maximus.sigilum.world.block.entity;

import dev.maximus.sigilum.content.SigilumBlockEntities;
import dev.maximus.sigilum.mana.PlayerManaManager;
import dev.maximus.sigilum.world.circuit.CarvedVoxelGrid;
import dev.maximus.sigilum.world.circuit.GridHit;
import dev.maximus.sigilum.world.circuit.mesh.EtchedMesh;
import dev.maximus.sigilum.world.circuit.mesh.EtchedMeshBuilder;
import dev.maximus.sigilum.world.circuit.pick.EtchedPickMode;
import dev.maximus.sigilum.world.circuit.sigil.ManaIntakeSigil;
import dev.maximus.sigilum.world.circuit.sigil.SigilMatch;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public final class RunestonePlateBlockEntity extends BlockEntity {
    private static final double PICK_RANGE = 6.0D;

    private final CarvedVoxelGrid grid = new CarvedVoxelGrid();
    private EtchedMesh cachedMesh = EtchedMeshBuilder.build(this.grid);

    public RunestonePlateBlockEntity(BlockPos pos, BlockState blockState) {
        super(SigilumBlockEntities.RUNESTONE_PLATE, pos, blockState);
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
            this.syncChanged();
        }

        return changed;
    }

    public boolean shallow(GridHit hit) {
        boolean changed = this.grid.uncarve(hit.face(), hit.x(), hit.y());

        if (changed) {
            this.syncChanged();
        }

        return changed;
    }

    public boolean paint(GridHit hit, ResourceLocation compound) {
        this.grid.setCompound(hit.voxelIndex(), compound);
        this.syncChanged();
        return true;
    }

    public boolean wash(GridHit hit) {
        boolean changed = this.grid.clearCompound(hit.voxelIndex());

        if (changed) {
            this.syncChanged();
        }

        return changed;
    }

    public boolean replaceVoxel(GridHit hit) {
        boolean changed = this.grid.restore(hit.voxelIndex());

        if (changed) {
            this.syncChanged();
        }

        return changed;
    }

    private void syncChanged() {
        this.cachedMesh = EtchedMeshBuilder.build(this.grid);
        this.setChanged();

        if (this.level != null) {
            BlockState state = this.getBlockState();
            this.level.sendBlockUpdated(this.worldPosition, state, state, 3);
        }
    }

    public boolean activateSigil(ServerPlayer player, GridHit hit) {
        if (!(this.level instanceof ServerLevel serverLevel)) {
            return false;
        }

        Optional<SigilMatch> manaIntake = ManaIntakeSigil.findAt(serverLevel, this.worldPosition, hit);

        if (manaIntake.isEmpty()) {
            return false;
        }

        if (!PlayerManaManager.consume(player, ManaIntakeSigil.MANA_DRAIN)) {
            player.displayClientMessage(Component.literal("Not enough mana."), true);
            return true;
        }

        player.displayClientMessage(
                Component.literal("Mana intake drained 100 mana. Ports: " + manaIntake.get().ports().size()),
                true
        );

        return true;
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

        this.cachedMesh = EtchedMeshBuilder.build(this.grid);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.put("CarvedGrid", this.grid.save());
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}