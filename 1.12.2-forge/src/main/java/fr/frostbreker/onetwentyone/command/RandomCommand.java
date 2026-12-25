package fr.frostbreker.onetwentyone.command;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandResultStats;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

/** /random, as in 1.20.2. */
public final class RandomCommand extends CommandBase {
    @Override
    public String getName() {
        return "random";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "commands.random.usage";
    }

    /** Everyone may draw a number. The series are for operators. */
    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return true;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length >= 2 && args[0].equals("reset")) {
            operator(sender);
            this.reset(server, sender, args);
        } else if ((args.length == 2 || args.length == 3) && (args[0].equals("value") || args[0].equals("roll"))) {
            if (args.length == 3) {
                operator(sender);
            }
            this.draw(server, sender, args);
        } else {
            throw new WrongUsageException(this.getUsage(sender));
        }
    }

    private static void operator(ICommandSender sender) throws CommandException {
        if (!sender.canUseCommand(2, "random")) {
            throw new CommandException("commands.generic.permission");
        }
    }

    private void draw(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        int dots = args[1].indexOf("..");
        String from = dots < 0 ? args[1] : args[1].substring(0, dots);
        String to = dots < 0 ? args[1] : args[1].substring(dots + 2);
        int min = from.isEmpty() ? Integer.MIN_VALUE : parseInt(from);
        int max = to.isEmpty() ? Integer.MAX_VALUE : parseInt(to, min);
        long size = (long) max - min;
        if (size == 0L) {
            throw new CommandException("commands.random.error.range_too_small");
        }
        if (size >= Integer.MAX_VALUE) {
            throw new CommandException("commands.random.error.range_too_large");
        }
        int number = min + (args.length == 2 ? sender.getEntityWorld().rand.nextInt((int) size + 1) : RandomSequences.of(server).next(new ResourceLocation(args[2]), (int) size + 1));
        if (args[0].equals("roll")) {
            server.getPlayerList().sendMessage(new TextComponentTranslation("commands.random.roll", sender.getDisplayName(), number, min, max));
        } else {
            sender.sendMessage(new TextComponentTranslation("commands.random.sample.success", number));
        }
        sender.setCommandStat(CommandResultStats.Type.QUERY_RESULT, number);
    }

    private void reset(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length > 5) {
            throw new WrongUsageException(this.getUsage(sender));
        }
        RandomSequences sequences = RandomSequences.of(server);
        int seed = args.length > 2 ? parseInt(args[2]) : 0;
        boolean world = args.length <= 3 || parseBoolean(args[3]);
        boolean name = args.length <= 4 || parseBoolean(args[4]);
        if (args[1].equals("*")) {
            sender.sendMessage(new TextComponentTranslation("commands.random.reset.all.success", sequences.resetAll(seed, world, name)));
            return;
        }
        ResourceLocation id = new ResourceLocation(args[1]);
        if (args.length == 2) {
            sequences.reset(id);
        } else {
            sequences.reset(id, seed, world, name);
        }
        sender.sendMessage(new TextComponentTranslation("commands.random.reset.success", id.toString()));
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, @Nullable BlockPos target) {
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, "value", "roll", "reset");
        }
        if (args.length == (args[0].equals("reset") ? 2 : 3)) {
            return getListOfStringsMatchingLastWord(args, RandomSequences.of(server).names());
        }
        return args[0].equals("reset") && args.length > 3 ? getListOfStringsMatchingLastWord(args, "true", "false") : Collections.emptyList();
    }
}
