package com.teamabnormals.blueprint.common.codec;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.util.Lazy;

import java.util.function.Supplier;
import java.util.stream.Stream;

/**
 * Similar to the {@link net.minecraft.util.ExtraCodecs} class, but for even more extra codecs!
 *
 * @author SmellyModder (Luke Tonon)
 */
public final class BlueprintExtraCodecs {
	public static final Codec<Either<Block, TagKey<Block>>> BLOCK_OR_BLOCK_TAG_CODEC = Codec.either(BuiltInRegistries.BLOCK.byNameCodec(), TagKey.hashedCodec(Registries.BLOCK));
	public static final Codec<BlockState> BLOCK_OR_BLOCKSTATE_CODEC = Codec.either(BuiltInRegistries.BLOCK.byNameCodec(), BlockState.CODEC).xmap(either -> either.map(Block::defaultBlockState, state -> state), state -> {
		if (state.equals(state.getBlock().defaultBlockState())) {
			return Either.left(state.getBlock());
		}
		return Either.right(state);
	});

	/**
	 * Creates a lazy-loaded {@link MapCodec} instance.
	 *
	 * @param codec The supplier to get the {@link MapCodec} instance from.
	 * @return A lazy {@link MapCodec} instance.
	 */
	public static <A> MapCodec<A> lazyMapCodec(Supplier<MapCodec<A>> codec) {
		Lazy<MapCodec<A>> lazyMapCodec = Lazy.of(codec);
		return new MapCodec<>() {
			@Override
			public <T> RecordBuilder<T> encode(A input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
				return lazyMapCodec.get().encode(input, ops, prefix);
			}

			@Override
			public <T> DataResult<A> decode(DynamicOps<T> ops, MapLike<T> input) {
				return lazyMapCodec.get().decode(ops, input);
			}

			@Override
			public <T> Stream<T> keys(DynamicOps<T> ops) {
				return lazyMapCodec.get().keys(ops);
			}
		};
	}
}
