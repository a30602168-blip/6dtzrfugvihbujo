package com.example.entity;

import java.util.EnumSet;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

/** Läuft auf das Ziel zu und wählt je nach Abstand eine Fähigkeit. */
public class GodzillaCombatGoal extends Goal {
	private final Godzilla g;

	public GodzillaCombatGoal(Godzilla g) {
		this.g = g;
		this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
	}

	@Override
	public boolean canUse() {
		LivingEntity t = this.g.getTarget();
		return t != null && t.isAlive() && !this.g.isEmerging();
	}

	@Override
	public boolean canContinueToUse() {
		return this.canUse();
	}

	@Override
	public boolean requiresUpdateEveryTick() {
		return true;
	}

	@Override
	public void stop() {
		this.g.haltMovement();
	}

	@Override
	public void tick() {
		LivingEntity t = this.g.getTarget();
		if (t == null) {
			return;
		}
		float s = this.g.getScale();
		double dx = t.getX() - this.g.getX();
		double dz = t.getZ() - this.g.getZ();
		double dist = Math.sqrt(dx * dx + dz * dz);
		float targetYaw = (float) (Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
		float angle = Math.abs(Mth.wrapDegrees(targetYaw - this.g.getYRot()));

		if (this.g.getAbility() == Ability.NONE) {
			this.g.getLookControl().setLookAt(t, 20.0F, 40.0F);
		}

		if (this.g.getAbility() != Ability.NONE) {
			this.g.haltMovement();
			if (this.g.getAbility() != Ability.TAIL_WHIP && this.g.getAbility() != Ability.ATOMIC_BREATH) {
				this.g.turnBodyToward(t.getX(), t.getZ(), 2.5F);
			}
			return;
		}

		if (dist > 2.6 * s) {
			this.g.walkToward(t.getX(), t.getZ(), 1.0);
		} else {
			this.g.haltMovement();
			if (angle > 10.0F) {
				this.g.turnBodyToward(t.getX(), t.getZ(), 3.0F);
			}
		}

		if (this.g.getAbilityCooldown() > 0) {
			return;
		}

		Ability pick = null;
		int r = this.g.getRandom().nextInt(100);
		boolean high = t.getY() - this.g.getY() > 40.0;
		if (dist < 3.2 * s && high) {
			if (angle < 60.0F) {
				pick = r < (this.g.breathAbility() == Ability.NUCLEAR_BREATH ? 40 : 70) ? this.g.breathAbility() : Ability.ROAR;
			}
		} else if (dist < 3.2 * s) {
			if (angle > 100.0F) {
				pick = Ability.TAIL_WHIP;
			} else if (angle < 60.0F) {
				if (r < 30) {
					pick = Ability.CLAW;
				} else if (r < 55) {
					pick = Ability.BITE;
				} else if (r < 75) {
					pick = Ability.STOMP;
				} else if (r < 88) {
					pick = Ability.TAIL_WHIP;
				} else {
					pick = Ability.ROAR;
				}
			}
		} else if (dist < 11.0 * s && angle < 40.0F) {
			int chance = this.g.breathAbility() == Ability.NUCLEAR_BREATH ? 35 : 55;
			if (r < chance) {
				pick = this.g.breathAbility();
			} else if (r < chance + 15) {
				pick = Ability.ROAR;
			}
		}
		if (pick != null) {
			this.g.tryStartAbility(pick);
		}
	}
}
