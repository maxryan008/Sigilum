package dev.maximus.sigilum.world.circuit.runtime;

import dev.maximus.sigilum.api.mana.ManaSignal;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class ManaPacket {
    private final UUID id = UUID.randomUUID();
    private final ServerPlayer caster;
    private final CircuitRoute route;
    private final Set<Integer> processedSteps = new HashSet<>();

    private ManaSignal signal;
    private double progressPixels;

    public ManaPacket(ServerPlayer caster, CircuitRoute route, ManaSignal signal) {
        this.caster = caster;
        this.route = route;
        this.signal = signal;
        this.progressPixels = 0.0D;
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

    public boolean hasProcessedStep(int pathIndex) {
        return this.processedSteps.contains(pathIndex);
    }

    public void markStepProcessed(int pathIndex) {
        this.processedSteps.add(pathIndex);
    }

    public int totalPathLength() {
        return this.route.intakeToTargetPath().size() + this.route.targetToIntakePath().size();
    }
}