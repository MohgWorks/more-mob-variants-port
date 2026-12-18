package com.mohgworks.moremobvariants.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mohgworks.moremobvariants.MobVariants;
import com.mohgworks.moremobvariants.client.MoreMobVariantsClient;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.SheepWoolLayer;
import net.minecraft.client.renderer.entity.state.SheepRenderState;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SheepWoolLayer.class)
public abstract class SheepWoolLayerMixin {
	@ModifyExpressionValue(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/SheepRenderState;FF)V",
			at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/layers/SheepWoolLayer;SHEEP_WOOL_LOCATION:Lnet/minecraft/resources/Identifier;"))
	private Identifier moremobvariants$variantWool(Identifier original, PoseStack poseStack, SubmitNodeCollector collector, int light, SheepRenderState state, float yRot, float xRot) {
		String variant = state.getData(MoreMobVariantsClient.VARIANT);
		if (variant != null && MobVariants.CUSTOM_WOOL.contains(variant)) {
			return MobVariants.texture("sheep", "wool/" + variant);
		}
		return original;
	}
}
