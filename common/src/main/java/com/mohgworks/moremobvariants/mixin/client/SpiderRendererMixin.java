package com.mohgworks.moremobvariants.mixin.client;

import com.mohgworks.moremobvariants.client.VariantTextures;
import net.minecraft.client.renderer.entity.SpiderRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SpiderRenderer.class)
public abstract class SpiderRendererMixin {
	@Inject(method = "getTextureLocation(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;)Lnet/minecraft/resources/Identifier;", at = @At("HEAD"), cancellable = true)
	private void moremobvariants$variantTexture(LivingEntityRenderState state, CallbackInfoReturnable<Identifier> cir) {
		Identifier texture = VariantTextures.adult(state, state.isBaby, "spider");
		if (texture != null) {
			cir.setReturnValue(texture);
		}
	}
}
