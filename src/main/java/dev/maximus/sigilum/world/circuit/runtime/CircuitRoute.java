package dev.maximus.sigilum.world.circuit.runtime;

import dev.maximus.sigilum.world.circuit.sigil.SigilMatch;

import java.util.List;

public record CircuitRoute(
        SigilMatch intake,
        SigilMatch target,
        List<SurfacePoint> intakeToTargetPath,
        List<SurfacePoint> targetToIntakePath,
        List<CircuitStep> steps
) {
}