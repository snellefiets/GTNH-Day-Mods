package com.snellefiets.daycreatures.hook;

import java.util.Collection;
import java.util.Set;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.snellefiets.daycreatures.DayCreaturesItems;

/** Our spawn eggs lie where all others are. */
@Mixin(CreativeModeTab.class)
abstract class CreativeModeTabMixin {

    @Shadow
    private Collection<ItemStack> displayItems;
    @Shadow
    private Set<ItemStack> displayItemsSearchTab;

    @Inject(method = "buildContents", at = @At("TAIL"))
    private void addOurs(CreativeModeTab.ItemDisplayParameters shown, CallbackInfo info) {
        if (!hasEggs()) return;
        for (Item egg : DayCreaturesItems.eggs()) {
            ItemStack stack = new ItemStack(egg);
            displayItems.add(stack);
            // The tab for searching collects what all others have
            displayItemsSearchTab.add(stack);
        }
    }

    private boolean hasEggs() {
        CreativeModeTab self = (CreativeModeTab) (Object) this;
        boolean isSearch = self.getType() == CreativeModeTab.Type.SEARCH;
        return !isSearch && displayItems.stream()
            .anyMatch(stack -> stack.is(Items.CHICKEN_SPAWN_EGG));
    }
}
