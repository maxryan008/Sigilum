package dev.maximus.sigilum.world.circuit.sigil;

import dev.maximus.sigilum.Sigilum;
import dev.maximus.sigilum.world.circuit.GridHit;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class ManaIntakeSigil {
    public static final int SIZE = 9;
    public static final int RADIUS = 4;
    public static final double MANA_DRAIN = 100.0D;

    public static final ResourceLocation GOLD = Sigilum.id("gold");
    public static final ResourceLocation REDSTONE_INPUT = Sigilum.id("redstone");
    public static final ResourceLocation ASH_OUTPUT = Sigilum.id("ash");
    public static final ResourceLocation MANA_FLUID = Sigilum.id("mana_conducting_fluid");

    private static final String[] SHELL = {
            "001111100",
            "010000010",
            "100000001",
            "100000001",
            "100000001",
            "100000001",
            "100000001",
            "010000010",
            "001111100"
    };

    private static final String[] INTERIOR = {
            "000010000",
            "000010000",
            "000010000",
            "000010000",
            "111111111",
            "000010000",
            "000010000",
            "000010000",
            "000010000"
    };

    private ManaIntakeSigil() {
    }

    public static Optional<SigilMatch> findAt(ServerLevel level, BlockPos clickedBlock, GridHit clickedPixel) {
        for (int localY = 0; localY < SIZE; localY++) {
            for (int localX = 0; localX < SIZE; localX++) {
                if (!insideOuterPerimeter(localX, localY)) {
                    continue;
                }

                int topLeftX = clickedPixel.x() - localX;
                int topLeftY = clickedPixel.y() - localY;

                Optional<SigilMatch> match = tryMatch(level, clickedBlock, clickedPixel, topLeftX, topLeftY);

                if (match.isPresent()) {
                    return match;
                }
            }
        }

        return Optional.empty();
    }

    private static Optional<SigilMatch> tryMatch(
            ServerLevel level,
            BlockPos clickedBlock,
            GridHit clickedPixel,
            int topLeftX,
            int topLeftY
    ) {
        SurfacePixelReader reader = new SurfacePixelReader(level, clickedPixel.face(), clickedBlock);
        List<SigilPort> ports = new ArrayList<>();

        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                int surfaceX = topLeftX + x;
                int surfaceY = topLeftY + y;

                ResourceLocation compound = reader.compoundAt(surfaceX, surfaceY);

                if (isOuterShell(x, y)) {
                    if (GOLD.equals(compound)) {
                        continue;
                    }

                    if (REDSTONE_INPUT.equals(compound) || ASH_OUTPUT.equals(compound)) {
                        ports.add(new SigilPort(surfaceX, surfaceY, compound));
                        continue;
                    }

                    return Optional.empty();
                }

                if (isInteriorPattern(x, y)) {
                    if (!MANA_FLUID.equals(compound)) {
                        return Optional.empty();
                    }
                }
            }
        }

        return Optional.of(new SigilMatch(clickedBlock, clickedPixel.face(), topLeftX, topLeftY, ports));
    }

    private static boolean insideOuterPerimeter(int x, int y) {
        int dx = x - RADIUS;
        int dy = y - RADIUS;
        return dx * dx + dy * dy <= RADIUS * RADIUS;
    }

    private static boolean isOuterShell(int x, int y) {
        return SHELL[y].charAt(x) == '1';
    }

    private static boolean isInteriorPattern(int x, int y) {
        return INTERIOR[y].charAt(x) == '1';
    }
}