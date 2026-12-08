package com.example.sound;

import com.example.GAG;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

/** Alle Sounds der Mod. Die Dateien liegen in assets/gag/sounds/godzilla/*.ogg (siehe sounds.json). */
public final class ModSounds {
	public static final SoundEvent ROAR = register("godzilla.roar");
	public static final SoundEvent GROWL = register("godzilla.growl");
	public static final SoundEvent DEATH = register("godzilla.death");
	public static final SoundEvent STEP = register("godzilla.step");
	public static final SoundEvent WHOOSH = register("godzilla.whoosh");
	public static final SoundEvent BREATH_CHARGE = register("godzilla.breath_charge");
	public static final SoundEvent BREATH_FIRE = register("godzilla.breath_fire");
	public static final SoundEvent ALARM = register("godzilla.alarm");
	public static final SoundEvent MINUS_ROAR = register("godzilla.minus_roar");
	public static final SoundEvent NUKE = register("godzilla.nuke");
	public static final SoundEvent GHIDORAH_ROAR = register("ghidorah.roar");
	public static final SoundEvent GHIDORAH_HURT = register("ghidorah.hurt");
	public static final SoundEvent GHIDORAH_DEATH = register("ghidorah.death");
	public static final SoundEvent GHIDORAH_BEAM = register("ghidorah.beam");
	public static final SoundEvent GHIDORAH_FLAP = register("ghidorah.flap");

	private ModSounds() {
	}

	private static SoundEvent register(String name) {
		Identifier id = GAG.id(name);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	/** Wird nur aufgerufen, damit die Klasse (und damit alle Sounds) geladen wird. */
	public static void init() {
	}
}
