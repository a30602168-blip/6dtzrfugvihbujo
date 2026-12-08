package com.example.client.render;

import com.example.GAG;
import com.example.client.model.GodzillaModel;
import com.example.entity.Ability;
import com.example.entity.Godzilla;
import com.example.entity.GodzillaMinusOne;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class GodzillaMinusOneRenderer extends MobRenderer<GodzillaMinusOne, GodzillaRenderState, GodzillaModel> {
	private static final Identifier TEXTURE = GAG.id("textures/entity/godzilla_minus_one.png");
	private static final Identifier TEXTURE_CHARGED = GAG.id("textures/entity/godzilla_minus_one_charged.png");
	private static final Identifier REBORN = GAG.id("textures/entity/godzilla_minus_one_reborn.png");
	private static final Identifier REBORN_CHARGED = GAG.id("textures/entity/godzilla_minus_one_reborn_charged.png");

	public GodzillaMinusOneRenderer(EntityRendererProvider.Context context) {
		super(context, new GodzillaModel(context.bakeLayer(GodzillaModel.LAYER_MINUS_ONE)), 1.0F);
	}

	@Override
	public Identifier getTextureLocation(GodzillaRenderState state) {
		if (state.reborn) {
			return state.charging ? REBORN_CHARGED : REBORN;
		}
		return state.charging ? TEXTURE_CHARGED : TEXTURE;
	}

	@Override
	public GodzillaRenderState createRenderState() {
		return new GodzillaRenderState();
	}

	/** Der liegende Körper wird angehoben, damit er auf dem Boden liegt und nicht halb darin steckt. */
	@Override
	protected void setupRotations(GodzillaRenderState state, PoseStack poseStack, float bodyRot, float scale) {
		float k = Mth.clamp(state.deathTime / 20.0F, 0.0F, 1.0F);
		poseStack.translate(0.0, 2.3 * Math.sqrt(k), 0.0);
		super.setupRotations(state, poseStack, bodyRot, scale);
	}

	@Override
	public void extractRenderState(GodzillaMinusOne entity, GodzillaRenderState state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		Ability ability = entity.getAbility();
		state.ability = ability.ordinal();
		state.abilityTime = ability == Ability.NONE ? 0.0F : entity.abilityTime + partialTick;
		state.stridePhase = Mth.lerp(partialTick, entity.stridePhaseO, entity.stridePhase);
		state.walkAmp = Mth.lerp(partialTick, entity.walkAmpO, entity.walkAmp);
		state.reborn = entity.isReborn();
		// Strahlung aus dem Körper: Textur leuchtet beim Atemstrahl und solange er liegt und regeneriert
		state.charging = ability == Ability.ATOMIC_BREATH || ability == Ability.NUCLEAR_BREATH || entity.isDeadOrDying();
		if (entity.isEmerging()) {
			float p = Mth.clamp((entity.tickCount + partialTick) / Godzilla.EMERGE_TICKS, 0.0F, 1.0F);
			state.emerge = p * p * (3.0F - 2.0F * p);
		} else {
			state.emerge = 1.0F;
		}
	}
}
