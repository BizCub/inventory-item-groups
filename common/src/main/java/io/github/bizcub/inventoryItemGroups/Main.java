package io.github.bizcub.inventoryItemGroups;

import io.github.bizcub.inventoryItemGroups.config.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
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
        for (ItemGroup group : Config.get().groups()) {
            if (group.hasTab(selectedTabId))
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
        List<String> tabs = List.of("minecraft:natural_blocks");
        addGroup(defaults, tabs, "dirt", List.of("#minecraft:dirt", "#minecraft:grass_blocks"), Items.DIRT_PATH, Items.FARMLAND);
        addGroup(defaults, tabs, "ice", Items.ICE, Items.PACKED_ICE, Items.BLUE_ICE, Items.BRITTLE_ICE);
        return defaults;
    }

    private static List<ItemGroup> getInitialDefaultGroups() {
        List<ItemGroup> defaults = new ArrayList<>();

        List<String> tabs = List.of("minecraft:building_blocks");
        addGroup(defaults, List.of("minecraft:building_blocks", "minecraft:natural_blocks"), "logs", List.of("#minecraft:logs", "#minecraft:bamboo_blocks", "_log", "_stem"), List.of("stripped", "_wood", "hyphae", "mushroom_stem"));
        addGroup(defaults, tabs, "woods", List.of("wood", "hyphae"), List.of("stripped"));
        addGroup(defaults, tabs, "stripped_logs", List.of("log", "stem", "bamboo_block"));
        addGroup(defaults, tabs, "stripped_woods", List.of("wood", "hyphae"));
        addGroup(defaults, tabs, "stairs", List.of("#minecraft:stairs"));
        addGroup(defaults, tabs, "slabs", List.of("#minecraft:slabs"));
        addGroup(defaults, tabs, "planks", List.of("#minecraft:planks"), Items.BAMBOO_MOSAIC);
        addGroup(defaults, tabs, "fence_gates", List.of("#minecraft:fence_gates"));
        addGroup(defaults, tabs, "fences", List.of("#minecraft:fences"));
        addGroup(defaults, tabs, "trapdoors", List.of("#minecraft:trapdoors"));
        addGroup(defaults, tabs, "doors", List.of("#minecraft:doors"));
        addGroup(defaults, List.of("minecraft:building_blocks", "minecraft:redstone_blocks"), "pressure_plates", List.of("#minecraft:wooden_pressure_plates", "pressure_plate"));
        addGroup(defaults, tabs, "buttons", List.of("#minecraft:buttons"));
        addGroup(defaults, tabs, "bars", List.of("#minecraft:bars"));
        addGroup(defaults, List.of("minecraft:building_blocks", "minecraft:functional_blocks"), "chains", List.of("#minecraft:chains"));
        addGroup(defaults, tabs, "copper", List.of("copper"));
        addGroup(defaults, tabs, "walls", List.of("#minecraft:walls"));
        addGroup(defaults, tabs, "decorative_stone", List.of("bricks", "chiseled", "tiles", "polished"));
        addGroup(defaults, tabs, "sandstone", List.of("sandstone"));

        tabs = List.of("minecraft:colored_blocks");
        addGroup(defaults, tabs, "wool_stairs", List.of("#minecraft:wool_stairs"));
        addGroup(defaults, tabs, "wool_slabs", List.of("#minecraft:wool_slabs"));
        addGroup(defaults, tabs, "wool", List.of("#minecraft:wool"));
        addGroup(defaults, tabs, "carpets", List.of("#minecraft:wool_carpets"));
        addGroup(defaults, tabs, "glazed_terracotta", List.of("#minecraft:glazed_terracotta"));
        addGroup(defaults, tabs, "terracotta", List.of("#minecraft:terracotta"));
        addGroup(defaults, tabs, "concrete_powder", List.of("#minecraft:concrete_powders"));
        addGroup(defaults, tabs, "concrete_stairs", List.of("#minecraft:concrete_stairs"));
        addGroup(defaults, tabs, "concrete_slabs", List.of("#minecraft:concrete_slabs"));
        addGroup(defaults, tabs, "concrete", List.of("#minecraft:concrete"));
        addGroup(defaults, tabs, "glass_panes", List.of("glass_pane"));
        addGroup(defaults, tabs, "glass", List.of("glass"));
        addGroup(defaults, tabs, "cushions", List.of("#minecraft:cushions"));

        List<String> coloredAndFunctional = List.of("minecraft:colored_blocks", "minecraft:functional_blocks");
        addGroup(defaults, coloredAndFunctional, "shulker_boxes", List.of("#minecraft:shulker_boxes"));
        addGroup(defaults, coloredAndFunctional, "candles", List.of("#minecraft:candles"));
        addGroup(defaults, coloredAndFunctional, "banners", List.of("#minecraft:banners"));
        addGroup(defaults, coloredAndFunctional, "beds", List.of("#minecraft:beds"), Items.STRAW_BED);

        tabs = List.of("minecraft:natural_blocks");
        addGroup(defaults, tabs, "ores", List.of("#minecraft:ores", "raw_"), Items.ANCIENT_DEBRIS);
        addGroup(defaults, tabs, "mushrooms", List.of("#minecraft:mushrooms", "mushroom", "fungus"));
        addGroup(defaults, tabs, "saplings", List.of("#minecraft:saplings"), List.of("azalea"));
        addGroup(defaults, tabs, "ground_cover", List.of("fern", "_grass", "bush", "_sprouts", "hanging_moss", "_vines", "shrub"), List.of("_bush"));
        addGroup(defaults, tabs, "seeds", List.of("seeds", "_pod"));
        addGroup(defaults, tabs, "flowers", List.of("#minecraft:flowers"), List.of("#minecraft:leaves", "#minecraft:saplings", "chorus_flower", "spore_blossom"), Items.CRIMSON_ROOTS, Items.WARPED_ROOTS);
        addGroup(defaults, tabs, "leaves", List.of("#minecraft:leaves"));
        addGroup(defaults, tabs, "coral_blocks", List.of("coral_block"));
        addGroup(defaults, tabs, "coral_decorations", List.of("coral"));
        addGroup(defaults, tabs, "stone", List.of("diorite", "andesite", "granite", "tuff", "basalt", "blackstone", "deepslate"), Items.STONE);

        tabs = List.of("minecraft:functional_blocks");
        addGroup(defaults, tabs, "lanterns", List.of("#minecraft:lanterns"));
        addGroup(defaults, List.of("minecraft:functional_blocks", "minecraft:redstone_blocks"), "bulbs", List.of("bulb"));
        addGroup(defaults, tabs, "anvils", List.of("#minecraft:anvil"));
        addGroup(defaults, tabs, "lightning_rods", List.of("#minecraft:lightning_rods"));
        addGroup(defaults, tabs, "shelves", List.of("#minecraft:wooden_shelves"));
        addGroup(defaults, tabs, "hanging_signs", List.of("#minecraft:hanging_signs"));
        addGroup(defaults, tabs, "signs", List.of("#minecraft:signs"));
        addGroup(defaults, tabs, "skulls", List.of("#minecraft:skulls"));
        addGroup(defaults, tabs, "golem_statues", List.of("#minecraft:copper_golem_statues"));
        addGroup(defaults, tabs, "infested_stone", List.of("infested"));
        addGroup(defaults, tabs, "paintings", Items.PAINTING);

        tabs = List.of("minecraft:redstone_blocks");
        addGroup(defaults, tabs, "transport", List.of("minecart", "#minecraft:boats"));
        addGroup(defaults, List.of("minecraft:functional_blocks", "minecraft:redstone_blocks"), "chests", List.of("chest"));
        addGroup(defaults, List.of("minecraft:redstone_blocks", "minecraft:tools_and_utilities"), "rails", List.of("#minecraft:rails"));

        tabs = List.of("minecraft:tools_and_utilities");
        addGroup(defaults, tabs, "shovels", List.of("#minecraft:shovels"));
        addGroup(defaults, tabs, "pickaxes", List.of("#minecraft:pickaxes"));
        addGroup(defaults, tabs, "hoes", List.of("#minecraft:hoes"));
        addGroup(defaults, tabs, "bundles", List.of("#minecraft:bundles"));
        addGroup(defaults, tabs, "harnesses", List.of("#minecraft:harnesses"));
        addGroup(defaults, tabs, "chest_boats", List.of("#minecraft:chest_boats"));
        addGroup(defaults, tabs, "boats", List.of("#minecraft:boats"), List.of("#minecraft:chest_boats"));
        addGroup(defaults, tabs, "minecarts", List.of("minecart"));
        addGroup(defaults, tabs, "discs", List.of("disc"));
        addGroup(defaults, tabs, "goat_horns", Items.GOAT_HORN);
        addGroup(defaults, tabs, "creature_buckets", Items.COD_BUCKET, Items.SALMON_BUCKET, Items.TROPICAL_FISH_BUCKET, Items.PUFFERFISH_BUCKET, Items.AXOLOTL_BUCKET, Items.TADPOLE_BUCKET, Items.SULFUR_CUBE_BUCKET);

        List<String> toolsAndCombat = List.of("minecraft:tools_and_utilities", "minecraft:combat");
        addGroup(defaults, toolsAndCombat, "axes", List.of("#minecraft:axes"));
        addGroup(defaults, toolsAndCombat, "firework_rockets", Items.FIREWORK_ROCKET);

        tabs = List.of("minecraft:combat");
        addGroup(defaults, tabs, "swords", List.of("#minecraft:swords"));
        addGroup(defaults, tabs, "spears", List.of("#minecraft:spears"));
        addGroup(defaults, tabs, "helmets", List.of("#minecraft:head_armor"));
        addGroup(defaults, tabs, "chestplates", List.of("#minecraft:chest_armor"));
        addGroup(defaults, tabs, "leggings", List.of("#minecraft:leg_armor"));
        addGroup(defaults, tabs, "boots", List.of("#minecraft:foot_armor"));
        addGroup(defaults, tabs, "horse_armor", List.of("horse_armor"));
        addGroup(defaults, tabs, "nautilus_armor", List.of("nautilus_armor"));
        addGroup(defaults, tabs, "eggs", List.of("#minecraft:eggs"));
        addGroup(defaults, tabs, "tipped_arrows", Items.TIPPED_ARROW);

        tabs = List.of("minecraft:food_and_drinks");
        addGroup(defaults, tabs, "suspicious_stews", Items.SUSPICIOUS_STEW);
        addGroup(defaults, tabs, "ominous_bottles", Items.OMINOUS_BOTTLE);
        addGroup(defaults, tabs, "splash_potions", Items.SPLASH_POTION);
        addGroup(defaults, tabs, "lingering_potions", Items.LINGERING_POTION);
        addGroup(defaults, tabs, "potions", Items.POTION);
        addGroup(defaults, tabs, "cooked_food", List.of("cooked"));
        addGroup(defaults, tabs, "raw_food", Items.BEEF, Items.PORKCHOP, Items.MUTTON, Items.CHICKEN, Items.RABBIT, Items.COD, Items.SALMON);

        tabs = List.of("minecraft:ingredients");
        addGroup(defaults, tabs, "dyes", List.of("#minecraft:dyes"));
        addGroup(defaults, tabs, "banner_patterns", List.of("#minecraft:loom_patterns"));
        addGroup(defaults, tabs, "pottery_sherds", List.of("#minecraft:decorated_pot_sherds"));
        addGroup(defaults, tabs, "smithing_templates", List.of("smithing_template"));
        addGroup(defaults, tabs, "enchanted_books", Items.ENCHANTED_BOOK);

        return defaults;
    }

    private static void addGroup(List<ItemGroup> list, List<String> tabs, String groupName, Item... equivalentItems) {
        addGroup(list, tabs, groupName, List.of(), List.of(), equivalentItems);
    }

    private static void addGroup(List<ItemGroup> list, List<String> tabs, String groupName, List<String> containedItems, Item... equivalentItems) {
        addGroup(list, tabs, groupName, containedItems, List.of(), equivalentItems);
    }

    private static void addGroup(List<ItemGroup> list, List<String> tabs, String groupName, List<String> containedItems, List<String> nonContainedItems, Item... equivalentItems) {
        ItemGroup group = new ItemGroup();
        group.tabIds.addAll(tabs);
        group.groupName = groupName;
        for (Item item : equivalentItems)
            group.equivalentItems.add(item.toString());
        group.containedItems.addAll(containedItems);
        group.nonContainedItems.addAll(nonContainedItems);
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
