package io.github.bizcub.inventoryItemGroups;

import com.google.gson.JsonPrimitive;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

record ItemFilter(List<String> parts, List<TagKey<Item>> tags) {
    private static final Codec<TagKey<Item>> TAG_CODEC = TagKey.hashedCodec(Registries.ITEM);

    static ItemFilter parse(List<String> entries) {
        List<String> parts = new ArrayList<>();
        List<TagKey<Item>> tags = new ArrayList<>();
        for (String entry : entries) {
            TAG_CODEC.parse(JsonOps.INSTANCE, new JsonPrimitive(entry)).result()
                    .ifPresentOrElse(tags::add, () -> parts.add(entry));
        }
        return new ItemFilter(parts, tags);
    }

    boolean matches(ItemStack stack, String itemId) {
        for (String part : parts) {
            if (itemId.contains(part)) return true;
        }
        for (TagKey<Item> tag : tags) {
            if (stack.typeHolder().is(tag)) return true;
        }
        return false;
    }
}
