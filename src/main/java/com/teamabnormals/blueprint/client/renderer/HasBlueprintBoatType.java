package com.teamabnormals.blueprint.client.renderer;

import com.teamabnormals.blueprint.core.registry.BlueprintBoatTypes;

/**
 * The interface for getting the type belonging to a Blueprint Boat.
 *
 * @author SmellyModder (Luke Tonon)
 */
@Deprecated(forRemoval = true) // Use NeoForge's enum extension for adding new boat types
public interface HasBlueprintBoatType {
	/**
	 * Gets this Blueprint Boat's {@link BlueprintBoatTypes.BlueprintBoatType} instance.
	 *
	 * @return This Blueprint Boat's {@link BlueprintBoatTypes.BlueprintBoatType} instance.
	 */
	BlueprintBoatTypes.BlueprintBoatType getBoatType();
	void setBoatType(BlueprintBoatTypes.BlueprintBoatType boatType);
}
