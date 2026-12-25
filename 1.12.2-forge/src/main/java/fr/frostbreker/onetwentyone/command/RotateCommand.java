package fr.frostbreker.onetwentyone.command;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

/** /rotate, as in 1.21.2. */
public final class RotateCommand extends CommandBase {
    @Override
    public String getName() {
        return "rotate";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "commands.rotate.usage";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length < 3) {
            throw new WrongUsageException(this.getUsage(sender));
        }
        Entity target = getEntity(server, sender, args[0]);
        if (args.length == 3) {
            Entity from = sender.getCommandSenderEntity() == null ? target : sender.getCommandSenderEntity();
            turn(target, (float) parseCoordinate(from.rotationYaw, args[1], false).getResult(), (float) parseCoordinate(from.rotationPitch, args[2], false).getResult());
        } else if (args[1].equals("facing") && args[2].equals("entity") && (args.length == 4 || args.length == 5)) {
            Entity other = getEntity(server, sender, args[3]);
            boolean eyes = args.length == 5 && args[4].equals("eyes");
            if (args.length == 5 && !eyes && !args[4].equals("feet")) {
                throw new CommandException("argument.anchor.invalid", args[4]);
            }
            face(target, eyes ? other.getPositionEyes(1.0F) : other.getPositionVector());
        } else if (args[1].equals("facing") && args.length == 5) {
            Vec3d here = sender.getPositionVector();
            face(target, new Vec3d(parseCoordinate(here.x, args[2], true).getResult(), parseCoordinate(here.y, args[3], false).getResult(), parseCoordinate(here.z, args[4], true).getResult()));
        } else {
            throw new WrongUsageException(this.getUsage(sender));
        }
        notifyCommandListener(sender, this, "commands.rotate.success", target.getDisplayName());
    }

    /** From the feet, like the command of the newer versions unless it is told otherwise. */
    private static void face(Entity target, Vec3d place) {
        Vec3d way = place.subtract(target.getPositionVector());
        turn(target, (float) Math.toDegrees(MathHelper.atan2(way.z, way.x)) - 90.0F, (float) -Math.toDegrees(MathHelper.atan2(way.y, Math.sqrt(way.x * way.x + way.z * way.z))));
    }

    private static void turn(Entity target, float yaw, float pitch) {
        yaw = MathHelper.wrapDegrees(yaw);
        pitch = MathHelper.clamp(MathHelper.wrapDegrees(pitch), -90.0F, 90.0F);
        if (target instanceof EntityPlayerMP) {
            ((EntityPlayerMP) target).connection.setPlayerLocation(target.posX, target.posY, target.posZ, yaw, pitch);
        } else {
            target.setLocationAndAngles(target.posX, target.posY, target.posZ, yaw, pitch);
        }
        target.setRenderYawOffset(yaw);
        target.setRotationYawHead(yaw);
    }

    @Override
    public boolean isUsernameIndex(String[] args, int index) {
        return index == 0;
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, @Nullable BlockPos target) {
        if (args.length == 1 || args.length == 4 && args[2].equals("entity")) {
            return getListOfStringsMatchingLastWord(args, server.getOnlinePlayerNames());
        }
        if (args.length == 2) {
            return getListOfStringsMatchingLastWord(args, "facing");
        }
        if (args.length == 3 && args[1].equals("facing")) {
            return getListOfStringsMatchingLastWord(args, "entity");
        }
        return args.length == 5 && args[2].equals("entity") ? getListOfStringsMatchingLastWord(args, "eyes", "feet") : Collections.emptyList();
    }
}
