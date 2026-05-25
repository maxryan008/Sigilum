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

public final class PressureInverterSigil implements CircuitSigilBehaviour {
    public static final ResourceLocation ID = Sigilum.id("pressure_inverter");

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
                    "0100010",
                    "0010100",
                    "0001000",
                    "0010100",
                    "0100010",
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
        output.invertPressure();
        output.addInstability(0.10D);
        return output;
    }

    @Override
    public SigilPattern pattern() {
        return PATTERN;
    }
}