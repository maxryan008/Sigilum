package dev.maximus.sigilum.world.circuit.runtime;

import dev.maximus.sigilum.world.circuit.sigil.SigilPort;

import java.util.List;

public record CircuitPacketResult(
        boolean consumed,
        List<PacketOutput> outputs
) {
    public static CircuitPacketResult pass() {
        return new CircuitPacketResult(false, List.of());
    }

    public static CircuitPacketResult consume() {
        return new CircuitPacketResult(true, List.of());
    }

    public static CircuitPacketResult forward(ManaPacket packet, List<SigilPort> outputPorts) {
        return new CircuitPacketResult(false, outputPorts.stream()
                .map(port -> new PacketOutput(packet.copy(), port))
                .toList());
    }

    public static CircuitPacketResult outputs(List<PacketOutput> outputs) {
        return new CircuitPacketResult(false, outputs);
    }

    public record PacketOutput(ManaPacket packet, SigilPort outputPort) {
    }
}