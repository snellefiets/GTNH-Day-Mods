package com.snellefiets.daywaterflows.mop;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

import com.snellefiets.daylib.api.WorldLiquid;
import com.snellefiets.daywaterflows.DayWaterFlows;
import com.snellefiets.daywaterflows.bucket.LiquidTargeting;
import com.snellefiets.daywaterflows.flow.ExtraFeature;
import com.snellefiets.daywaterflows.flow.LiquidFlow;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * A right-click collects from one block and around it until it is full, with {@link OneBlockKey} only from that block.
 * While sneaking it pours everything out again. For Forge it is not a container, otherwise a machine would take any
 * number of L from it, and odd amounts would remain.
 */
public class ItemMopBucket extends Item {

    private static final String TEXT = DayWaterFlows.MOD_ID + ".mop_bucket.";

    public ItemMopBucket(String name) {
        setUnlocalizedName(DayWaterFlows.MOD_ID + "." + name);
        setTextureName(DayWaterFlows.MOD_ID + ":" + name);
        setCreativeTab(CreativeTabs.tabTools);
        setMaxStackSize(1);
    }

    // Contents --------------------------------------------------------------------------------

    public static MopContents contents(ItemStack bucket) {
        return MopContents.read(bucket.getTagCompound());
    }

    /** An empty one has no NBT, so that all empty ones are equal. */
    private static void write(ItemStack bucket, MopContents contents) {
        NBTTagCompound nbt = bucket.hasTagCompound() ? bucket.getTagCompound() : new NBTTagCompound();
        contents.write(nbt);
        bucket.setTagCompound(nbt.hasNoTags() ? null : nbt);
    }

    // Clicks ----------------------------------------------------------------------------------

    /** The client does not guess. One tick later the server tells it what is in the bucket. */
    @Override
    public ItemStack onItemRightClick(ItemStack bucket, World world, EntityPlayer player) {
        if (world.isRemote || !ExtraFeature.MOP_BUCKET.isRunning()) {
            return bucket;
        }
        MovingObjectPosition target = target(world, player);
        if (target != null && target.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK
            && world.canMineBlock(player, target.blockX, target.blockY, target.blockZ)) {
            MopContents before = contents(bucket);
            MopContents after = click(new MopClick(world, player, bucket, target), player, before);
            if (after != before) {
                write(bucket, after);
            }
        }
        return bucket;
    }

    private static MopContents click(MopClick click, EntityPlayer player, MopContents before) {
        if (player.isSneaking()) {
            return click.pourOut(before);
        }
        return OneBlockKey.isHeldBy(player) ? click.mopUpHere(before) : click.mopUpAround(before);
    }

    /** Minecraft itself hits full blocks, partial ones are found by the search of the normal bucket. */
    private MovingObjectPosition target(World world, EntityPlayer player) {
        MovingObjectPosition minecraft = getMovingObjectPositionFromPlayer(world, player, true);
        MovingObjectPosition partial = LiquidFlow.isHere(world) ? LiquidTargeting.findPartial(world, player, minecraft)
            : null;
        return partial == null ? minecraft : partial;
    }

    // Appearance ------------------------------------------------------------------------------

    /** Eighths of a block. Stands on the picture in the inventory, nothing on an empty one. */
    public static String label(ItemStack bucket) {
        MopContents contents = contents(bucket);
        return contents.isEmpty() ? null : String.valueOf(contents.steps);
    }

    public static boolean isFull(ItemStack bucket) {
        return contents(bucket).isFull();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack bucket, EntityPlayer player, List<String> lines, boolean advanced) {
        MopContents contents = contents(bucket);
        lines.add(
            contents.isEmpty() ? StatCollector.translateToLocal(TEXT + "empty")
                : StatCollector.translateToLocalFormatted(
                    TEXT + "contents",
                    displayName(contents.liquid),
                    contents.steps,
                    contents.liters()));
        lines.add(StatCollector.translateToLocal(TEXT + "help1"));
        lines.add(StatCollector.translateToLocalFormatted(TEXT + "help2", OneBlockKey.displayName()));
        lines.add(StatCollector.translateToLocalFormatted(TEXT + "help3", sneakKey()));
    }

    @SideOnly(Side.CLIENT)
    private static String sneakKey() {
        return GameSettings.getKeyDisplayString(Minecraft.getMinecraft().gameSettings.keyBindSneak.getKeyCode());
    }

    private static String displayName(String liquid) {
        Fluid fluid = FluidRegistry.getFluid(liquid);
        return fluid == null ? liquid : fluid.getLocalizedName(new FluidStack(fluid, WorldLiquid.LITERS_PER_STEP));
    }

    /** Two layers: behind it the normal bucket, as the texture pack in use draws it, and the mop in front. */
    @Override
    @SideOnly(Side.CLIENT)
    public boolean requiresMultipleRenderPasses() {
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(ItemStack bucket, int pass) {
        return pass > 0 ? itemIcon : normalBucket(contents(bucket)).getIconIndex();
    }

    /** Whoever asks this way does not know the contents. */
    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamageForRenderPass(int damage, int pass) {
        return pass > 0 ? itemIcon : Items.bucket.getIconFromDamage(0);
    }

    /** Any amount looks like a full one. A liquid that has no bucket looks like water. */
    private static ItemStack normalBucket(MopContents contents) {
        ItemStack empty = new ItemStack(Items.bucket);
        if (contents.isEmpty()) {
            return empty;
        }
        FluidStack full = FluidRegistry.getFluidStack(contents.liquid, FluidContainerRegistry.BUCKET_VOLUME);
        ItemStack filled = FluidContainerRegistry.fillFluidContainer(full, empty);
        return filled == null ? new ItemStack(Items.water_bucket) : filled;
    }
}
