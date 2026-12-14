package com.teamabnormals.blueprint.core.mixin;

import com.teamabnormals.blueprint.core.other.tags.BlueprintBlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TrunkPlacer.class)
public final class FeatureMixin {

	@Inject(method = "isDirt", at = @At("RETURN"), cancellable = true)
	private static void isDirt(LevelSimulatedReader level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
		cir.setReturnValue(level.isStateAtPosition(pos, state -> state.is(BlueprintBlockTags.CANNOT_REPLACE_BELOW_TREE_TRUNK)));
	}
}
