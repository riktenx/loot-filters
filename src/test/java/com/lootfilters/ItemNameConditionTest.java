package com.lootfilters;

import com.lootfilters.ast.leaf.ItemNameCondition;
import com.lootfilters.model.PluginTileItem;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ItemNameConditionTest {
    @Test
    public void matchesWildcardsIgnoringCase() {
        assertMatch(true, "Dragon bones", "*");
        assertMatch(true, "Dragon bones", "dragon BONES");
        assertMatch(false, "Dragon bones", "Dragon");
        assertMatch(true, "Dragon bones", "DRAGON*");
        assertMatch(false, "Baby dragon bones", "Dragon*");
        assertMatch(true, "Dragon bones", "*Bones");
        assertMatch(false, "Bones to peaches", "*Bones");
        assertMatch(true, "Baby dragon bones", "*Dragon*");
        assertMatch(true, "Dragon bones", "Dra*NES");
        assertMatch(false, "Dragon bones", "Dra*x");
    }

    @Test
    public void matchesAnyOfSeveralNames() {
        var condition = new ItemNameCondition(List.of("Coal", "*ore", "Dragon*"));
        assertEquals(true, condition.test(null, named("Iron ore")));
        assertEquals(false, condition.test(null, named("Iron bar")));
    }

    private static void assertMatch(boolean expected, String name, String target) {
        assertEquals(name + " against " + target, expected, new ItemNameCondition(target).test(null, named(name)));
    }

    private static PluginTileItem named(String name) {
        var item = mock(PluginTileItem.class);
        when(item.getName()).thenReturn(name);
        when(item.getLowercaseName()).thenReturn(name.toLowerCase());
        return item;
    }
}
