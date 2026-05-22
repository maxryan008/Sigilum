package dev.maximus.sigilum.content;

import dev.maximus.sigilum.Sigilum;
import dev.maximus.sigilum.world.item.EtchingChiselItem;
import dev.maximus.sigilum.world.item.RunestoneBitItem;
import dev.maximus.sigilum.world.item.RunicBrushItem;
import dev.maximus.sigilum.world.item.WashingBrushItem;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class SigilumItems {
    public static final List<RunicBrushItem> BRUSHES = new ArrayList<>();
    public static final BlockItem RUNESTONE_PLATE = new BlockItem(SigilumBlocks.RUNESTONE_PLATE, new Item.Properties());

    public static final EtchingChiselItem ETCHING_CHISEL = new EtchingChiselItem(4, new Item.Properties().stacksTo(1));

    public static final RunicBrushItem ASH_RUNIC_BRUSH = new RunicBrushItem(
            Sigilum.id("ash"),
            0xFF202020,
            new Item.Properties().stacksTo(1)
    );

    public static final RunicBrushItem SILVER_RUNIC_BRUSH = new RunicBrushItem(
            Sigilum.id("silver"),
            0xFFD8E8F0,
            new Item.Properties().stacksTo(1)
    );

    public static final RunicBrushItem GOLD_RUNIC_BRUSH = new RunicBrushItem(
            Sigilum.id("gold"),
            0xFFFFD24A,
            new Item.Properties().stacksTo(1)
    );

    public static final RunicBrushItem REDSTONE_RUNIC_BRUSH = new RunicBrushItem(
            Sigilum.id("redstone"),
            0xFFE03025,
            new Item.Properties().stacksTo(1)
    );

    public static final RunicBrushItem MANA_FLUID_RUNIC_BRUSH = new RunicBrushItem(
            Sigilum.id("mana_conducting_fluid"),
            0xFF3DBDFF,
            new Item.Properties().stacksTo(1)
    );

    public static final WashingBrushItem WASHING_BRUSH = new WashingBrushItem(
            new Item.Properties().stacksTo(1)
    );

    public static final RunestoneBitItem RUNESTONE_BIT = new RunestoneBitItem(
            new Item.Properties()
    );

    private SigilumItems() {
    }

    public static void register() {
        Registry.register(BuiltInRegistries.ITEM, Sigilum.id("runestone_plate"), RUNESTONE_PLATE);
        Registry.register(BuiltInRegistries.ITEM, Sigilum.id("etching_chisel"), ETCHING_CHISEL);
        Registry.register(BuiltInRegistries.ITEM, Sigilum.id("ash_runic_brush"), ASH_RUNIC_BRUSH);
        BRUSHES.add(ASH_RUNIC_BRUSH);
        Registry.register(BuiltInRegistries.ITEM, Sigilum.id("silver_runic_brush"), SILVER_RUNIC_BRUSH);
        BRUSHES.add(SILVER_RUNIC_BRUSH);
        Registry.register(BuiltInRegistries.ITEM, Sigilum.id("gold_runic_brush"), GOLD_RUNIC_BRUSH);
        BRUSHES.add(GOLD_RUNIC_BRUSH);
        Registry.register(BuiltInRegistries.ITEM, Sigilum.id("redstone_runic_brush"), REDSTONE_RUNIC_BRUSH);
        BRUSHES.add(REDSTONE_RUNIC_BRUSH);
        Registry.register(BuiltInRegistries.ITEM, Sigilum.id("mana_fluid_runic_brush"), MANA_FLUID_RUNIC_BRUSH);
        BRUSHES.add(MANA_FLUID_RUNIC_BRUSH);

        Registry.register(BuiltInRegistries.ITEM, Sigilum.id("washing_brush"), WASHING_BRUSH);
        Registry.register(BuiltInRegistries.ITEM, Sigilum.id("runestone_bit"), RUNESTONE_BIT);
    }
}