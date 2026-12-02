package com.teamabnormals.blueprint.common.block.thatch;

import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.neoforged.neoforge.common.ItemAbility;

public class TrimmableThatchStairBlock extends ThatchStairBlock implements TrimmableThatch {

	public TrimmableThatchStairBlock(BlockState state, Properties properties) {
		super(state, properties);
		this.registerDefaultState(this.defaultBlockState().setValue(TRIMMED, false));
	}

	@Override
	public BlockState getToolModifiedState(BlockState state, UseOnContext context, ItemAbility action, boolean simulate) {
		BlockState trim = this.trim(state, context, action, this.soundType);
		return trim != null ? trim : super.getToolModifiedState(state, context, action, simulate);
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(TRIMMED);
	}
}
