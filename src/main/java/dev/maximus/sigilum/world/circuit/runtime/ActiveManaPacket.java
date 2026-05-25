package dev.maximus.sigilum.world.circuit.runtime;

import dev.maximus.sigilum.world.circuit.sigil.SigilMatch;
import dev.maximus.sigilum.world.circuit.sigil.SigilPort;

import java.util.List;

public final class ActiveManaPacket {
    private final ManaPacket packet;
    private final SigilMatch source;
    private final SigilPort sourceOutput;
    private final SigilMatch target;
    private final SigilPort targetInput;
    private final List<SurfacePoint> path;
    private double progress;

    public ActiveManaPacket(
            ManaPacket packet,
            SigilMatch source,
            SigilPort sourceOutput,
            SigilMatch target,
            SigilPort targetInput,
            List<SurfacePoint> path
    ) {
        this.packet = packet;
        this.source = source;
        this.sourceOutput = sourceOutput;
        this.target = target;
        this.targetInput = targetInput;
        this.path = path;
        this.progress = 0.0D;
    }

    public ManaPacket packet() {
        return this.packet;
    }

    public SigilMatch source() {
        return this.source;
    }

    public SigilPort sourceOutput() {
        return this.sourceOutput;
    }

    public SigilMatch target() {
        return this.target;
    }

    public SigilPort targetInput() {
        return this.targetInput;
    }

    public List<SurfacePoint> path() {
        return this.path;
    }

    public double progress() {
        return this.progress;
    }

    public void advance() {
        this.progress += this.packet.signal().speedPixelsPerTick();
    }

    public boolean reachedTarget() {
        return this.progress >= this.path.size();
    }
}