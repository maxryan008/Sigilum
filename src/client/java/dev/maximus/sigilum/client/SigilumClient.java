package dev.maximus.sigilum.client;

import dev.maximus.sigilum.client.render.RunestonePlateRenderer;
import dev.maximus.sigilum.content.SigilumBlockEntities;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;

public final class SigilumClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BlockEntityRenderers.register(SigilumBlockEntities.RUNESTONE_PLATE, RunestonePlateRenderer::new);
    }
}