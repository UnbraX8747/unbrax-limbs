package com.unbrax.limbs;

import com.unbrax.limbs.net.Net;
import com.unbrax.limbs.net.PacketSync;
import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.common.network.NetworkRegistry;

/** Sunucu tarafı uzuv işlemleri: kesme, takma, çıkarma, yere bırakma, senkron. */
public final class LimbOps {
    private LimbOps() {
    }

    // ------------------------------------------------------------------ senkron

    public static void sync(EntityPlayerMP player) {
        LimbState s = LimbState.get(player);
        if (s == null) {
            return;
        }
        PacketSync msg = new PacketSync(player.getEntityId(), s.toNBT());
        Net.CHANNEL.sendToAllAround(msg, new NetworkRegistry.TargetPoint(player.dimension, player.posX, player.posY, player.posZ, 160.0D));
        // Oyuncunun kendisi de aynı menzilde olduğu için ayrıca göndermeye gerek yok ama zararı da yok.
        Net.CHANNEL.sendTo(msg, player);
    }

    public static void syncTo(EntityPlayerMP viewer, EntityPlayer target) {
        LimbState s = LimbState.get(target);
        if (s == null) {
            return;
        }
        Net.CHANNEL.sendTo(new PacketSync(target.getEntityId(), s.toNBT()), viewer);
    }

    // ------------------------------------------------------------------ efektler

    public static void playRemoveSound(EntityPlayer p) {
        if (ModRegistry.LIMB_REMOVE == null) {
            return;
        }
        p.world.playSound(null, p.posX, p.posY + 1.0D, p.posZ, ModRegistry.LIMB_REMOVE, SoundCategory.PLAYERS, 1.0F,
                0.9F + p.world.rand.nextFloat() * 0.2F);
    }

    public static void playAttachSound(EntityPlayer p) {
        p.world.playSound(null, p.posX, p.posY + 1.0D, p.posZ, SoundEvents.ITEM_ARMOR_EQUIP_GENERIC, SoundCategory.PLAYERS, 1.0F, 0.8F);
    }

    private static void bloodParticles(EntityPlayer p) {
        if (p.world instanceof WorldServer) {
            ((WorldServer) p.world).spawnParticle(EnumParticleTypes.BLOCK_CRACK, p.posX, p.posY + 1.0D, p.posZ,
                    24, 0.25D, 0.35D, 0.25D, 0.05D, Block.getStateId(Blocks.REDSTONE_BLOCK.getDefaultState()));
        }
    }

    // ------------------------------------------------------------------ yere bırakma

    /** Uzuv eşyasını yere koyar: otomatik alınmaz, kaybolmaz, yanmaz. Shift + sağ tık ile alınır. */
    public static void dropLimb(World world, double x, double y, double z, ItemStack stack) {
        EntityItem ei = new EntityItem(world, x, y, z, stack);
        ei.motionX = (world.rand.nextDouble() - 0.5D) * 0.25D;
        ei.motionY = 0.2D + world.rand.nextDouble() * 0.15D;
        ei.motionZ = (world.rand.nextDouble() - 0.5D) * 0.25D;
        ei.setInfinitePickupDelay();
        ei.setNoDespawn();
        ei.setEntityInvulnerable(true);
        world.spawnEntity(ei);
    }

    // ------------------------------------------------------------------ çıkarma / kesme

    /** Uzvu oyuncudan söker ve eşya olarak döner. (Eğer takılı yabancı uzuvsa orijinal skini korunur.) */
    private static ItemStack detachToStack(EntityPlayer p, LimbState s, LimbSlot slot) {
        LimbData d;
        if (s.status(slot) == LimbState.FOREIGN && s.getForeign(slot) != null) {
            d = s.getForeign(slot).copy();
        } else {
            d = MorphBridge.captureDonor(p);
        }
        s.setMissing(slot);
        return ItemLimb.create(slot, d);
    }

    /** Kesici vuruşu: sıradaki uzvu koparıp yere düşürür. */
    public static boolean cut(EntityPlayerMP victim) {
        LimbState s = LimbState.get(victim);
        if (s == null) {
            return false;
        }
        for (LimbSlot slot : LimbSlot.CUT_ORDER) {
            if (s.isPresent(slot)) {
                ItemStack stack = detachToStack(victim, s, slot);
                dropLimb(victim.world, victim.posX, victim.posY + victim.height * 0.6D, victim.posZ, stack);
                bloodParticles(victim);
                playRemoveSound(victim);
                sync(victim);
                return true;
            }
        }
        return false;
    }

    /** Ölünce takılı yabancı uzuvlar yere düşer. */
    public static void dropForeignOnDeath(EntityPlayerMP p) {
        LimbState s = LimbState.get(p);
        if (s == null) {
            return;
        }
        for (LimbSlot slot : LimbSlot.values()) {
            if (s.status(slot) == LimbState.FOREIGN) {
                ItemStack stack = detachToStack(p, s, slot);
                dropLimb(p.world, p.posX, p.posY + p.height * 0.5D, p.posZ, stack);
            }
        }
    }

    // ------------------------------------------------------------------ takma

