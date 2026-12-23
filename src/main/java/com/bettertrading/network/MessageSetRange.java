package com.bettertrading.network;

import net.minecraft.entity.player.EntityPlayerMP;

import com.bettertrading.container.ContainerMarketStall;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** Client -> Server: Suchradius im offenen Marktstand-Fenster aendern. */
public class MessageSetRange implements IMessage {

    public int windowId, range;

    public MessageSetRange() {}

    public MessageSetRange(int windowId, int range) {
        this.windowId = windowId;
        this.range = range;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        windowId = buf.readInt();
        range = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(windowId);
        buf.writeInt(range);
    }

    public static class Handler implements IMessageHandler<MessageSetRange, IMessage> {

        @Override
        public IMessage onMessage(MessageSetRange message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().playerEntity;
            if (player.openContainer instanceof ContainerMarketStall
                && player.openContainer.windowId == message.windowId) {
                ((ContainerMarketStall) player.openContainer).setRange(player, message.range);
            }
            return null;
        }
    }
}
