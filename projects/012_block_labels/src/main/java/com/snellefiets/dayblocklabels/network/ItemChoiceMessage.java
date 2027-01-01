package com.snellefiets.dayblocklabels.network;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import com.snellefiets.dayblocklabels.label.ItemPicture;
import com.snellefiets.dayblocklabels.window.LabelContainer;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/**
 * The player puts an item into a slot or takes it out. It does not have to be theirs, NEI also supplies what they
 * never had. It never becomes more than a picture.
 */
public final class ItemChoiceMessage implements IMessage {

    /** Number of the open window, as assigned by Minecraft. */
    int windowId;
    int slot;
    /** {@code null} removes the item. */
    ItemStack item;

    /** Forge needs this one. */
    public ItemChoiceMessage() {}

    public ItemChoiceMessage(int windowId, int slot, ItemStack item) {
        this.windowId = windowId;
        this.slot = slot;
        // Already shortened here, otherwise the message would be too large with a full backpack
        this.item = item == null ? null : ItemPicture.of(item);
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeInt(windowId);
        buffer.writeByte(slot);
        ByteBufUtils.writeItemStack(buffer, item);
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        windowId = buffer.readInt();
        slot = buffer.readByte();
        item = ByteBufUtils.readItemStack(buffer);
    }

    public static final class Handler implements IMessageHandler<ItemChoiceMessage, IMessage> {

        @Override
        public IMessage onMessage(ItemChoiceMessage choice, MessageContext context) {
            EntityPlayer player = context.getServerHandler().playerEntity;
            if (player.openContainer instanceof LabelContainer container && container.windowId == choice.windowId) {
                container.setItem(player, choice.slot, choice.item);
            }
            return null;
        }
    }
}
