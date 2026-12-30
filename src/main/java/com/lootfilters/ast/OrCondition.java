package com.lootfilters.ast;

import com.lootfilters.LootFiltersPlugin;
import com.lootfilters.model.PluginTileItem;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.List;

@EqualsAndHashCode(callSuper = false)
@ToString
public class OrCondition extends Condition {
    private final List<Condition> rules;

    public OrCondition(List<Condition> rules) {
        this.rules = rules;
    }

    public OrCondition(Condition left, Condition right) {
        this.rules = List.of(left, right);
    }

    @Override
    public boolean test(LootFiltersPlugin plugin, PluginTileItem item) {
        for (var rule : rules) {
            if (rule.test(plugin, item)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public Boolean testItemType(LootFiltersPlugin plugin, PluginTileItem item) {
        Boolean result = false;
        for (var rule : rules) {
            var ruleResult = rule.testItemType(plugin, item);
            if (ruleResult == null) {
                result = null;
            } else if (ruleResult) {
                return true;
            }
        }
        return result;
    }
}
