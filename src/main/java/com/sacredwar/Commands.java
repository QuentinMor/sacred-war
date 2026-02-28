package com.sacredwar;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.server.players.NameAndId;

import java.util.function.Function;

public class Commands {

    public static void startWarCommand() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environnment) -> {
            dispatcher.register(net.minecraft.commands.Commands.literal("startwar").requires(source -> {
                if (source.getEntity() == null) return true;
                var playerGameProfile = source.getPlayer().getGameProfile();
                return source.getServer().getProfilePermissions(new NameAndId(playerGameProfile.id(), playerGameProfile.name())).hasPermission(Permissions.COMMANDS_ADMIN);
            }).executes(context -> {
                return Services.executeStartWar(context.getSource());
            }));
        });
    }

    public static void clearTeams() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environnment) -> {
            dispatcher.register(net.minecraft.commands.Commands.literal("clearteams").requires(source -> {
                if (source.getEntity() == null) return true;
                var playerGameProfile = source.getPlayer().getGameProfile();
                return source.getServer().getProfilePermissions(new NameAndId(playerGameProfile.id(), playerGameProfile.name())).hasPermission(Permissions.COMMANDS_ADMIN);
            }).executes(context -> {
                return Services.clearScoreBoard(context.getSource());
            }));
        });

    }
}
