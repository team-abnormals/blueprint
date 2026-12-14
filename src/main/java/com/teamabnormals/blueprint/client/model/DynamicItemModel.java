package com.teamabnormals.blueprint.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Transformation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.QuadTransformers;
import net.neoforged.neoforge.client.model.SimpleModelState;
import net.neoforged.neoforge.client.model.geometry.UnbakedGeometryHelper;

import javax.annotation.Nullable;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@OnlyIn(Dist.CLIENT)
public class DynamicItemModel implements BakedModel {
	private static final Map<ResourceLocation, List<BakedQuad>> OVERLAY_CACHE = new ConcurrentHashMap<>();

	private final BakedModel model;
	private final ItemOverrides overrideList;

	public DynamicItemModel(String folder, ModelResourceLocation defaultModel, ModelPredicate predicate, Map<ModelResourceLocation, BakedModel> modelManager) {
		this.model = modelManager.get(defaultModel);
		this.overrideList = new Overrides(modelManager, folder, defaultModel, predicate);
	}

	@Override
	public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand) {
		return this.model.getQuads(state, side, rand);
	}

	@Override
	public boolean useAmbientOcclusion() {
		return this.model.useAmbientOcclusion();
	}

	@Override
	public boolean isGui3d() {
		return this.model.isGui3d();
	}

	@Override
	public boolean usesBlockLight() {
		return this.model.usesBlockLight();
	}

	@Override
	public boolean isCustomRenderer() {
		return this.model.isCustomRenderer();
	}

	@Override
	public TextureAtlasSprite getParticleIcon() {
		return this.model.getParticleIcon();
	}

	@Override
	public ItemOverrides getOverrides() {
		return this.overrideList;
	}

	public static class Overrides extends ItemOverrides {
		private final Map<ModelResourceLocation, BakedModel> modelManager;
		private final BakedModel model;
		private final Map<String, ResourceLocation> locationCache;
		private final Map<ResourceLocation, ModelResourceLocation> modelLocations;
		private final ModelPredicate predicate;

		private Overrides(Map<ModelResourceLocation, BakedModel> modelManager, String folder, ModelResourceLocation defaultModel, ModelPredicate predicate) {
			this.predicate = predicate;
			this.modelManager = modelManager;
			this.model = modelManager.get(defaultModel);
			this.locationCache = new HashMap<>();
			this.modelLocations = new HashMap<>();
			for (ResourceLocation location : Minecraft.getInstance().getResourceManager().listResources("models/item/" + folder, s -> s.getPath().endsWith(".json")).keySet()) {
				this.modelLocations.put(
						location.withPath(location.getPath().substring(("models/item/" + folder + "/").length(), location.getPath().length() - ".json".length())),
						ModelResourceLocation.standalone(location.withPath(location.getPath().substring("models/".length(), location.getPath().length() - ".json".length())))
				);
			}
		}

		@Nullable
		@Override
		public BakedModel resolve(BakedModel model, ItemStack stack, @Nullable ClientLevel clientLevel, @Nullable LivingEntity entity, int i) {
			ClientLevel level = clientLevel;
			if (level == null) {
				level = Minecraft.getInstance().level;
			}

			Optional<String> str = this.predicate.test(stack, level, entity);
			if (str.isPresent()) {
				ResourceLocation variant = this.locationCache.computeIfAbsent(str.get(), ResourceLocation::parse);
				if (this.modelLocations.containsKey(variant)) {
					return this.modelManager.get(this.modelLocations.get(variant));
				}
			}

			return this.model;
		}
	}

	public interface ModelPredicate {
		Optional<String> test(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity);
	}

	public static FishBucketPredicate fishBucket() {
		return FishBucketPredicate.INSTANCE;
	}

	public static class FishBucketPredicate implements ModelPredicate {
		private static final FishBucketPredicate INSTANCE = new FishBucketPredicate();

		private FishBucketPredicate() {
		}

		@Override
		public Optional<String> test(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity) {
			CustomData data = stack.getOrDefault(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY);
			if (!data.isEmpty() && level != null) {
				CompoundTag tag = data.copyTag();
				if (tag.contains("BucketVariantTag", Tag.TAG_STRING)) {
					return Optional.of(tag.getString("BucketVariantTag"));
				}
			}

			return Optional.empty();
		}
	}

	public static void register(ModelEvent.RegisterAdditional event, String folder) {
		for (ResourceLocation location : Minecraft.getInstance().getResourceManager().listResources("models/item/" + folder, s -> s.getPath().endsWith(".json")).keySet()) {
			event.register(ModelResourceLocation.standalone(location.withPath(location.getPath().substring("models/".length(), location.getPath().length() - ".json".length()))));
		}
	}

	public static void renderOverlay(ItemRenderer itemRenderer, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay, ItemStack stack, TextureAtlasSprite sprite, BakedModel original) {
		renderOverlay(itemRenderer, poseStack, buffer, packedLight, packedOverlay, stack, sprite, original, -1);
	}

	public static void renderOverlay(ItemRenderer itemRenderer, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay, ItemStack stack, TextureAtlasSprite sprite, BakedModel original, int tintColor) {
		if (!isMissingSprite(sprite)) {
			itemRenderer.render(stack, ItemDisplayContext.FIXED, true, poseStack, buffer, packedLight, packedOverlay, createOverlayModel(sprite, original, tintColor));
		}
	}

	public static String getItemPath(ItemStack stack) {
		return stack.getItemHolder().unwrapKey().map(key -> key.location().getPath()).orElse("");
	}

	public static void bake(ModelEvent.ModifyBakingResult event, ResourceLocation model, String folder, ModelResourceLocation defaultModel, ModelPredicate predicate) {
		event.getModels().put(ModelResourceLocation.inventory(model), new DynamicItemModel(folder, defaultModel, predicate, event.getModels()));
	}

	public static TextureAtlasSprite getSprite(ModelManager manager, ResourceLocation location) {
		return manager.getAtlas(TextureAtlas.LOCATION_BLOCKS).getSprite(location);
	}

	public static boolean isMissingSprite(TextureAtlasSprite sprite) {
		return sprite == null || sprite.contents().name().equals(MissingTextureAtlasSprite.getLocation());
	}

	public static BakedModel createOverlayModel(TextureAtlasSprite sprite, BakedModel original, int tintColor) {
		List<BakedQuad> quads = OVERLAY_CACHE.computeIfAbsent(sprite.contents().name(), location -> {
			List<BlockElement> elements = UnbakedGeometryHelper.createUnbakedItemElements(1, sprite);
			return List.copyOf(UnbakedGeometryHelper.bakeElements(elements, material -> sprite, new SimpleModelState(Transformation.identity())));
		});

		if (tintColor != -1) {
			quads = QuadTransformers.applyingColor(tintColor).process(quads);
		}

		Map<Direction, List<BakedQuad>> culledFaces = new EnumMap<>(Direction.class);
		for (Direction direction : Direction.values()) {
			culledFaces.put(direction, List.of());
		}
		return new SimpleBakedModel(quads, culledFaces, false, false, false, sprite, original.getTransforms(), ItemOverrides.EMPTY);
	}

	public static void wrapModel(ModelEvent.ModifyBakingResult event, Item item) {
		ModelResourceLocation id = ModelResourceLocation.inventory(item.builtInRegistryHolder().key().location());
		BakedModel original = event.getModels().get(id);
		if (original != null) {
			event.getModels().put(id, new WrappedGeneratedItemModel(original));
		}
	}

	public static class WrappedGeneratedItemModel extends BakedModelWrapper<BakedModel> {
		public WrappedGeneratedItemModel(BakedModel original) {
			super(original);
		}

		public BakedModel getOriginal() {
			return this.originalModel;
		}

		@Override
		public BakedModel applyTransform(ItemDisplayContext context, PoseStack poseStack, boolean leftHand) {
			this.originalModel.applyTransform(context, poseStack, leftHand);
			return this;
		}

		@Override
		public boolean isCustomRenderer() {
			return true;
		}
	}
}