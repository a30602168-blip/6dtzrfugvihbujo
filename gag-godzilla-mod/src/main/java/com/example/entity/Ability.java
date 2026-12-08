package com.example.entity;

/** Alle Fähigkeiten von Godzilla. {@code duration} ist die Dauer in Ticks (20 Ticks = 1 Sekunde). */
public enum Ability {
	NONE("none", 0),
	ROAR("roar", 70),
	ATOMIC_BREATH("atomic_breath", 130),
	TAIL_WHIP("tail_whip", 50),
	CLAW("claw", 30),
	BITE("bite", 36),
	STOMP("stomp", 50),
	/** Godzilla Minus One: Atemstrahl, der am Einschlag eine Atomexplosion auslöst. */
	NUCLEAR_BREATH("nuclear_breath", 120);

	/** So lange wird der Atemstrahl aufgeladen, danach feuert er. */
	public static final int BREATH_CHARGE_TICKS = 50;
	/** Nuklear-Atemstrahl: Rückenplatten-Welle und Aufladen, danach feuern. */
	public static final int NUCLEAR_CHARGE_TICKS = 70;

	private final String commandName;
	public final int duration;

	Ability(String commandName, int duration) {
		this.commandName = commandName;
		this.duration = duration;
	}

	public String commandName() {
		return this.commandName;
	}

	public static Ability byId(int id) {
		Ability[] all = values();
		return id >= 0 && id < all.length ? all[id] : NONE;
	}
}
