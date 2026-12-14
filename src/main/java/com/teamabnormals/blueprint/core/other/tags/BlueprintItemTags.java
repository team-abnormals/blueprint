package com.teamabnormals.blueprint.core.other.tags;

import com.teamabnormals.blueprint.core.Blueprint;
import com.teamabnormals.blueprint.core.util.TagUtil;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class BlueprintItemTags {
	@Deprecated(forRemoval = true)
	public static final TagKey<Item> MILK = TagUtil.itemTag("c", "milk");
	@Deprecated(forRemoval = true)
	public static final TagKey<Item> PUMPKINS = TagUtil.itemTag("c", "pumpkins");
	public static final TagKey<Item> HORSE_ARMOR = TagUtil.itemTag("c", "horse_armor");
	public static final TagKey<Item> MINECARTS = TagUtil.itemTag("c", "minecarts");

	public static final TagKey<Item> LADDERS = TagUtil.itemTag("c", "ladders");

	public static final TagKey<Item> CHESTS_ALLOWED_IN_VEHICLES = TagUtil.itemTag("c", "chests/allowed_in_vehicles");

	public static final TagKey<Item> WOODEN_CHESTS = itemTag("wooden_chests");
	public static final TagKey<Item> WOODEN_TRAPPED_CHESTS = itemTag("wooden_trapped_chests");
	public static final TagKey<Item> WOODEN_LADDERS = itemTag("wooden_ladders");
	public static final TagKey<Item> WOODEN_BEEHIVES = itemTag("wooden_beehives");
	public static final TagKey<Item> WOODEN_BOOKSHELVES = itemTag("wooden_bookshelves");
	public static final TagKey<Item> WOODEN_CHISELED_BOOKSHELVES = itemTag("wooden_chiseled_bookshelves");

	public static final TagKey<Item> WOODEN_BOARDS = TagUtil.itemTag("woodworks", "wooden_boards");
	public static final TagKey<Item> LEAF_PILES = TagUtil.itemTag("woodworks", "leaf_piles");

	public static final TagKey<Item> FURNACE_BOATS = TagUtil.itemTag("boatload", "furnace_boats");
	public static final TagKey<Item> LARGE_BOATS = TagUtil.itemTag("boatload", "large_boats");

	public static final TagKey<Item> WOODEN_SHELVES = TagUtil.itemTag("minecraft", "wooden_shelves");
	public static final TagKey<Item> WOODEN_CABINETS = TagUtil.itemTag("farmersdelight", "cabinets/wooden");
	public static final TagKey<Item> KNIVES = TagUtil.itemTag("farmersdelight", "tools/knives");
	public static final TagKey<Item> TOOLS_KNIFE = TagUtil.itemTag("c", "tools/knife");

	private static TagKey<Item> itemTag(String name) {
		return TagUtil.itemTag(Blueprint.MOD_ID, name);
	}
}