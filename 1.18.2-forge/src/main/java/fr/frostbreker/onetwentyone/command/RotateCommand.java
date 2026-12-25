package fr.frostbreker.onetwentyone.command;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.RotationArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

/** /rotate, as in 1.21.2. */
final class RotateCommand {
    private RotateCommand() {
    }

    static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("rotate").requires(source -> source.hasPermission(2))
                .then(Commands.argument("target", EntityArgument.entity())
                        .then(Commands.argument("rotation", RotationArgument.rotation())
                                .executes(context -> turn(context.getSource(), EntityArgument.getEntity(context, "target"), RotationArgument.getRotation(context, "rotation").getRotation(context.getSource()))))
                        .then(Commands.literal("facing")
                                .then(Commands.literal("entity")
                                        .then(Commands.argument("facingEntity", EntityArgument.entity())
                                                .executes(context -> face(context.getSource(), EntityArgument.getEntity(context, "target"), EntityArgument.getEntity(context, "facingEntity").position()))
                                                .then(Commands.argument("facingAnchor", EntityAnchorArgument.anchor())
                                                        .executes(context -> face(context.getSource(), EntityArgument.getEntity(context, "target"),
                                                                EntityAnchorArgument.getAnchor(context, "facingAnchor").apply(EntityArgument.getEntity(context, "facingEntity")))))))
                                .then(Commands.argument("facingLocation", Vec3Argument.vec3())
                                        .executes(context -> face(context.getSource(), EntityArgument.getEntity(context, "target"), Vec3Argument.getVec3(context, "facingLocation")))))));
    }

    private static int turn(CommandSourceStack source, Entity target, Vec2 rotation) {
        float yaw = Mth.wrapDegrees(rotation.y);
        float pitch = Mth.clamp(Mth.wrapDegrees(rotation.x), -90.0F, 90.0F);
        if (target instanceof ServerPlayer) {
            ((ServerPlayer) target).connection.teleport(target.getX(), target.getY(), target.getZ(), yaw, pitch);
        } else {
            target.setYRot(yaw);
            target.setXRot(pitch);
            target.yRotO = yaw;
            target.xRotO = pitch;
        }
        target.setYHeadRot(yaw);
        return done(source, target);
    }

    private static int face(CommandSourceStack source, Entity target, Vec3 place) {
        target.lookAt(source.getAnchor(), place);
        return done(source, target);
    }

    private static int done(CommandSourceStack source, Entity target) {
        source.sendSuccess(new TranslatableComponent("commands.rotate.success", target.getDisplayName()), true);
        return 1;
    }
}
