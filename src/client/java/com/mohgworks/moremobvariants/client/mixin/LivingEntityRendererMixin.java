package com.mohgworks.moremobvariants.client.mixin;

import java.util.Map;

import com.mohgworks.moremobvariants.MobVariants;
import com.mohgworks.moremobvariants.MoreMobVariants;
import com.mohgworks.moremobvariants.client.MoreMobVariantsClient;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V", at = @At("TAIL"))
	private void moremobvariants$copyVariant(LivingEntity entity, LivingEntityRenderState state, float partialTick, CallbackInfo ci) {
		String variant = entity.getAttached(MoreMobVariants.VARIANT);
		Map<String, String> nameTags = MobVariants.NAME_TAGS.get(entity.getType());
		Component name = entity.getCustomName();
		if (nameTags != null && name != null) {
			String override = nameTags.get(name.getString());
			if (override != null) {
				variant = override;
			}
		}
		state.setData(MoreMobVariantsClient.VARIANT, variant);
	}
}
