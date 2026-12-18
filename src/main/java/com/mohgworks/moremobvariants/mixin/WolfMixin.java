package com.mohgworks.moremobvariants.mixin;

import com.mohgworks.moremobvariants.WolfBreeding;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.wolf.Wolf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Wolf.class)
public abstract class WolfMixin {
	@Inject(method = "getBreedOffspring(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/AgeableMob;)Lnet/minecraft/world/entity/animal/wolf/Wolf;", at = @At("RETURN"))
	private void moremobvariants$breedDogs(ServerLevel level, AgeableMob partner, CallbackInfoReturnable<Wolf> cir) {
		Wolf pup = cir.getReturnValue();
		if (pup == null || !(partner instanceof Wolf other)) {
			return;
		}
		WolfBreeding.pick(level, ((WolfAccessor) this).moremobvariants$getVariant(), ((WolfAccessor) other).moremobvariants$getVariant())
				.ifPresent(v -> ((WolfAccessor) pup).moremobvariants$setVariant(v));
	}
}
