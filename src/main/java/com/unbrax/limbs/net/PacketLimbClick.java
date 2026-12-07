package com.unbrax.limbs.net;

import com.unbrax.limbs.LimbOps;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** İstemci -> sunucu: envanterdeki Uzuvlar panelinde bir yuvaya tıklandı. */
public class PacketLimbClick implements IMessage {
    public int slot;

    public PacketLimbClick() {
    }

    public PacketLimbClick(int slot) {
        this.slot = slot;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        slot = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(slot);
    }

    public static class Handler implements IMessageHandler<PacketLimbClick, IMessage> {
        @Override
        public IMessage onMessage(final PacketLimbClick message, MessageContext ctx) {
            final EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(new Runnable() {
                @Override
                public void run() {
                    LimbOps.guiClick(player, message.slot);
                }
            });
            return null;
        }
    }
}
