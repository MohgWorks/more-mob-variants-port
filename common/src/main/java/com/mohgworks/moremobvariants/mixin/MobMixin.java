package com.mohgworks.moremobvariants.mixin;

import java.util.List;

import com.mohgworks.moremobvariants.MobVariants;
import com.mohgworks.moremobvariants.MoreMobVariants;
import com.mohgworks.moremobvariants.VariantHolder;
import com.mohgworks.moremobvariants.platform.Services;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Gives every mob a variant name (stored by the loader); rolls one when a zombie, skeleton, spider or sheep first spawns. */
@Mixin(Mob.class)
public abstract class MobMixin implements VariantHolder {
	@Override
	public String moremobvariants$getVariant() {
		return Services.VARIANTS.get((Mob) (Object) this);
	}

	@Override
	public void moremobvariants$setVariant(String variant) {
		Services.VARIANTS.set((Mob) (Object) this, variant);
	}

	@Inject(method = "finalizeSpawn", at = @At("RETURN"))
	private void moremobvariants$roll(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, SpawnGroupData data, CallbackInfoReturnable<SpawnGroupData> cir) {
		Mob self = (Mob) (Object) this;
		List<MobVariants.Variant> table = MobVariants.TABLES.get(self.getType());
		if (table != null && moremobvariants$getVariant().isEmpty()) {
			moremobvariants$setVariant(MoreMobVariants.pick(table, level.getBiome(self.blockPosition()), level.getRandom()));
		}
	}

	/** Zombie -> Frostbite (and back) keeps the variant when the new mob has the same one; otherwise it falls back to vanilla. */
	@Inject(method = "convertTo(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/entity/ConversionParams;Lnet/minecraft/world/entity/EntitySpawnReason;Lnet/minecraft/world/entity/ConversionParams$AfterConversion;)Lnet/minecraft/world/entity/Mob;", at = @At("RETURN"))
	private <T extends Mob> void moremobvariants$keepVariant(EntityType<T> type, ConversionParams params, EntitySpawnReason reason, ConversionParams.AfterConversion<T> after, CallbackInfoReturnable<T> cir) {
		T converted = cir.getReturnValue();
		String variant = moremobvariants$getVariant();
		if (converted instanceof VariantHolder holder && !variant.isEmpty()) {
			holder.moremobvariants$setVariant(MobVariants.has(type, variant) ? variant : MobVariants.DEFAULT);
		}
	}
}
