package io.github.bizcub.inventoryItemGroups.config;

import java.util.Locale;

public enum Icon {
    SINGLE, ANIMATED, STACKED;

    public String getKey() {
        return "enum.icon." + name().toLowerCase(Locale.ROOT);
    }
}
