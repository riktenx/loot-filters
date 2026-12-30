package com.lootfilters.ast.leaf;

import com.lootfilters.LootFiltersPlugin;
import com.lootfilters.ast.LeafCondition;
import com.lootfilters.model.PluginTileItem;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.util.List;

@Getter
@EqualsAndHashCode(callSuper = false)
@ToString
public class ItemIdCondition extends LeafCondition {
    private final List<Integer> ids;

    public ItemIdCondition(List<Integer> ids) {
        this.ids = ids;
    }

    public ItemIdCondition(int id) {
        this.ids = List.of(id);
    }

    @Override
    public boolean test(LootFiltersPlugin plugin, PluginTileItem item) {
        var itemId = item.getId();
        for (int id : ids) {
            if (id == itemId) {
                return true;
            }
        }
        return false;
    }

    @Override
    public Boolean testItemType(LootFiltersPlugin plugin, PluginTileItem item) {
        return test(plugin, item);
    }
}
