package com.mohgworks.moremobvariants.mixin;

import com.mohgworks.moremobvariants.MobVariants;
import com.mohgworks.moremobvariants.MoreMobVariants;
import com.mohgworks.moremobvariants.VariantHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.sheep.Sheep;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Lambs take after one of their parents; a quarter of the time they roll a fresh variant instead. */
@Mixin(Sheep.class)
public abstract class SheepMixin {
	@Inject(method = "getBreedOffspring(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/AgeableMob;)Lnet/minecraft/world/entity/animal/sheep/Sheep;", at = @At("RETURN"))
	private void moremobvariants$inheritVariant(ServerLevel level, AgeableMob partner, CallbackInfoReturnable<Sheep> cir) {
		Sheep child = cir.getReturnValue();
		if (child == null) {
			return;
		}
		if (level.getRandom().nextFloat() < 0.25F) {
			((VariantHolder) child).moremobvariants$setVariant(MoreMobVariants.pick(
					MobVariants.TABLES.get(child.getType()), level.getBiome(child.blockPosition()), level.getRandom()));
			return;
		}
		Sheep self = (Sheep) (Object) this;
		Sheep parent = level.getRandom().nextBoolean() || !(partner instanceof Sheep) ? self : (Sheep) partner;
		String variant = ((VariantHolder) parent).moremobvariants$getVariant();
		if (!variant.isEmpty()) {
			((VariantHolder) child).moremobvariants$setVariant(variant);
		}
	}
}
