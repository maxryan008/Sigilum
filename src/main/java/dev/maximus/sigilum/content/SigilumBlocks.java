package dev.maximus.sigilum.content;

import dev.maximus.sigilum.Sigilum;
import dev.maximus.sigilum.world.block.RunestonePlateBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class SigilumBlocks {
    public static final Block RUNESTONE_PLATE = new RunestonePlateBlock(
            BlockBehaviour.Properties.of()
                    .strength(2.5F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .noOcclusion()
    );

    private SigilumBlocks() {
    }

    public static void register() {
        Registry.register(BuiltInRegistries.BLOCK, Sigilum.id("runestone_plate"), RUNESTONE_PLATE);
    }
}