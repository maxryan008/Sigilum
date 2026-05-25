package dev.maximus.sigilum.world.circuit.runtime;

import dev.maximus.sigilum.api.mana.ManaSignal;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;

public final class ManaPacket {
    private final UUID id;
    private final ServerPlayer caster;
    private ManaSignal signal;

    public ManaPacket(ServerPlayer caster, ManaSignal signal) {
        this(UUID.randomUUID(), caster, signal);
    }

    private ManaPacket(UUID id, ServerPlayer caster, ManaSignal signal) {
        this.id = id;
        this.caster = caster;
        this.signal = signal;
    }

    public UUID id() {
        return this.id;
    }

    public ServerPlayer caster() {
        return this.caster;
    }

    public ManaSignal signal() {
        return this.signal;
    }

    public void setSignal(ManaSignal signal) {
        this.signal = signal;
    }

    public ManaPacket copy() {
        return new ManaPacket(UUID.randomUUID(), this.caster, this.signal.copy());
    }
}