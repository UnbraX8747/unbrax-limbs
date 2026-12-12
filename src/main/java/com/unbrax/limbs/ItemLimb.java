package com.unbrax.limbs;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;

/** "UnbraX Sol Kol", "UnbraX Sağ Kol", "UnbraX Sol Bacak", "UnbraX Sağ Bacak" */
public class ItemLimb extends Item {
    public static final String TAG = "UnbraX";

    public final LimbSlot slot;

    public ItemLimb(LimbSlot slot) {
        this.slot = slot;
        setMaxStackSize(1);
        setTranslationKey("unbrax_" + slot.id);
        setRegistryName(UnbraXLimbs.MODID, "unbrax_" + slot.id);
    }

    // ------------------------------------------------------------------ veri

    public static LimbData readData(ItemStack stack) {
        NBTTagCompound t = stack.getTagCompound();
        if (t != null && t.hasKey(TAG, 10)) {
            return LimbData.fromNBT(t.getCompoundTag(TAG));
        }
        return new LimbData();
    }

    public static ItemStack create(LimbSlot slot, LimbData data) {
        ItemStack stack = new ItemStack(ModRegistry.LIMBS[slot.ordinal()]);
        NBTTagCompound t = new NBTTagCompound();
        t.setTag(TAG, data.toNBT());
        stack.setTagCompound(t);
        return stack;
    }

    /** Creative sekmesi için hazır Steve / Alex uzuvları. */
    public static ItemStack createDefault(LimbSlot slot, boolean alex) {
        LimbData d = new LimbData();
        d.kind = LimbData.KIND_SKIN;
        d.skin = new NBTTagString(alex ? "minecraft:textures/entity/alex.png" : "minecraft:textures/entity/steve.png");
        d.slim = alex ? 1 : 0;
        d.label = alex ? "Alex" : "Steve";
        return create(slot, d);
    }

    /** Toprak kol: toprak dokulu, sahibi olmayan hazır kol (creative sekmesinde). */
    public static ItemStack createDirt(LimbSlot slot) {
        LimbData d = new LimbData();
        d.kind = LimbData.KIND_SKIN;
        d.skin = new NBTTagString("unbraxlimbs:textures/limbs/dirt.png");
        d.slim = 0;
        d.label = "Toprak";
        return create(slot, d);
    }

    // ------------------------------------------------------------------ takma kuralları

    /** Zırh slotuna (göğüslük = kol, pantolon = bacak) konabilir mi? */
    @Override
    public EntityEquipmentSlot getEquipmentSlot(ItemStack stack) {
        return slot.isArm() ? EntityEquipmentSlot.CHEST : EntityEquipmentSlot.LEGS;
    }

    @Override
    public boolean isValidArmor(ItemStack stack, EntityEquipmentSlot armorType, Entity entity) {
        EntityEquipmentSlot want = slot.isArm() ? EntityEquipmentSlot.CHEST : EntityEquipmentSlot.LEGS;
        if (armorType != want || !(entity instanceof EntityPlayer)) {
            return false;
        }
        LimbState s = LimbState.get((EntityPlayer) entity);
        // Kolsuz kimse bir şey takamaz; yuva doluysa da takılamaz.
        return s != null && s.hasAnyArm() && !s.isPresent(slot);
    }

    /** Elde sağ tık da uzvu takar (göğüslük/pantolon slotu dolu olanlar için kolaylık). */
    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (!world.isRemote && player instanceof EntityPlayerMP && LimbOps.tryAttach((EntityPlayerMP) player, stack)) {
            stack.shrink(1);
            return new ActionResult<ItemStack>(EnumActionResult.SUCCESS, stack);
        }
        return new ActionResult<ItemStack>(EnumActionResult.PASS, stack);
    }

    // ------------------------------------------------------------------ görünüm

    /** Ad uzvun sahibine göre: "Steve Sol Kol" (sahip bilinmiyorsa "UnbraX Sol Kol"). */
    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        LimbData d = readData(stack);
        String who = d.label != null && !d.label.isEmpty() ? d.label : d.ownerName;
        if (who == null || who.isEmpty()) {
            return super.getItemStackDisplayName(stack);
        }
        return who + " " + I18n.translateToLocal("limb.unbraxlimbs." + slot.id);
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        LimbData d = readData(stack);
        if (d.label != null && !d.label.isEmpty()) {
            tooltip.add(TextFormatting.GRAY + "Sahibi: " + TextFormatting.WHITE + d.label);
        }
        tooltip.add(TextFormatting.DARK_GRAY + (slot.isArm() ? "Göğüslük slotuna koy" : "Pantolon slotuna koy"));
        tooltip.add(TextFormatting.DARK_GRAY + "Yerdeyken: Shift + Sağ tık ile al");
        tooltip.add(TextFormatting.DARK_GRAY + "Elde: Shift + başka oyuncuya sağ tık = ona tak");
    }

    @Override
    public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (tab == this.getCreativeTab() || tab == CreativeTabs.SEARCH) {
            items.add(createDefault(slot, false));
            items.add(createDefault(slot, true));
            if (slot.isArm()) {
                items.add(createDirt(slot));
            }
        }
    }
}
