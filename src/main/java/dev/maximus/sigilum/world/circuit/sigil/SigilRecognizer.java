package dev.maximus.sigilum.world.circuit.sigil;

import dev.maximus.sigilum.Sigilum;
import dev.maximus.sigilum.world.circuit.GridHit;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class SigilRecognizer {
    public static final ResourceLocation GOLD = Sigilum.id("gold");
    public static final ResourceLocation REDSTONE_INPUT = Sigilum.id("redstone");
    public static final ResourceLocation ASH_OUTPUT = Sigilum.id("ash");
    public static final ResourceLocation MANA_FLUID = Sigilum.id("mana_conducting_fluid");

    private SigilRecognizer() {
    }

    public static Optional<SigilMatch> findAt(ServerLevel level, BlockPos clickedBlock, GridHit clickedPixel, SigilPattern pattern) {
        for (int localY = 0; localY < pattern.height(); localY++) {
            for (int localX = 0; localX < pattern.width(); localX++) {
                if (!pattern.isActivationArea(localX, localY)) {
                    continue;
                }

                int topLeftX = clickedPixel.x() - localX;
                int topLeftY = clickedPixel.y() - localY;

                Optional<SigilMatch> match = tryMatch(level, clickedBlock, clickedPixel, pattern, topLeftX, topLeftY);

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
            SigilPattern pattern,
            int topLeftX,
            int topLeftY
    ) {
        SurfacePixelReader reader = new SurfacePixelReader(level, clickedPixel.face(), clickedBlock);
        List<SigilPort> ports = new ArrayList<>();

        for (int y = 0; y < pattern.height(); y++) {
            for (int x = 0; x < pattern.width(); x++) {
                int surfaceX = topLeftX + x;
                int surfaceY = topLeftY + y;
                ResourceLocation compound = reader.compoundAt(surfaceX, surfaceY);

                if (pattern.isShell(x, y)) {
                    if (GOLD.equals(compound)) {
                        continue;
                    }

                    if (REDSTONE_INPUT.equals(compound) || ASH_OUTPUT.equals(compound)) {
                        ports.add(new SigilPort(surfaceX, surfaceY, compound));
                        continue;
                    }

                    return Optional.empty();
                }

                if (pattern.isInterior(x, y) && !MANA_FLUID.equals(compound)) {
                    return Optional.empty();
                }
            }
        }

        return Optional.of(new SigilMatch(
                pattern.id(),
                clickedBlock,
                clickedPixel.face(),
                topLeftX,
                topLeftY,
                pattern.width(),
                pattern.height(),
                ports
        ));
    }
}