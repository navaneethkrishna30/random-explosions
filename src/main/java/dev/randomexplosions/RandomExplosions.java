package dev.randomexplosions;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import dev.challengecore.Args;
import dev.challengecore.ChallengeCore;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/** Something explosive appears on players: three kinds, each on a timer or by a dice roll every second. */
public class RandomExplosions implements ModInitializer {
    private final List<Curse> curses = new ArrayList<>();

    @Override
    public void onInitialize() {
        for (Explosive explosive : Explosive.values()) {
            curses.add(new Curse(explosive, true));
            curses.add(new Curse(explosive, false));
        }
        ServerLifecycleEvents.SERVER_STARTED.register(server -> curses.forEach(Curse::restart));
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.tickRateManager().runsNormally()) curses.forEach(c -> c.tick(server)); // not during /tick freeze
        });
        CommandRegistrationCallback.EVENT.register((dispatcher, access, env) -> register(dispatcher));
    }

    private void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        var root = Commands.literal("explosions").executes(c -> status(c.getSource()));
        for (Explosive explosive : Explosive.values()) {
            var kind = op(explosive.id);
            for (Curse curse : curses) {
                if (curse.explosive != explosive) continue;
                kind.then(Commands.literal(curse.timer ? "timer" : "random")
                        .executes(c -> start(c.getSource(), curse))
                        .then(Commands.argument(curse.timer ? "seconds" : "one_in", Args.integer(1, 3600))
                                .executes(c -> set(c.getSource(), curse, value(c, curse), null))
                                .then(Commands.argument("players", Args.players()).executes(c ->
                                        set(c.getSource(), curse, value(c, curse), EntityArgument.getPlayers(c, "players"))))));
            }
            root.then(kind);
        }
        root.then(op("stop").executes(c -> stop(c.getSource(), null))
                .then(Commands.argument("players", Args.players()).executes(c ->
                        stop(c.getSource(), EntityArgument.getPlayers(c, "players")))));
        dispatcher.register(root);
    }

    private static int value(CommandContext<CommandSourceStack> context, Curse curse) {
        return IntegerArgumentType.getInteger(context, curse.timer ? "seconds" : "one_in");
    }

    private static LiteralArgumentBuilder<CommandSourceStack> op(String name) {
        return Commands.literal(name).requires(Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER)));
    }

    /** Turns it on for everyone. */
    private int start(CommandSourceStack source, Curse curse) {
        MinecraftServer server = source.getServer();
        return ChallengeCore.report(source, curse.challenge, curse.challenge.start(server), "is already on for everyone");
    }

    /**
     * Changes the setting, which all players of this curse share, and adds these players.
     * Without players it goes on for everyone if it is off, and keeps its players if it is on.
     */
    private int set(CommandSourceStack source, Curse curse, int value, Collection<ServerPlayer> players) {
        MinecraftServer server = source.getServer();
        boolean on = curse.challenge.isOn(server);
        if (players != null && on && curse.challenge.affected(server).equals("everyone")) {
            source.sendFailure(Component.literal(curse.challenge.name + " is on for everyone. Stop it first."));
            return 0;
        }
        curse.challenge.setValue(server, value);
        curse.restart();
        if (players == null && !on) return start(source, curse);
        if (players != null) curse.challenge.start(server, players);
        return ChallengeCore.report(source, curse.challenge, true, "");
    }

    /** Stops everything, or only frees these players. */
    private int stop(CommandSourceStack source, Collection<ServerPlayer> players) {
        MinecraftServer server = source.getServer();
        int count = 0;
        for (Curse curse : curses) {
            boolean changed = players == null ? curse.challenge.stop(server) : curse.challenge.stop(server, players);
            if (changed) count += ChallengeCore.report(source, curse.challenge, true, "");
        }
        if (count == 0) source.sendFailure(Component.literal(players == null ? "No explosions are on." : "They have no explosions."));
        return count;
    }

    private int status(CommandSourceStack source) {
        MinecraftServer server = source.getServer();
        MutableComponent out = Component.literal("Random Explosions").withStyle(ChatFormatting.GOLD);
        for (Curse curse : curses) {
            boolean on = curse.challenge.isOn(server), paused = curse.challenge.isPaused(server);
            out.append(Component.literal("\n" + curse.challenge.name + " (" + curse.challenge.settingText(server) + "): ").withStyle(ChatFormatting.WHITE))
                    .append(Component.literal(!on ? "off" : (paused ? "paused, " : "on, ") + curse.challenge.affected(server))
                            .withStyle(!on ? ChatFormatting.GRAY : paused ? ChatFormatting.YELLOW : ChatFormatting.GREEN));
        }
        source.sendSuccess(() -> out, false);
        return 1;
    }
}
