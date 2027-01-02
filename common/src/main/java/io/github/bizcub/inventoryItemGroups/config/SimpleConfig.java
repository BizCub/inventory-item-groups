package io.github.bizcub.inventoryItemGroups.config;

import io.github.bizcub.inventoryItemGroups.GroupExporter;
import io.github.bizcub.inventoryItemGroups.GroupResources;
import io.github.bizcub.inventoryItemGroups.Main;
import io.github.bizcub.simpleConfigLib.autoconfig.ConfigHolder;
import io.github.bizcub.simpleConfigLib.autoconfig.ConfigSide;
import io.github.bizcub.simpleConfigLib.autoconfig.annotation.*;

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

    @DependsOn(field = "icon", value = "ANIMATED", hide = true)
    @DecimalSlider(min = 0.1, max = 10, step = 0.1)
    public double animationInterval = Config.super.animationInterval();

    @EnumConfig(translate = true)
    public RememberGroups rememberGroups = Config.super.rememberGroups();

    @ListConfig(addToFront = true, translateElements = true, expandElements = false,
            elementNameField = "groupName", elementNamePrefix = "group_name." + Main.MOD_ID + ".")
    public List<ItemGroup> groups = Config.super.groups();

    @Button
    public void exportResourcePack() {
        GroupExporter.export(groups);
    }

    private boolean migrateGroups() {
        boolean tabsMigrated = false;
        for (ItemGroup group : groups) {
            if (group != null) tabsMigrated |= group.migrateTabs();
        }

        int currentVersion = GroupResources.defaultVersion();
        if (groupsVersion >= currentVersion) {
            return tabsMigrated;
        }

        var updatedGroups = new ArrayList<>(groups);
        int insertIndex = 0;
        for (ItemGroup addition : GroupResources.defaultsAfter(Math.max(groupsVersion, LEGACY_GROUPS_VERSION))) {
            if (updatedGroups.stream().noneMatch(group -> group != null
                    && group.hasTab(addition.tabIds.getFirst()) && addition.groupName.equals(group.groupName))) {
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
    public RememberGroups rememberGroups() {
        return rememberGroups;
    }

    @Override
    public List<ItemGroup> groups() {
        return this.groups;
    }
}
