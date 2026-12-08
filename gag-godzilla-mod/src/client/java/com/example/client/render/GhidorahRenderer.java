package com.example.client.render;

import com.example.GAG;
import com.example.client.model.GhidorahModel;
import com.example.entity.GhidorahAbility;
import com.example.entity.KingGhidorah;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class GhidorahRenderer extends MobRenderer<KingGhidorah, GhidorahRenderState, GhidorahModel> {
	private static final Identifier TEXTURE = GAG.id("textures/entity/king_ghidorah.png");
	private static final Identifier TEXTURE_CHARGED = GAG.id("textures/entity/king_ghidorah_charged.png");

	public GhidorahRenderer(EntityRendererProvider.Context context) {
		super(context, new GhidorahModel(context.bakeLayer(GhidorahModel.LAYER)), 1.0F);
	}

	@Override
	public Identifier getTextureLocation(GhidorahRenderState state) {
		return state.charging ? TEXTURE_CHARGED : TEXTURE;
	}

	@Override
	public GhidorahRenderState createRenderState() {
		return new GhidorahRenderState();
	}

	@Override
	public void extractRenderState(KingGhidorah entity, GhidorahRenderState state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		GhidorahAbility ability = entity.getAbility();
		state.ability = ability.ordinal();
		state.abilityTime = ability == GhidorahAbility.NONE ? 0.0F : entity.abilityTime + partialTick;
		state.speedAmp = Mth.lerp(partialTick, entity.speedAmpO, entity.speedAmp);
		state.bodyPitch = Mth.lerp(partialTick, entity.bodyPitchO, entity.bodyPitch);
		state.charging = ability == GhidorahAbility.GRAVITY_BEAM;
	}
}
