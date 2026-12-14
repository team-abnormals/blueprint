* Backported `#minecraft:cannot_replace_below_tree_trunk` tag and functionality, for better controlling what blocks under trees get replaced with dirt
* Set the CreativeModeTabContentsPopulator setup event to run on LOW event priority, to better allow modifying mods tabs (but you can still use LOWEST if you need to do further modification via the event)
* Streamlined some of WoodSetProperties
* Added CompatUtil, to ease some repeated constants among the mods we add compatibility for