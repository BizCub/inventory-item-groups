package io.github.bizcub.inventoryItemGroups.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.bizcub.inventoryItemGroups.Group;
import io.github.bizcub.inventoryItemGroups.Main;
import io.github.bizcub.inventoryItemGroups.config.Config;
import io.github.bizcub.inventoryItemGroups.config.RememberGroups;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.Collection;

@Mixin(CreativeModeInventoryScreen.class)
public class CreativeModeInventoryScreenMixin {

    @Shadow private static CreativeModeTab selectedTab;

    @WrapOperation(method = "showTab", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/CreativeModeTab;getDisplayItems()Ljava/util/Collection;"))
    private Collection<ItemStack> iig$groupsImplementation(CreativeModeTab selectedTab, Operation<Collection<ItemStack>> original) {
        Main.selectedTab = selectedTab;
        Main.createGroups();

        ArrayList<Group> groupsOnSelectedTab = Main.groupsOnSelectedTab(selectedTab);
        ArrayList<ItemStack> newStack = new ArrayList<>(original.call(selectedTab));
        ArrayList<ItemStack> removeItems = new ArrayList<>();

        for (Group group : groupsOnSelectedTab) {
            removeItems.addAll(group.getItems());
            removeItems.remove(group.getIcon());
        }

        newStack.removeAll(removeItems);
        for (Group group : groupsOnSelectedTab) {
            if (!group.isVisibility()) continue;
            int icon = newStack.indexOf(group.getIcon());
            if (icon >= 0) newStack.addAll(icon + 1, group.getItems());
        }

        Main.tempItemStacks = newStack;
        Main.setIndexes();
        return newStack;
    }

    @Inject(method = "slotClicked", at = @At("HEAD"), cancellable = true)
    private void iig$toggleInsteadOfCarry(SlotWidget slotWidget, int slotId, int buttonNum, ContainerInput containerInput, CallbackInfo ci) {
        if (slotWidget == null || (containerInput != ContainerInput.PICKUP && containerInput != ContainerInput.QUICK_MOVE)) return;
        var slots = ((CreativeModeInventoryScreen) (Object) this).getMenu().slots;
        Slot slot = slotWidget.slot();
        if (slot.index < 0 || slot.index > 44 || slot.index >= slots.size() || slots.get(slot.index) != slot) return;

        int index = Main.calculateIndex(slots, slot.index);
        Group group = Main.findGroupByIndex(index);
        if (group != null && selectedTab.equals(group.getTab()) && group.getIconIndex() == index) {
            Main.pendingGroup = group;
            ci.cancel();
        }
    }

    @Inject(method = "showTab", at = @At("HEAD"))
    private void iig$updateSelectedTab(CreativeModeTab tab, CallbackInfo ci) {
        Main.pendingGroup = null;
        Main.selectedTab = tab;
    }

    @Inject(method = "removed", at = @At("HEAD"))
    private void iig$closeInventory(CallbackInfo ci) {
        Main.pendingGroup = null;
        if (Config.get().rememberGroups() != RememberGroups.SESSION) Group.forgetExpanded();
    }
}
