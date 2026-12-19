package com.example.twitchmod;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.command.CommandSource;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.item.ItemStack;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.List;

/**
 * /twitchmod                          открыть панель
 * /twitchmod give <игроки> <уровень>  выдать награду этого уровня
 * /twitchmod kit <игроки> <уровень>   выдать все награды с 1 до этого уровня
 * /twitchmod setlevel <игроки> <ур.>  выставить уровень (награды придут при открытии панели)
 */
public final class Commands {
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("twitchmod")
                .executes(ctx -> {
                    Game.open(ctx.getSource().getPlayerOrThrow());
                    return 1;
                })
                .then(branch("give", false))
                .then(branch("kit", true))
                .then(CommandManager.literal("packs").requires(s -> s.hasPermissionLevel(2))
                        .executes(ctx -> {
                            ctx.getSource().sendFeedback(() -> Text.literal("Наборы: "
                                    + String.join(", ", Loot.packNames())), false);
                            return 1;
                        }))
                .then(CommandManager.literal("pack").requires(s -> s.hasPermissionLevel(2))
                        .then(CommandManager.argument("players", EntityArgumentType.players())
                                .then(CommandManager.argument("name", StringArgumentType.greedyString())
                                        .suggests((ctx, builder) -> CommandSource.suggestMatching(Loot.packNames(), builder))
                                        .executes(Commands::pack))))
                .then(CommandManager.literal("setlevel").requires(s -> s.hasPermissionLevel(2))
                        .then(CommandManager.argument("players", EntityArgumentType.players())
                                .then(CommandManager.argument("level", IntegerArgumentType.integer(1, Loot.MAX_LEVEL))
                                        .executes(Commands::setLevel)))));
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<ServerCommandSource> branch(String name, boolean kit) {
        return CommandManager.literal(name).requires(s -> s.hasPermissionLevel(2))
                .then(CommandManager.argument("players", EntityArgumentType.players())
                        .then(CommandManager.argument("level", IntegerArgumentType.integer(1, Loot.MAX_LEVEL))
                                .executes(ctx -> give(ctx, kit))));
    }

    private static int give(CommandContext<ServerCommandSource> ctx, boolean kit) throws CommandSyntaxException {
        int level = IntegerArgumentType.getInteger(ctx, "level");
        int count = 0;
        for (ServerPlayerEntity player : EntityArgumentType.getPlayers(ctx, "players")) {
            for (int l = kit ? 1 : level; l <= level; l++) {
                player.getInventory().offerOrDrop(Loot.reward(player, l));
            }
            count++;
        }
        int n = count;
        ctx.getSource().sendFeedback(() -> Text.literal((kit ? "Кит до уровня " : "Награда уровня ")
                + level + " выдана игрокам: " + n), true);
        return count;
    }

    private static int pack(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        String name = StringArgumentType.getString(ctx, "name");
        int count = 0;
        for (ServerPlayerEntity player : EntityArgumentType.getPlayers(ctx, "players")) {
            List<ItemStack> items = Loot.pack(player, name);
            if (items == null) {
                ctx.getSource().sendError(Text.literal("Нет такого набора. Список: /twitchmod packs"));
                return 0;
            }
            items.forEach(item -> player.getInventory().offerOrDrop(item));
            count++;
        }
        int n = count;
        ctx.getSource().sendFeedback(() -> Text.literal("Набор «" + name + "» выдан игрокам: " + n), true);
        return count;
    }

    private static int setLevel(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        int level = IntegerArgumentType.getInteger(ctx, "level");
        int count = 0;
        for (ServerPlayerEntity player : EntityArgumentType.getPlayers(ctx, "players")) {
            Game.setLevel(player, level);
            count++;
        }
        int n = count;
        ctx.getSource().sendFeedback(() -> Text.literal("Уровень " + level + " выставлен игрокам: " + n), true);
        return count;
    }
}
