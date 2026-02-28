package com.sacredwar;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.api.ModInitializer;

import net.minecraft.world.item.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.*;

import static com.sacredwar.Events.*;
import static com.sacredwar.Services.loadTeamConfigFile;

public class SacredWar implements ModInitializer {
	public static final String MOD_ID = "fall-down";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static TeamConfiguration config;
	public static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	public static Dictionary<String, Item> totemTeams = new Hashtable<>();
	public static TeamDatas traitorsTeam;

	@Override
	public void onInitialize() {
		// load configFile
		loadTeamConfigFile();

		// Commands setup
		Commands.startWarCommand();
		Commands.clearTeams();

		// Rules setup
		bedrockPlaced();
		totemPlaced();
		canBreakTotem();
		canBreakBedRock();
	}












}