package com.somnathgiri.lifeseriesmod.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.somnathgiri.lifeseriesmod.powerup.PlayerPowerUpData;
import com.somnathgiri.lifeseriesmod.powerup.PowerUp;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Collection;
import java.util.Collections;

/**
 * Extensible command system for managing player power-ups and cooldowns.
 *
 * Usage:
 *   /powerup set <id> [targets]
 *   /powerup give <id> [targets]
 *   /powerup random [targets]
 *   /powerup clear [targets]
 *   /powerup reset [targets]
 *   /powerup ready [targets]
 *   /powerup cooldown reset [targets]
 *   /powerup list
 *   /powerup info [target]
 */
public class PowerUpCommands {

    private static final SuggestionProvider<CommandSourceStack> POWERUP_SUGGESTIONS =
            (context, builder) -> SharedSuggestionProvider.suggest(PowerUp.allIds(), builder);

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        register(event.getDispatcher());
    }

    private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("powerup")
                // /powerup list
                .then(Commands.literal("list")
                        .executes(PowerUpCommands::listPowerUps))

                // /powerup info [target]
                .then(Commands.literal("info")
                        .executes(ctx -> infoPowerUp(ctx, ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("target", EntityArgument.player())
                                .requires(src -> src.hasPermission(2))
                                .executes(ctx -> infoPowerUp(ctx, EntityArgument.getPlayer(ctx, "target")))))

                // /powerup set <powerup> [targets]
                .then(Commands.literal("set")
                        .requires(src -> src.hasPermission(2))
                        .then(Commands.argument("powerup", StringArgumentType.word())
                                .suggests(POWERUP_SUGGESTIONS)
                                .executes(ctx -> setPowerUp(ctx,
                                        StringArgumentType.getString(ctx, "powerup"),
                                        Collections.singleton(ctx.getSource().getPlayerOrException())))
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .executes(ctx -> setPowerUp(ctx,
                                                StringArgumentType.getString(ctx, "powerup"),
                                                EntityArgument.getPlayers(ctx, "targets"))))))

                // /powerup give <powerup> [targets] (alias for set)
                .then(Commands.literal("give")
                        .requires(src -> src.hasPermission(2))
                        .then(Commands.argument("powerup", StringArgumentType.word())
                                .suggests(POWERUP_SUGGESTIONS)
                                .executes(ctx -> setPowerUp(ctx,
                                        StringArgumentType.getString(ctx, "powerup"),
                                        Collections.singleton(ctx.getSource().getPlayerOrException())))
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .executes(ctx -> setPowerUp(ctx,
                                                StringArgumentType.getString(ctx, "powerup"),
                                                EntityArgument.getPlayers(ctx, "targets"))))))

                // /powerup random [targets]
                .then(Commands.literal("random")
                        .requires(src -> src.hasPermission(2))
                        .executes(ctx -> randomPowerUp(ctx,
                                Collections.singleton(ctx.getSource().getPlayerOrException())))
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(ctx -> randomPowerUp(ctx,
                                        EntityArgument.getPlayers(ctx, "targets")))))

                // /powerup clear [targets]
                .then(Commands.literal("clear")
                        .requires(src -> src.hasPermission(2))
                        .executes(ctx -> clearPowerUp(ctx,
                                Collections.singleton(ctx.getSource().getPlayerOrException())))
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(ctx -> clearPowerUp(ctx,
                                        EntityArgument.getPlayers(ctx, "targets")))))

                // /powerup reset [targets]
                .then(Commands.literal("reset")
                        .requires(src -> src.hasPermission(2))
                        .executes(ctx -> resetCooldown(ctx,
                                Collections.singleton(ctx.getSource().getPlayerOrException())))
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(ctx -> resetCooldown(ctx,
                                        EntityArgument.getPlayers(ctx, "targets")))))

                // /powerup ready [targets] (alias for reset)
                .then(Commands.literal("ready")
                        .requires(src -> src.hasPermission(2))
                        .executes(ctx -> resetCooldown(ctx,
                                Collections.singleton(ctx.getSource().getPlayerOrException())))
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(ctx -> resetCooldown(ctx,
                                        EntityArgument.getPlayers(ctx, "targets")))))

                // /powerup cooldown reset [targets]
                .then(Commands.literal("cooldown")
                        .requires(src -> src.hasPermission(2))
                        .then(Commands.literal("reset")
                                .executes(ctx -> resetCooldown(ctx,
                                        Collections.singleton(ctx.getSource().getPlayerOrException())))
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .executes(ctx -> resetCooldown(ctx,
                                                EntityArgument.getPlayers(ctx, "targets"))))))
        );
    }

    private static int listPowerUps(CommandContext<CommandSourceStack> ctx) {
        String ids = String.join(", ", PowerUp.allIds());
        ctx.getSource().sendSuccess(
                () -> Component.literal("Available power-ups: ").withStyle(ChatFormatting.GRAY)
                        .append(Component.literal(ids).withStyle(ChatFormatting.LIGHT_PURPLE)),
                false
        );
        return PowerUp.values().length;
    }

    private static int infoPowerUp(CommandContext<CommandSourceStack> ctx, ServerPlayer target) {
        PowerUp current = PlayerPowerUpData.getPowerUp(target);
        if (current == null) {
            ctx.getSource().sendSuccess(
                    () -> Component.literal(target.getName().getString() + " has no power-up assigned.")
                            .withStyle(ChatFormatting.YELLOW),
                    false
            );
            return 0;
        }
        int cooldown = PlayerPowerUpData.getCooldownTicks(target);
        String status = cooldown <= 0
                ? "READY"
                : ((int) Math.ceil(cooldown / 20.0)) + "s cooldown";
        ChatFormatting statusColor = cooldown <= 0 ? ChatFormatting.GREEN : ChatFormatting.RED;

        ctx.getSource().sendSuccess(
                () -> Component.literal(target.getName().getString() + ": ").withStyle(ChatFormatting.GRAY)
                        .append(Component.literal(current.getDisplayName()).withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD))
                        .append(Component.literal(" [" + status + "]").withStyle(statusColor)),
                false
        );
        return 1;
    }

    private static int setPowerUp(CommandContext<CommandSourceStack> ctx, String id, Collection<ServerPlayer> targets) {
        PowerUp powerUp = PowerUp.byId(id);
        if (powerUp == null) {
            ctx.getSource().sendFailure(
                    Component.literal("Unknown power-up '" + id + "'. Available: " + String.join(", ", PowerUp.allIds()))
            );
            return 0;
        }

        for (ServerPlayer target : targets) {
            PlayerPowerUpData.setPowerUp(target, powerUp);
            target.sendSystemMessage(
                    Component.literal("Power-up set to: ").withStyle(ChatFormatting.GRAY)
                            .append(Component.literal(powerUp.getDisplayName()).withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD))
                            .append(Component.literal(" (Press C to use)").withStyle(ChatFormatting.YELLOW))
            );
        }

        int count = targets.size();
        ctx.getSource().sendSuccess(
                () -> Component.literal("Set power-up ")
                        .append(Component.literal(powerUp.getDisplayName()).withStyle(ChatFormatting.LIGHT_PURPLE))
                        .append(" for " + count + (count == 1 ? " player." : " players.")),
                true
        );
        return count;
    }

    private static int randomPowerUp(CommandContext<CommandSourceStack> ctx, Collection<ServerPlayer> targets) {
        for (ServerPlayer target : targets) {
            PowerUp chosen = PowerUp.random();
            PlayerPowerUpData.setPowerUp(target, chosen);
            target.sendSystemMessage(
                    Component.literal("Random power-up: ").withStyle(ChatFormatting.GRAY)
                            .append(Component.literal(chosen.getDisplayName()).withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD))
                            .append(Component.literal(" (Press C to use)").withStyle(ChatFormatting.YELLOW))
            );
        }
        int count = targets.size();
        ctx.getSource().sendSuccess(
                () -> Component.literal("Assigned random power-up to " + count + (count == 1 ? " player." : " players.")),
                true
        );
        return count;
    }

    private static int clearPowerUp(CommandContext<CommandSourceStack> ctx, Collection<ServerPlayer> targets) {
        for (ServerPlayer target : targets) {
            PlayerPowerUpData.setPowerUp(target, null);
        }
        int count = targets.size();
        ctx.getSource().sendSuccess(
                () -> Component.literal("Cleared power-up for " + count + (count == 1 ? " player." : " players.")),
                true
        );
        return count;
    }

    private static int resetCooldown(CommandContext<CommandSourceStack> ctx, Collection<ServerPlayer> targets) {
        for (ServerPlayer target : targets) {
            PlayerPowerUpData.resetCooldown(target);
            target.displayClientMessage(
                    Component.literal("Power-up cooldown reset! Ready!").withStyle(ChatFormatting.GREEN),
                    true
            );
        }
        int count = targets.size();
        ctx.getSource().sendSuccess(
                () -> Component.literal("Reset cooldown for " + count + (count == 1 ? " player." : " players.")),
                true
        );
        return count;
    }
}
