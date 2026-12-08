package com.example.client.render;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class GhidorahRenderState extends LivingEntityRenderState {
	public int ability;
	public float abilityTime;
	public float speedAmp;
	public float bodyPitch;
	/** Goldene Blitzadern leuchten (Gravitationsstrahl). */
	public boolean charging;
}
