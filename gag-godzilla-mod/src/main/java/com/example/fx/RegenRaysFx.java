package com.example.fx;

import java.util.Random;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

/** Blaue Strahlen, die aus dem liegenden Körper schießen, solange Godzilla Minus One regeneriert. */
public final class RegenRaysFx {
	private static final int N = 14;
	private final DisplayFx.Box[] outer = new DisplayFx.Box[N];
	private final DisplayFx.Box[] core = new DisplayFx.Box[N];
	private final Vec3[] dirs = new Vec3[N];
	private final double[] along = new double[N];
	private final double[] len = new double[N];
	private final double[] width = new double[N];
	private boolean built;

	private void build(ServerLevel level, Vec3 base) {
		this.built = true;
		Random r = new Random(7);
		for (int i = 0; i < N; i++) {
			this.outer[i] = DisplayFx.spawn(level, base, "minecraft:light_blue_stained_glass");
			this.core[i] = DisplayFx.spawn(level, base, "minecraft:white_concrete");
			double a = r.nextDouble() * Math.PI * 2.0;
			double up = 0.45 + r.nextDouble() * 0.55;
			double h = Math.sqrt(1.0 - up * up);
			this.dirs[i] = new Vec3(Math.cos(a) * h, up, Math.sin(a) * h);
			this.along[i] = 0.05 + r.nextDouble() * 0.9;
			this.len[i] = 45.0 + r.nextDouble() * 60.0;
			this.width[i] = 1.6 + r.nextDouble() * 2.2;
		}
	}

	/** progress 0..1 = Fortschritt der Regeneration (Strahlen werden länger und dicker). */
	public void update(ServerLevel level, Vec3 pos, Vec3 left, float s, int t, float progress) {
		if (!this.built) {
			this.build(level, pos);
		}
		if (t % 3 != 0) {
			return;
		}
		float sc = s / 10.0F;
		double boost = 0.6 + 1.0 * progress + (progress > 0.97F ? 1.2 : 0.0);
		for (int i = 0; i < N; i++) {
			Vec3 origin = pos.add(left.scale(this.along[i] * 6.5 * s)).add(0.0, 1.3 * s, 0.0);
			double wob = Math.sin(t * 0.17 + i * 1.7);
			Vec3 d = this.dirs[i].add(new Vec3(Math.sin(t * 0.11 + i) * 0.08, wob * 0.05, Math.cos(t * 0.13 + i * 2.0) * 0.08)).normalize();
			double l = this.len[i] * sc * boost * (0.75 + 0.25 * Math.sin(t * 0.3 + i));
			DisplayFx.setLine(level, this.outer[i], origin, origin.add(d.scale(l)), (float) (this.width[i] * sc * boost), 2);
			DisplayFx.setLine(level, this.core[i], origin, origin.add(d.scale(l * 0.97)), (float) (this.width[i] * 0.35 * sc * boost), 2);
		}
	}

	public void stop(ServerLevel level) {
		for (int i = 0; i < N; i++) {
			DisplayFx.kill(level, this.outer[i]);
			DisplayFx.kill(level, this.core[i]);
			this.outer[i] = null;
			this.core[i] = null;
		}
		this.built = false;
	}
}
