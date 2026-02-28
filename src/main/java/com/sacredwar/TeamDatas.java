package com.sacredwar;

import net.minecraft.core.BlockPos;

import java.util.List;

public class TeamDatas {
    public String name;
    public List<String> playerNames;
    public BlockPos basePosition;

    public TeamDatas(String name, List<String> playerNames) {
        this.name = name;
        this.playerNames = playerNames;
    }
}
