package dev.maximus.sigilum.world.circuit.runtime;

import dev.maximus.sigilum.api.action.ActionContext;
import dev.maximus.sigilum.api.action.ActionResult;
import dev.maximus.sigilum.api.sigil.SigilContext;
import dev.maximus.sigilum.world.block.entity.RunestonePlateBlockEntity;
import dev.maximus.sigilum.world.circuit.CarvedVoxelGrid;
import dev.maximus.sigilum.world.circuit.sigil.SigilMatch;
import dev.maximus.sigilum.world.circuit.sigil.SurfacePixelReader;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class ManaCircuitRuntime {
    private static final List<ManaPacket> PACKETS = new ArrayList<>();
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
                tickPacket(level, packet);

                if (packet.progressPixels() >= packet.totalPathLength()) {
                    iterator.remove();
                }
            }
        });
    }

    public static void spawn(ManaPacket packet) {
        if (packet.caster().level() instanceof ServerLevel level) {
            lightSigil(level, packet.route().intake(), GLOW_COLOR, 1.0D, 5);
        }

        PACKETS.add(packet);
    }

    private static void tickPacket(ServerLevel level, ManaPacket packet) {
        packet.advance();
        processReachedSteps(level, packet);
        lightCurrentPacketPixels(level, packet);
    }

    private static void processReachedSteps(ServerLevel level, ManaPacket packet) {
        for (CircuitStep step : packet.route().steps()) {
            if (packet.hasProcessedStep(step.pathIndex())) {
                continue;
            }

            if (packet.progressPixels() < step.pathIndex()) {
                continue;
            }

            packet.markStepProcessed(step.pathIndex());
            lightSigil(level, step.match(), GLOW_COLOR, 1.0D, 5);

            SigilContext context = new SigilContext(level, step.match().originBlock(), step.match(), step.reversed());

            if (step.reversed()) {
                packet.setSignal(step.behaviour().processReverse(context, packet.signal()));
            } else {
                packet.setSignal(step.behaviour().process(context, packet.signal()));
            }

            if (step.terminal()) {
                applyTerminalSizeAction(level, packet, step.match());
            }
        }
    }

    private static void applyTerminalSizeAction(ServerLevel level, ManaPacket packet, SigilMatch target) {
        ActionContext context = new ActionContext(
                level,
                target.originBlock(),
                packet.signal(),
                entitiesAbove(level, target),
                List.of()
        );

        ActionResult result = dev.maximus.sigilum.content.SigilumActions.SIZE_ENTITY.apply(context);
        packet.caster().displayClientMessage(Component.literal("Size packet reached sigil: " + result), true);
    }

    private static void lightCurrentPacketPixels(ServerLevel level, ManaPacket packet) {
        int index = (int) Math.floor(packet.progressPixels());
        List<SurfacePoint> path = fullPath(packet);

        for (int offset = -2; offset <= 2; offset++) {
            int glowIndex = index + offset;

            if (glowIndex < 0 || glowIndex >= path.size()) {
                continue;
            }

            SurfacePoint point = path.get(glowIndex);
            double strength = 1.0D - Math.abs(offset) / 3.0D;

            addGlow(level, packet, point, strength);
        }
    }

    private static List<SurfacePoint> fullPath(ManaPacket packet) {
        List<SurfacePoint> path = new ArrayList<>(packet.route().intakeToTargetPath());
        path.addAll(packet.route().targetToIntakePath());
        return path;
    }

    private static void addGlow(ServerLevel level, ManaPacket packet, SurfacePoint point, double strength) {
        int blockOffsetX = Math.floorDiv(point.x(), CarvedVoxelGrid.SIZE);
        int blockOffsetY = Math.floorDiv(point.y(), CarvedVoxelGrid.SIZE);

        int localX = Math.floorMod(point.x(), CarvedVoxelGrid.SIZE);
        int localY = Math.floorMod(point.y(), CarvedVoxelGrid.SIZE);

        BlockEntity blockEntity = level.getBlockEntity(
                packet.route().intake()
                        .originBlock()
                        .relative(xAxis(packet.route().intake().face()), blockOffsetX)
                        .relative(yAxis(packet.route().intake().face()), blockOffsetY)
        );

        if (blockEntity instanceof RunestonePlateBlockEntity plate) {
            plate.addManaGlow(packet.route().intake().face(), localX, localY, GLOW_COLOR, strength, 8);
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
}