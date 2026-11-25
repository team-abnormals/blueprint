package com.teamabnormals.blueprint.common.world.modification.structure;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.teamabnormals.blueprint.common.codec.BlueprintExtraCodecs;
import com.teamabnormals.blueprint.core.util.BlockUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedEntry;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * An implementation of {@link StructureRepaletter} that replaces {@link BlockState} instances matching a {@link Block} or {@link TagKey} with weighted random blocks.
 * <p>Use {@link #CODEC} for serializing and deserializing instances of this class.</p>
 *
 * @author SmellyModder (Luke Tonon)
 * @see StructureRepaletter
 */
public record WeightedStructureRepaletter(Either<Block, TagKey<Block>> replaces, WeightedRandomList<WeightedEntry.Wrapper<BlockState>> replacesWith, float chance) implements StructureRepaletter, StructureRepaletter.Replacer {

	public WeightedStructureRepaletter(Block replacesBlock, WeightedRandomList<WeightedEntry.Wrapper<BlockState>> replacesWith) {
		this(Either.left(replacesBlock), replacesWith, 1.0F);
	}

	public WeightedStructureRepaletter(Block replacesBlock, WeightedRandomList<WeightedEntry.Wrapper<BlockState>> replacesWith, float chance) {
		this(Either.left(replacesBlock), replacesWith, chance);
	}

	public WeightedStructureRepaletter(TagKey<Block> replacesBlocks, WeightedRandomList<WeightedEntry.Wrapper<BlockState>> replacesWith) {
		this(Either.right(replacesBlocks), replacesWith, 1.0F);
	}

	public WeightedStructureRepaletter(TagKey<Block> replacesBlocks, WeightedRandomList<WeightedEntry.Wrapper<BlockState>> replacesWith, float chance) {
		this(Either.right(replacesBlocks), replacesWith, chance);
	}

	@Nullable
	public Block replacesBlock() {
		return this.replaces.left().orElse(null);
	}

	public static final MapCodec<WeightedStructureRepaletter> CODEC = RecordCodecBuilder.mapCodec(instance -> {
		return instance.group(
				BlueprintExtraCodecs.BLOCK_OR_BLOCK_TAG_CODEC.fieldOf("replaces_block").forGetter(WeightedStructureRepaletter::replaces),
				WeightedRandomList.codec(WeightedEntry.Wrapper.codec(BlueprintExtraCodecs.BLOCK_OR_BLOCKSTATE_CODEC)).fieldOf("replaces_with").forGetter(repaletter -> repaletter.replacesWith),
				Codec.FLOAT.optionalFieldOf("chance", 1.0F).forGetter(repaletter -> repaletter.chance)
		).apply(instance, WeightedStructureRepaletter::new);
	});

	@Override
	public Replacer createReplacer(StructureModificationContext context) {
		return this;
	}

	@Nullable
	@Override
	public BlockState getReplacement(ServerLevelAccessor level, BlockState state, RandomSource random) {
		boolean matches = this.replaces.map(state::is, state::is);
		return matches && level.getRandom().nextFloat() <= this.chance ? BlockUtil.transferAllBlockStates(state, this.replacesWith.getRandom(random).orElseThrow().data()) : null;
	}

	@Override
	public MapCodec<? extends StructureRepaletter> codec() {
		return CODEC;
	}

	@Override
	public MapCodec<? extends Replacer> savedTagCodec() {
		return CODEC;
	}
}
