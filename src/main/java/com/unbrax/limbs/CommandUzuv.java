package com.unbrax.limbs;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** /limbs reset <oyuncu> [sol_kol|sag_kol|sol_bacak|sag_bacak] — yalnızca operatörler. */
public class CommandUzuv extends CommandBase {
    private static final List<String> SLOT_NAMES = Arrays.asList("sol_kol", "sag_kol", "sol_bacak", "sag_bacak");

    @Override
    public String getName() {
        return "limbs";
    }

    @Override
    public List<String> getAliases() {
        return Arrays.asList("uzuv", "uzuvlar");
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/limbs reset <oyuncu> [sol_kol|sag_kol|sol_bacak|sag_bacak]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length < 2 || !("reset".equalsIgnoreCase(args[0]) || "yenile".equalsIgnoreCase(args[0]))) {
            throw new WrongUsageException(getUsage(sender));
        }
        EntityPlayerMP target = getPlayer(server, sender, args[1]);
        LimbSlot only = null;
        if (args.length >= 3 && !"hepsi".equalsIgnoreCase(args[2])) {
            only = parseSlot(args[2]);
            if (only == null) {
                throw new WrongUsageException(getUsage(sender));
            }
        }
        int n = LimbOps.regrow(target, only);
        String msg = n > 0
                ? target.getName() + " oyuncusunun " + n + " uzvu yenilendi."
                : target.getName() + " oyuncusunun yenilenecek uzvu yok.";
        sender.sendMessage(new TextComponentString((n > 0 ? TextFormatting.GREEN : TextFormatting.YELLOW) + msg));
    }

    private static LimbSlot parseSlot(String s) {
        switch (s.toLowerCase()) {
            case "sol_kol":
                return LimbSlot.LEFT_ARM;
            case "sag_kol":
                return LimbSlot.RIGHT_ARM;
            case "sol_bacak":
                return LimbSlot.LEFT_LEG;
            case "sag_bacak":
                return LimbSlot.RIGHT_LEG;
            default:
                return null;
        }
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, @Nullable BlockPos targetPos) {
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, "reset");
        }
        if (args.length == 2) {
            return getListOfStringsMatchingLastWord(args, server.getOnlinePlayerNames());
        }
        if (args.length == 3) {
            return getListOfStringsMatchingLastWord(args, SLOT_NAMES);
        }
        return Collections.emptyList();
    }

    @Override
    public boolean isUsernameIndex(String[] args, int index) {
        return index == 1;
    }
}
