package com.teamabnormals.blueprint.common.block.thatch;

import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;

import javax.annotation.Nullable;

public interface TrimmableThatch {
	BooleanProperty TRIMMED = BooleanProperty.create("trimmed");

	@Nullable
	default BlockState trim(BlockState state, UseOnContext context, ItemAbility action, SoundType soundType) {
		if (action == ItemAbilities.SHEARS_TRIM && !state.getValue(TRIMMED)) {
			context.getLevel().playSound(context.getPlayer(), context.getClickedPos(), soundType.getBreakSound(), SoundSource.BLOCKS, 1.0F, 1.0F);
			return state.setValue(TRIMMED, true);
		}
		return null;
	}
}
