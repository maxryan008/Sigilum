package dev.maximus.sigilum.content.sigil.functional;

import dev.maximus.sigilum.Sigilum;
import dev.maximus.sigilum.api.action.ActionContext;
import dev.maximus.sigilum.api.mana.ManaSignal;
import dev.maximus.sigilum.api.sigil.CircuitSigilBehaviour;
import dev.maximus.sigilum.api.sigil.SigilContext;
import dev.maximus.sigilum.content.SigilumActions;
import dev.maximus.sigilum.content.SigilumAspects;
import dev.maximus.sigilum.world.circuit.runtime.CircuitPacketResult;
import dev.maximus.sigilum.world.circuit.runtime.CircuitRuntimeContext;
import dev.maximus.sigilum.world.circuit.runtime.EntityTargeting;
import dev.maximus.sigilum.world.circuit.runtime.ManaPacket;
import dev.maximus.sigilum.world.circuit.sigil.SigilMatch;
import dev.maximus.sigilum.world.circuit.sigil.SigilPattern;
import dev.maximus.sigilum.world.circuit.sigil.SigilPort;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public final class SizeChangeSigil implements CircuitSigilBehaviour {
    public static final ResourceLocation ID = Sigilum.id("size_change");
    public static final double TARGET_SCALE = 0.2D;

    public static final SigilPattern PATTERN = new SigilPattern(
            ID,
            7,
            7,
            new String[]{
                    "1111111",
                    "1000001",
                    "1000001",
                    "1000001",
                    "1000001",
                    "1000001",
                    "1111111"
            },
            new String[]{
                    "0000000",
                    "0011100",
                    "0111110",
                    "0111110",
                    "0111110",
                    "0011100",
                    "0000000"
            },
            new String[]{
                    "1111111",
                    "1111111",
                    "1111111",
                    "1111111",
                    "1111111",
                    "1111111",
                    "1111111"
            }
    );

    @Override
    public ResourceLocation id() {
        return ID;
    }

    @Override
    public ManaSignal process(SigilContext context, ManaSignal input) {
        ManaSignal output = input.copy();

        double usable = Math.min(output.amount(), 300.0D);

        if (usable <= 0.0D) {
            output.addInstability(0.35D);
            return output;
        }

        output.addAspect(SigilumAspects.STRUCTURAL_ID, usable);
        output.addInstability(usable / 1000.0D);

        return output;
    }

    @Override
    public CircuitPacketResult onPacket(CircuitRuntimeContext context, ManaPacket packet, SigilMatch match, SigilPort entryPort) {
        ManaPacket processedPacket = packet.copy();

        ManaSignal processedSignal = this.process(
                new SigilContext(context.level(), match.originBlock(), match, context.isOutputPort(entryPort)),
                packet.signal()
        );

        processedPacket.setSignal(processedSignal);

        ActionContext actionContext = new ActionContext(
                context.level(),
                match.originBlock(),
                processedSignal,
                EntityTargeting.entitiesAbove(context.level(), match),
                List.of()
        );

        SigilumActions.SIZE_ENTITY.apply(actionContext);

        List<SigilPort> outputs = this.outputPorts(context, processedPacket, match, entryPort);

        if (outputs.isEmpty()) {
            return CircuitPacketResult.consume();
        }

        return CircuitPacketResult.forward(processedPacket, outputs);
    }

    @Override
    public SigilPattern pattern() {
        return PATTERN;
    }
}