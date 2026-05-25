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
    public static final ResourceLocation INPUT = Sigilum.id("redstone");
    public static final ResourceLocation OUTPUT = Sigilum.id("ash");
    public static final ResourceLocation MANA_FLUID = Sigilum.id("mana_conducting_fluid");

    private SigilRecognizer() {
    }

    public static Optional<SigilMatch> findAt(ServerLevel level, BlockPos clickedBlock, GridHit clickedPixel, SigilPattern pattern) {
        for (SigilRotation rotation : SigilRotation.values()) {
            Optional<SigilMatch> match = findAt(level, clickedBlock, clickedPixel, pattern, rotation);

            if (match.isPresent()) {
                return match;
            }
        }

        return Optional.empty();
    }

    private static Optional<SigilMatch> findAt(
            ServerLevel level,
            BlockPos clickedBlock,
            GridHit clickedPixel,
            SigilPattern pattern,
            SigilRotation rotation
    ) {
        for (int localY = 0; localY < pattern.height(); localY++) {
            for (int localX = 0; localX < pattern.width(); localX++) {
                if (!pattern.isActivationArea(localX, localY, rotation)) {
                    continue;
                }

                int topLeftX = clickedPixel.x() - localX;
                int topLeftY = clickedPixel.y() - localY;

                Optional<SigilMatch> match = tryMatch(level, clickedBlock, clickedPixel, pattern, rotation, topLeftX, topLeftY);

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
            SigilRotation rotation,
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

                if (pattern.isShell(x, y, rotation)) {
                    if (GOLD.equals(compound)) {
                        continue;
                    }

                    if (INPUT.equals(compound) || OUTPUT.equals(compound)) {
                        ports.add(new SigilPort(surfaceX, surfaceY, compound));
                        continue;
                    }

                    return Optional.empty();
                }

                if (pattern.isInterior(x, y, rotation) && !MANA_FLUID.equals(compound)) {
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
                rotation,
                ports
        ));
    }
}