    /**
     * Uzuv eşyasını oyuncuya takar. Kurallar:
     *  - oyuncunun en az bir kolu olmalı (kolsuz kimse bir şey takamaz)
     *  - ilgili yuva boş olmalı
     * Başarılıysa true döner; eşyayı tüketmek çağıranın işidir.
     */
    public static boolean tryAttach(EntityPlayerMP p, ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof ItemLimb)) {
            return false;
        }
        LimbSlot slot = ((ItemLimb) stack.getItem()).slot;
        LimbState s = LimbState.get(p);
        if (s == null || !s.hasAnyArm() || s.isPresent(slot)) {
            return false;
        }
        applyAttach(p, s, slot, stack);
        return true;
    }

    private static void applyAttach(EntityPlayerMP p, LimbState s, LimbSlot slot, ItemStack stack) {
        LimbData d = ItemLimb.readData(stack);
        if (!d.ownerUuid.isEmpty() && d.ownerUuid.equals(p.getUniqueID().toString())) {
            s.setNatural(slot); // kendi uzvu geri geldi
        } else {
            s.setForeign(slot, d);
        }
        playAttachSound(p);
        sync(p);
    }

    /**
     * Elindeki uzvu BAŞKA bir oyuncuya takar (eğilip sağ tık).
     * Takan oyuncunun en az bir kolu olmalı; hedefin kolsuz olması sorun değil.
     * Hedefte o yuva boş olmalı. Eşyayı tüketmek çağıranın işidir.
     */
    public static boolean attachToOther(EntityPlayerMP giver, EntityPlayerMP target, ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof ItemLimb)) {
            return false;
        }
        LimbState gs = LimbState.get(giver);
        LimbState ts = LimbState.get(target);
        if (gs == null || ts == null || !gs.hasAnyArm()) {
            return false;
        }
        LimbSlot slot = ((ItemLimb) stack.getItem()).slot;
        if (ts.isPresent(slot)) {
            return false;
        }
        applyAttach(target, ts, slot, stack);
        return true;
    }

    /**
     * Komut: oyuncunun uzuvlarını kendi haline getirir (only = null ise dördü de).
     * Takılı yabancı uzuvlar yere düşer. Döner: yenilenen uzuv sayısı.
     */
    public static int regrow(EntityPlayerMP p, LimbSlot only) {
        LimbState s = LimbState.get(p);
        if (s == null) {
            return 0;
        }
        int n = 0;
        for (LimbSlot slot : LimbSlot.values()) {
            if (only != null && slot != only) {
                continue;
            }
            int st = s.status(slot);
            if (st == LimbState.NATURAL) {
                continue;
            }
            if (st == LimbState.FOREIGN) {
                ItemStack out = detachToStack(p, s, slot);
                dropLimb(p.world, p.posX, p.posY + p.height * 0.5D, p.posZ, out);
            }
            s.setNatural(slot);
            n++;
        }
        if (n > 0) {
            playAttachSound(p);
            sync(p);
        }
        return n;
    }

    /** Her tick: göğüslük/pantolon slotuna konan uzuvları vücuda tak. */
    public static void tickEquip(EntityPlayerMP p) {
        // armorInventory: 0 ayakkabı, 1 pantolon, 2 göğüslük, 3 kask
        convertArmorSlot(p, 2);
        convertArmorSlot(p, 1);
    }

    private static void convertArmorSlot(EntityPlayerMP p, int index) {
        ItemStack st = p.inventory.armorInventory.get(index);
        if (st.isEmpty() || !(st.getItem() instanceof ItemLimb)) {
            return;
        }
        ItemStack copy = st.copy();
        if (tryAttach(p, copy)) {
            p.inventory.armorInventory.set(index, ItemStack.EMPTY);
        } else {
            p.inventory.armorInventory.set(index, ItemStack.EMPTY);
            if (!p.inventory.addItemStackToInventory(copy)) {
                dropLimb(p.world, p.posX, p.posY + 1.0D, p.posZ, copy);
            }
        }
    }

    // ------------------------------------------------------------------ GUI

    /** Envanterdeki "Uzuvlar" panelinde bir yuvaya tıklandı. Fare imleci (cursor) kullanılır. */
    public static void guiClick(EntityPlayerMP p, int slotIndex) {
        LimbSlot slot = LimbSlot.byIndex(slotIndex);
        LimbState s = LimbState.get(p);
        if (slot == null || s == null || !s.hasAnyArm()) {
            return; // kolsuz kimse hiçbir şey yapamaz
        }
        ItemStack cursor = p.inventory.getItemStack();
        if (s.isPresent(slot)) {
            if (!cursor.isEmpty()) {
                return;
            }
            ItemStack out = detachToStack(p, s, slot);
            p.inventory.setItemStack(out);
            p.updateHeldItem();
            playRemoveSound(p);
            sync(p);
        } else if (!cursor.isEmpty() && cursor.getItem() instanceof ItemLimb && ((ItemLimb) cursor.getItem()).slot == slot) {
            ItemStack copy = cursor.copy();
            if (tryAttach(p, copy)) {
                p.inventory.setItemStack(ItemStack.EMPTY);
                p.updateHeldItem();
            }
        }
    }

    // ------------------------------------------------------------------ yerden alma

    /** Shift + sağ tık ile yerdeki uzvu al. */
    public static void pickup(EntityPlayerMP p, int entityId) {
        if (!p.isSneaking()) {
            return;
        }
        LimbState s = LimbState.get(p);
        if (s == null || !s.hasAnyArm()) {
            return;
        }
        net.minecraft.entity.Entity e = p.world.getEntityByID(entityId);
        if (!(e instanceof EntityItem) || e.isDead || p.getDistanceSq(e) > 36.0D) {
            return;
        }
        ItemStack stack = ((EntityItem) e).getItem();
        if (stack.isEmpty() || !(stack.getItem() instanceof ItemLimb)) {
            return;
        }
        ItemStack copy = stack.copy();
        if (p.inventory.addItemStackToInventory(copy)) {
            e.setDead();
            p.world.playSound(null, p.posX, p.posY, p.posZ, SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.PLAYERS, 0.4F, 1.2F);
            p.inventoryContainer.detectAndSendChanges();
        }
    }
}
