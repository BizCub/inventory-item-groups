package io.github.bizcub.inventoryItemGroups.config;

import io.github.bizcub.inventoryItemGroups.Main;
import io.github.bizcub.simpleConfigLib.autoconfig.ConfigHolder;
import io.github.bizcub.simpleConfigLib.autoconfig.ConfigSide;
import io.github.bizcub.simpleConfigLib.autoconfig.annotation.*;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

@AutoConfig(name = Main.MOD_ID, side = ConfigSide.CLIENT, translate = true, snakeCaseKeys = true)
public class SimpleConfig implements Config {
    private static final int LEGACY_GROUPS_VERSION = 1;

    @HiddenInGui
    private int groupsVersion;

    public static ConfigHolder<SimpleConfig> getInstance() {
        var holder = ConfigHolder.register(SimpleConfig.class);
        if (holder.get().migrateGroups()) {
            holder.save();
        }
        return holder;
    }

    @EnumConfig(translate = true)
    public Sort sort = Config.super.sort();

    @EnumConfig(translate = true)
    public Icon icon = Config.super.icon();

    @DependsOn(field = "icon", value = "ANIMATED")
    @DecimalSlider(min = 0.1, max = 10, step = 0.1)
    public double animationInterval = Config.super.animationInterval();

    @ListConfig(addToFront = true, translateElements = true)
    public List<ItemGroup> groups = Config.super.groups();

    @ListConfig(editable = false)
    public List<Component> idOfMenuTabs = Main.getTabIds();

    private boolean migrateGroups() {
        int currentVersion = Main.getDefaultGroupsVersion();
        if (groupsVersion >= currentVersion) {
            return false;
        }

        var updatedGroups = new ArrayList<>(groups);
        int insertIndex = 0;
        for (ItemGroup addition : Main.getDefaultGroupsAddedAfter(Math.max(groupsVersion, LEGACY_GROUPS_VERSION))) {
            if (updatedGroups.stream().noneMatch(group -> group != null
                    && addition.tabId.equals(group.tabId) && addition.groupName.equals(group.groupName))) {
                updatedGroups.add(insertIndex++, addition);
            }
        }
        groups = updatedGroups;
        groupsVersion = currentVersion;
        return true;
    }

    @Override
    public Sort sort() {
        return this.sort;
    }

    @Override
    public Icon icon() {
        return icon;
    }

    @Override
    public double animationInterval() {
        return animationInterval;
    }

    @Override
    public List<ItemGroup> groups() {
        return this.groups;
    }
}
