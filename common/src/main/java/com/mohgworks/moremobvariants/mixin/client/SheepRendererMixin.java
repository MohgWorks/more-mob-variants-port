package com.mohgworks.moremobvariants.mixin.client;

import com.mohgworks.moremobvariants.client.VariantTextures;
import net.minecraft.client.renderer.entity.SheepRenderer;
import net.minecraft.client.renderer.entity.state.SheepRenderState;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SheepRenderer.class)
public abstract class SheepRendererMixin {
	@Inject(method = "getTextureLocation(Lnet/minecraft/client/renderer/entity/state/SheepRenderState;)Lnet/minecraft/resources/Identifier;", at = @At("HEAD"), cancellable = true)
	private void moremobvariants$variantTexture(SheepRenderState state, CallbackInfoReturnable<Identifier> cir) {
		Identifier texture = VariantTextures.adult(state, state.isBaby, "sheep");
		if (texture != null) {
			cir.setReturnValue(texture);
		}
	}
}
