package com.example.entity;

import java.util.EnumSet;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.levelgen.Heightmap;

/** Kreist in der Luft um das Ziel, feuert Gravitationsstrahlen und stürzt sich gelegentlich zum Nahkampf herab. */
public class GhidorahCombatGoal extends Goal {
	private final KingGhidorah g;
	private boolean diving;
	private int diveTimer;

	public GhidorahCombatGoal(KingGhidorah g) {
		this.g = g;
		this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
	}

	@Override
	public boolean canUse() {
		LivingEntity t = this.g.getTarget();
		return t != null && t.isAlive();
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
		this.diving = false;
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
		GhidorahAbility ab = this.g.getAbility();

		this.g.getLookControl().setLookAt(t.getX(), t.getY() + t.getBbHeight() * 0.5, t.getZ(), 15.0F, 60.0F);
		if (ab != GhidorahAbility.TAIL_WHIP) {
			this.g.turnBodyToward(t.getX(), t.getZ(), 3.0F);
		}
		if (ab != GhidorahAbility.NONE) {
			this.g.hover();
			return;
		}

		if (this.diving) {
			this.g.flyToward(t.getX(), t.getY() + t.getBbHeight() * 0.5 + 20.0, t.getZ(), 1.8);
			if (--this.diveTimer <= 0 || dist < 4.0 * s) {
				this.diving = false;
			}
		} else {
			double d0 = 11.0 * s;
			double ang = Math.atan2(this.g.getZ() - t.getZ(), this.g.getX() - t.getX()) + 0.35;
			double px = t.getX() + Math.cos(ang) * d0;
			double pz = t.getZ() + Math.sin(ang) * d0;
			double ground = this.g.level().getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(px), Mth.floor(pz));
			double py = Math.max(t.getY() + 45.0, ground + 35.0);
			this.g.flyToward(px, py, pz, 1.0);
		}

		if (this.g.getAbilityCooldown() > 0) {
			return;
		}
		GhidorahAbility pick = null;
		int r = this.g.getRandom().nextInt(100);
		if (dist < 5.5 * s) {
			if (r < 30) {
				pick = GhidorahAbility.BITE;
			} else if (r < 55) {
				pick = GhidorahAbility.TAIL_WHIP;
			} else if (r < 80) {
				pick = GhidorahAbility.WING_BLAST;
			} else {
				pick = GhidorahAbility.SCREECH;
			}
		} else if (dist < 20.0 * s && angle < 40.0F) {
			if (r < 55) {
				pick = GhidorahAbility.GRAVITY_BEAM;
			} else if (r < 70) {
				pick = GhidorahAbility.SCREECH;
			} else if (r < 85 && dist < 15.0 * s) {
				this.diving = true;
				this.diveTimer = 160;
			}
		}
		if (pick != null) {
			this.g.tryStartAbility(pick);
		}
	}
}
