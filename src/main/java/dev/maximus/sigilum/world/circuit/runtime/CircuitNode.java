package dev.maximus.sigilum.world.circuit.runtime;

import dev.maximus.sigilum.api.sigil.SigilBehaviour;
import dev.maximus.sigilum.world.circuit.sigil.SigilMatch;

public record CircuitNode(
        int id,
        SigilMatch match,
        SigilBehaviour behaviour
) {
}