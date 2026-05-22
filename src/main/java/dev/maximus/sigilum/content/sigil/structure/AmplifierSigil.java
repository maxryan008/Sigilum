package dev.maximus.sigilum.content.sigil.structure;

import dev.maximus.sigilum.Sigilum;
import dev.maximus.sigilum.api.mana.ManaSignal;
import dev.maximus.sigilum.api.sigil.SigilBehaviour;
import dev.maximus.sigilum.api.sigil.SigilContext;
import net.minecraft.resources.ResourceLocation;

public final class AmplifierSigil implements SigilBehaviour {
    public static final ResourceLocation ID = Sigilum.id("amplifier");

    @Override
    public ResourceLocation id() {
        return ID;
    }

    @Override
    public ManaSignal process(SigilContext context, ManaSignal input) {
        ManaSignal output = input.copy();
        output.multiplyAmount(1.35D);
        output.setPressure(output.pressure() * 1.25D);
        output.addInstability(0.2D);
        return output;
    }
}