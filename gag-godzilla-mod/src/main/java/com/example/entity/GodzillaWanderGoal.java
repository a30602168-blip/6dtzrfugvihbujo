package com.example.entity;

import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.Goal;

/** Ohne Ziel stapft Godzilla gemächlich in eine zufällige Richtung. */
public class GodzillaWanderGoal extends Goal {
	private final Godzilla g;
	private double tx, tz;
	private int timer;

	public GodzillaWanderGoal(Godzilla g) {
		this.g = g;
		this.setFlags(EnumSet.of(Goal.Flag.MOVE));
	}

	@Override
	public boolean canUse() {
		return this.g.getTarget() == null && !this.g.isEmerging()
			&& this.g.getAbility() == Ability.NONE && this.g.getRandom().nextInt(60) == 0;
	}

	@Override
	public void start() {
		double a = this.g.getRandom().nextDouble() * Math.PI * 2.0;
		double d = 60.0 + this.g.getRandom().nextDouble() * 80.0;
		this.tx = this.g.getX() + Math.cos(a) * d;
		this.tz = this.g.getZ() + Math.sin(a) * d;
		this.timer = 400;
	}

	@Override
	public boolean canContinueToUse() {
		double dx = this.tx - this.g.getX();
		double dz = this.tz - this.g.getZ();
		return this.g.getTarget() == null && !this.g.isEmerging() && this.timer > 0 && dx * dx + dz * dz > 64.0;
	}

	@Override
	public boolean requiresUpdateEveryTick() {
		return true;
	}

	@Override
	public void tick() {
		this.timer--;
		this.g.walkToward(this.tx, this.tz, 0.55);
	}

	@Override
	public void stop() {
		this.g.haltMovement();
	}
}
