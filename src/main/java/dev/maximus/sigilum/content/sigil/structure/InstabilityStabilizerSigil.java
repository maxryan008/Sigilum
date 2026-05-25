package dev.maximus.sigilum.content.sigil.structure;

import dev.maximus.sigilum.Sigilum;
import dev.maximus.sigilum.api.mana.ManaSignal;
import dev.maximus.sigilum.api.sigil.CircuitSigilBehaviour;
import dev.maximus.sigilum.api.sigil.SigilContext;
import dev.maximus.sigilum.world.circuit.GridHit;
import dev.maximus.sigilum.world.circuit.sigil.SigilMatch;
import dev.maximus.sigilum.world.circuit.sigil.SigilPattern;
import dev.maximus.sigilum.world.circuit.sigil.SigilRecognizer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;

import java.util.Optional;

public final class InstabilityStabilizerSigil implements CircuitSigilBehaviour {
    public static final ResourceLocation ID = Sigilum.id("instability_stabilizer");

    public static final SigilPattern PATTERN = new SigilPattern(
            ID,
            16,
            16,
            new String[]{
                    "1111111111111111",
                    "1000000000000001",
                    "1000000000000001",
                    "1000000000000001",
                    "1000000000000001",
                    "1000000000000001",
                    "1000000000000001",
                    "1000000000000001",
                    "1000000000000001",
                    "1000000000000001",
                    "1000000000000001",
                    "1000000000000001",
                    "1000000000000001",
                    "1000000000000001",
                    "1000000000000001",
                    "1111111111111111"
            },
            new String[]{
                    "0000000000000000",
                    "0000001111000000",
                    "0000011001100000",
                    "0000110000110000",
                    "0001100000011000",
                    "0011000110001100",
                    "0110001111000110",
                    "0100011001100010",
                    "0100011001100010",
                    "0110001111000110",
                    "0011000110001100",
                    "0001100000011000",
                    "0000110000110000",
                    "0000011001100000",
                    "0000001111000000",
                    "0000000000000000"
            },
            new String[]{
                    "1111111111111111",
                    "1111111111111111",
                    "1111111111111111",
                    "1111111111111111",
                    "1111111111111111",
                    "1111111111111111",
                    "1111111111111111",
                    "1111111111111111",
                    "1111111111111111",
                    "1111111111111111",
                    "1111111111111111",
                    "1111111111111111",
                    "1111111111111111",
                    "1111111111111111",
                    "1111111111111111",
                    "1111111111111111"
            }
    );

    public static Optional<SigilMatch> findAt(ServerLevel level, BlockPos clickedBlock, GridHit clickedPixel) {
        return SigilRecognizer.findAt(level, clickedBlock, clickedPixel, PATTERN);
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }

    @Override
    public ManaSignal process(SigilContext context, ManaSignal input) {
        ManaSignal output = input.copy();

        output.multiplyPressure(0.90D);
        output.multiplyInstability(0.90D);
        output.multiplyAmount(0.98D);

        return output;
    }

    @Override
    public SigilPattern pattern() {
        return PATTERN;
    }
}