package dev.maximus.sigilum.content.sigil.intake;

import dev.maximus.sigilum.Sigilum;
import dev.maximus.sigilum.api.mana.ManaSignal;
import dev.maximus.sigilum.api.sigil.SigilBehaviour;
import dev.maximus.sigilum.api.sigil.SigilContext;
import dev.maximus.sigilum.content.SigilumAspects;
import dev.maximus.sigilum.world.circuit.GridHit;
import dev.maximus.sigilum.world.circuit.sigil.SigilMatch;
import dev.maximus.sigilum.world.circuit.sigil.SigilPattern;
import dev.maximus.sigilum.world.circuit.sigil.SigilRecognizer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;

import java.util.Optional;

public final class ManaIntakeSigil implements SigilBehaviour {
    public static final ResourceLocation ID = Sigilum.id("mana_intake");
    public static final double MANA_DRAIN = 100.0D;

    public static final SigilPattern PATTERN = new SigilPattern(
            ID,
            9,
            9,
            new String[]{
                    "001111100",
                    "010000010",
                    "100000001",
                    "100000001",
                    "100000001",
                    "100000001",
                    "100000001",
                    "010000010",
                    "001111100"
            },
            new String[]{
                    "000000000",
                    "000010000",
                    "000010000",
                    "000010000",
                    "011111110",
                    "000010000",
                    "000010000",
                    "000010000",
                    "000000000"
            },
            new String[]{
                    "001111100",
                    "011111110",
                    "111111111",
                    "111111111",
                    "111111111",
                    "111111111",
                    "111111111",
                    "011111110",
                    "001111100"
            }
    );

    @Override
    public ResourceLocation id() {
        return ID;
    }

    @Override
    public ManaSignal process(SigilContext context, ManaSignal input) {
        ManaSignal output = input.copy();
        output.addAspect(SigilumAspects.RAW_ID, MANA_DRAIN);
        output.setAmount(output.amount() + MANA_DRAIN);
        output.setPressure(output.pressure() + 0.25D);
        return output;
    }

    public static Optional<SigilMatch> findAt(ServerLevel level, BlockPos clickedBlock, GridHit clickedPixel) {
        return SigilRecognizer.findAt(level, clickedBlock, clickedPixel, PATTERN);
    }
}