package com.lootfilters;

import com.lootfilters.model.PluginTileItem;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Items of one type share the rules that could match it, but not the answers that depend on the item itself. */
public class LootFilterTest {
    private static final int COAL = 453;
    private static final int BONES = 526;

    private final LootFiltersPlugin plugin = mock(LootFiltersPlugin.class);

    @Before
    public void setUp() {
        when(plugin.getConfig()).thenReturn(mock(LootFiltersConfig.class));
    }

    @Test
    public void quantityIsCheckedForEachItem() throws Exception {
        var filter = filter("rule (name:\"Coal\" && quantity:>10) { hidden = true; }");
        assertHidden(false, filter, item(COAL, "Coal", 1, 0));
        assertHidden(true, filter, item(COAL, "Coal", 11, 0));
        assertHidden(false, filter, item(COAL, "Coal", 1, 0));
    }

    @Test
    public void notIsCheckedForEachItem() throws Exception {
        var filter = filter("rule (!(name:\"Coal\" && ownership:1)) { hidden = true; }");
        assertHidden(false, filter, item(COAL, "Coal", 1, 1));
        assertHidden(true, filter, item(COAL, "Coal", 1, 0));
        assertHidden(true, filter, item(BONES, "Bones", 1, 1));
    }

    @Test
    public void eitherSideOfOrCanMatch() throws Exception {
        var filter = filter("rule (name:\"Coal\" || quantity:>10) { hidden = true; }");
        assertHidden(true, filter, item(COAL, "Coal", 1, 0));
        assertHidden(false, filter, item(BONES, "Bones", 1, 0));
        assertHidden(true, filter, item(BONES, "Bones", 11, 0));
    }

    @Test
    public void laterRulesStillApplyInOrder() throws Exception {
        var filter = filter("apply (name:\"Coal\") { hidden = true; }\n"
                + "rule (quantity:>10) { hidden = false; }\n"
                + "rule (name:\"Coal\") { menuSort = 5; }\n"
                + "rule (name:\"Coal\") { menuSort = 9; }");
        assertHidden(false, filter, item(COAL, "Coal", 11, 0));
        assertHidden(true, filter, item(COAL, "Coal", 1, 0));
        assertEquals(5, filter.findMatch(plugin, item(COAL, "Coal", 1, 0)).getMenuSort());
    }

    @Test
    public void aChangedFilterStartsAgain() throws Exception {
        var filter = filter("rule (name:\"Coal\") { hidden = true; }");
        assertHidden(true, filter, item(COAL, "Coal", 1, 0));
        var changed = filter.toBuilder().setRules(filter("rule (name:\"Bones\") { hidden = true; }").getRules()).build();
        assertHidden(false, changed, item(COAL, "Coal", 1, 0));
        assertHidden(true, changed, item(BONES, "Bones", 1, 0));
    }

    private static LootFilter filter(String source) throws Exception {
        return LootFilter.fromSource("test", source);
    }

    private void assertHidden(boolean expected, LootFilter filter, PluginTileItem item) {
        assertEquals(expected, filter.findMatch(plugin, item).isHidden());
    }

    private static PluginTileItem item(int id, String name, int quantity, int ownership) {
        var item = mock(PluginTileItem.class);
        when(item.getId()).thenReturn(id);
        when(item.getName()).thenReturn(name);
        when(item.getLowercaseName()).thenReturn(name.toLowerCase());
        when(item.getQuantity()).thenReturn(quantity);
        when(item.getOwnership()).thenReturn(ownership);
        return item;
    }
}
