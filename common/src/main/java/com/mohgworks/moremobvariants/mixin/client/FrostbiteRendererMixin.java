package com.mohgworks.moremobvariants.mixin.client;

import com.mohgworks.moremobvariants.client.VariantTextures;
import net.minecraft.client.renderer.entity.FrostbiteRenderer;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** FrostbiteRenderer overrides getTextureLocation, so the AbstractZombieRenderer hook never sees it. */
@Mixin(FrostbiteRenderer.class)
public abstract class FrostbiteRendererMixin {
	@Inject(method = "getTextureLocation(Lnet/minecraft/client/renderer/entity/state/ZombieRenderState;)Lnet/minecraft/resources/Identifier;", at = @At("HEAD"), cancellable = true)
	private void moremobvariants$variantTexture(ZombieRenderState state, CallbackInfoReturnable<Identifier> cir) {
		Identifier texture = VariantTextures.adult(state, state.isBaby, "frostbite");
		if (texture != null) {
			cir.setReturnValue(texture);
		}
	}
}
