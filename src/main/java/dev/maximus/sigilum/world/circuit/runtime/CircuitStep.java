package dev.maximus.sigilum.world.circuit.runtime;

import dev.maximus.sigilum.api.sigil.SigilBehaviour;
import dev.maximus.sigilum.world.circuit.sigil.SigilMatch;

public record CircuitStep(
        SigilMatch match,
        SigilBehaviour behaviour,
        int pathIndex,
        boolean reversed,
        boolean terminal
) {
}