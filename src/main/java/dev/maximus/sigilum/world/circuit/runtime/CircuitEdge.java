package dev.maximus.sigilum.world.circuit.runtime;

import java.util.List;

public record CircuitEdge(
        int fromNodeId,
        int toNodeId,
        List<SurfacePoint> path,
        boolean reversedAtTarget
) {
}