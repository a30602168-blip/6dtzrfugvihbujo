package com.example;

import com.example.command.GhidorahCommand;
import com.example.command.GodzillaCommand;
import com.example.command.MinusOneCommand;
import com.example.entity.ModEntities;
import com.example.event.GodzillaEvents;
import com.example.sound.ModSounds;
import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GAG implements ModInitializer {
	public static final String MOD_ID = "gag";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		// Reihenfolge: erst Sounds, dann Entities, dann Befehle und Events.
		ModSounds.init();
		ModEntities.init();
		GodzillaCommand.register();
		GhidorahCommand.register();
		MinusOneCommand.register();
		GodzillaEvents.init();

		LOGGER.info("GAG: Godzilla ist erwacht!");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
