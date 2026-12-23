package com.bettertrading.network;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;

import com.bettertrading.BetterTrading;
import com.bettertrading.container.ContainerMarketStall;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** Server -> Client: alle Haendler im Umkreis mit ihren Angeboten. */
public class MessageTraders implements IMessage {

    public static class Wire {

        public int id, profession, distance;
        public String name;
        public NBTTagCompound recipes;

        public Wire(int id, String name, int profession, int distance, NBTTagCompound recipes) {
            this.id = id;
            this.name = name;
            this.profession = profession;
            this.distance = distance;
            this.recipes = recipes;
        }
    }

    public int windowId;
    /** aktueller Suchradius und erlaubtes Maximum */
    public int range, maxRange;
    /** Name des naechsten Dorfes, leer = keins */
    public String villageName = "";
    public List<Wire> traders = new ArrayList<>();

    public MessageTraders() {}

    public MessageTraders(int windowId, int range, int maxRange, String villageName, List<Wire> traders) {
        this.windowId = windowId;
        this.range = range;
        this.maxRange = maxRange;
        this.villageName = villageName;
        this.traders = traders;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        windowId = buf.readInt();
        range = buf.readInt();
        maxRange = buf.readInt();
        villageName = ByteBufUtils.readUTF8String(buf);
        int n = buf.readInt();
        traders = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            int id = buf.readInt();
            String name = ByteBufUtils.readUTF8String(buf);
            int profession = buf.readInt();
            int distance = buf.readInt();
            NBTTagCompound tag = ByteBufUtils.readTag(buf);
            traders.add(new Wire(id, name, profession, distance, tag));
        }
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(windowId);
        buf.writeInt(range);
        buf.writeInt(maxRange);
        ByteBufUtils.writeUTF8String(buf, villageName);
        buf.writeInt(traders.size());
        for (Wire w : traders) {
            buf.writeInt(w.id);
            ByteBufUtils.writeUTF8String(buf, w.name);
            buf.writeInt(w.profession);
            buf.writeInt(w.distance);
            ByteBufUtils.writeTag(buf, w.recipes);
        }
    }

    public static class Handler implements IMessageHandler<MessageTraders, IMessage> {

        @Override
        public IMessage onMessage(MessageTraders message, MessageContext ctx) {
            EntityPlayer player = BetterTrading.proxy.getClientPlayer();
            if (player != null && player.openContainer instanceof ContainerMarketStall
                && player.openContainer.windowId == message.windowId) {
                ((ContainerMarketStall) player.openContainer).setClientData(message);
            }
            return null;
        }
    }
}
