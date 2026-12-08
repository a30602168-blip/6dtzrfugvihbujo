package com.example.client.render;

import com.example.GAG;
import com.example.client.model.GodzillaModel;
import com.example.entity.Ability;
import com.example.entity.Godzilla;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class GodzillaRenderer extends MobRenderer<Godzilla, GodzillaRenderState, GodzillaModel> {
	private static final Identifier TEXTURE = GAG.id("textures/entity/godzilla.png");
	private static final Identifier TEXTURE_CHARGED = GAG.id("textures/entity/godzilla_charged.png");

	public GodzillaRenderer(EntityRendererProvider.Context context) {
		super(context, new GodzillaModel(context.bakeLayer(GodzillaModel.LAYER)), 1.0F);
	}

	@Override
	public Identifier getTextureLocation(GodzillaRenderState state) {
		return state.charging ? TEXTURE_CHARGED : TEXTURE;
	}

	@Override
	public GodzillaRenderState createRenderState() {
		return new GodzillaRenderState();
	}

	@Override
	public void extractRenderState(Godzilla entity, GodzillaRenderState state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		Ability ability = entity.getAbility();
		state.ability = ability.ordinal();
		state.abilityTime = ability == Ability.NONE ? 0.0F : entity.abilityTime + partialTick;
		state.stridePhase = Mth.lerp(partialTick, entity.stridePhaseO, entity.stridePhase);
		state.walkAmp = Mth.lerp(partialTick, entity.walkAmpO, entity.walkAmp);
		state.charging = ability == Ability.ATOMIC_BREATH || ability == Ability.NUCLEAR_BREATH;
		if (entity.isEmerging()) {
			float p = Mth.clamp((entity.tickCount + partialTick) / Godzilla.EMERGE_TICKS, 0.0F, 1.0F);
			state.emerge = p * p * (3.0F - 2.0F * p);
		} else {
			state.emerge = 1.0F;
		}
	}
}
