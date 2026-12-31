package com.snellefiets.daycreatures.animal;

import java.util.function.Function;

import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Facing;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** An item of its own: the numbers of Minecraft's spawn eggs are shared by all mods and may clash. */
public final class ItemCreatureEgg extends Item {

    /** What an egg lets into the world. */
    public interface Content {

        /**
         * @param feet x, y and z
         * @param name of the egg, {@code null} if nobody gave it one
         * @return has anything come out of it?
         */
        boolean release(World world, double[] feet, String name);
    }

    private final int shell;
    private final int pattern;
    private final Content content;

    @SideOnly(Side.CLIENT)
    private IIcon spots;

    public ItemCreatureEgg(String name, int shell, int pattern, Content content) {
        this.shell = shell;
        this.pattern = pattern;
        this.content = content;
        setUnlocalizedName(name);
        setCreativeTab(CreativeTabs.tabMisc);
    }

    /** One animal, with the name of the egg if it has one. */
    public static Content animal(Function<World, ? extends EntityLiving> kind) {
        return (world, feet, name) -> {
            EntityLiving animal = kind.apply(world);
            animal.setLocationAndAngles(feet[0], feet[1], feet[2], world.rand.nextFloat() * 360, 0);
            animal.rotationYawHead = animal.renderYawOffset = animal.rotationYaw;
            if (name != null) animal.setCustomNameTag(name);
            return world.spawnEntityInWorld(animal);
        };
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ) {
        if (world.isRemote) return true;
        x += Facing.offsetsXForSide[side];
        y += Facing.offsetsYForSide[side];
        z += Facing.offsetsZForSide[side];
        if (!player.canPlayerEdit(x, y, z, side, stack)) return false;
        Material material = world.getBlock(x, y, z)
            .getMaterial();
        if (material.isSolid()) return false;
        release(stack, player, new double[] { x + 0.5, y, z + 0.5 });
        return true;
    }

    /** On water that is too deep to click on the ground. */
    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (world.isRemote) return stack;
        MovingObjectPosition hit = getMovingObjectPositionFromPlayer(world, player, true);
        if (hit == null || hit.typeOfHit != MovingObjectType.BLOCK) return stack;
        int x = hit.blockX;
        int y = hit.blockY;
        int z = hit.blockZ;
        boolean isWater = world.getBlock(x, y, z)
            .getMaterial() == Material.water;
        if (isWater && player.canPlayerEdit(x, y, z, hit.sideHit, stack)) {
            release(stack, player, new double[] { x + 0.5, y + 0.5, z + 0.5 });
        }
        return stack;
    }

    private void release(ItemStack stack, EntityPlayer player, double[] feet) {
        String name = stack.hasDisplayName() ? stack.getDisplayName() : null;
        boolean isUsed = content.release(player.worldObj, feet, name);
        if (isUsed && !player.capabilities.isCreativeMode) stack.stackSize--;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getColorFromItemStack(ItemStack stack, int pass) {
        return pass == 0 ? shell : pattern;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean requiresMultipleRenderPasses() {
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamageForRenderPass(int damage, int pass) {
        return pass == 0 ? itemIcon : spots;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        itemIcon = register.registerIcon("spawn_egg");
        spots = register.registerIcon("spawn_egg_overlay");
    }
}
