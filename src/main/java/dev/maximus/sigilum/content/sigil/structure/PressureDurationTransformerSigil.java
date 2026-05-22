package dev.maximus.sigilum.content.sigil.structure;

import dev.maximus.sigilum.Sigilum;
import dev.maximus.sigilum.api.mana.ManaSignal;
import dev.maximus.sigilum.api.sigil.SigilBehaviour;
import dev.maximus.sigilum.api.sigil.SigilContext;
import dev.maximus.sigilum.world.circuit.GridHit;
import dev.maximus.sigilum.world.circuit.sigil.SigilMatch;
import dev.maximus.sigilum.world.circuit.sigil.SigilPattern;
import dev.maximus.sigilum.world.circuit.sigil.SigilRecognizer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;

import java.util.Optional;

public final class PressureDurationTransformerSigil implements SigilBehaviour {
    public static final ResourceLocation ID = Sigilum.id("pressure_duration_transformer");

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
                    "0010100",
                    "0110110",
                    "0001000",
                    "0110110",
                    "0010100",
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
        output.multiplyPressure(1.4D);
        output.multiplyFrequency(0.75D);
        output.multiplyAmount(0.95D);
        output.addInstability(0.12D);
        return output;
    }

    @Override
    public ManaSignal processReverse(SigilContext context, ManaSignal input) {
        ManaSignal output = input.copy();
        output.multiplyPressure(0.75D);
        output.multiplyFrequency(1.4D);
        output.multiplyAmount(0.95D);
        output.addInstability(0.12D);
        return output;
    }

    public static Optional<SigilMatch> findAt(ServerLevel level, BlockPos clickedBlock, GridHit clickedPixel) {
        return SigilRecognizer.findAt(level, clickedBlock, clickedPixel, PATTERN);
    }
}