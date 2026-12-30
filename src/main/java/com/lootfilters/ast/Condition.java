package com.lootfilters.ast;

import com.lootfilters.LootFiltersPlugin;
import com.lootfilters.model.PluginTileItem;

public abstract class Condition {
    public abstract boolean test(LootFiltersPlugin plugin, PluginTileItem item);

    /**
     * The answer for every item with this one's id, or null if it depends on the individual item, such as its quantity
     * or where it is.
     */
    public Boolean testItemType(LootFiltersPlugin plugin, PluginTileItem item) {
        return null;
    }
}
