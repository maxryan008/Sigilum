package dev.maximus.sigilum.world.circuit;

import dev.maximus.sigilum.Sigilum;
import dev.maximus.sigilum.api.mana.ManaSignal;
import dev.maximus.sigilum.api.sigil.SigilContext;
import dev.maximus.sigilum.content.SigilumSigils;
import dev.maximus.sigilum.content.sigil.intake.ManaIntakeSigil;
import dev.maximus.sigilum.mana.PlayerManaManager;
import dev.maximus.sigilum.world.circuit.runtime.CircuitRoute;
import dev.maximus.sigilum.world.circuit.runtime.ManaCircuitRuntime;
import dev.maximus.sigilum.world.circuit.runtime.ManaPacket;
import dev.maximus.sigilum.world.circuit.sigil.SigilMatch;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

public final class ManaCircuitExecutor {
    private static final ResourceLocation INPUT = Sigilum.id("redstone");
    private static final ResourceLocation OUTPUT = Sigilum.id("ash");

    private ManaCircuitExecutor() {
    }

    public static boolean activate(ServerLevel level, ServerPlayer player, SigilMatch intake) {
        if (!hasPort(intake, OUTPUT)) {
            player.displayClientMessage(Component.literal("Mana intake has no output port."), true);
            return true;
        }

        if (!hasPort(intake, INPUT)) {
            player.displayClientMessage(Component.literal("Mana intake has no input port. Circuit is not closed."), true);
            return true;
        }

        Optional<CircuitRoute> route = SurfaceCircuitWalker.findSizeRoute(level, intake);

        if (route.isEmpty()) {
            player.displayClientMessage(Component.literal("No closed size-change circuit found."), true);
            return true;
        }

        if (!PlayerManaManager.consume(player, ManaIntakeSigil.MANA_DRAIN)) {
            player.displayClientMessage(Component.literal("Not enough mana."), true);
            return true;
        }

        ManaSignal signal = new ManaSignal(0.0D);
        signal = SigilumSigils.MANA_INTAKE.process(new SigilContext(level, intake.originBlock()), signal);

        ManaCircuitRuntime.spawn(new ManaPacket(player, route.get(), signal));

        player.displayClientMessage(Component.literal("Mana packet released."), true);
        return true;
    }

    private static boolean hasPort(SigilMatch match, ResourceLocation compound) {
        return match.ports().stream().anyMatch(port -> compound.equals(port.compound()));
    }
}