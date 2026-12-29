package io.github.bizcub.inventoryItemGroups.config;

import com.mojang.logging.LogUtils;
import io.github.bizcub.inventoryItemGroups.Main;
import io.github.bizcub.simpleConfigLib.autoconfig.selector.SelectorIcon;
import io.github.bizcub.simpleConfigLib.autoconfig.selector.SelectorEntry;
import io.github.bizcub.simpleConfigLib.autoconfig.selector.StringSelectorProvider;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class CreativeTabProvider implements StringSelectorProvider {
    private static final Set<String> EXCLUDED = Set.of(
            "minecraft:hotbar", "minecraft:search", "minecraft:op_blocks", "minecraft:inventory");

    @Override
    public List<SelectorEntry> entries() {
        List<SelectorEntry> entries = new ArrayList<>();
        for (CreativeModeTab tab : CreativeModeTabs.allTabs()) {
            String id = Main.getTabId(tab);
            if (!EXCLUDED.contains(id)) {
                entries.add(new SelectorEntry(id, tab.getDisplayName(), icon(tab, id)));
            }
        }
        return entries;
    }

    @Override
    public SelectorEntry resolve(String value) {
        for (CreativeModeTab tab : CreativeModeTabs.allTabs()) {
            if (value.equals(Main.getTabId(tab)) && !EXCLUDED.contains(value)) {
                return new SelectorEntry(value, tab.getDisplayName(), icon(tab, value));
            }
        }
        return new SelectorEntry(value, Component.literal(value));
    }

    private static SelectorIcon icon(CreativeModeTab tab, String id) {
        if (Minecraft.getInstance().level == null) {
            return (graphics, x, y) -> graphics.text(Minecraft.getInstance().font, "?", x + 5, y + 4, 0xFFAAAAAA);
        }
        try {
            return SelectorIcon.item(tab.getIconItem());
        } catch (RuntimeException e) {
            LogUtils.getLogger().warn("Cannot create creative tab icon for {}", id, e);
            return null;
        }
    }
}
