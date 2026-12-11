package com.unbrax.limbs;

import com.unbrax.limbs.net.Net;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityInject;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;

@Mod(modid = UnbraXLimbs.MODID, name = "UnbraX Limbs", version = "2.0.0",
        acceptedMinecraftVersions = "[1.12.2]",
        dependencies = "after:metamorph;after:blockbuster;after:mclib")
public class UnbraXLimbs {
    public static final String MODID = "unbraxlimbs";

    @CapabilityInject(LimbState.class)
    public static Capability<LimbState> LIMBS_CAP = null;

    @SidedProxy(clientSide = "com.unbrax.limbs.client.ClientProxy", serverSide = "com.unbrax.limbs.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        CapabilityManager.INSTANCE.register(LimbState.class, new Capability.IStorage<LimbState>() {
            @Override
            public NBTBase writeNBT(Capability<LimbState> capability, LimbState instance, EnumFacing side) {
                return instance.toNBT();
            }

            @Override
            public void readNBT(Capability<LimbState> capability, LimbState instance, EnumFacing side, NBTBase nbt) {
                if (nbt instanceof NBTTagCompound) {
                    instance.fromNBT((NBTTagCompound) nbt);
                }
            }
        }, LimbState::new);

        Net.init();
        proxy.preInit();
        MinecraftForge.EVENT_BUS.register(new CommonEvents());
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent e) {
        proxy.init();
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent e) {
        e.registerServerCommand(new CommandUzuv());
    }
}
