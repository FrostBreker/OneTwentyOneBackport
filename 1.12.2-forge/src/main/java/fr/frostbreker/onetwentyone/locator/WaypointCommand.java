package fr.frostbreker.onetwentyone.locator;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandResultStats;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** /waypoint list, and /waypoint modify to change the color and the icon of an entity on the locator bar. */
public final class WaypointCommand extends CommandBase {
    @Override
    public String getName() {
        return "waypoint";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "commands.waypoint.usage";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length == 1 && args[0].equals("list")) {
            list(sender);
            return;
        }
        if (args.length < 4 || !args[0].equals("modify")) {
            throw new WrongUsageException(this.getUsage(sender));
        }
        EntityLivingBase target = target(server, sender, args[1]);
        if (args[2].equals("color")) {
            this.color(sender, target, args);
        } else if (args[2].equals("style") && args[3].equals("reset")) {
            this.style(sender, target, WaypointStyle.DEFAULT);
        } else if (args[2].equals("style") && args[3].equals("set") && args.length == 5) {
            this.style(sender, target, new ResourceLocation(args[4]).getPath().equals(WaypointStyle.BOWTIE.id()) ? WaypointStyle.BOWTIE : WaypointStyle.DEFAULT);
        } else {
            throw new WrongUsageException(this.getUsage(sender));
        }
    }

    private static EntityLivingBase target(MinecraftServer server, ICommandSender sender, String name) throws CommandException {
        Entity entity = getEntity(server, sender, name);
        if (entity instanceof EntityLivingBase living) {
            return living;
        }
        throw new CommandException("argument.waypoint.invalid");
    }

    private void color(ICommandSender sender, EntityLivingBase target, String[] args) throws CommandException {
        if (args[3].equals("reset")) {
            LocatorBar.setColor(target, null);
            notifyCommandListener(sender, this, "commands.waypoint.modify.color.reset");
            return;
        }
        int color;
        ITextComponent name;
        if (args[3].equals("hex") && args.length == 5) {
            color = hex(args[4]);
            name = new TextComponentString(String.format(Locale.ROOT, "%06X", color));
        } else {
            TextFormatting format = TextFormatting.getValueByName(args[3]);
            if (format == null || !format.isColor() && format != TextFormatting.RESET) {
                throw new CommandException("argument.hexcolor.invalid", args[3]);
            }
            Integer value = LocatorBar.colorOf(format);
            color = value == null ? 0xFFFFFF : value;
            name = new TextComponentString(format.getFriendlyName());
            name.getStyle().setColor(format);
        }
        LocatorBar.setColor(target, color);
        notifyCommandListener(sender, this, "commands.waypoint.modify.color", name);
    }

    private static int hex(String text) throws CommandException {
        String full = text.length() == 3 ? text.replaceAll("(.)", "$1$1") : text;
        if (!full.matches("[0-9a-fA-F]{6}")) {
            throw new CommandException("argument.hexcolor.invalid", text);
        }
        return Integer.parseInt(full, 16);
    }

    private void style(ICommandSender sender, EntityLivingBase target, WaypointStyle style) {
        LocatorBar.setStyle(target, style);
        notifyCommandListener(sender, this, "commands.waypoint.modify.style");
    }

    private static void list(ICommandSender sender) {
        World level = sender.getEntityWorld();
        List<EntityLivingBase> waypoints = level instanceof WorldServer server ? LocatorBar.transmitters(server) : Collections.emptyList();
        String name = level.provider.getDimensionType().getName();
        if (waypoints.isEmpty()) {
            sender.sendMessage(new TextComponentTranslation("commands.waypoint.list.empty", name));
            return;
        }
        ITextComponent names = new TextComponentString("");
        for (int i = 0; i < waypoints.size(); i++) {
            if (i > 0) {
                names.appendText(", ");
            }
            names.appendSibling(waypoints.get(i).getDisplayName());
        }
        sender.sendMessage(new TextComponentTranslation("commands.waypoint.list.success", waypoints.size(), name, names));
        sender.setCommandStat(CommandResultStats.Type.QUERY_RESULT, waypoints.size());
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, @Nullable BlockPos target) {
        switch (args.length) {
            case 1:
                return getListOfStringsMatchingLastWord(args, "list", "modify");
            case 2:
                return getListOfStringsMatchingLastWord(args, server.getOnlinePlayerNames());
            case 3:
                return getListOfStringsMatchingLastWord(args, "color", "style");
            case 4:
                if (args[2].equals("style")) {
                    return getListOfStringsMatchingLastWord(args, "reset", "set");
                }
                List<String> colors = new ArrayList<>(TextFormatting.getValidValues(true, false));
                colors.add("hex");
                return getListOfStringsMatchingLastWord(args, colors);
            default:
                return args[2].equals("style") ? getListOfStringsMatchingLastWord(args, WaypointStyle.DEFAULT.id(), WaypointStyle.BOWTIE.id()) : Collections.emptyList();
        }
    }

    @Override
    public boolean isUsernameIndex(String[] args, int index) {
        return index == 1;
    }
}
