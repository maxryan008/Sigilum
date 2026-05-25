package dev.maximus.sigilum.world.circuit.runtime;

import dev.maximus.sigilum.api.sigil.CircuitSigilBehaviour;
import dev.maximus.sigilum.world.block.entity.RunestonePlateBlockEntity;
import dev.maximus.sigilum.world.circuit.CarvedVoxelGrid;
import dev.maximus.sigilum.world.circuit.CircuitPathSolver;
import dev.maximus.sigilum.world.circuit.sigil.SigilMatch;
import dev.maximus.sigilum.world.circuit.sigil.SigilPort;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

public final class ManaCircuitRuntime {
    private static final List<ActiveManaPacket> ACTIVE = new ArrayList<>();
    private static final List<ActiveManaPacket> PENDING = new ArrayList<>();
    private static final int GLOW_COLOR = 0xFF3DBDFF;

    private ManaCircuitRuntime() {
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            Iterator<ActiveManaPacket> iterator = ACTIVE.iterator();

            while (iterator.hasNext()) {
                ActiveManaPacket active = iterator.next();

                if (!active.packet().caster().isAlive()) {
                    iterator.remove();
                    continue;
                }

                if (tick(active.packet().caster().serverLevel(), active)) {
                    iterator.remove();
                }
            }

            if (!PENDING.isEmpty()) {
                ACTIVE.addAll(PENDING);
                PENDING.clear();
            }
        });
    }

    public static void emit(ServerLevel level, ManaPacket packet, SigilMatch source, SigilPort outputPort, SigilMatch circuitStart) {
        Optional<CircuitPath> path = CircuitPathSolver.findNextPath(level, source, outputPort, circuitStart);

        if (path.isEmpty()) {
            return;
        }

        lightSigil(level, source, GLOW_COLOR, 1.0D, 5);

        PENDING.add(new ActiveManaPacket(
                packet,
                source,
                outputPort,
                path.get().target(),
                path.get().targetInput(),
                path.get().pixels()
        ));
    }

    private static boolean tick(ServerLevel level, ActiveManaPacket active) {
        active.advance();
        lightCurrentPacketPixels(level, active);

        if (!active.reachedTarget()) {
            return false;
        }

        return deliver(level, active);
    }

    private static boolean deliver(ServerLevel level, ActiveManaPacket active) {
        CircuitRuntimeContext context = new CircuitRuntimeContext(level);
        Optional<CircuitSigilBehaviour> behaviour = context.behaviour(active.target());

        if (behaviour.isEmpty()) {
            return true;
        }

        lightSigil(level, active.target(), GLOW_COLOR, 1.0D, 5);

        CircuitPacketResult result = behaviour.get().onPacket(context, active.packet(), active.target(), active.targetInput());

        for (CircuitPacketResult.PacketOutput output : result.outputs()) {
            emit(level, output.packet(), active.target(), output.outputPort(), active.source());
        }

        return true;
    }

    private static void lightCurrentPacketPixels(ServerLevel level, ActiveManaPacket active) {
        int index = (int) Math.floor(active.progress());

        for (int offset = -2; offset <= 2; offset++) {
            int glowIndex = index + offset;

            if (glowIndex < 0 || glowIndex >= active.path().size()) {
                continue;
            }

            SurfacePoint point = active.path().get(glowIndex);
            double strength = 1.0D - Math.abs(offset) / 3.0D;

            addGlow(level, active.source(), point, strength);
        }
    }

    private static void addGlow(ServerLevel level, SigilMatch origin, SurfacePoint point, double strength) {
        int blockOffsetX = Math.floorDiv(point.x(), CarvedVoxelGrid.SIZE);
        int blockOffsetY = Math.floorDiv(point.y(), CarvedVoxelGrid.SIZE);

        int localX = Math.floorMod(point.x(), CarvedVoxelGrid.SIZE);
        int localY = Math.floorMod(point.y(), CarvedVoxelGrid.SIZE);

        BlockEntity blockEntity = level.getBlockEntity(
                origin.originBlock()
                        .relative(xAxis(origin.face()), blockOffsetX)
                        .relative(yAxis(origin.face()), blockOffsetY)
        );

        if (blockEntity instanceof RunestonePlateBlockEntity plate) {
            plate.addManaGlow(origin.face(), localX, localY, GLOW_COLOR, strength, 8);
        }
    }

    private static void lightSigil(ServerLevel level, SigilMatch sigil, int color, double strength, int lifetimeTicks) {
        if (level.getBlockEntity(sigil.originBlock()) instanceof RunestonePlateBlockEntity plate) {
            plate.addSigilGlow(sigil, color, strength, lifetimeTicks);
        }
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
}