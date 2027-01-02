package io.github.bizcub.inventoryItemGroups.config;

import io.github.bizcub.simpleConfigLib.autoconfig.annotation.HiddenInGui;
import io.github.bizcub.simpleConfigLib.autoconfig.annotation.StringSelector;
import io.github.bizcub.simpleConfigLib.autoconfig.annotation.ListConfig;
import io.github.bizcub.simpleConfigLib.autoconfig.annotation.Tooltip;
import io.github.bizcub.simpleConfigLib.autoconfig.selector.ItemProvider;

import java.util.ArrayList;
import java.util.List;

public class ItemGroup {
    public String groupName = "";

    @Tooltip
    @StringSelector(CreativeTabProvider.class)
    @ListConfig(expanded = true)
    public List<String> tabIds = new ArrayList<>();

    @HiddenInGui
    private String tabId;

    @Tooltip
    @StringSelector(ItemProvider.class)
    @ListConfig(addToFront = true, expanded = true)
    public List<String> equivalentItems = new ArrayList<>();

    @Tooltip
    @ListConfig(addToFront = true)
    public List<String> containedItems = new ArrayList<>();

    @Tooltip
    @ListConfig(addToFront = true)
    public List<String> nonContainedItems = new ArrayList<>();

    public ItemGroup copy() {
        ItemGroup copy = new ItemGroup();
        copy.groupName = groupName;
        copy.tabIds.addAll(tabIds);
        copy.equivalentItems.addAll(equivalentItems);
        copy.containedItems.addAll(containedItems);
        copy.nonContainedItems.addAll(nonContainedItems);
        return copy;
    }

    public boolean hasTab(String id) {
        return tabIds.contains(id);
    }

    boolean migrateTabs() {
        if (tabId == null) return false;

        if (!tabId.isBlank()) {
            tabIds.remove(tabId);
            tabIds.addFirst(tabId);
        }
        tabId = null;
        return true;
    }
}
