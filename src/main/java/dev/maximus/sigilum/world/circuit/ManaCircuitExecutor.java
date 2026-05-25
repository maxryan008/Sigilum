package dev.maximus.sigilum.world.circuit;

import dev.maximus.sigilum.api.sigil.CircuitSigilBehaviour;
import dev.maximus.sigilum.world.circuit.runtime.CircuitPacketResult;
import dev.maximus.sigilum.world.circuit.runtime.CircuitRuntimeContext;
import dev.maximus.sigilum.world.circuit.runtime.ManaCircuitRuntime;
import dev.maximus.sigilum.world.circuit.sigil.SigilMatch;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public final class ManaCircuitExecutor {
    private ManaCircuitExecutor() {
    }

    public static boolean activate(ServerLevel level, ServerPlayer player, SigilMatch intake, CircuitSigilBehaviour behaviour) {
        CircuitRuntimeContext context = new CircuitRuntimeContext(level);
        CircuitPacketResult result = behaviour.onActivated(context, player, intake);

        for (CircuitPacketResult.PacketOutput output : result.outputs()) {
            ManaCircuitRuntime.emit(level, output.packet(), intake, output.outputPort(), intake);
        }

        return result.consumed() || !result.outputs().isEmpty();
    }
}