package dev.maximus.sigilum.api;

import dev.maximus.sigilum.Sigilum;
import net.minecraft.resources.ResourceLocation;

public final class SigilumApi {
    private SigilumApi() {
    }

    public static ResourceLocation id(String path) {
        return Sigilum.id(path);
    }
}