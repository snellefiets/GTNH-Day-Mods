package com.snellefiets.daylightball;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import com.gtnewhorizons.angelica.api.IDynamicLightProducer;

import cpw.mods.fml.common.Optional;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * The light ball in the inventory. A right-click throws it. Angelica asks the item for its luminance, in the hand just
 * like in the world. If Angelica is missing, Forge removes the interface while loading.
 */
@Optional.Interface(iface = "com.gtnewhorizons.angelica.api.IDynamicLightProducer", modid = "angelica")
public class ItemLightBall extends Item implements IDynamicLightProducer {

    /**
     * Two thirds above the usual maximum of 15. Angelica fades linearly with distance and limits only the result to 15:
     * up to 3 blocks it is fully bright, after that 66 % brighter everywhere than with 15. It never reaches further
     * than 7.75 blocks.
     */
    private static final int LUMINANCE = 25;

    /** Water dims: up to 2 blocks as on land, further away still half to two thirds of the brightness. */
    private static final int LUMINANCE_UNDER_WATER = 20;

    @Override
    public int getLuminance(ItemStack stack) {
        return UnderwaterGlow.isActive() ? LUMINANCE_UNDER_WATER : LUMINANCE;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        ItemStack one = stack.copy();
        one.stackSize = 1;
        if (!player.capabilities.isCreativeMode) --stack.stackSize;
        // Sound as with the snowball
        world.playSoundAtEntity(player, "random.bow", 0.5F, 0.4F / (itemRand.nextFloat() * 0.4F + 0.8F));
        if (!world.isRemote) world.spawnEntityInWorld(EntityLightBall.thrown(player, one));
        return stack;
    }

    /** For Forge: this item has its own class in the world. */
    @Override
    public boolean hasCustomEntity(ItemStack stack) {
        return true;
    }

    /** Forge calls this for every dropped item before it enters the world. With null it would stay as it is. */
    @Override
    public Entity createEntity(World world, Entity dropped, ItemStack stack) {
        return dropped instanceof EntityItem item ? EntityLightBall.insteadOf(item, stack) : null;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List<String> lines, boolean advanced) {
        lines.add(StatCollector.translateToLocal(getUnlocalizedName() + ".tooltip.1"));
        lines.add(StatCollector.translateToLocal(getUnlocalizedName() + ".tooltip.2"));
    }
}
