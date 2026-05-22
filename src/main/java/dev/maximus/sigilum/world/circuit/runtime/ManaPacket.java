package dev.maximus.sigilum.world.circuit.runtime;

import dev.maximus.sigilum.api.mana.ManaSignal;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;

public final class ManaPacket {
    private final UUID id = UUID.randomUUID();
    private final ServerPlayer caster;
    private final CircuitRoute route;
    private ManaSignal signal;
    private double progressPixels;
    private boolean processedTarget;

    public ManaPacket(ServerPlayer caster, CircuitRoute route, ManaSignal signal) {
        this.caster = caster;
        this.route = route;
        this.signal = signal;
        this.progressPixels = 0.0D;
        this.processedTarget = false;
    }

    public UUID id() {
        return this.id;
    }

    public ServerPlayer caster() {
        return this.caster;
    }

    public CircuitRoute route() {
        return this.route;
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

    public boolean processedTarget() {
        return this.processedTarget;
    }

    public void markProcessedTarget() {
        this.processedTarget = true;
    }

    public int totalPathLength() {
        return this.route.intakeToTargetPath().size() + this.route.targetToIntakePath().size();
    }
}