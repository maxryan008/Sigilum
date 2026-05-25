package dev.maximus.sigilum.world.circuit.runtime;

import dev.maximus.sigilum.Sigilum;
import dev.maximus.sigilum.api.sigil.CircuitSigilBehaviour;
import dev.maximus.sigilum.content.SigilumSigils;
import dev.maximus.sigilum.world.circuit.sigil.SigilMatch;
import dev.maximus.sigilum.world.circuit.sigil.SigilPort;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;

import java.util.Optional;

public record CircuitRuntimeContext(ServerLevel level) {
    public static final ResourceLocation CONDUIT = Sigilum.id("mana_conducting_fluid");
    public static final ResourceLocation INPUT = Sigilum.id("redstone");
    public static final ResourceLocation OUTPUT = Sigilum.id("ash");

    public boolean isInputPort(SigilPort port) {
        return INPUT.equals(port.compound());
    }

    public boolean isOutputPort(SigilPort port) {
        return OUTPUT.equals(port.compound());
    }

    public Optional<CircuitSigilBehaviour> behaviour(SigilMatch match) {
        return SigilumSigils.circuit(match.sigilId());
    }
}