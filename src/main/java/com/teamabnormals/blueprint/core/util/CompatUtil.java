package com.teamabnormals.blueprint.core.util;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.fml.ModList;

/**
 * A utility class containing some small useful information repeatedly used between Team Abnormals' mods for easier integration
 *
 * @author bageldotjpg
 */
public final class CompatUtil {
	/**
	 * The two mods most Team Abnormals mods need to add as a soft dependency to add support for
	 */
	public static final String BOATLOAD = "boatload";
	public static final String WOODWORKS = "woodworks";

	/**
	 * The only two external mods Team Abnormals supports, and their respective Creative Tabs
	 */
	public static final String FARMERS_DELIGHT = "farmersdelight";
	public static final ResourceKey<CreativeModeTab> FARMERS_DELIGHT_TAB = ResourceKey.create(Registries.CREATIVE_MODE_TAB, ResourceLocation.fromNamespaceAndPath(FARMERS_DELIGHT, FARMERS_DELIGHT));

	public static final String VANILLA_BACKPORT = "vanillabackport";
	public static final ResourceKey<CreativeModeTab> VANILLA_BACKPORT_TAB = ResourceKey.create(Registries.CREATIVE_MODE_TAB, ResourceLocation.fromNamespaceAndPath(VANILLA_BACKPORT, "vanilla_backport"));

	/**
	 * Wood-variant items often insert before their respective bamboo variant during Creative Mode Tab insertion and are thus reused across many mods
	 */
	public static final ResourceLocation AZALEA_LEAF_PILE = ResourceLocation.fromNamespaceAndPath(WOODWORKS, "azalea_leaf_pile");
	public static final ResourceLocation BAMBOO_LADDER = ResourceLocation.fromNamespaceAndPath(WOODWORKS, "bamboo_ladder");
	public static final ResourceLocation BAMBOO_BEEHIVE = ResourceLocation.fromNamespaceAndPath(WOODWORKS, "bamboo_beehive");
	public static final ResourceLocation BAMBOO_BOOKSHELF = ResourceLocation.fromNamespaceAndPath(WOODWORKS, "bamboo_bookshelf");
	public static final ResourceLocation BAMBOO_CLOSET = ResourceLocation.fromNamespaceAndPath(WOODWORKS, "bamboo_closet");
	public static final ResourceLocation TRAPPED_BAMBOO_CLOSET = ResourceLocation.fromNamespaceAndPath(WOODWORKS, "trapped_bamboo_closet");
	public static final ResourceLocation BAMBOO_CABINET = ResourceLocation.fromNamespaceAndPath(FARMERS_DELIGHT, "bamboo_cabinet");
	public static final ResourceLocation BAMBOO_SHELF = ResourceLocation.withDefaultNamespace("bamboo_shelf");

	/**
	 * Helpers for checking that the above mods are loaded
	 */

	public static boolean boatload() {
		return ModList.get().isLoaded(BOATLOAD);
	}

	public static boolean woodworks() {
		return ModList.get().isLoaded(WOODWORKS);
	}

	public static boolean farmersDelight() {
		return ModList.get().isLoaded(FARMERS_DELIGHT);
	}

	public static boolean vanillaBackport() {
		return ModList.get().isLoaded(VANILLA_BACKPORT);
	}
}