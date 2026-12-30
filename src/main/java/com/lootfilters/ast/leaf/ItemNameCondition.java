package com.lootfilters.ast.leaf;

import com.lootfilters.LootFiltersPlugin;
import com.lootfilters.ast.LeafCondition;
import com.lootfilters.model.PluginTileItem;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.List;

import static com.lootfilters.util.TextUtil.isInfixWildcard;

@EqualsAndHashCode(callSuper = false)
@ToString
public class ItemNameCondition extends LeafCondition {
    private final List<String> names;

    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private final Matcher[] matchers;

    public ItemNameCondition(List<String> names) {
        this.names = names;
        this.matchers = names.stream().map(Matcher::new).toArray(Matcher[]::new);
    }

    public ItemNameCondition(String name) {
        this(List.of(name));
    }

    @Override
    public boolean test(LootFiltersPlugin plugin, PluginTileItem item) {
        for (var matcher : matchers) {
            if (matcher.test(item)) {
                return true;
            }
        }
        return false;
    }

    private enum MatchType { ANY, CONTAINS, ENDS_WITH, STARTS_WITH, INFIX, EXACT }

    /**
     * A name with its wildcards worked out up front, since every rule can be tested against every item that spawns.
     */
    private static class Matcher {
        private final MatchType type;
        private final String text;
        private final String suffix;

        private Matcher(String target) {
            var lowercase = target.toLowerCase();
            var infixSuffix = "";
            if (target.equals("*")) {
                type = MatchType.ANY;
                text = "";
            } else if (target.startsWith("*") && target.endsWith("*")) {
                type = MatchType.CONTAINS;
                text = lowercase.substring(1, lowercase.length() - 1);
            } else if (target.startsWith("*")) {
                type = MatchType.ENDS_WITH;
                text = lowercase.substring(1);
            } else if (target.endsWith("*")) {
                type = MatchType.STARTS_WITH;
                text = lowercase.substring(0, lowercase.length() - 1);
            } else if (isInfixWildcard(target)) {
                type = MatchType.INFIX;
                text = lowercase.substring(0, lowercase.indexOf('*'));
                infixSuffix = lowercase.substring(lowercase.indexOf('*') + 1);
            } else {
                type = MatchType.EXACT;
                text = target;
            }
            suffix = infixSuffix;
        }

        private boolean test(PluginTileItem item) {
            switch (type) {
                case ANY: return true;
                case CONTAINS: return item.getLowercaseName().contains(text);
                case ENDS_WITH: return item.getLowercaseName().endsWith(text);
                case STARTS_WITH: return item.getLowercaseName().startsWith(text);
                case INFIX: return item.getLowercaseName().startsWith(text) && item.getLowercaseName().endsWith(suffix);
                default: return item.getName().equalsIgnoreCase(text);
            }
        }
    }

    @Override
    public Boolean testItemType(LootFiltersPlugin plugin, PluginTileItem item) {
        return test(plugin, item);
    }
}
