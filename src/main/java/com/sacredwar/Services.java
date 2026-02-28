package com.sacredwar;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Random;

import static com.sacredwar.SacredWar.*;

public class Services {

    public static int executeStartWar(CommandSourceStack source) {
        var server = source.getServer();
        Scoreboard scoreboard = server.getScoreboard();

        if (config.teams == null || config.teams.isEmpty()) {
            source.sendSystemMessage(Component.literal("Erreur : Aucune équipe défini dans le fichier de configuration"));
            return 0;
        }

        for (TeamDatas teamDatas : config.teams) {
            PlayerTeam team = scoreboard.getPlayerTeam(teamDatas.name);
            if (team == null) {
                team = scoreboard.addPlayerTeam(teamDatas.name);
            }

            if (teamDatas.playerNames != null) {
                for (String playerName : teamDatas.playerNames) {
                    scoreboard.addPlayerToTeam(playerName, team);
                    ServerPlayer onlinePlayer = server.getPlayerList().getPlayerByName(playerName);

                    if (onlinePlayer != null) {
                        onlinePlayer.sendSystemMessage(Component.literal("La guerre commence. Bonne chance !!"));
                    }
                }
            }
            int index = new Random().nextInt(team.getPlayers().size());
            String playerName = new ArrayList<>(team.getPlayers()).get(index);
            ServerPlayer player = server.getPlayerList().getPlayer(playerName);

            var itemTotem = createTeamTotem(team);
            var sacredStick = createSacredStick();

            totemTeams.put(team.getName(), itemTotem.getItem());

            player.getInventory().add(sacredStick);
            player.getInventory().add(itemTotem);
            player.sendSystemMessage(Component.literal("Vous êtes builder ! Posez le totem pour créer votre base. Vous pourrez aussi casser la bedrock avec le baton sacré"));

            ServerPlayer traitor = null;
            while (traitor == null) {
                int traitorIndex = new Random().nextInt(team.getPlayers().size());
                String traitorName = new ArrayList<>(team.getPlayers()).get(traitorIndex);
                if (traitorName != playerName) {
                    traitor = server.getPlayerList().getPlayer(playerName);
                    var traitorSacredStick = createSacredStick();
                    traitor.getInventory().add(traitorSacredStick);
                    traitor.sendSystemMessage(Component.literal("Vous êtes le traitre de votre équipe !! Vous devez aider les autres traitres à voler le totem et voler les autres totems."));
                    traitorsTeam.playerNames.add(traitorName);
                }
            }
        }
        return 1;
    }

    public static ItemStack createTeamTotem(PlayerTeam team) {
        Item itemTotem = BuiltInRegistries.ITEM.get(Identifier.parse("minecraft:dragon_head")).get().value();
        ItemStack totemStack = new ItemStack(itemTotem);
        totemStack.set(DataComponents.CUSTOM_NAME, Component.literal("Totem de l'équipe " + team.getName()));
        return totemStack;
    }

    public static ItemStack createSacredStick() {
        ItemStack sacredStick = new ItemStack(Items.STICK);

        sacredStick.set(DataComponents.CUSTOM_NAME, Component.literal("Baton sacré").withStyle(ChatFormatting.GOLD));
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("sacredStick", true);
        sacredStick.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        sacredStick.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        return sacredStick;
    }

    public static void loadTeamConfigFile() {
        Path configFolder = FabricLoader.getInstance().getConfigDir();
        Path configFile = configFolder.resolve("sacredwars_teams.json");

        try {
            if (Files.exists(configFile)) {
                Reader reader = Files.newBufferedReader(configFile);
                config = GSON.fromJson(reader, TeamConfiguration.class);
                reader.close();
            } else {
                throw new NoSuchFileException("No config team file found");
            }
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }


    public static int clearScoreBoard(CommandSourceStack source) {
        var server = source.getServer();
        Scoreboard scoreboard = server.getScoreboard();

        for (PlayerTeam team : scoreboard.getPlayerTeams()) {
            scoreboard.removePlayerTeam(team);
        }
        return 1;
    }
}
