package dev.maximus.sigilum.content.sigil.functional;

import dev.maximus.sigilum.Sigilum;
import dev.maximus.sigilum.api.mana.ManaSignal;
import dev.maximus.sigilum.api.sigil.SigilBehaviour;
import dev.maximus.sigilum.api.sigil.SigilContext;
import dev.maximus.sigilum.content.SigilumAspects;
import net.minecraft.resources.ResourceLocation;

public final class ThermalConversionSigil implements SigilBehaviour {
    public static final ResourceLocation ID = Sigilum.id("thermal_conversion");

    @Override
    public ResourceLocation id() {
        return ID;
    }

    @Override
    public ManaSignal process(SigilContext context, ManaSignal input) {
        ManaSignal output = input.copy();

        double converted = output.amount() * 0.65D;
        output.addAspect(SigilumAspects.THERMAL_ID, converted);
        output.multiplyAmount(0.85D);
        output.addInstability(0.05D);

        return output;
    }
}