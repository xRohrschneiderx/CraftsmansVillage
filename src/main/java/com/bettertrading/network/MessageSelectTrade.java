package com.bettertrading.network;

import net.minecraft.entity.player.EntityPlayerMP;

import com.bettertrading.container.ContainerMarketStall;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** Client -> Server: Haendler (und optional Angebot, -1 = keins) im offenen Fenster waehlen. */
public class MessageSelectTrade implements IMessage {

    public int windowId, merchantId, index;

    public MessageSelectTrade() {}

    public MessageSelectTrade(int windowId, int merchantId, int index) {
        this.windowId = windowId;
        this.merchantId = merchantId;
        this.index = index;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        windowId = buf.readInt();
        merchantId = buf.readInt();
        index = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(windowId);
        buf.writeInt(merchantId);
        buf.writeInt(index);
    }

    public static class Handler implements IMessageHandler<MessageSelectTrade, IMessage> {

        @Override
        public IMessage onMessage(MessageSelectTrade message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().playerEntity;
            if (player.openContainer instanceof ContainerMarketStall
                && player.openContainer.windowId == message.windowId) {
                ((ContainerMarketStall) player.openContainer).selectTrade(player, message.merchantId, message.index);
            }
            return null;
        }
    }
}
