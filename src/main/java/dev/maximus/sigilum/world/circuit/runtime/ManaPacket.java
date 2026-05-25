package dev.maximus.sigilum.world.circuit.runtime;

import dev.maximus.sigilum.api.mana.ManaSignal;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;

public final class ManaPacket {
    private final UUID id = UUID.randomUUID();
    private final ServerPlayer caster;
    private final CircuitNetwork network;
    private CircuitEdge edge;
    private ManaSignal signal;
    private double progressPixels;

    public ManaPacket(ServerPlayer caster, CircuitNetwork network, CircuitEdge edge, ManaSignal signal) {
        this.caster = caster;
        this.network = network;
        this.edge = edge;
        this.signal = signal;
        this.progressPixels = 0.0D;
    }

    public UUID id() {
        return this.id;
    }

    public ServerPlayer caster() {
        return this.caster;
    }

    public CircuitNetwork network() {
        return this.network;
    }

    public CircuitEdge edge() {
        return this.edge;
    }

    public void setEdge(CircuitEdge edge) {
        this.edge = edge;
        this.progressPixels = 0.0D;
    }

    public ManaSignal signal() {
        return this.signal;
    }

    public void setSignal(ManaSignal signal) {
        this.signal = signal;
    }

    public double progressPixels() {
        return this.progressPixels;
    }

    public void advance() {
        this.progressPixels += this.signal.speedPixelsPerTick();
    }

    public boolean hasReachedTarget() {
        return this.progressPixels >= this.edge.path().size();
    }
}