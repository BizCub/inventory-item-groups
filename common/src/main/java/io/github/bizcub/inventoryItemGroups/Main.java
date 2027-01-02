package io.github.bizcub.inventoryItemGroups;

import io.github.bizcub.inventoryItemGroups.config.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class Main {
    public static final String MOD_ID = "inventory_item_groups";

    public static ArrayList<Group> groups = new ArrayList<>();
    public static ArrayList<RawGroup> rawDefaultGroups = new ArrayList<>();
    public static CreativeModeTab selectedTab;
    public static Group pendingGroup = null;
    public static ArrayList<ItemStack> tempItemStacks = new ArrayList<>();

    private static boolean hasSimpleConfig;

    public static void init(boolean loaded) {
        hasSimpleConfig = loaded;
    }

    static void loadConfig() {
        if (hasSimpleConfig && !Config.isLoaded()) {
            Config.set(SimpleConfig.getInstance().get());
        }
    }

    public static String getTabId(CreativeModeTab tab) {
        Identifier key = BuiltInRegistries.CREATIVE_MODE_TAB.getKey(tab);
        return key != null ? key.toString() : tab.getDisplayName().getString();
    }

    public static int calculateIndex(List<Slot> slots, int slotIndex) {
        if (slots.isEmpty()) return -1;

        int result;
        int secondItemIndex = slots.size() >= 2 ? tempItemStacks.indexOf(slots.get(1).getItem()) : -1;

        if (secondItemIndex >= 0) {
            result = secondItemIndex;
            if (!slots.get(0).getItem().equals(slots.get(1).getItem())) result--;
        } else {
            result = tempItemStacks.indexOf(slots.getFirst().getItem());
        }

        if (result < 0) result = 0;
        return result + slotIndex;
    }

    public static ArrayList<Group> groupsOnSelectedTab(CreativeModeTab selectedTab) {
        ArrayList<Group> groupsOnSelectedTab = new ArrayList<>();
        groups.forEach(group -> {
            if (selectedTab.equals(group.getTab()))
                groupsOnSelectedTab.add(group);
        });
        return groupsOnSelectedTab;
    }

    public static Group findGroupByIndex(int index) {
        for (Group group : groups) {
            if (group.getIconIndex() == index || group.getItemsWithIndexes().stream().anyMatch(entry -> entry.getIndex() == index)) {
                return group;
            }
        }
        return null;
    }

    public static void setIndexes() {
        ArrayList<Group> groupsOnSelectedTab = groupsOnSelectedTab(selectedTab);
        ArrayList<ItemStack> newStack = new ArrayList<>(tempItemStacks);

        for (Group group : groupsOnSelectedTab) {
            boolean setIcon = false;
            for (ItemStack itemStack : group.getItems()) {
                int firstIndex = newStack.indexOf(itemStack);
                int lastIndex = newStack.lastIndexOf(itemStack);
                if (newStack.contains(itemStack)) {
                    if (group.isVisibility()) {
                        if (firstIndex != lastIndex && !setIcon) {
                            group.setIconIndex(firstIndex);
                            group.setItemWithIndex(itemStack, lastIndex);
                            setIcon = true;
                        } else
                            group.setItemWithIndex(itemStack, firstIndex);
                    } else {
                        group.setIconIndex(firstIndex);
                        group.getItems().forEach(item1 ->
                            group.setItemWithIndex(item1, -1));
                    }
                }
            }
        }
    }

    private static void addItems(String groupName, List<String> containedItems, List<String> nonContainedItems, List<String> equivalentItems) {
        RawGroup rawGroup = new RawGroup();
        rawGroup.name = groupName;
        ItemFilter included = ItemFilter.parse(containedItems);
        ItemFilter excluded = ItemFilter.parse(nonContainedItems);

        for (ItemStack itemStack : selectedTab.getDisplayItems()) {
            String itemName = itemStack.getItem().toString();

            boolean contained = included.matches(itemStack, itemName) && !excluded.matches(itemStack, itemName);

            if (contained || equivalentItems.contains(itemName))
                rawGroup.items.add(itemStack);
        }

        rawDefaultGroups.add(rawGroup);
    }

    public static void createGroups() {
        rawDefaultGroups.clear();
        groups.clear();

        String selectedTabId = getTabId(selectedTab);
        addGroups(Config.get().groups(), selectedTabId);
        addGroups(GroupResources.additionalGroups(), selectedTabId);

        Group.updateMode();
        var occurrences = new HashMap<String, Integer>();
        for (RawGroup raw : rawDefaultGroups) {
            groups.add(new Group(raw, selectedTab, selectedTabId, occurrences.merge(raw.name, 1, Integer::sum)));
        }
        groups.removeIf(group -> group.getItems().size() < 3);
    }

    private static void addGroups(List<ItemGroup> definitions, String selectedTabId) {
        for (ItemGroup group : definitions) {
            if (group.hasTab(selectedTabId))
                addItems(group.groupName, group.containedItems, group.nonContainedItems, group.equivalentItems);
        }
    }

    public static Component getGroupTranslate(RawGroup rawGroup) {
        String key = "group_name.inventory_item_groups." + rawGroup.name;
        Language language = Language.getInstance();
        if (language.has(key)) {
            return Component.translatable(key);
        }
        if (language.has(rawGroup.name)) {
            return Component.translatable(rawGroup.name);
        }
        return Component.literal(rawGroup.name);
    }
}
