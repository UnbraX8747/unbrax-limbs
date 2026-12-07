package com.unbrax.limbs;

import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@Mod.EventBusSubscriber(modid = UnbraXLimbs.MODID)
public class ModRegistry {
    public static ItemCutter CUTTER;
    public static final ItemLimb[] LIMBS = new ItemLimb[4];
    public static SoundEvent LIMB_REMOVE;

    public static final CreativeTabs TAB = new CreativeTabs("unbrax") {
        @Override
        @SideOnly(Side.CLIENT)
        public ItemStack getTabIconItem() {
            return new ItemStack(CUTTER == null ? net.minecraft.init.Items.STICK : CUTTER);
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void displayAllRelevantItems(net.minecraft.util.NonNullList<ItemStack> list) {
            list.add(new ItemStack(CUTTER));
            for (LimbSlot slot : LimbSlot.values()) {
                list.add(ItemLimb.createDefault(slot, false));
            }
            for (LimbSlot slot : LimbSlot.values()) {
                list.add(ItemLimb.createDefault(slot, true));
            }
        }
    };

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        CUTTER = new ItemCutter();
        CUTTER.setCreativeTab(TAB);
        event.getRegistry().register(CUTTER);
        for (LimbSlot slot : LimbSlot.values()) {
            ItemLimb item = new ItemLimb(slot);
            // Kendi sekmemizde yalnızca displayAllRelevantItems listesi gösterilir; aramada getSubItems devreye girer.
            item.setCreativeTab(TAB);
            LIMBS[slot.ordinal()] = item;
            event.getRegistry().register(item);
        }
    }

    @SubscribeEvent
    public static void registerSounds(RegistryEvent.Register<SoundEvent> event) {
        ResourceLocation rl = new ResourceLocation(UnbraXLimbs.MODID, "limb_remove");
        LIMB_REMOVE = new SoundEvent(rl).setRegistryName(rl);
        event.getRegistry().register(LIMB_REMOVE);
    }

    @SubscribeEvent
    @SideOnly(Side.CLIENT)
    public static void registerModels(ModelRegistryEvent event) {
        register(CUTTER);
        for (ItemLimb item : LIMBS) {
            register(item);
        }
    }

    @SideOnly(Side.CLIENT)
    private static void register(Item item) {
        ModelLoader.setCustomModelResourceLocation(item, 0, new ModelResourceLocation(item.getRegistryName(), "inventory"));
    }
}
