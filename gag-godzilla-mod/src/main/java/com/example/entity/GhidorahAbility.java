package com.example.entity;

/** Fähigkeiten von King Ghidorah. Dauer in Ticks (20 Ticks = 1 Sekunde). */
public enum GhidorahAbility {
	NONE("none", 0),
	SCREECH("screech", 60),
	GRAVITY_BEAM("gravity_beam", 120),
	WING_BLAST("wing_blast", 50),
	BITE("bite", 40),
	TAIL_WHIP("tail_whip", 50);

	/** So lange werden die Gravitationsstrahlen aufgeladen, danach feuern alle drei Köpfe. */
	public static final int BEAM_CHARGE_TICKS = 30;

	private final String commandName;
	public final int duration;

	GhidorahAbility(String commandName, int duration) {
		this.commandName = commandName;
		this.duration = duration;
	}

	public String commandName() {
		return this.commandName;
	}

	public static GhidorahAbility byId(int id) {
		GhidorahAbility[] all = values();
		return id >= 0 && id < all.length ? all[id] : NONE;
	}
}
