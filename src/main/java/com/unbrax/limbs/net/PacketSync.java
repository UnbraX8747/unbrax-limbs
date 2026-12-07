package com.unbrax.limbs.net;

import com.unbrax.limbs.UnbraXLimbs;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** Sunucu -> istemci: bir oyuncunun uzuv durumu. */
public class PacketSync implements IMessage {
    public int entityId;
    public NBTTagCompound tag;

    public PacketSync() {
    }

    public PacketSync(int entityId, NBTTagCompound tag) {
        this.entityId = entityId;
        this.tag = tag;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        entityId = buf.readInt();
        tag = ByteBufUtils.readTag(buf);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(entityId);
        ByteBufUtils.writeTag(buf, tag);
    }

    public static class Handler implements IMessageHandler<PacketSync, IMessage> {
        @Override
        public IMessage onMessage(PacketSync message, MessageContext ctx) {
            UnbraXLimbs.proxy.handleSync(message.entityId, message.tag);
            return null;
        }
    }
}
