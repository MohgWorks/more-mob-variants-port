package com.mohgworks.moremobvariants.mixin.client;

import com.mohgworks.moremobvariants.client.RenderVariantHolder;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LivingEntityRenderState.class)
public abstract class LivingEntityRenderStateMixin implements RenderVariantHolder {
	@Unique
	private String moremobvariants$variant;

	@Override
	public String moremobvariants$getVariant() {
		return moremobvariants$variant;
	}

	@Override
	public void moremobvariants$setVariant(String variant) {
		moremobvariants$variant = variant;
	}
}
