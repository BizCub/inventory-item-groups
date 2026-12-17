package io.github.bizcub.inventoryItemGroups;

import io.github.bizcub.inventoryItemGroups.config.*;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.*;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class Main {
    public static final String MOD_ID = "inventory_item_groups";

    public static ArrayList<Group> groups = new ArrayList<>();
    public static ArrayList<RawGroup> rawDefaultGroups = new ArrayList<>();
    public static CreativeModeTab selectedTab;
    public static Group pendingGroup = null;
    public static ArrayList<ItemStack> tempItemStacks = new ArrayList<>();

    public static void init(boolean hasSimpleConfig) {
        if (hasSimpleConfig) {
            Config.set(SimpleConfig.getInstance().get());
        }
    }

    public static String getTabId(CreativeModeTab tab) {
        Identifier key = BuiltInRegistries.CREATIVE_MODE_TAB.getKey(tab);
        return key != null ? key.toString() : tab.getDisplayName().getString();
    }

    public static List<Component> getTabIds() {
        List<Component> list = new ArrayList<>();

        for (CreativeModeTab creativeModeTab : CreativeModeTabs.allTabs()) {
            String tabId = Main.getTabId(creativeModeTab);
            if (!tabId.equals("minecraft:hotbar") && !tabId.equals("minecraft:search") && !tabId.equals("minecraft:op_blocks") && !tabId.equals("minecraft:inventory")) {
                list.add(
                        Component.translatable(
                                        "text.inventory_item_groups.option.id_of_menu_tabs.element",
                                        Component.literal(creativeModeTab.getDisplayName().getString()),
                                        Component.literal(tabId).withStyle(style -> style
                                                .withHoverEvent(new HoverEvent.ShowText(Component.translatable("chat.copy")))
                                                .withClickEvent(new ClickEvent.CopyToClipboard(tabId))
                                                .withColor(ChatFormatting.WHITE))
                                )
                                .withStyle(ChatFormatting.GRAY)
                );
            }
        }

        return list;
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

        for (ItemStack itemStack : selectedTab.getDisplayItems()) {
            String itemName = itemStack.getItem().toString();

            boolean contained = containedItems.stream().anyMatch(itemName::contains)
                    && nonContainedItems.stream().noneMatch(itemName::contains);

            if (contained || equivalentItems.contains(itemName))
                rawGroup.items.add(itemStack);
        }

        rawDefaultGroups.add(rawGroup);
    }

    public static void createGroups() {
        rawDefaultGroups.clear();
        groups.clear();

        String selectedTabId = getTabId(selectedTab);
        for (ItemGroup group : Config.get().groups()) {
            if (selectedTabId.equals(group.tabId))
                addItems(group.groupName, group.containedItems, group.nonContainedItems, group.equivalentItems);
        }

        rawDefaultGroups.forEach(rawGroup -> groups.add(new Group(getGroupTranslate(rawGroup), selectedTab, rawGroup.items)));
        groups.removeIf(group -> group.getItems().size() < 3);
    }

    private static final List<Supplier<List<ItemGroup>>> DEFAULT_GROUPS_BY_VERSION = List.of(
            Main::getInitialDefaultGroups,
            Main::getVersion2Groups
    );

    public static int getDefaultGroupsVersion() {
        return DEFAULT_GROUPS_BY_VERSION.size();
    }

    public static List<ItemGroup> getDefaultGroups() {
        return getDefaultGroupsAddedAfter(0);
    }

    public static List<ItemGroup> getDefaultGroupsAddedAfter(int version) {
        List<ItemGroup> defaults = new ArrayList<>();
        for (var additions : DEFAULT_GROUPS_BY_VERSION.subList(version, getDefaultGroupsVersion()).reversed()) {
            defaults.addAll(additions.get());
        }
        return defaults;
    }

    private static List<ItemGroup> getVersion2Groups() {
        List<ItemGroup> defaults = new ArrayList<>();
        String tabId = "minecraft:natural_blocks";
        addGroup(defaults, tabId, "dirt", List.of("grass_block", "podzol", "mycelium", "dirt", "farmland"));
        addGroup(defaults, tabId, "ice", List.of(":ice", "packed_ice", "blue_ice", "brittle_ice"), List.of("ice_crystal"));
        return defaults;
    }

    private static List<ItemGroup> getInitialDefaultGroups() {
        List<ItemGroup> defaults = new ArrayList<>();

        String tabId = "minecraft:building_blocks";
        addGroup(defaults, tabId, "logs", List.of("log", "stem", "bamboo_block"), List.of("stripped"));
        addGroup(defaults, tabId, "woods", List.of("wood", "hyphae"), List.of("stripped"));
        addGroup(defaults, tabId, "stripped_logs", List.of("log", "stem", "bamboo_block"));
        addGroup(defaults, tabId, "stripped_woods", List.of("wood", "hyphae"));
        addGroup(defaults, tabId, "stairs", List.of("stair"));
        addGroup(defaults, tabId, "slabs", List.of("slab"));
        addGroup(defaults, tabId, "planks", List.of("planks", "mosaic"));
        addGroup(defaults, tabId, "fence_gates", List.of("fence_gate"));
        addGroup(defaults, tabId, "fences", List.of("fence"));
        addGroup(defaults, tabId, "trapdoors", List.of("trapdoor"));
        addGroup(defaults, tabId, "doors", List.of("door"));
        addGroup(defaults, tabId, "pressure_plates", List.of("pressure_plate"));
        addGroup(defaults, tabId, "buttons", List.of("button"));
        addGroup(defaults, tabId, "bars", List.of("bar"), List.of("cinnabar"));
        addGroup(defaults, tabId, "chains", List.of("chain"));
        addGroup(defaults, tabId, "copper", List.of("copper"));
        addGroup(defaults, tabId, "walls", List.of("wall"));
        addGroup(defaults, tabId, "decorative_stone", List.of("bricks", "chiseled", "tiles", "polished"));
        addGroup(defaults, tabId, "sandstone", List.of("sandstone"));

        tabId = "minecraft:colored_blocks";
        addGroup(defaults, tabId, "wool_stairs", List.of("wool_stairs"));
        addGroup(defaults, tabId, "wool_slabs", List.of("wool_slab"));
        addGroup(defaults, tabId, "wool", List.of("wool"));
        addGroup(defaults, tabId, "carpets", List.of("carpet"));
        addGroup(defaults, tabId, "glazed_terracotta", List.of("glazed_terracotta"));
        addGroup(defaults, tabId, "terracotta", List.of("terracotta"));
        addGroup(defaults, tabId, "concrete_powder", List.of("concrete_powder"));
        addGroup(defaults, tabId, "concrete_stairs", List.of("concrete_stairs"));
        addGroup(defaults, tabId, "concrete_slabs", List.of("concrete_slab"));
        addGroup(defaults, tabId, "concrete", List.of("concrete"));
        addGroup(defaults, tabId, "glass_panes", List.of("glass_pane"));
        addGroup(defaults, tabId, "glass", List.of("glass"));
        addGroup(defaults, tabId, "shulker_boxes", List.of("shulker_box"));
        addGroup(defaults, tabId, "candles", List.of("candle"));
        addGroup(defaults, tabId, "banners", List.of("banner"));
        addGroup(defaults, tabId, "beds", List.of("bed"));
        addGroup(defaults, tabId, "cushions", List.of("_cushion"));

        tabId = "minecraft:natural_blocks";
        addGroup(defaults, tabId, "ores", List.of("_ore", "debris", "raw_"));
        addGroup(defaults, tabId, "mushrooms", List.of("mushroom", "fungus"));
        addGroup(defaults, tabId, "saplings", List.of("sapling", "propagule"));
        addGroup(defaults, tabId, "ground_cover", List.of("fern", "_grass", "bush", "_sprouts", "hanging_moss", "_vines", "shrub"), List.of("_bush"));
        addGroup(defaults, tabId, "seeds", List.of("seeds", "_pod"));
        addGroup(defaults, tabId, "flowers", List.of("dandelion", "poppy", "orchid", "allium", "tulip", "daisy", "cornflower", "torchflower", "azure_bluet", "valley", "cactus_flower", "eyeblossom", "rose", "petals", "wildflower", "crimson_roots", "warped_roots", "sunflower", "peony", "lilac", "pitcher_plant"));
        addGroup(defaults, tabId, "leaves", List.of("leaves"));
        addGroup(defaults, tabId, "coral_blocks", List.of("coral_block"));
        addGroup(defaults, tabId, "coral_decorations", List.of("coral"));
        addGroup(defaults, tabId, "stone", List.of(":stone", "diorite", "andesite", "granite", "tuff", "basalt", "blackstone", "deepslate"));
        addGroup(defaults, tabId, "logs", List.of("log", "stem"));

        tabId = "minecraft:functional_blocks";
        addGroup(defaults, tabId, "lanterns", List.of("lantern"), List.of("sea"));
        addGroup(defaults, tabId, "chains", List.of("chain"));
        addGroup(defaults, tabId, "bulbs", List.of("bulb"));
        addGroup(defaults, tabId, "anvils", List.of("anvil"));
        addGroup(defaults, tabId, "lightning_rods", List.of("lightning_rod"));
        addGroup(defaults, tabId, "shelves", List.of("_shelf"));
        addGroup(defaults, tabId, "hanging_signs", List.of("hanging_sign"));
        addGroup(defaults, tabId, "signs", List.of("sign"));
        addGroup(defaults, tabId, "chests", List.of("chest"));
        addGroup(defaults, tabId, "shulker_boxes", List.of("shulker_box"));
        addGroup(defaults, tabId, "beds", List.of("_bed"));
        addGroup(defaults, tabId, "candles", List.of("candle"));
        addGroup(defaults, tabId, "banners", List.of("banner"));
        addGroup(defaults, tabId, "skulls", List.of("head", "skull"));
        addGroup(defaults, tabId, "golem_statues", List.of("golem_statue"));
        addGroup(defaults, tabId, "infested_stone", List.of("infested"));
        addGroup(defaults, tabId, "paintings", List.of("painting"));

        tabId = "minecraft:redstone_blocks";
        addGroup(defaults, tabId, "bulbs", List.of("bulb"));
        addGroup(defaults, tabId, "pressure_plates", List.of("pressure_plate"));
        addGroup(defaults, tabId, "transport", List.of("minecart", "boat", "_raft"));
        addGroup(defaults, tabId, "chests", List.of("chest"));
        addGroup(defaults, tabId, "rails", List.of("rail"));

        tabId = "minecraft:tools_and_utilities";
        addGroup(defaults, tabId, "shovels", List.of("shovel"));
        addGroup(defaults, tabId, "pickaxes", List.of("pickaxe"));
        addGroup(defaults, tabId, "axes", List.of("axe"));
        addGroup(defaults, tabId, "hoes", List.of("hoe"));
        addGroup(defaults, tabId, "bundles", List.of("bundle"));
        addGroup(defaults, tabId, "firework_rockets", List.of("firework_rocket"));
        addGroup(defaults, tabId, "harnesses", List.of("harness"));
        addGroup(defaults, tabId, "chest_boats", List.of("chest_boat", "chest_raft"));
        addGroup(defaults, tabId, "boats", List.of("boat", "_raft"));
        addGroup(defaults, tabId, "rails", List.of("rail"));
        addGroup(defaults, tabId, "minecarts", List.of("minecart"));
        addGroup(defaults, tabId, "discs", List.of("disc"));
        addGroup(defaults, tabId, "goat_horns", List.of("goat_horn"));
        addGroup(defaults, tabId, "creature_buckets", List.of("cod_bucket", "salmon_bucket", "tropical_fish_bucket", "pufferfish_bucket", "axolotl_bucket", "tadpole_bucket", "sulfur_cube_bucket"));

        tabId = "minecraft:combat";
        addGroup(defaults, tabId, "swords", List.of("sword"));
        addGroup(defaults, tabId, "spears", List.of("spear"));
        addGroup(defaults, tabId, "axes", List.of("axe"));
        addGroup(defaults, tabId, "helmets", List.of("helmet"));
        addGroup(defaults, tabId, "chestplates", List.of("chestplate"));
        addGroup(defaults, tabId, "leggings", List.of("leggings"));
        addGroup(defaults, tabId, "boots", List.of("boots"));
        addGroup(defaults, tabId, "horse_armor", List.of("horse_armor"));
        addGroup(defaults, tabId, "nautilus_armor", List.of("nautilus_armor"));
        addGroup(defaults, tabId, "eggs", List.of("egg"));
        addGroup(defaults, tabId, "tipped_arrows", List.of("tipped_arrow"));
        addGroup(defaults, tabId, "firework_rockets", List.of("firework_rocket"));

        tabId = "minecraft:food_and_drinks";
        addGroup(defaults, tabId, "suspicious_stews", List.of("suspicious_stew"));
        addGroup(defaults, tabId, "ominous_bottles", List.of("ominous_bottle"));
        addGroup(defaults, tabId, "splash_potions", List.of("splash_potion"));
        addGroup(defaults, tabId, "lingering_potions", List.of("lingering_potion"));
        addGroup(defaults, tabId, "potions", List.of("potion"));
        addGroup(defaults, tabId, "cooked_food", List.of("cooked"));
        addGroup(defaults, tabId, "raw_food", List.of("beef", "porkchop", "mutton", "chicken", "rabbit", ":cod", "salmon"), List.of("rabbit_"));

        tabId = "minecraft:ingredients";
        addGroup(defaults, tabId, "dyes", List.of("dye"));
        addGroup(defaults, tabId, "banner_patterns", List.of("banner_pattern"));
        addGroup(defaults, tabId, "pottery_sherds", List.of("pottery_sherd"));
        addGroup(defaults, tabId, "smithing_templates", List.of("smithing_template"));
        addGroup(defaults, tabId, "enchanted_books", List.of("enchanted_book"));

        return defaults;
    }

    private static void addGroup(List<ItemGroup> list, String tabId, String groupName, List<String> containedItems) {
        addGroup(list, tabId, groupName, containedItems, List.of());
    }

    private static void addGroup(List<ItemGroup> list, String tabId, String groupName, List<String> containedItems, List<String> nonContainedItems) {
        ItemGroup group = new ItemGroup();
        group.tabId = tabId;
        group.groupName = groupName;
        group.containedItems = new ArrayList<>(containedItems);
        group.nonContainedItems = new ArrayList<>(nonContainedItems);
        list.add(group);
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
