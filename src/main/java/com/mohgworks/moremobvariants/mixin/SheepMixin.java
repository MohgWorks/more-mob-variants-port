package com.mohgworks.moremobvariants.mixin;

import com.mohgworks.moremobvariants.MoreMobVariants;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.sheep.Sheep;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Lambs take after one of their parents (or, a quarter of the time, roll a fresh variant on spawn). */
@Mixin(Sheep.class)
public abstract class SheepMixin {
	@Inject(method = "getBreedOffspring(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/AgeableMob;)Lnet/minecraft/world/entity/animal/sheep/Sheep;", at = @At("RETURN"))
	private void moremobvariants$inheritVariant(ServerLevel level, AgeableMob partner, CallbackInfoReturnable<Sheep> cir) {
		Sheep child = cir.getReturnValue();
		if (child == null || level.getRandom().nextFloat() < 0.25F) {
			return;
		}
		Sheep self = (Sheep) (Object) this;
		Sheep parent = level.getRandom().nextBoolean() || !(partner instanceof Sheep) ? self : (Sheep) partner;
		String variant = parent.getAttached(MoreMobVariants.VARIANT);
		if (variant != null) {
			child.setAttached(MoreMobVariants.VARIANT, variant);
		}
	}
}
