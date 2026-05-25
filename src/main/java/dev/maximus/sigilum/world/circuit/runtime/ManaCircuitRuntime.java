package dev.maximus.sigilum.world.circuit.runtime;

import dev.maximus.sigilum.api.action.ActionContext;
import dev.maximus.sigilum.api.action.ActionResult;
import dev.maximus.sigilum.api.mana.ManaSignal;
import dev.maximus.sigilum.api.sigil.SigilContext;
import dev.maximus.sigilum.content.SigilumActions;
import dev.maximus.sigilum.content.sigil.functional.SizeChangeSigil;
import dev.maximus.sigilum.content.sigil.structure.MergerSigil;
import dev.maximus.sigilum.content.sigil.structure.SplitterSigil;
import dev.maximus.sigilum.world.block.entity.RunestonePlateBlockEntity;
import dev.maximus.sigilum.world.circuit.CarvedVoxelGrid;
import dev.maximus.sigilum.world.circuit.sigil.SigilMatch;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public final class ManaCircuitRuntime {
    private static final List<ManaPacket> PACKETS = new ArrayList<>();
    private static final List<ManaPacket> PENDING_PACKETS = new ArrayList<>();
    private static final Map<String, WaitingMerge> WAITING_MERGERS = new HashMap<>();

    private static final int GLOW_COLOR = 0xFF3DBDFF;

    private ManaCircuitRuntime() {
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            Iterator<ManaPacket> iterator = PACKETS.iterator();

            while (iterator.hasNext()) {
                ManaPacket packet = iterator.next();

                if (!packet.caster().isAlive()) {
                    iterator.remove();
                    continue;
                }

                ServerLevel level = packet.caster().serverLevel();

                if (tickPacket(level, packet)) {
                    iterator.remove();
                }
            }

            if (!PENDING_PACKETS.isEmpty()) {
                PACKETS.addAll(PENDING_PACKETS);
                PENDING_PACKETS.clear();
            }
        });
    }

    public static void spawn(ServerLevel level, ServerPlayer caster, CircuitNetwork network, ManaSignal signal) {
        lightSigil(level, network.node(network.intakeNodeId()).match(), GLOW_COLOR, 1.0D, 5);

        for (CircuitEdge edge : network.outgoingEdges(network.intakeNodeId())) {
            PENDING_PACKETS.add(new ManaPacket(caster, network, edge, signal.copy()));
        }
    }

    private static boolean tickPacket(ServerLevel level, ManaPacket packet) {
        packet.advance();
        lightCurrentPacketPixels(level, packet);

        if (!packet.hasReachedTarget()) {
            return false;
        }

        return processReachedNode(level, packet);
    }

    private static boolean processReachedNode(ServerLevel level, ManaPacket packet) {
        CircuitNode node = packet.network().node(packet.edge().toNodeId());

        lightSigil(level, node.match(), GLOW_COLOR, 1.0D, 5);

        if (node.id() == packet.network().intakeNodeId()) {
            return true;
        }

        if (SplitterSigil.ID.equals(node.behaviour().id())) {
            processSplitter(packet, node);
            return true;
        }

        if (MergerSigil.ID.equals(node.behaviour().id())) {
            processMerger(packet, node);
            return true;
        }

        SigilContext context = new SigilContext(level, node.match().originBlock(), node.match(), packet.edge().reversedAtTarget());

        ManaSignal output = packet.edge().reversedAtTarget()
                ? node.behaviour().processReverse(context, packet.signal())
                : node.behaviour().process(context, packet.signal());

        packet.setSignal(output);

        if (SizeChangeSigil.ID.equals(node.behaviour().id())) {
            applySizeAction(level, packet, node.match());
        }

        List<CircuitEdge> outgoing = packet.network().outgoingEdges(node.id());

        if (outgoing.isEmpty()) {
            return true;
        }

        packet.setEdge(outgoing.getFirst());

        for (int i = 1; i < outgoing.size(); i++) {
            PENDING_PACKETS.add(new ManaPacket(packet.caster(), packet.network(), outgoing.get(i), packet.signal().copy()));
        }

        return false;
    }

    private static void processSplitter(ManaPacket packet, CircuitNode node) {
        ManaSignal processed = node.behaviour().process(
                new SigilContext(packet.caster().serverLevel(), node.match().originBlock(), node.match(), packet.edge().reversedAtTarget()),
                packet.signal()
        );

        List<CircuitEdge> outgoing = packet.network().outgoingEdges(node.id());

        if (outgoing.isEmpty()) {
            return;
        }

        double divisor = outgoing.size();

        for (CircuitEdge edge : outgoing) {
            ManaSignal split = processed.copy();
            split.setPressure(split.pressure() / divisor);
            split.multiplyAmount(1.0D / divisor);
            PENDING_PACKETS.add(new ManaPacket(packet.caster(), packet.network(), edge, split));
        }
    }

    private static void processMerger(ManaPacket packet, CircuitNode node) {
        String key = mergerKey(packet, node);

        WaitingMerge waiting = WAITING_MERGERS.remove(key);

        if (waiting == null) {
            WAITING_MERGERS.put(key, new WaitingMerge(packet.caster(), packet.network(), node, packet.signal().copy()));
            packet.caster().displayClientMessage(Component.literal("Merger waiting for second packet."), true);
            return;
        }

        ManaSignal merged = mergeSignals(waiting.signal(), packet.signal());
        merged = node.behaviour().process(
                new SigilContext(packet.caster().serverLevel(), node.match().originBlock(), node.match(), packet.edge().reversedAtTarget()),
                merged
        );

        List<CircuitEdge> outgoing = packet.network().outgoingEdges(node.id());

        for (CircuitEdge edge : outgoing) {
            PENDING_PACKETS.add(new ManaPacket(packet.caster(), packet.network(), edge, merged.copy()));
        }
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

    private static String mergerKey(ManaPacket packet, CircuitNode node) {
        SigilMatch match = node.match();
        return packet.caster().serverLevel().dimension().location()
                + "|" + match.face()
                + "|" + match.originBlock()
                + "|" + match.topLeftX()
                + "|" + match.topLeftY();
    }

    private static void applySizeAction(ServerLevel level, ManaPacket packet, SigilMatch target) {
        ActionContext context = new ActionContext(
                level,
                target.originBlock(),
                packet.signal(),
                entitiesAbove(level, target),
                List.of()
        );

        ActionResult result = SigilumActions.SIZE_ENTITY.apply(context);
        packet.caster().displayClientMessage(Component.literal("Size sigil activated: " + result), true);
    }

    private static void lightCurrentPacketPixels(ServerLevel level, ManaPacket packet) {
        int index = (int) Math.floor(packet.progressPixels());

        for (int offset = -2; offset <= 2; offset++) {
            int glowIndex = index + offset;

            if (glowIndex < 0 || glowIndex >= packet.edge().path().size()) {
                continue;
            }

            SurfacePoint point = packet.edge().path().get(glowIndex);
            double strength = 1.0D - Math.abs(offset) / 3.0D;
            addGlow(level, packet, point, strength);
        }
    }

    private static void addGlow(ServerLevel level, ManaPacket packet, SurfacePoint point, double strength) {
        SigilMatch intake = packet.network().node(packet.network().intakeNodeId()).match();

        int blockOffsetX = Math.floorDiv(point.x(), CarvedVoxelGrid.SIZE);
        int blockOffsetY = Math.floorDiv(point.y(), CarvedVoxelGrid.SIZE);

        int localX = Math.floorMod(point.x(), CarvedVoxelGrid.SIZE);
        int localY = Math.floorMod(point.y(), CarvedVoxelGrid.SIZE);

        BlockEntity blockEntity = level.getBlockEntity(
                intake.originBlock()
                        .relative(xAxis(intake.face()), blockOffsetX)
                        .relative(yAxis(intake.face()), blockOffsetY)
        );

        if (blockEntity instanceof RunestonePlateBlockEntity plate) {
            plate.addManaGlow(intake.face(), localX, localY, GLOW_COLOR, strength, 8);
        }
    }

    private static void lightSigil(ServerLevel level, SigilMatch sigil, int color, double strength, int lifetimeTicks) {
        if (level.getBlockEntity(sigil.originBlock()) instanceof RunestonePlateBlockEntity plate) {
            plate.addSigilGlow(sigil, color, strength, lifetimeTicks);
        }
    }

    private static List<Entity> entitiesAbove(ServerLevel level, SigilMatch sigil) {
        double minX = sigil.originBlock().getX() + sigil.topLeftX() / 16.0D;
        double minZ = sigil.originBlock().getZ() + sigil.topLeftY() / 16.0D;

        double width = sigil.width() / 16.0D;
        double length = sigil.height() / 16.0D;
        double height = Math.max(width, length) + 2.0D;

        AABB box = new AABB(
                minX,
                sigil.originBlock().getY() + 0.01D,
                minZ,
                minX + width,
                sigil.originBlock().getY() + height,
                minZ + length
        );

        return level.getEntities((Entity) null, box, entity -> entity.isAlive() && !entity.isSpectator());
    }

    private static Direction xAxis(Direction face) {
        return switch (face) {
            case UP, DOWN, SOUTH -> Direction.EAST;
            case NORTH -> Direction.WEST;
            case EAST -> Direction.NORTH;
            case WEST -> Direction.SOUTH;
        };
    }

    private static Direction yAxis(Direction face) {
        return switch (face) {
            case UP -> Direction.SOUTH;
            case DOWN -> Direction.NORTH;
            case NORTH, SOUTH, EAST, WEST -> Direction.DOWN;
        };
    }

    private record WaitingMerge(
            ServerPlayer caster,
            CircuitNetwork network,
            CircuitNode node,
            ManaSignal signal
    ) {
    }
}