package dev.maximus.sigilum.content;

import dev.maximus.sigilum.Sigilum;
import dev.maximus.sigilum.world.block.entity.RunestonePlateBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class SigilumBlockEntities {
    public static BlockEntityType<RunestonePlateBlockEntity> RUNESTONE_PLATE;

    private SigilumBlockEntities() {
    }

    public static void register() {
        RUNESTONE_PLATE = Registry.register(
                BuiltInRegistries.BLOCK_ENTITY_TYPE,
                Sigilum.id("runestone_plate"),
                FabricBlockEntityTypeBuilder.create(RunestonePlateBlockEntity::new, SigilumBlocks.RUNESTONE_PLATE).build()
        );
    }
}