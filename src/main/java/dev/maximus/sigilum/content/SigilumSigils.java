package dev.maximus.sigilum.content;

import dev.maximus.sigilum.api.registry.SigilumRegistries;
import dev.maximus.sigilum.api.sigil.CircuitSigilBehaviour;
import dev.maximus.sigilum.content.sigil.functional.SizeChangeSigil;
import dev.maximus.sigilum.content.sigil.intake.ManaIntakeSigil;
import dev.maximus.sigilum.content.sigil.structure.*;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class SigilumSigils {
    public static final List<CircuitSigilBehaviour> CIRCUIT = new ArrayList<>();

    public static CircuitSigilBehaviour MANA_INTAKE;
    public static CircuitSigilBehaviour SIZE_CHANGE;
    public static CircuitSigilBehaviour PRESSURE_DURATION_TRANSFORMER;
    public static CircuitSigilBehaviour PRESSURE_INVERTER;
    public static CircuitSigilBehaviour INSTABILITY_STABILIZER;
    public static CircuitSigilBehaviour SPLIT_MERGE;


    private SigilumSigils() {
    }

    public static void register() {
        MANA_INTAKE = registerCircuit(new ManaIntakeSigil());
        SIZE_CHANGE = registerCircuit(new SizeChangeSigil());
        PRESSURE_DURATION_TRANSFORMER = registerCircuit(new PressureDurationTransformerSigil());
        PRESSURE_INVERTER = registerCircuit(new PressureInverterSigil());
        INSTABILITY_STABILIZER = registerCircuit(new InstabilityStabilizerSigil());
        SPLIT_MERGE = registerCircuit(new SplitMergeSigil());
    }

    private static <T extends CircuitSigilBehaviour> T registerCircuit(T behaviour) {
        SigilumRegistries.SIGIL_BEHAVIOURS.register(behaviour.id(), behaviour);
        CIRCUIT.add(behaviour);
        return behaviour;
    }

    public static Optional<CircuitSigilBehaviour> circuit(ResourceLocation id) {
        for (CircuitSigilBehaviour behaviour : CIRCUIT) {
            if (behaviour.id().equals(id)) {
                return Optional.of(behaviour);
            }
        }

        return Optional.empty();
    }
}