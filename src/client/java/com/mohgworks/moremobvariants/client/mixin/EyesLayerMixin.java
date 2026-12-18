package com.mohgworks.moremobvariants.client.mixin;

import java.util.HashMap;
import java.util.Map;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mohgworks.moremobvariants.MobVariants;
import com.mohgworks.moremobvariants.client.MoreMobVariantsClient;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.layers.SpiderEyesLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** Spiders with their own eye colours (brown, bone). */
@Mixin(EyesLayer.class)
public abstract class EyesLayerMixin {
	@Unique
	private static final Map<String, RenderType> MOREMOBVARIANTS$EYES = new HashMap<>();

	@WrapOperation(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/EntityRenderState;FF)V",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/layers/EyesLayer;renderType()Lnet/minecraft/client/renderer/rendertype/RenderType;"))
	private RenderType moremobvariants$variantEyes(EyesLayer<?, ?> layer, Operation<RenderType> original, PoseStack poseStack, SubmitNodeCollector collector, int light, EntityRenderState state, float yRot, float xRot) {
		if ((Object) this instanceof SpiderEyesLayer) {
			String variant = state.getData(MoreMobVariantsClient.VARIANT);
			if (variant != null && MobVariants.CUSTOM_SPIDER_EYES.contains(variant)) {
				return MOREMOBVARIANTS$EYES.computeIfAbsent(variant, v -> RenderTypes.eyes(MobVariants.texture("spider", "eyes/" + v)));
			}
		}
		return original.call(layer);
	}
}
