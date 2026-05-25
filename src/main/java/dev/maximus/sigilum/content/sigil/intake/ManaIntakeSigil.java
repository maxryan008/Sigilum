package dev.maximus.sigilum.content.sigil.intake;

import dev.maximus.sigilum.Sigilum;
import dev.maximus.sigilum.api.mana.ManaSignal;
import dev.maximus.sigilum.api.sigil.CircuitSigilBehaviour;
import dev.maximus.sigilum.api.sigil.SigilContext;
import dev.maximus.sigilum.content.SigilumAspects;
import dev.maximus.sigilum.mana.PlayerManaManager;
import dev.maximus.sigilum.world.circuit.runtime.CircuitPacketResult;
import dev.maximus.sigilum.world.circuit.runtime.CircuitRuntimeContext;
import dev.maximus.sigilum.world.circuit.runtime.ManaPacket;
import dev.maximus.sigilum.world.circuit.sigil.SigilMatch;
import dev.maximus.sigilum.world.circuit.sigil.SigilPattern;
import dev.maximus.sigilum.world.circuit.sigil.SigilPort;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;

public final class ManaIntakeSigil implements CircuitSigilBehaviour {
    public static final ResourceLocation ID = Sigilum.id("mana_intake");
    public static final double MANA_DRAIN = 100.0D;

    public static final SigilPattern PATTERN = new SigilPattern(
            ID,
            9,
            9,
            new String[]{
                    "001111100",
                    "010000010",
                    "100000001",
                    "100000001",
                    "100000001",
                    "100000001",
                    "100000001",
                    "010000010",
                    "001111100"
            },
            new String[]{
                    "000000000",
                    "000010000",
                    "000010000",
                    "000010000",
                    "011111110",
                    "000010000",
                    "000010000",
                    "000010000",
                    "000000000"
            },
            new String[]{
                    "001111100",
                    "011111110",
                    "111111111",
                    "111111111",
                    "111111111",
                    "111111111",
                    "111111111",
                    "011111110",
                    "001111100"
            }
    );

    @Override
    public ResourceLocation id() {
        return ID;
    }

    @Override
    public SigilPattern pattern() {
        return PATTERN;
    }

    @Override
    public boolean isManaSource() {
        return true;
    }

    @Override
    public ManaSignal process(SigilContext context, ManaSignal input) {
        ManaSignal output = input.copy();
        output.addAspect(SigilumAspects.RAW_ID, MANA_DRAIN);
        output.setAmount(output.amount() + MANA_DRAIN);
        output.setPressure(output.pressure() + 0.25D);
        return output;
    }

    @Override
    public CircuitPacketResult onActivated(CircuitRuntimeContext context, ServerPlayer player, SigilMatch match) {
        if (!PlayerManaManager.consume(player, MANA_DRAIN)) {
            player.displayClientMessage(Component.literal("Not enough mana."), true);
            return CircuitPacketResult.consume();
        }

        ManaSignal signal = this.process(
                new SigilContext(context.level(), match.originBlock(), match, false),
                new ManaSignal(0.0D)
        );

        ManaPacket packet = new ManaPacket(player, signal);

        List<CircuitPacketResult.PacketOutput> outputs = new ArrayList<>();

        for (SigilPort port : match.ports()) {
            if (context.isOutputPort(port)) {
                outputs.add(new CircuitPacketResult.PacketOutput(packet.copy(), port));
            }
        }

        if (outputs.isEmpty()) {
            player.displayClientMessage(Component.literal("Mana intake has no output port."), true);
            return CircuitPacketResult.consume();
        }

        player.displayClientMessage(Component.literal("Mana packet released."), true);
        return CircuitPacketResult.outputs(outputs);
    }

    @Override
    public CircuitPacketResult onPacket(CircuitRuntimeContext context, ManaPacket packet, SigilMatch match, SigilPort entryPort) {
        return CircuitPacketResult.consume();
    }
}