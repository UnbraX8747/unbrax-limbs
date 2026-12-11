package com.unbrax.limbs;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Hem istemcide hem sunucuda çalışan olaylar: kesme, kolsuz kalma kısıtları, senkron, ölüm. */
public class CommonEvents {

    private static boolean armless(EntityPlayer p) {
        LimbState s = LimbState.get(p);
        return s != null && !s.hasAnyArm();
    }

    // ------------------------------------------------------------------ capability

    @SubscribeEvent
    public void onAttach(AttachCapabilitiesEvent<Entity> e) {
        if (e.getObject() instanceof EntityPlayer) {
            e.addCapability(new ResourceLocation(UnbraXLimbs.MODID, "limbs"), new LimbProvider());
        }
    }

    @SubscribeEvent
    public void onClone(net.minecraftforge.event.entity.player.PlayerEvent.Clone e) {
        // Ölünce her şey sıfırlanır (tüm uzuvlar geri gelir). Ölüm dışı klonlamada (End çıkışı) durum korunur.
        if (!e.isWasDeath()) {
            LimbState from = LimbState.get(e.getOriginal());
            LimbState to = LimbState.get(e.getEntityPlayer());
            if (from != null && to != null) {
                to.copyFrom(from);
            }
        }
    }

    @SubscribeEvent
    public void onDeath(LivingDeathEvent e) {
        if (e.getEntityLiving() instanceof EntityPlayerMP) {
            LimbOps.dropForeignOnDeath((EntityPlayerMP) e.getEntityLiving());
        }
    }

    @SubscribeEvent
    public void onLogin(net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent e) {
        if (e.player instanceof EntityPlayerMP) {
            LimbOps.sync((EntityPlayerMP) e.player);
        }
    }

    @SubscribeEvent
    public void onRespawn(net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerRespawnEvent e) {
        if (e.player instanceof EntityPlayerMP) {
            LimbOps.sync((EntityPlayerMP) e.player);
        }
    }

    @SubscribeEvent
    public void onDimension(net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerChangedDimensionEvent e) {
        if (e.player instanceof EntityPlayerMP) {
            LimbOps.sync((EntityPlayerMP) e.player);
        }
    }

    @SubscribeEvent
    public void onStartTracking(net.minecraftforge.event.entity.player.PlayerEvent.StartTracking e) {
        if (e.getEntityPlayer() instanceof EntityPlayerMP && e.getTarget() instanceof EntityPlayer) {
            LimbOps.syncTo((EntityPlayerMP) e.getEntityPlayer(), (EntityPlayer) e.getTarget());
        }
    }

    // ------------------------------------------------------------------ kesici

    @SubscribeEvent
    public void onAttack(AttackEntityEvent e) {
        EntityPlayer attacker = e.getEntityPlayer();
        if (armless(attacker)) {
            e.setCanceled(true); // kolsuz kimse vuramaz
            return;
        }
        ItemStack held = attacker.getHeldItemMainhand();
        if (held.getItem() == ModRegistry.CUTTER) {
            e.setCanceled(true); // kesici normal hasar vermez
            if (attacker.world.isRemote) {
                return;
            }
            if (e.getTarget() instanceof EntityPlayerMP && !attacker.getCooldownTracker().hasCooldown(held.getItem())) {
                if (LimbOps.cut((EntityPlayerMP) e.getTarget())) {
                    attacker.getCooldownTracker().setCooldown(held.getItem(), 10);
                }
            }
        }
    }

    // ------------------------------------------------------------------ başkasına uzuv takma

    /** Elinde uzuv varken eğilip (Shift) başka bir oyuncuya sağ tık: uzvu ona tak. */
    @SubscribeEvent
    public void onGiveLimb(PlayerInteractEvent.EntityInteract e) {
        if (e.getWorld().isRemote || e.getHand() != EnumHand.MAIN_HAND) {
            return;
        }
        if (!(e.getEntityPlayer() instanceof EntityPlayerMP) || !(e.getTarget() instanceof EntityPlayerMP)) {
            return;
        }
        EntityPlayerMP giver = (EntityPlayerMP) e.getEntityPlayer();
        EntityPlayerMP target = (EntityPlayerMP) e.getTarget();
        ItemStack held = giver.getHeldItemMainhand();
        if (!giver.isSneaking() || held.isEmpty() || !(held.getItem() instanceof ItemLimb)) {
            return;
        }
        e.setCanceled(true);
        if (armless(giver)) {
            return;
        }
        if (LimbOps.attachToOther(giver, target, held)) {
            held.shrink(1);
            giver.swingArm(EnumHand.MAIN_HAND);
            giver.sendStatusMessage(new TextComponentString(TextFormatting.GREEN + target.getName() + " oyuncusuna uzuv takıldı."), true);
        } else {
            giver.sendStatusMessage(new TextComponentString(TextFormatting.RED + "Bu uzuv takılamadı (o yuva dolu)."), true);
        }
    }

    // ------------------------------------------------------------------ kolsuz kısıtları

    @SubscribeEvent
    public void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock e) {
        if (armless(e.getEntityPlayer())) {
            e.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onRightClickBlock(PlayerInteractEvent.RightClickBlock e) {
        if (armless(e.getEntityPlayer())) {
            e.setCanceled(true); // blok koyma, sandık, kapı...
        }
    }

    @SubscribeEvent
    public void onRightClickItem(PlayerInteractEvent.RightClickItem e) {
        if (armless(e.getEntityPlayer())) {
            e.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onEntityInteract(PlayerInteractEvent.EntityInteract e) {
        if (armless(e.getEntityPlayer())) {
            e.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onEntityInteractSpecific(PlayerInteractEvent.EntityInteractSpecific e) {
        if (armless(e.getEntityPlayer())) {
            e.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onBreakSpeed(net.minecraftforge.event.entity.player.PlayerEvent.BreakSpeed e) {
        if (armless(e.getEntityPlayer())) {
            e.setNewSpeed(0.0F);
            e.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onBreak(BlockEvent.BreakEvent e) {
        if (armless(e.getPlayer())) {
            e.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onUseItem(LivingEntityUseItemEvent.Start e) {
        if (e.getEntityLiving() instanceof EntityPlayer && armless((EntityPlayer) e.getEntityLiving())) {
            e.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onPickup(EntityItemPickupEvent e) {
        if (armless(e.getEntityPlayer())) {
            e.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onToss(ItemTossEvent e) {
        EntityPlayer p = e.getPlayer();
        EntityItem ei = e.getEntityItem();
        if (armless(p)) {
            // Kolsuz eşya atamaz: eşyayı envantere geri ver.
            e.setCanceled(true);
            ItemStack back = ei.getItem().copy();
            if (!p.inventory.addItemStackToInventory(back)) {
                p.inventory.setItemStack(back);
            }
            return;
        }
        if (ei.getItem().getItem() instanceof ItemLimb) {
            // Atılan uzuvlar da yerde kalır; sadece shift + sağ tık ile alınır.
            ei.setInfinitePickupDelay();
            ei.setNoDespawn();
            ei.setEntityInvulnerable(true);
        }
    }

    // ------------------------------------------------------------------ tick

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) {
            return;
        }
        LimbState s = LimbState.get(e.player);
        if (s != null && s.legCount() < 2 && e.player.isSprinting()) {
            e.player.setSprinting(false); // tek bacakla (ya da hiç) koşulamaz
        }
        if (!e.player.world.isRemote && e.player instanceof EntityPlayerMP) {
            LimbOps.tickEquip((EntityPlayerMP) e.player);
        }
    }
}
