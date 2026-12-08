* Deprecated BlueprintBoat, BlueprintChestBoat, BlueprintBoatType, and more in favor of using NeoForge's Boat.Type enum extension
* Fixed Bamboo Raft with Chest and Cherry Boat with Chest not having the updated `#c:chests/allowed_in_vehicles` item tag
* Added `#c:minecarts` item tag
* Backported some item model fixes from 1.21.11
  * This helps with the rendering of dynamic item models and fixes a bug with trimmed armor rendering
  * This can be disabled in the config if it causes any problems