package com.mohgworks.moremobvariants.mixin;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.animal.wolf.WolfVariant;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Wolf.class)
public interface WolfAccessor {
	@Invoker("getVariant")
	Holder<WolfVariant> moremobvariants$getVariant();

	@Invoker("setVariant")
	void moremobvariants$setVariant(Holder<WolfVariant> variant);
}
