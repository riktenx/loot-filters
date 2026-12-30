package com.lootfilters.ast.leaf;

import com.lootfilters.LootFiltersPlugin;
import com.lootfilters.ast.LeafCondition;
import com.lootfilters.model.PluginTileItem;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.List;
import java.util.stream.Collectors;

import static com.lootfilters.util.TextUtil.isInfixWildcard;

@EqualsAndHashCode(callSuper = false)
@ToString
public class ItemNameCondition extends LeafCondition {
    private final List<String> names;

    public ItemNameCondition(List<String> names) {
        this.names = names.stream().map(String::toLowerCase).collect(Collectors.toList());
    }

    public ItemNameCondition(String name) {
        this(List.of(name));
    }

    @Override
    public boolean test(LootFiltersPlugin plugin, PluginTileItem item) {
        for (var name : names) {
            if (test(item.getLowercaseName(), name)) {
                return true;
            }
        }
        return false;
    }

    private boolean test(String name, String target) {
        if (!target.contains("*")) {
            return name.equals(target);
        } else if (target.equals("*")) {
            return true;
        } else if (target.startsWith("*") && target.endsWith("*")) {
            return name.contains(target.substring(1, target.length() - 1));
        } else if (target.startsWith("*")) {
            return name.endsWith(target.substring(1));
        } else if (target.endsWith("*")) {
            return name.startsWith(target.substring(0, target.length() - 1));
        } else if (isInfixWildcard(target)) {
            var index = target.indexOf('*');
            var before = target.substring(0, index);
            var after = target.substring(index + 1);
            return name.startsWith(before) && name.endsWith(after);
        }
        return name.equals(target);
    }

    @Override
    public Boolean testItemType(LootFiltersPlugin plugin, PluginTileItem item) {
        return test(plugin, item);
    }
}
