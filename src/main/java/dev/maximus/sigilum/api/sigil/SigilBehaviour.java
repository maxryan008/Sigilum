package dev.maximus.sigilum.api.sigil;

import dev.maximus.sigilum.api.mana.ManaSignal;
import net.minecraft.resources.ResourceLocation;

public interface SigilBehaviour {
    ResourceLocation id();

    ManaSignal process(SigilContext context, ManaSignal input);

    default ManaSignal processReverse(SigilContext context, ManaSignal input) {
        return this.process(context, input);
    }
}