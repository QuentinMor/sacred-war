package com.sacredwar;

import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

import java.util.Optional;

import static com.sacredwar.SacredWar.config;

public class Events {

    public static void canBreakBedRock() {
        AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) -> {
            if (world.isClientSide()) {
                return InteractionResult.PASS;
            }

            ItemStack itemInHand = player.getMainHandItem();
            CustomData customData = itemInHand.get(DataComponents.CUSTOM_DATA);
            boolean hasSacredStick = customData != null && customData.copyTag().contains("sacredStick");

            if (hasSacredStick && world.getBlockState(pos).is(Blocks.BEDROCK)) {
                world.destroyBlock(pos, true);
                return InteractionResult.SUCCESS;
            }

            return InteractionResult.PASS;
        });
    }

    public static void canBreakTotem() {
        PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, blockEntity) -> {
            if (level.isClientSide()) {
                return false;
            }

            ServerPlayer serverPlayer = (ServerPlayer) player;

            Scoreboard scoreboard = level.getServer().getScoreboard();
            PlayerTeam playerTeam = scoreboard.getPlayersTeam(serverPlayer.getScoreboardName());
            Optional<TeamDatas> team = config.getTeamByTeamName(playerTeam.getName());
            if (team.isPresent()) {
                BlockPos totemPos = team.get().basePosition;
                if (totemPos != null && totemPos.equals(pos)) {
                    serverPlayer.sendSystemMessage(Component.literal("Tu ne peux pas casser le totem de ta propre équipe."));
                    return false;
                } else if (config.totemPositions.contains(pos)){
                    TeamDatas teamDatas = config.getTeamByTotemPosition(pos).orElse(null);
                    if (teamDatas == null) {
                        return true;
                    }
                    serverPlayer.sendSystemMessage(Component.literal("Le totem de l'équipe " + teamDatas.name + " a été récupéré par " + serverPlayer.getName()));
                    return true;
                }
                return true;
            }
            return true;
        });
    }

    public static void totemPlaced() {
        UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
            if (level.isClientSide()) {
                return InteractionResult.PASS;
            }
            ServerPlayer serverPlayer = (ServerPlayer) player;
            ItemStack handItem = serverPlayer.getItemInHand(hand);
            if (handItem.isEmpty()) return InteractionResult.PASS;

            Scoreboard scoreboard = level.getServer().getScoreboard();
            PlayerTeam playerTeam = scoreboard.getPlayersTeam(player.getScoreboardName());
            if (playerTeam == null) return InteractionResult.PASS;

            BlockPos hitPosition = hitResult.getBlockPos().relative(hitResult.getDirection());
            Optional<TeamDatas> optTeam = config.getTeamByTeamName(playerTeam.getName());
            if (handItem.has(DataComponents.CUSTOM_NAME)
                    && handItem.getHoverName().getString().contains("Totem")
                    && handItem.getHoverName().getString().contains(playerTeam.getName())
                    && optTeam.isPresent()
                    && optTeam.get().basePosition == null
            ) {
                optTeam.get().basePosition = hitPosition;
                serverPlayer.sendSystemMessage(Component.literal("Base définie pour ton équipe en " + hitPosition.toShortString()));
                level.getServer().getPlayerList().broadcastSystemMessage(
                        Component.literal("L'équipe " + playerTeam.getName() + " a établi sa base en " + hitPosition.toShortString()),
                        false
                );
            }

            return InteractionResult.PASS;
        });
    }


    public static void bedrockPlaced() {
        UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
            if (level.isClientSide()) {
                return InteractionResult.PASS;
            }
            ServerPlayer serverPlayer = (ServerPlayer) player;
            ItemStack handItem = serverPlayer.getItemInHand(hand);
            if (handItem.isEmpty()) return InteractionResult.PASS;

            Scoreboard scoreboard = level.getServer().getScoreboard();
            PlayerTeam playerTeam = scoreboard.getPlayersTeam(player.getScoreboardName());
            if (playerTeam == null) return InteractionResult.PASS;

            BlockPos hitPosition = hitResult.getBlockPos().relative(hitResult.getDirection());

            if (handItem.is(Blocks.BEDROCK.asItem())) {
                BlockPos basePosition = config.getTeamByTeamName(playerTeam.getName()).map(teamDatas -> teamDatas.basePosition).orElse(null);

                if (basePosition == null) {
                    serverPlayer.sendSystemMessage(Component.literal("Le totem de ton équipe n'a pas été posé."));
                    return InteractionResult.FAIL;
                }

                if (Math.abs(hitPosition.getX() - basePosition.getX()) > 10 ||
                        Math.abs(hitPosition.getZ() - basePosition.getZ()) > 10) {
                    serverPlayer.sendSystemMessage(Component.literal("Tu ne peux poser de la bedrock que dans la zone 20x20."));
                    return InteractionResult.FAIL;
                }
            }
            return InteractionResult.PASS;
        });
    }
}
