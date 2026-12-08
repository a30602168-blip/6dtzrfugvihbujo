package com.example.fx;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Ghidorahs Gravitationsstrahlen: drei zackige goldene Blitze (flackern ständig neu) plus Energiekugeln. */
public final class GravityBoltFx {
	private static final int SEG = 8;
	private final DisplayFx.Box[][] outer = new DisplayFx.Box[3][SEG];
	private final DisplayFx.Box[][] core = new DisplayFx.Box[3][SEG];
	private final DisplayFx.Box[] orbGlow = new DisplayFx.Box[3];
	private final DisplayFx.Box[] orbCore = new DisplayFx.Box[3];
	private boolean orbs, bolts;

	private void buildOrbs(ServerLevel level, Vec3[] mouths) {
		if (this.orbs) {
			return;
		}
		this.orbs = true;
		for (int k = 0; k < 3; k++) {
			this.orbGlow[k] = DisplayFx.spawn(level, mouths[k], "minecraft:yellow_stained_glass");
			this.orbCore[k] = DisplayFx.spawn(level, mouths[k], "minecraft:white_concrete");
		}
	}

	public void charge(ServerLevel level, Vec3[] mouths, float power, int t, float s) {
		this.buildOrbs(level, mouths);
		float sc = s / 10.0F;
		for (int k = 0; k < 3; k++) {
			Quaternionf q = new Quaternionf().rotationXYZ(t * 0.13F + k, t * 0.17F, t * 0.09F);
			float g = (2.0F + 12.0F * power) * sc;
			float c = (1.0F + 6.0F * power) * sc;
			DisplayFx.set(level, this.orbGlow[k], mouths[k], new Vector3f(g, g, g), q, 2);
			DisplayFx.set(level, this.orbCore[k], mouths[k], new Vector3f(c, c, c), new Quaternionf(q).rotateY(0.7F), 2);
		}
	}

	public void fire(ServerLevel level, Vec3[] starts, Vec3[] ends, int ft, float s, int total) {
		this.buildOrbs(level, starts);
		if (!this.bolts) {
			this.bolts = true;
			for (int k = 0; k < 3; k++) {
				for (int i = 0; i < SEG; i++) {
					this.outer[k][i] = DisplayFx.spawn(level, starts[k], "minecraft:yellow_stained_glass");
					this.core[k][i] = DisplayFx.spawn(level, starts[k], "minecraft:white_concrete");
				}
			}
		}
		if (ft % 3 != 0) {
			return; // alle 3 Ticks ein neuer Zickzack = Flackern
		}
		float sc = s / 10.0F;
		float grow = Mth.clamp(ft / 6.0F, 0.0F, 1.0F);
		float fade = 1.0F - Mth.clamp((ft - (total - 10)) / 10.0F, 0.0F, 1.0F);
		float w = Math.max(0.02F, sc * grow * fade);
		RandomSource rnd = level.getRandom();

		for (int k = 0; k < 3; k++) {
			Vec3 a = starts[k];
			Vec3 b = ends[k];
			Vec3 d = b.subtract(a);
			double len = d.length();
			if (len < 1.0) {
				continue;
			}
			Vec3 n = d.scale(1.0 / len);
			Vec3 up = Math.abs(n.y) > 0.95 ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, 1.0, 0.0);
			Vec3 u = n.cross(up).normalize();
			Vec3 v = n.cross(u);
			Vec3[] pts = new Vec3[SEG + 1];
			for (int i = 0; i <= SEG; i++) {
				Vec3 p = a.add(d.scale(i / (double) SEG));
				if (i > 0 && i < SEG) {
					double amp = Math.min(0.07 * len, 14.0 * sc) * Math.sin(Math.PI * i / SEG);
					p = p.add(u.scale(rnd.nextGaussian() * amp)).add(v.scale(rnd.nextGaussian() * amp));
				}
				pts[i] = p;
			}
			for (int i = 0; i < SEG; i++) {
				DisplayFx.setLine(level, this.outer[k][i], pts[i], pts[i + 1], 3.2F * w, 1);
				DisplayFx.setLine(level, this.core[k][i], pts[i], pts[i + 1], 1.1F * w, 1);
			}
			Quaternionf spin = new Quaternionf().rotationXYZ(ft * 0.3F + k, ft * 0.2F, ft * 0.25F);
			float g = 12.0F * w * (0.9F + 0.2F * rnd.nextFloat());
			DisplayFx.set(level, this.orbGlow[k], a, new Vector3f(g, g, g), spin, 1);
			DisplayFx.set(level, this.orbCore[k], a, new Vector3f(g * 0.5F, g * 0.5F, g * 0.5F), new Quaternionf(spin).rotateY(0.7F), 1);
		}
	}

	public void stop(ServerLevel level) {
		for (int k = 0; k < 3; k++) {
			DisplayFx.kill(level, this.orbGlow[k]);
			DisplayFx.kill(level, this.orbCore[k]);
			this.orbGlow[k] = null;
			this.orbCore[k] = null;
			for (int i = 0; i < SEG; i++) {
				DisplayFx.kill(level, this.outer[k][i]);
				DisplayFx.kill(level, this.core[k][i]);
				this.outer[k][i] = null;
				this.core[k][i] = null;
			}
		}
		this.orbs = false;
		this.bolts = false;
	}
}
