package com.example.entity;

import java.util.EnumSet;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.levelgen.Heightmap;

/** Ohne Ziel gleitet Ghidorah in großer Höhe über die Landschaft. */
public class GhidorahWanderGoal extends Goal {
	private final KingGhidorah g;
	private double tx, ty, tz;
	private int timer;

	public GhidorahWanderGoal(KingGhidorah g) {
		this.g = g;
		this.setFlags(EnumSet.of(Goal.Flag.MOVE));
	}

	@Override
	public boolean canUse() {
		return this.g.getTarget() == null && this.g.getAbility() == GhidorahAbility.NONE
			&& this.g.getRandom().nextInt(50) == 0;
	}

	@Override
	public void start() {
		double a = this.g.getRandom().nextDouble() * Math.PI * 2.0;
		double d = 80.0 + this.g.getRandom().nextDouble() * 100.0;
		this.tx = this.g.getX() + Math.cos(a) * d;
		this.tz = this.g.getZ() + Math.sin(a) * d;
		double ground = this.g.level().getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(this.tx), Mth.floor(this.tz));
		this.ty = ground + 70.0;
		this.timer = 300;
	}

	@Override
	public boolean canContinueToUse() {
		double dx = this.tx - this.g.getX();
		double dz = this.tz - this.g.getZ();
		return this.g.getTarget() == null && this.timer > 0 && dx * dx + dz * dz > 100.0;
	}

	@Override
	public boolean requiresUpdateEveryTick() {
		return true;
	}

	@Override
	public void tick() {
		this.timer--;
		this.g.turnBodyToward(this.tx, this.tz, 2.0F);
		this.g.flyToward(this.tx, this.ty, this.tz, 0.6);
	}
}
