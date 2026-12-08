package com.example.fx;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Godzillas Atomstrahl: dicker blauweißer Strahl (Glanz, Mantel, weißer Kern) und eine Energiekugel im Maul. */
public final class AtomicBeamFx {
	private final float mul;
	private DisplayFx.Box orbGlow, orbCore;

	public AtomicBeamFx() {
		this(1.0F);
	}

	public AtomicBeamFx(float mul) {
		this.mul = mul;
	}

	private DisplayFx.Box glow, mid0, mid1, core0, core1;

	/** Aufladen: wachsende, rotierende Energiekugel am Maul. */
	public void charge(ServerLevel level, Vec3 mouth, float power, int t, float s) {
		float sc = s / 10.0F * this.mul;
		if (this.orbGlow == null) {
			this.orbGlow = DisplayFx.spawn(level, mouth, "minecraft:light_blue_stained_glass");
			this.orbCore = DisplayFx.spawn(level, mouth, "minecraft:white_concrete");
		}
		Quaternionf q = new Quaternionf().rotationXYZ(t * 0.11F, t * 0.17F, t * 0.07F);
		float g = (3.0F + 20.0F * power) * sc;
		float c = (1.5F + 10.0F * power) * sc;
		DisplayFx.set(level, this.orbGlow, mouth, new Vector3f(g, g, g), q, 2);
		DisplayFx.set(level, this.orbCore, mouth, new Vector3f(c, c, c), new Quaternionf(q).rotateY(0.8F), 2);
	}

	/** Feuern: ft = Ticks seit Feuerbeginn, total = Gesamtdauer des Feuerns. */
	public void fire(ServerLevel level, Vec3 mouth, Vec3 dir, Vec3 end, float s, int ft, int total) {
		if (this.glow == null) {
			this.glow = DisplayFx.spawn(level, mouth, "minecraft:light_blue_stained_glass");
			this.mid0 = DisplayFx.spawn(level, mouth, "minecraft:cyan_stained_glass");
			this.mid1 = DisplayFx.spawn(level, mouth, "minecraft:cyan_stained_glass");
			this.core0 = DisplayFx.spawn(level, mouth, "minecraft:white_concrete");
			this.core1 = DisplayFx.spawn(level, mouth, "minecraft:white_concrete");
			if (this.orbGlow == null) {
				this.orbGlow = DisplayFx.spawn(level, mouth, "minecraft:light_blue_stained_glass");
				this.orbCore = DisplayFx.spawn(level, mouth, "minecraft:white_concrete");
			}
		}
		if (ft % 2 != 0) {
			return;
		}
		float sc = s / 10.0F * this.mul;
		float grow = smooth(ft / 8.0F);
		float fade = 1.0F - smooth((ft - (total - 12)) / 12.0F);
		float w = Math.max(0.02F, sc * (1.0F + 0.07F * Mth.sin(ft * 0.9F)) * grow * fade);

		Vec3 start = mouth.subtract(dir.scale(2.0));
		double len = start.distanceTo(end);
		Quaternionf q = new Quaternionf().rotationTo(0.0F, 0.0F, 1.0F, (float) dir.x, (float) dir.y, (float) dir.z);
		Quaternionf q45 = new Quaternionf(q).rotateZ((float) (Math.PI / 4.0));
		Vec3 center = start.add(end).scale(0.5);

		DisplayFx.set(level, this.glow, center, new Vector3f(18.0F * w, 18.0F * w, (float) len), q, 2);
		DisplayFx.set(level, this.mid0, center, new Vector3f(11.0F * w, 11.0F * w, (float) len), q, 2);
		DisplayFx.set(level, this.mid1, center, new Vector3f(11.0F * w, 11.0F * w, (float) len), q45, 2);
		DisplayFx.set(level, this.core0, center, new Vector3f(5.0F * w, 5.0F * w, (float) len), q, 2);
		DisplayFx.set(level, this.core1, center, new Vector3f(5.0F * w, 5.0F * w, (float) len), q45, 2);

		// Energiekugel am Maul bleibt als Mündungsfeuer
		Quaternionf spin = new Quaternionf().rotationXYZ(ft * 0.2F, ft * 0.3F, ft * 0.1F);
		DisplayFx.set(level, this.orbGlow, mouth, new Vector3f(24.0F * w, 24.0F * w, 24.0F * w), spin, 2);
		DisplayFx.set(level, this.orbCore, mouth, new Vector3f(12.0F * w, 12.0F * w, 12.0F * w), new Quaternionf(spin).rotateY(0.8F), 2);
		// Einschlag: leuchtende Kugel am Strahlende
		// (wiederverwendet die Kugel-Boxen nicht, deshalb nur über Explosionen/Partikel im Entity)
	}

	private static float smooth(float x) {
		float v = Mth.clamp(x, 0.0F, 1.0F);
		return v * v * (3.0F - 2.0F * v);
	}

	public void stop(ServerLevel level) {
		DisplayFx.kill(level, this.orbGlow);
		DisplayFx.kill(level, this.orbCore);
		DisplayFx.kill(level, this.glow);
		DisplayFx.kill(level, this.mid0);
		DisplayFx.kill(level, this.mid1);
		DisplayFx.kill(level, this.core0);
		DisplayFx.kill(level, this.core1);
		this.orbGlow = this.orbCore = this.glow = this.mid0 = this.mid1 = this.core0 = this.core1 = null;
	}
}
