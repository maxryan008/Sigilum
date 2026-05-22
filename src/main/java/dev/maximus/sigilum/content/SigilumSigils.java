package dev.maximus.sigilum.content;

import dev.maximus.sigilum.api.sigil.SigilBehaviour;
import dev.maximus.sigilum.api.registry.SigilumRegistries;
import dev.maximus.sigilum.content.sigil.AmplifierSigil;
import dev.maximus.sigilum.content.sigil.ManaIntakeSigil;
import dev.maximus.sigilum.content.sigil.SizeChangeSigil;
import dev.maximus.sigilum.content.sigil.ThermalConversionSigil;

public final class SigilumSigils {
    public static SigilBehaviour AMPLIFIER;
    public static SigilBehaviour THERMAL_CONVERSION;
    public static SigilBehaviour MANA_INTAKE;
    public static SigilBehaviour SIZE_CHANGE;

    private SigilumSigils() {
    }

    public static void register() {
        AMPLIFIER = SigilumRegistries.SIGIL_BEHAVIOURS.register(AmplifierSigil.ID, new AmplifierSigil());
        THERMAL_CONVERSION = SigilumRegistries.SIGIL_BEHAVIOURS.register(ThermalConversionSigil.ID, new ThermalConversionSigil());
        MANA_INTAKE = SigilumRegistries.SIGIL_BEHAVIOURS.register(ManaIntakeSigil.ID, new ManaIntakeSigil());
        SIZE_CHANGE = SigilumRegistries.SIGIL_BEHAVIOURS.register(SizeChangeSigil.ID, new SizeChangeSigil());
    }
}