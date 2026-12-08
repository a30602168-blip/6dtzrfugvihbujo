package com.example.entity;

/** Einfache Schalter, die man per Befehl ändern kann (/godzilla destruction, /godzilla random). */
public final class GodzillaSettings {
	/** Zerstört Godzilla beim Laufen und mit Fähigkeiten Blöcke? */
	public static volatile boolean destruction = true;
	/** Taucht Godzilla ab und zu von selbst aus dem Meer auf? */
	public static volatile boolean randomArrivals = true;

	private GodzillaSettings() {
	}
}
