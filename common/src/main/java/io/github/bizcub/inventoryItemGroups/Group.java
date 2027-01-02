package io.github.bizcub.inventoryItemGroups;

import io.github.bizcub.inventoryItemGroups.config.Config;
import io.github.bizcub.inventoryItemGroups.config.RememberGroups;
import io.github.bizcub.inventoryItemGroups.config.Sort;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

public class Group {
    private record Key(String tabId, String name, int occurrence) {}

    private static final Set<Key> expanded = new HashSet<>();
    private static RememberGroups mode = RememberGroups.NEVER;
    private final Key key;
    private boolean visibility;
    private final CreativeModeTab tab;
    private IndexedItemStack icon;
    private final Component name;
    private final ArrayList<IndexedItemStack> itemStacks = new ArrayList<>();

    public Group(RawGroup raw, CreativeModeTab tab, String tabId, int occurrence) {
        this.name = Main.getGroupTranslate(raw);
        this.tab = tab;
        this.key = new Key(tabId, raw.name, occurrence);
        this.visibility = expanded.contains(key);
        ArrayList<ItemStack> itemStacks = raw.items;
        removeDuplicates(itemStacks);
        sort(itemStacks);

        if (!itemStacks.isEmpty()) {
            this.icon = new IndexedItemStack(itemStacks.getFirst(), -1);

            for (ItemStack itemStack : itemStacks) {
                this.itemStacks.add(new IndexedItemStack(itemStack, -1));
            }
        }
    }

    private void sort(ArrayList<ItemStack> itemStacks) {
        if (Config.get().sort() == Sort.ALPHABETICALLY) {
            itemStacks.sort(Comparator.comparing(stack -> stack.getItem().toString()));
        }
    }

    private void removeDuplicates(ArrayList<ItemStack> list) {
        ArrayList<Group> groupsOnSelectedTab = Main.groupsOnSelectedTab(tab);
        groupsOnSelectedTab.forEach(group -> list.removeAll(group.getItems()));
    }

    public Component getName() {
        return name;
    }

    public CreativeModeTab getTab() {
        return tab;
    }

    public ArrayList<ItemStack> getItems() {
        return this.itemStacks.stream()
                .map(IndexedItemStack::getItemStack)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public ArrayList<IndexedItemStack> getItemsWithIndexes() {
        return this.itemStacks;
    }

    public void setItemWithIndex(ItemStack item, int index) {
        this.itemStacks.forEach(entry -> {
            if (entry.getItemStack().equals(item)) {
                entry.setIndex(index);
            }
        });
    }

    public boolean isVisibility() {
        return visibility;
    }

    public void setVisibility(boolean visibility) {
        this.visibility = visibility;
        if (visibility && mode != RememberGroups.NEVER) expanded.add(key);
        else expanded.remove(key);
    }

    static void updateMode() {
        RememberGroups current = Config.get().rememberGroups();
        if (mode != current) {
            forgetExpanded();
            mode = current;
        }
    }

    public static void forgetExpanded() {
        expanded.clear();
    }

    public ItemStack getIcon() {
        return icon.getItemStack();
    }

    public int getIconIndex() {
        return icon.getIndex();
    }

    public void setIconIndex(int index) {
        this.icon.setIndex(index);
    }
}
