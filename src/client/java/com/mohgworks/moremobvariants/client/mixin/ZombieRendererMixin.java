package com.mohgworks.moremobvariants.client.mixin;

import com.mohgworks.moremobvariants.client.MoreMobVariantsClient;
import net.minecraft.client.renderer.entity.AbstractZombieRenderer;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractZombieRenderer.class)
public abstract class ZombieRendererMixin {
	@Inject(method = "getTextureLocation(Lnet/minecraft/client/renderer/entity/state/ZombieRenderState;)Lnet/minecraft/resources/Identifier;", at = @At("HEAD"), cancellable = true)
	private void moremobvariants$variantTexture(ZombieRenderState state, CallbackInfoReturnable<Identifier> cir) {
		Identifier texture = MoreMobVariantsClient.adultTexture(state, state.isBaby, "zombie");
		if (texture != null) {
			cir.setReturnValue(texture);
		}
	}
}
