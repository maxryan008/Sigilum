package dev.maximus.sigilum.command;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import dev.maximus.sigilum.mana.PlayerManaData;
import dev.maximus.sigilum.mana.PlayerManaManager;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class SigilumCommands {
    private SigilumCommands() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(
                    Commands.literal("sigilum")
                            .then(Commands.literal("mana")
                                    .then(Commands.literal("get")
                                            .executes(context -> {
                                                ServerPlayer player = context.getSource().getPlayerOrException();
                                                PlayerManaData data = PlayerManaManager.get(player);

                                                context.getSource().sendSuccess(
                                                        () -> Component.literal("Mana: " + data.mana() + " / " + data.maxMana()),
                                                        false
                                                );

                                                return 1;
                                            })
                                    )
                                    .then(Commands.literal("set")
                                            .then(Commands.argument("amount", DoubleArgumentType.doubleArg(0.0D))
                                                    .executes(context -> {
                                                        ServerPlayer player = context.getSource().getPlayerOrException();
                                                        double amount = DoubleArgumentType.getDouble(context, "amount");

                                                        PlayerManaManager.get(player).setMana(amount);

                                                        context.getSource().sendSuccess(
                                                                () -> Component.literal("Set mana to " + amount),
                                                                false
                                                        );

                                                        return 1;
                                                    })
                                            )
                                    )
                                    .then(Commands.literal("reset")
                                            .executes(context -> {
                                                ServerPlayer player = context.getSource().getPlayerOrException();
                                                PlayerManaManager.get(player).resetMana();

                                                context.getSource().sendSuccess(
                                                        () -> Component.literal("Mana reset."),
                                                        false
                                                );

                                                return 1;
                                            })
                                    )
                            )
                            .then(Commands.literal("maxmana")
                                    .then(Commands.literal("get")
                                            .executes(context -> {
                                                ServerPlayer player = context.getSource().getPlayerOrException();
                                                PlayerManaData data = PlayerManaManager.get(player);

                                                context.getSource().sendSuccess(
                                                        () -> Component.literal("Max mana: " + data.maxMana()),
                                                        false
                                                );

                                                return 1;
                                            })
                                    )
                                    .then(Commands.literal("set")
                                            .then(Commands.argument("amount", DoubleArgumentType.doubleArg(0.0D))
                                                    .executes(context -> {
                                                        ServerPlayer player = context.getSource().getPlayerOrException();
                                                        double amount = DoubleArgumentType.getDouble(context, "amount");

                                                        PlayerManaManager.get(player).setMaxMana(amount);

                                                        context.getSource().sendSuccess(
                                                                () -> Component.literal("Set max mana to " + amount),
                                                                false
                                                        );

                                                        return 1;
                                                    })
                                            )
                                    )
                                    .then(Commands.literal("reset")
                                            .executes(context -> {
                                                ServerPlayer player = context.getSource().getPlayerOrException();
                                                PlayerManaManager.get(player).resetMaxMana();

                                                context.getSource().sendSuccess(
                                                        () -> Component.literal("Max mana reset."),
                                                        false
                                                );

                                                return 1;
                                            })
                                    )
                            )
                            .then(Commands.literal("manarate")
                                    .then(Commands.literal("get")
                                            .executes(context -> {
                                                ServerPlayer player = context.getSource().getPlayerOrException();
                                                PlayerManaData data = PlayerManaManager.get(player);

                                                context.getSource().sendSuccess(
                                                        () -> Component.literal("Mana regen: " + data.regenPerMinute() + " per minute"),
                                                        false
                                                );

                                                return 1;
                                            })
                                    )
                                    .then(Commands.literal("set")
                                            .then(Commands.argument("amount", DoubleArgumentType.doubleArg(0.0D))
                                                    .executes(context -> {
                                                        ServerPlayer player = context.getSource().getPlayerOrException();
                                                        double amount = DoubleArgumentType.getDouble(context, "amount");

                                                        PlayerManaManager.get(player).setRegenPerMinute(amount);

                                                        context.getSource().sendSuccess(
                                                                () -> Component.literal("Set mana regen to " + amount + " per minute"),
                                                                false
                                                        );

                                                        return 1;
                                                    })
                                            )
                                    )
                                    .then(Commands.literal("reset")
                                            .executes(context -> {
                                                ServerPlayer player = context.getSource().getPlayerOrException();
                                                PlayerManaManager.get(player).resetRegenPerMinute();

                                                context.getSource().sendSuccess(
                                                        () -> Component.literal("Mana regen reset."),
                                                        false
                                                );

                                                return 1;
                                            })
                                    )
                            )
            );
        });
    }
}