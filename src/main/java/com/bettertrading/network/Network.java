package com.bettertrading.network;

import com.bettertrading.BetterTrading;

import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

public final class Network {

    public static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(BetterTrading.MODID);

    private Network() {}

    public static void init() {
        CHANNEL.registerMessage(MessageTraders.Handler.class, MessageTraders.class, 0, Side.CLIENT);
        CHANNEL.registerMessage(MessageSelectTrade.Handler.class, MessageSelectTrade.class, 1, Side.SERVER);
        CHANNEL.registerMessage(MessageSetRange.Handler.class, MessageSetRange.class, 2, Side.SERVER);
    }
}
