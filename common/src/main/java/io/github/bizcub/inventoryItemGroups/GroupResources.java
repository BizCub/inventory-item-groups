package io.github.bizcub.inventoryItemGroups;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import io.github.bizcub.inventoryItemGroups.config.ItemGroup;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;

public final class GroupResources {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new Gson();
    private static final Set<String> MOD_PACKS = Set.of(Main.MOD_ID, "mod:" + Main.MOD_ID, "mod/" + Main.MOD_ID, "mod_resources");
    private static List<Definition> defaults = List.of();
    private static List<ItemGroup> additionalGroups = List.of();

    private record Definition(int version, ItemGroup group) {}

    private static void loadDefaults(ResourceManager manager) {
        var files = new TreeMap<Identifier, Resource>();
        manager.listPacks().filter(pack -> MOD_PACKS.contains(pack.packId())).forEach(pack ->
                pack.listResources(PackType.CLIENT_RESOURCES, Main.MOD_ID, "standard_groups", (id, stream) -> {
                    if (id.getPath().endsWith(".json")) files.put(id, new Resource(pack, stream));
                }));
        List<Definition> definitions = new ArrayList<>();
        files.forEach((id, resource) -> {
            try (var reader = resource.openAsReader()) {
                definitions.addAll(read(reader, true));
            } catch (IOException | RuntimeException e) {
                throw new IllegalStateException("Failed to load " + id + " from " + resource.sourcePackId(), e);
            }
        });
        if (definitions.isEmpty()) throw new IllegalStateException("No standard groups found for " + Main.MOD_ID);
        definitions.sort(Comparator.comparingInt(Definition::version).reversed());
        defaults = List.copyOf(definitions);
    }

    private static List<Definition> read(Reader reader, boolean defaults) {
        List<Definition> result = new ArrayList<>();
        for (var entry : GSON.fromJson(reader, JsonObject.class).getAsJsonArray("groups")) {
            JsonObject json = entry.getAsJsonObject();
            ItemGroup group = GSON.fromJson(json, ItemGroup.class);
            if (!isValid(group)) throw new IllegalArgumentException("Invalid group: " + group.groupName);
            int version = defaults && json.has("version") ? json.get("version").getAsInt() : 1;
            result.add(new Definition(version, group));
        }
        return result;
    }

    static boolean isValid(ItemGroup group) {
        return !(group.groupName.isBlank() || group.tabIds.isEmpty()
                    || group.containedItems.isEmpty() && group.equivalentItems.isEmpty()
                    || List.of(group.tabIds, group.containedItems, group.nonContainedItems, group.equivalentItems)
                    .stream().flatMap(List::stream).anyMatch(String::isBlank));
    }

    static boolean isStandard(String name, String tab) {
        return defaults.stream().anyMatch(entry -> entry.group().groupName.equals(name) && entry.group().hasTab(tab));
    }

    public static int defaultVersion() {
        return defaults.getFirst().version();
    }

    public static List<ItemGroup> defaultsAfter(int version) {
        List<ItemGroup> groups = new ArrayList<>();
        for (Definition definition : defaults) {
            if (definition.version() > version) groups.add(definition.group().copy());
        }
        return groups;
    }

    public static void reload(ResourceManager manager) {
        if (defaults.isEmpty()) loadDefaults(manager);
        Main.loadConfig();

        List<ItemGroup> groups = new ArrayList<>();
        var resources = manager.listResources("groups", id -> id.getNamespace().equals(Main.MOD_ID)
                && id.getPath().endsWith(".json"));
        new TreeMap<>(resources).forEach((id, resource) -> {
            try (var reader = resource.openAsReader()) {
                for (Definition definition : read(reader, false)) groups.add(definition.group());
            } catch (IOException | RuntimeException e) {
                LOGGER.warn("Skipping {} from {}", id, resource.sourcePackId(), e);
            }
        });
        additionalGroups = List.copyOf(groups);
    }

    static List<ItemGroup> additionalGroups() {
        return additionalGroups;
    }
}
