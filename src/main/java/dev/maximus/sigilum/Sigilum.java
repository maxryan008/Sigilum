package dev.maximus.sigilum;

import dev.maximus.sigilum.command.SigilumCommands;
import dev.maximus.sigilum.content.SigilumActions;
import dev.maximus.sigilum.content.SigilumAspects;
import dev.maximus.sigilum.content.SigilumBlockEntities;
import dev.maximus.sigilum.content.SigilumBlocks;
import dev.maximus.sigilum.content.SigilumItems;
import dev.maximus.sigilum.content.SigilumSigils;
import dev.maximus.sigilum.content.action.SizeSpellEffectTracker;
import dev.maximus.sigilum.mana.SigilumPlayerManaEvents;
import dev.maximus.sigilum.world.circuit.runtime.ManaCircuitRuntime;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Sigilum implements ModInitializer {
    public static final String MOD_ID = "sigilum";
    public static final Logger LOGGER = LoggerFactory.getLogger("Sigilum");

    @Override
    public void onInitialize() {
        SigilumAspects.register();
        SigilumActions.register();
        SigilumSigils.register();

        SigilumBlocks.register();
        SigilumBlockEntities.register();
        SigilumItems.register();

        SigilumPlayerManaEvents.register();
        SigilumCommands.register();
        SizeSpellEffectTracker.register();
        ManaCircuitRuntime.register();

        LOGGER.info("Sigilum initialized.");
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}