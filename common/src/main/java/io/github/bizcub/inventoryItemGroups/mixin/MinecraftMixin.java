package io.github.bizcub.inventoryItemGroups.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.bizcub.inventoryItemGroups.Group;
import io.github.bizcub.inventoryItemGroups.GroupResources;
import io.github.bizcub.inventoryItemGroups.Main;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.server.packs.resources.ReloadableResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftMixin {

    @Unique Screen newScreen;

    @ModifyExpressionValue(method = "<init>", at = @At(value = "NEW", target = "net/minecraft/server/packs/resources/ReloadableResourceManager"))
    private ReloadableResourceManager iig$registerGroups(ReloadableResourceManager manager) {
        manager.registerReloadListener((ResourceManagerReloadListener) GroupResources::reload);
        return manager;
    }

    @Inject(method = "disconnect(Lnet/minecraft/client/gui/screens/Screen;ZZ)V", at = @At("HEAD"))
    private void iig$forgetExpandedGroups(CallbackInfo ci) {
        Group.forgetExpanded();
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void iig$clearGroups(CallbackInfo ci) {
        Screen currentScreen = Minecraft.getInstance().gui.screen();
        if (currentScreen != null) {
            if (newScreen != null && !currentScreen.equals(newScreen) && !(currentScreen instanceof CreativeModeInventoryScreen)) {
                Main.groups.clear();
            }
            newScreen = currentScreen;
        } else {
            Main.groups.clear();
        }
    }
}
