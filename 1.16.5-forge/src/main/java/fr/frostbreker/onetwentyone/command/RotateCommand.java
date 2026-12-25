package fr.frostbreker.onetwentyone.command;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.command.arguments.EntityAnchorArgument;
import net.minecraft.command.arguments.EntityArgument;
import net.minecraft.command.arguments.RotationArgument;
import net.minecraft.command.arguments.Vec3Argument;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector2f;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.TranslationTextComponent;

/** /rotate, as in 1.21.2. */
final class RotateCommand {
    private RotateCommand() {
    }

    static void register(CommandDispatcher<CommandSource> dispatcher) {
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

    private static int turn(CommandSource source, Entity target, Vector2f rotation) {
        float yaw = MathHelper.wrapDegrees(rotation.y);
        float pitch = MathHelper.clamp(MathHelper.wrapDegrees(rotation.x), -90.0F, 90.0F);
        if (target instanceof ServerPlayerEntity) {
            ((ServerPlayerEntity) target).connection.teleport(target.getX(), target.getY(), target.getZ(), yaw, pitch);
        } else {
            target.yRot = yaw;
            target.xRot = pitch;
            target.yRotO = yaw;
            target.xRotO = pitch;
        }
        target.setYHeadRot(yaw);
        return done(source, target);
    }

    private static int face(CommandSource source, Entity target, Vector3d place) {
        target.lookAt(source.getAnchor(), place);
        return done(source, target);
    }

    private static int done(CommandSource source, Entity target) {
        source.sendSuccess(new TranslationTextComponent("commands.rotate.success", target.getDisplayName()), true);
        return 1;
    }
}
