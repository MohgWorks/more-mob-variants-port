package com.mohgworks.moremobvariants.client.mixin;

import com.mohgworks.moremobvariants.client.MoreMobVariantsClient;
import net.minecraft.client.renderer.entity.SkeletonRenderer;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SkeletonRenderer.class)
public abstract class SkeletonRendererMixin {
	@Inject(method = "getTextureLocation(Lnet/minecraft/client/renderer/entity/state/SkeletonRenderState;)Lnet/minecraft/resources/Identifier;", at = @At("HEAD"), cancellable = true)
	private void moremobvariants$variantTexture(SkeletonRenderState state, CallbackInfoReturnable<Identifier> cir) {
		Identifier texture = MoreMobVariantsClient.adultTexture(state, state.isBaby, "skeleton");
		if (texture != null) {
			cir.setReturnValue(texture);
		}
	}
}
