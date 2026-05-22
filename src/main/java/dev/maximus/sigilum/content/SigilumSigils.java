package dev.maximus.sigilum.content;

import dev.maximus.sigilum.api.registry.SigilumRegistries;
import dev.maximus.sigilum.api.sigil.SigilBehaviour;
import dev.maximus.sigilum.content.sigil.functional.SizeChangeSigil;
import dev.maximus.sigilum.content.sigil.functional.ThermalConversionSigil;
import dev.maximus.sigilum.content.sigil.intake.ManaIntakeSigil;
import dev.maximus.sigilum.content.sigil.structure.AmplifierSigil;
import dev.maximus.sigilum.content.sigil.structure.InstabilityStabilizerSigil;
import dev.maximus.sigilum.content.sigil.structure.PressureDurationTransformerSigil;
import dev.maximus.sigilum.content.sigil.structure.PressureInverterSigil;

public final class SigilumSigils {
    public static SigilBehaviour AMPLIFIER;
    public static SigilBehaviour THERMAL_CONVERSION;
    public static SigilBehaviour MANA_INTAKE;
    public static SigilBehaviour SIZE_CHANGE;
    public static SigilBehaviour PRESSURE_DURATION_TRANSFORMER;
    public static SigilBehaviour PRESSURE_INVERTER;
    public static SigilBehaviour INSTABILITY_STABILIZER;

    private SigilumSigils() {
    }

    public static void register() {
        AMPLIFIER = SigilumRegistries.SIGIL_BEHAVIOURS.register(AmplifierSigil.ID, new AmplifierSigil());
        THERMAL_CONVERSION = SigilumRegistries.SIGIL_BEHAVIOURS.register(ThermalConversionSigil.ID, new ThermalConversionSigil());
        MANA_INTAKE = SigilumRegistries.SIGIL_BEHAVIOURS.register(ManaIntakeSigil.ID, new ManaIntakeSigil());
        SIZE_CHANGE = SigilumRegistries.SIGIL_BEHAVIOURS.register(SizeChangeSigil.ID, new SizeChangeSigil());
        PRESSURE_DURATION_TRANSFORMER = SigilumRegistries.SIGIL_BEHAVIOURS.register(PressureDurationTransformerSigil.ID, new PressureDurationTransformerSigil());
        PRESSURE_INVERTER = SigilumRegistries.SIGIL_BEHAVIOURS.register(PressureInverterSigil.ID, new PressureInverterSigil());
        INSTABILITY_STABILIZER = SigilumRegistries.SIGIL_BEHAVIOURS.register(InstabilityStabilizerSigil.ID, new InstabilityStabilizerSigil());
    }
}