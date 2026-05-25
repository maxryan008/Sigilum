package dev.maximus.sigilum.content.sigil.structure;

import dev.maximus.sigilum.Sigilum;
import dev.maximus.sigilum.api.mana.ManaSignal;
import dev.maximus.sigilum.api.sigil.CircuitSigilBehaviour;
import dev.maximus.sigilum.api.sigil.SigilContext;
import dev.maximus.sigilum.world.circuit.runtime.CircuitPacketResult;
import dev.maximus.sigilum.world.circuit.runtime.CircuitRuntimeContext;
import dev.maximus.sigilum.world.circuit.runtime.ManaPacket;
import dev.maximus.sigilum.world.circuit.sigil.SigilMatch;
import dev.maximus.sigilum.world.circuit.sigil.SigilPattern;
import dev.maximus.sigilum.world.circuit.sigil.SigilPort;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class SplitMergeSigil implements CircuitSigilBehaviour {
    public static final ResourceLocation ID = Sigilum.id("split_merge");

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
                    "0001000",
                    "0001000",
                    "0011100",
                    "0111110",
                    "0011100",
                    "0100010",
                    "1000001"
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

    private static final Map<String, ManaPacket> WAITING = new HashMap<>();

    @Override
    public ResourceLocation id() {
        return ID;
    }

    @Override
    public SigilPattern pattern() {
        return PATTERN;
    }

    @Override
    public boolean isValidMatch(CircuitRuntimeContext context, SigilMatch match) {
        return this.isSplitter(context, match) || this.isMerger(context, match);
    }

    @Override
    public boolean canReceivePacket(CircuitRuntimeContext context, ManaPacket packet, SigilMatch match, SigilPort entryPort) {
        if (!this.isValidMatch(context, match)) {
            return false;
        }

        return context.isInputPort(entryPort);
    }

    @Override
    public List<SigilPort> outputPorts(CircuitRuntimeContext context, ManaPacket packet, SigilMatch match, SigilPort entryPort) {
        return outputs(context, match);
    }

    @Override
    public CircuitPacketResult onPacket(CircuitRuntimeContext context, ManaPacket packet, SigilMatch match, SigilPort entryPort) {
        if (this.isSplitter(context, match)) {
            return this.split(context, packet, match, entryPort);
        }

        if (this.isMerger(context, match)) {
            return this.merge(context, packet, match, entryPort);
        }

        return CircuitPacketResult.consume();
    }

    @Override
    public ManaSignal process(SigilContext context, ManaSignal input) {
        ManaSignal output = input.copy();
        output.addInstability(0.05D);
        return output;
    }

    private CircuitPacketResult split(CircuitRuntimeContext context, ManaPacket packet, SigilMatch match, SigilPort entryPort) {
        ManaSignal processed = this.process(
                new SigilContext(context.level(), match.originBlock(), match, false),
                packet.signal()
        );

        List<SigilPort> outputs = outputs(context, match);

        if (outputs.size() != 2) {
            return CircuitPacketResult.consume();
        }

        List<CircuitPacketResult.PacketOutput> packetOutputs = new ArrayList<>();

        for (SigilPort outputPort : outputs) {
            ManaPacket split = packet.copy();
            ManaSignal splitSignal = processed.copy();

            splitSignal.setPressure(splitSignal.pressure() / 2.0D);
            splitSignal.multiplyAmount(0.5D);

            split.setSignal(splitSignal);
            packetOutputs.add(new CircuitPacketResult.PacketOutput(split, outputPort));
        }

        return CircuitPacketResult.outputs(packetOutputs);
    }

    private CircuitPacketResult merge(CircuitRuntimeContext context, ManaPacket packet, SigilMatch match, SigilPort entryPort) {
        String key = key(context, match);
        ManaPacket waiting = WAITING.remove(key);

        if (waiting == null) {
            WAITING.put(key, packet.copy());
            return CircuitPacketResult.consume();
        }

        ManaSignal merged = mergeSignals(waiting.signal(), packet.signal());
        merged = this.process(new SigilContext(context.level(), match.originBlock(), match, false), merged);

        ManaPacket output = packet.copy();
        output.setSignal(merged);

        List<SigilPort> outputs = outputs(context, match);

        if (outputs.size() != 1) {
            return CircuitPacketResult.consume();
        }

        return CircuitPacketResult.outputs(List.of(new CircuitPacketResult.PacketOutput(output, outputs.getFirst())));
    }

    private static ManaSignal mergeSignals(ManaSignal first, ManaSignal second) {
        ManaSignal merged = new ManaSignal(first.amount() + second.amount());

        merged.setPressure(first.pressure() + second.pressure());
        merged.setFrequency((first.frequency() + second.frequency()) * 0.5D);
        merged.setSpeedPixelsPerTick(Math.min(first.speedPixelsPerTick(), second.speedPixelsPerTick()));
        merged.addInstability(first.instability() + second.instability() + 0.08D);

        first.aspects().forEach(merged::addAspect);
        second.aspects().forEach(merged::addAspect);

        return merged;
    }

    private boolean isSplitter(CircuitRuntimeContext context, SigilMatch match) {
        return inputs(context, match).size() == 1 && outputs(context, match).size() == 2;
    }

    private boolean isMerger(CircuitRuntimeContext context, SigilMatch match) {
        return inputs(context, match).size() == 2 && outputs(context, match).size() == 1;
    }

    private static List<SigilPort> inputs(CircuitRuntimeContext context, SigilMatch match) {
        List<SigilPort> result = new ArrayList<>();

        for (SigilPort port : match.ports()) {
            if (context.isInputPort(port)) {
                result.add(port);
            }
        }

        return result;
    }

    private static List<SigilPort> outputs(CircuitRuntimeContext context, SigilMatch match) {
        List<SigilPort> result = new ArrayList<>();

        for (SigilPort port : match.ports()) {
            if (context.isOutputPort(port)) {
                result.add(port);
            }
        }

        return result;
    }

    private static String key(CircuitRuntimeContext context, SigilMatch match) {
        return context.level().dimension().location()
                + "|" + match.sigilId()
                + "|" + match.face()
                + "|" + match.originBlock()
                + "|" + match.topLeftX()
                + "|" + match.topLeftY();
    }
}