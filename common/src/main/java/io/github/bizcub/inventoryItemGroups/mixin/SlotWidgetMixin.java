package io.github.bizcub.inventoryItemGroups.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.bizcub.inventoryItemGroups.Group;
import io.github.bizcub.inventoryItemGroups.IndexedItemStack;
import io.github.bizcub.inventoryItemGroups.Main;
import io.github.bizcub.inventoryItemGroups.config.Config;
import io.github.bizcub.inventoryItemGroups.config.Icon;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(SlotWidget.class)
public abstract class SlotWidgetMixin {

    @Shadow @Final private Slot slot;

    @Unique
    private int iig$getGroupIndex() {
        if (!(Minecraft.getInstance().gui.screen() instanceof CreativeModeInventoryScreen screen)
                || Main.selectedTab == null || slot.index < 0 || slot.index > 44) {
            return -1;
        }
        List<Slot> slots = screen.getMenu().slots;
        if (slot.index >= slots.size() || slots.get(slot.index) != slot) {
            return -1;
        }
        return Main.calculateIndex(slots, slot.index);
    }

    @Unique
    private void iig$renderSprite(GuiGraphicsExtractor graphics, String location, int offset, int size) {
        SlotWidget widget = (SlotWidget) (Object) this;
        Identifier sprite = Identifier.fromNamespaceAndPath(Main.MOD_ID, "container/" + location);
        graphics.blitSprite(GuiPipeline.TEXTURED, sprite, widget.getX() + offset, widget.getY() + offset, size, size);
    }

    @WrapOperation(method = "extractWidgetRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/Slot;getItem()Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack iig$renderItems(Slot slot, Operation<ItemStack> original) {
        ItemStack real = original.call(slot);
        int index = iig$getGroupIndex();
        if (index < 0 || Config.get().icon() != Icon.ANIMATED) {
            return real;
        }

        Group group = Main.findGroupByIndex(index);
        if (group == null || !Main.selectedTab.equals(group.getTab()) || group.getIconIndex() != index
                || !ItemStack.isSameItem(real, group.getIcon())) return real;

        var items = group.getItemsWithIndexes();
        long intervalMillis = Math.clamp(Math.round(Config.get().animationInterval() * 1000), 100L, 10000L);
        return items.get(Math.floorMod(Util.getMillis() / intervalMillis, items.size())).getItemStack();
    }

    @WrapOperation(method = "extractWidgetRenderState", at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;item(Lnet/minecraft/world/item/ItemStack;III)V"),
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fakeItem(Lnet/minecraft/world/item/ItemStack;III)V")
    })
    private void iig$renderDiagonalIcons(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y, int seed, Operation<Void> original) {
        int index = Config.get().icon() == Icon.STACKED ? iig$getGroupIndex() : -1;
        Group group = index < 0 ? null : Main.findGroupByIndex(index);
        if (group == null || !Main.selectedTab.equals(group.getTab()) || group.getIconIndex() != index
                || !ItemStack.isSameItem(stack, group.getIcon()) || group.getItemsWithIndexes().size() < 2) {
            original.call(graphics, stack, x, y, seed);
            return;
        }

        List<IndexedItemStack> items = group.getItemsWithIndexes();
        int count = Math.min(3, items.size());
        int size = count == 3 ? 8 : 10;
        var pose = graphics.pose();
        for (int i = count - 1; i >= 0; i--) {
            int offset = i * (16 - size) / (count - 1);
            int itemIndex = i == 0 ? 0 : i == count - 1 ? items.size() - 1 : items.size() / 2;
            ItemStack item = items.get(itemIndex).getItemStack();
            pose.pushMatrix();
            try {
                pose.translate(x + offset, y + 16 - size - offset);
                pose.scale(size / 16.0f);
                original.call(graphics, item, 0, 0, seed);
            } finally {
                pose.popMatrix();
            }
        }
    }

    @Inject(method = "extractWidgetRenderState", at = @At("HEAD"))
    private void iig$renderSlotSprites(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        int index = iig$getGroupIndex();
        if (index < 0 || !slot.isActive()) {
            return;
        }
        for (Group group : Main.groupsOnSelectedTab(Main.selectedTab)) {
            if (group.isVisibility()) {
                if (group.getIconIndex() == index)
                    iig$renderSprite(graphics, "icon_slot", 0, 18);

                for (IndexedItemStack entry : group.getItemsWithIndexes())
                    if (entry.getIndex() == index)
                        iig$renderSprite(graphics, "item_slot", 0, 18);
            }
        }
    }

    @Inject(method = "extractWidgetRenderState", at = @At("TAIL"))
    private void iig$renderVisibilitySprites(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        int index = iig$getGroupIndex();
        if (index < 0) {
            return;
        }
        for (Group group : Main.groupsOnSelectedTab(Main.selectedTab)) {
            if (group.getIconIndex() == index) {
                iig$renderSprite(graphics, group.isVisibility() ? "minus" : "plus", 1, 16);
            }
        }
    }

    @WrapOperation(method = "updateTooltip", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/inventory/SlotWidget$TooltipProvider;forSlot(Lnet/minecraft/world/inventory/Slot;)Lnet/minecraft/client/gui/components/Tooltip;"))
    private Tooltip iig$renderGroupName(SlotWidget.TooltipProvider provider, Slot slot, Operation<Tooltip> original) {
        int index = iig$getGroupIndex();
        Group group = index < 0 ? null : Main.findGroupByIndex(index);

        return (group != null && Main.selectedTab.equals(group.getTab()) && index == group.getIconIndex())
                ? Tooltip.createForItem(List.of(group.getName()), ItemStack.EMPTY)
                : original.call(provider, slot);
    }
}
