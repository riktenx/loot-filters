package com.lootfilters.ast;

import com.lootfilters.LootFiltersPlugin;
import com.lootfilters.model.PluginTileItem;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.List;

@EqualsAndHashCode(callSuper = false)
@ToString
public class AndCondition extends Condition {
    private final List<Condition> rules;

    public AndCondition(List<Condition> rules) {
        this.rules = rules;
    }

    public AndCondition(Condition left, Condition right) {
        this.rules = List.of(left, right);
    }

    @Override
    public boolean test(LootFiltersPlugin plugin, PluginTileItem item) {
        for (var rule : rules) {
            if (!rule.test(plugin, item)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public Boolean testItemType(LootFiltersPlugin plugin, PluginTileItem item) {
        Boolean result = true;
        for (var rule : rules) {
            var ruleResult = rule.testItemType(plugin, item);
            if (ruleResult == null) {
                result = null;
            } else if (!ruleResult) {
                return false;
            }
        }
        return result;
    }
}
