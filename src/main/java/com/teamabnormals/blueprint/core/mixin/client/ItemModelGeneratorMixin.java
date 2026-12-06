package com.teamabnormals.blueprint.core.mixin.client;

import com.teamabnormals.blueprint.core.BlueprintConfig;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.client.renderer.block.model.ItemModelGenerator;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.core.Direction;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.*;

@Mixin(ItemModelGenerator.class)
public abstract class ItemModelGeneratorMixin {

	@Inject(method = "createSideElements", at = @At("HEAD"), cancellable = true)
	private void blueprint$createSideElements(SpriteContents spriteContents, String string, int i, CallbackInfoReturnable<List<BlockElement>> cir) {
		if (!BlueprintConfig.CLIENT.backportItemModelFixes.get())
			return;

		float f = 16.0F / spriteContents.width();
		float g = 16.0F / spriteContents.height();
		Set<Integer> set = blueprint$getSideFaces(spriteContents);
		List<BlockElement> list = new ArrayList<>();

		for (int j : set) {
			int k = j % 4;
			int l = j / 4;
			int m = l % spriteContents.width();
			int n = l / spriteContents.width();
			float o = m;
			float p = n;
			float q = m;
			float r = n;
			Direction direction = blueprint$getDirection(k);

			switch (k) {
				case 0 -> q++;
				case 1 -> {
					q++;
					p++;
					r++;
				}
				case 2 -> r++;
				case 3 -> {
					o++;
					q++;
					r++;
				}
			}

			float s = m + 0.1F;
			float t = m + 1.0F - 0.1F;
			float u;
			float v;

			if (k < 2) {
				u = n + 0.1F;
				v = n + 1.0F - 0.1F;
			} else {
				u = n + 1.0F - 0.1F;
				v = n + 0.1F;
			}

			o *= f;
			q *= f;
			p *= g;
			r *= g;
			p = 16.0F - p;
			r = 16.0F - r;

			Map<Direction, BlockElementFace> map = Map.of(direction, new BlockElementFace(null, i, string, new BlockFaceUV(new float[]{s * f, u * f, t * f, v * g}, 0)));

			switch (k) {
				case 0 -> list.add(new BlockElement(new Vector3f(o, p, 7.5F), new Vector3f(q, p, 8.5F), map, null, true));
				case 1 -> list.add(new BlockElement(new Vector3f(o, r, 7.5F), new Vector3f(q, r, 8.5F), map, null, true));
				case 2 -> list.add(new BlockElement(new Vector3f(o, p, 7.5F), new Vector3f(o, r, 8.5F), map, null, true));
				case 3 -> list.add(new BlockElement(new Vector3f(q, p, 7.5F), new Vector3f(q, r, 8.5F), map, null, true));
			}
		}

		cir.setReturnValue(list);
	}

	@Unique
	private static Set<Integer> blueprint$getSideFaces(SpriteContents spriteContents) {
		int i = spriteContents.width();
		int j = spriteContents.height();
		Set<Integer> set = new HashSet<>();

		spriteContents.getUniqueFrames().forEach(k -> {
			for (int l = 0; l < j; l++) {
				for (int m = 0; m < i; m++) {
					boolean bl = !blueprint$isTransparent(spriteContents, k, m, l, i, j);

					if (bl) {
						blueprint$checkTransition(0, set, spriteContents, k, m, l, i, j);
						blueprint$checkTransition(1, set, spriteContents, k, m, l, i, j);
						blueprint$checkTransition(2, set, spriteContents, k, m, l, i, j);
						blueprint$checkTransition(3, set, spriteContents, k, m, l, i, j);
					}
				}
			}
		});

		return set;
	}

	@Unique
	private static void blueprint$checkTransition(int side, Set<Integer> set, SpriteContents spriteContents, int i, int j, int k, int l, int m) {
		if (blueprint$isTransparent(spriteContents, i, j - (side == 2 ? 1 : side == 3 ? -1 : 0), k - (side == 0 ? 1 : side == 1 ? -1 : 0), l, m)) {
			set.add((k * l + j) * 4 + side);
		}
	}

	@Unique
	private static boolean blueprint$isTransparent(SpriteContents spriteContents, int i, int j, int k, int l, int m) {
		return j < 0 || k < 0 || j >= l || k >= m || spriteContents.isTransparent(i, j, k);
	}

	@Unique
	private static Direction blueprint$getDirection(int i) {
		return switch (i) {
			case 0 -> Direction.UP;
			case 1 -> Direction.DOWN;
			case 2 -> Direction.EAST;
			default -> Direction.WEST;
		};
	}
}
