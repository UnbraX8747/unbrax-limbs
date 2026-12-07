package com.unbrax.limbs.net;

import com.unbrax.limbs.UnbraXLimbs;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

public final class Net {
    public static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(UnbraXLimbs.MODID);

    private Net() {
    }

    public static void init() {
        CHANNEL.registerMessage(PacketSync.Handler.class, PacketSync.class, 0, Side.CLIENT);
        CHANNEL.registerMessage(PacketLimbClick.Handler.class, PacketLimbClick.class, 1, Side.SERVER);
        CHANNEL.registerMessage(PacketPickup.Handler.class, PacketPickup.class, 2, Side.SERVER);
    }
}
