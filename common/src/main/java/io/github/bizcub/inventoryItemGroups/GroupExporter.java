package io.github.bizcub.inventoryItemGroups;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.logging.LogUtils;
import io.github.bizcub.inventoryItemGroups.config.ItemGroup;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.pack.PackFormat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public final class GroupExporter {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final SystemToast.SystemToastId TOAST = new SystemToast.SystemToastId();

    public static void export(List<ItemGroup> groups) {
        try {
            List<ItemGroup> custom = customGroups(groups);
            if (custom.isEmpty()) {
                notifyPlayer("empty");
                return;
            }
            var format = SharedConstants.getCurrentVersion().packVersion(PackType.CLIENT_RESOURCES);
            Path file = writePack(Minecraft.getInstance().getResourcePackDirectory(), custom, format);
            notifyPlayer("success", file.getFileName().toString());
        } catch (IllegalArgumentException e) {
            notifyPlayer("invalid", e.getMessage());
        } catch (IOException | RuntimeException e) {
            LogUtils.getLogger().error("Failed to export item groups", e);
            notifyPlayer("failed");
        }
    }

    static List<ItemGroup> customGroups(List<ItemGroup> groups) {
        List<ItemGroup> custom = new ArrayList<>();
        for (ItemGroup group : groups) {
            ItemGroup copy = group.copy();
            copy.tabIds.removeIf(tab -> GroupResources.isStandard(copy.groupName, tab));
            if (copy.tabIds.isEmpty() && !group.tabIds.isEmpty()) continue;
            if (!GroupResources.isValid(copy)) throw new IllegalArgumentException(group.groupName);
            custom.add(copy);
        }
        return custom;
    }

    static Path writePack(Path directory, List<ItemGroup> groups, PackFormat format) throws IOException {
        Files.createDirectories(directory);
        Path temp = Files.createTempFile(directory, "iig-", ".tmp");
        try {
            try (var zip = new ZipOutputStream(Files.newOutputStream(temp))) {
                var version = List.of(format.major(), format.minor());
                write(zip, "pack.mcmeta", Map.of("pack", Map.of("min_format", version, "max_format", version,
                        "description", "Inventory Item Groups")));
                write(zip, "assets/" + Main.MOD_ID + "/groups/" + UUID.randomUUID() + ".json", Map.of("groups", groups));
            }
            for (int i = 1; ; i++) {
                String suffix = i == 1 ? "" : " (" + i + ")";
                try {
                    return Files.move(temp, directory.resolve("IIG Groups" + suffix + ".zip"));
                } catch (FileAlreadyExistsException ignored) {
                }
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private static void write(ZipOutputStream zip, String name, Object data) throws IOException {
        zip.putNextEntry(new ZipEntry(name));
        zip.write(GSON.toJson(data).getBytes(StandardCharsets.UTF_8));
        zip.closeEntry();
    }

    private static void notifyPlayer(String key, Object... args) {
        SystemToast.addOrUpdate(Minecraft.getInstance().gui.toastManager(), TOAST,
                Component.literal("Inventory Item Groups"), Component.translatable("text.inventory_item_groups.export." + key, args));
    }
}
