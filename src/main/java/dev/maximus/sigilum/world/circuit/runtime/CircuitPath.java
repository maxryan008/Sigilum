package dev.maximus.sigilum.world.circuit.runtime;

import dev.maximus.sigilum.world.circuit.sigil.SigilMatch;
import dev.maximus.sigilum.world.circuit.sigil.SigilPort;

import java.util.List;

public record CircuitPath(
        SigilMatch target,
        SigilPort targetInput,
        List<SurfacePoint> pixels,
        int totalLoopCost
) {
}