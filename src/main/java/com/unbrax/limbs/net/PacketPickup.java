package com.unbrax.limbs.net;

import com.unbrax.limbs.LimbOps;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** İstemci -> sunucu: eğilip (shift) yerdeki uzva sağ tık. */
public class PacketPickup implements IMessage {
    public int entityId;

    public PacketPickup() {
    }

    public PacketPickup(int entityId) {
        this.entityId = entityId;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        entityId = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(entityId);
    }

    public static class Handler implements IMessageHandler<PacketPickup, IMessage> {
        @Override
        public IMessage onMessage(final PacketPickup message, MessageContext ctx) {
            final EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(new Runnable() {
                @Override
                public void run() {
                    LimbOps.pickup(player, message.entityId);
                }
            });
            return null;
        }
    }
}
