package com.sacredwar;

import net.minecraft.core.BlockPos;

import java.util.Dictionary;
import java.util.List;
import java.util.Optional;

public class TeamConfiguration {
    public List<TeamDatas> teams;
    public List<BlockPos> totemPositions;
    public Optional<TeamDatas> getTeamByTeamName(String teamName) {
        return teams.stream()
                .filter(teamDatas -> teamDatas.name.equals(teamName))
                .findFirst();
    }

    public Optional<TeamDatas> getTeamByTotemPosition(BlockPos position) {
        return teams.stream()
                .filter(teamDatas -> teamDatas.basePosition.equals(position))
                .findFirst();
    }
}