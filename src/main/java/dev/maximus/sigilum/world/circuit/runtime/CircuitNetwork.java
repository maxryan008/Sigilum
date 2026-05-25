package dev.maximus.sigilum.world.circuit.runtime;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class CircuitNetwork {
    private final List<CircuitNode> nodes = new ArrayList<>();
    private final List<CircuitEdge> edges = new ArrayList<>();
    private int intakeNodeId = -1;

    public int intakeNodeId() {
        return this.intakeNodeId;
    }

    public void setIntakeNodeId(int intakeNodeId) {
        this.intakeNodeId = intakeNodeId;
    }

    public List<CircuitNode> nodes() {
        return Collections.unmodifiableList(this.nodes);
    }

    public List<CircuitEdge> edges() {
        return Collections.unmodifiableList(this.edges);
    }

    public CircuitNode addNode(SigilumNodeFactory factory) {
        CircuitNode node = new CircuitNode(this.nodes.size(), factory.match(), factory.behaviour());
        this.nodes.add(node);
        return node;
    }

    public void addEdge(CircuitEdge edge) {
        this.edges.add(edge);
    }

    public CircuitNode node(int id) {
        return this.nodes.get(id);
    }

    public List<CircuitEdge> outgoingEdges(int nodeId) {
        List<CircuitEdge> result = new ArrayList<>();

        for (CircuitEdge edge : this.edges) {
            if (edge.fromNodeId() == nodeId) {
                result.add(edge);
            }
        }

        return result;
    }

    public boolean hasOutgoingEdges(int nodeId) {
        for (CircuitEdge edge : this.edges) {
            if (edge.fromNodeId() == nodeId) {
                return true;
            }
        }

        return false;
    }

    public record SigilumNodeFactory(
            dev.maximus.sigilum.world.circuit.sigil.SigilMatch match,
            dev.maximus.sigilum.api.sigil.SigilBehaviour behaviour
    ) {
    }
}