package dev.maximus.sigilum.api.sigil;

import dev.maximus.sigilum.api.mana.ManaSignal;
import dev.maximus.sigilum.world.circuit.runtime.CircuitPacketResult;
import dev.maximus.sigilum.world.circuit.runtime.CircuitRuntimeContext;
import dev.maximus.sigilum.world.circuit.runtime.ManaPacket;
import dev.maximus.sigilum.world.circuit.sigil.SigilMatch;
import dev.maximus.sigilum.world.circuit.sigil.SigilPattern;
import dev.maximus.sigilum.world.circuit.sigil.SigilPort;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;

public interface CircuitSigilBehaviour extends SigilBehaviour {
    SigilPattern pattern();

    default boolean isManaSource() {
        return false;
    }

    default boolean isValidMatch(CircuitRuntimeContext context, SigilMatch match) {
        return true;
    }

    default boolean canReceivePacket(CircuitRuntimeContext context, ManaPacket packet, SigilMatch match, SigilPort entryPort) {
        return this.isValidMatch(context, match);
    }

    default List<SigilPort> outputPorts(CircuitRuntimeContext context, ManaPacket packet, SigilMatch match, SigilPort entryPort) {
        List<SigilPort> result = new ArrayList<>();

        for (SigilPort port : match.ports()) {
            if (!port.equals(entryPort) && context.isOutputPort(port)) {
                result.add(port);
            }
        }

        return result;
    }

    default CircuitPacketResult onActivated(CircuitRuntimeContext context, ServerPlayer player, SigilMatch match) {
        return CircuitPacketResult.pass();
    }

    default CircuitPacketResult onPacket(CircuitRuntimeContext context, ManaPacket packet, SigilMatch match, SigilPort entryPort) {
        ManaPacket output = packet.copy();

        ManaSignal signal = context.isOutputPort(entryPort)
                ? this.processReverse(new SigilContext(context.level(), match.originBlock(), match, true), packet.signal())
                : this.process(new SigilContext(context.level(), match.originBlock(), match, false), packet.signal());

        output.setSignal(signal);
        return CircuitPacketResult.forward(output, this.outputPorts(context, output, match, entryPort));
    }
}