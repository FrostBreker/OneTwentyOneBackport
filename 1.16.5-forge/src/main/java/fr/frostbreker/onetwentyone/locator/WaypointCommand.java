package fr.frostbreker.onetwentyone.locator;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.command.ISuggestionProvider;
import net.minecraft.command.arguments.ColorArgument;
import net.minecraft.command.arguments.EntityArgument;
import net.minecraft.command.arguments.ResourceLocationArgument;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.text.Color;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextComponentUtils;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** /waypoint list, and /waypoint modify to change the color and the icon of an entity on the locator bar. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class WaypointCommand {
    private static final SimpleCommandExceptionType NOT_A_WAYPOINT = new SimpleCommandExceptionType(new TranslationTextComponent("argument.waypoint.invalid"));
    private static final DynamicCommandExceptionType BAD_COLOR = new DynamicCommandExceptionType(color -> new TranslationTextComponent("argument.hexcolor.invalid", color));

    private WaypointCommand() {
    }

    @SubscribeEvent
    public static void onRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("waypoint").requires(source -> source.hasPermission(2))
                .then(Commands.literal("list").executes(WaypointCommand::list))
                .then(Commands.literal("modify").then(Commands.argument("waypoint", EntityArgument.entity())
                        .then(Commands.literal("color")
                                .then(Commands.argument("color", ColorArgument.color()).executes(context -> {
                                    TextFormatting color = ColorArgument.getColor(context, "color");
                                    return color(context, color.getColor() == null ? 0xFFFFFF : color.getColor(), new StringTextComponent(color.getName()).withStyle(color));
                                }))
                                .then(Commands.literal("hex").then(Commands.argument("color", StringArgumentType.word()).executes(context -> {
                                    int color = hex(StringArgumentType.getString(context, "color"));
                                    return color(context, color, new StringTextComponent(String.format(Locale.ROOT, "%06X", color)).withStyle(style -> style.withColor(Color.fromRgb(color))));
                                })))
                                .then(Commands.literal("reset").executes(context -> {
                                    LocatorBar.setColor(target(context), null);
                                    context.getSource().sendSuccess(new TranslationTextComponent("commands.waypoint.modify.color.reset"), false);
                                    return 0;
                                })))
                        .then(Commands.literal("style")
                                .then(Commands.literal("reset").executes(context -> style(context, WaypointStyle.DEFAULT)))
                                .then(Commands.literal("set").then(Commands.argument("style", ResourceLocationArgument.id())
                                        .suggests((context, builder) -> ISuggestionProvider.suggest(Arrays.stream(WaypointStyle.values()).map(WaypointStyle::id), builder))
                                        .executes(context -> style(context, ResourceLocationArgument.getId(context, "style").getPath().equals(WaypointStyle.BOWTIE.id())
                                                ? WaypointStyle.BOWTIE : WaypointStyle.DEFAULT))))))));
    }

    private static LivingEntity target(CommandContext<CommandSource> context) throws CommandSyntaxException {
        Entity entity = EntityArgument.getEntity(context, "waypoint");
        if (entity instanceof LivingEntity living && living.getAttributes().hasAttribute(LocatorBar.TRANSMIT_RANGE.get())) {
            return living;
        }
        throw NOT_A_WAYPOINT.create();
    }

    private static int hex(String text) throws CommandSyntaxException {
        String full = text.length() == 3 ? text.replaceAll("(.)", "$1$1") : text;
        if (!full.matches("[0-9a-fA-F]{6}")) {
            throw BAD_COLOR.create(text);
        }
        return Integer.parseInt(full, 16);
    }

    private static int color(CommandContext<CommandSource> context, int color, ITextComponent name) throws CommandSyntaxException {
        LocatorBar.setColor(target(context), color);
        context.getSource().sendSuccess(new TranslationTextComponent("commands.waypoint.modify.color", name), false);
        return 0;
    }

    private static int style(CommandContext<CommandSource> context, WaypointStyle style) throws CommandSyntaxException {
        LocatorBar.setStyle(target(context), style);
        context.getSource().sendSuccess(new TranslationTextComponent("commands.waypoint.modify.style"), false);
        return 0;
    }

    private static int list(CommandContext<CommandSource> context) {
        List<LivingEntity> waypoints = LocatorBar.transmitters(context.getSource().getLevel());
        String level = context.getSource().getLevel().dimension().location().toString();
        if (waypoints.isEmpty()) {
            context.getSource().sendSuccess(new TranslationTextComponent("commands.waypoint.list.empty", level), false);
        } else {
            ITextComponent names = TextComponentUtils.formatList(waypoints, LivingEntity::getDisplayName);
            context.getSource().sendSuccess(new TranslationTextComponent("commands.waypoint.list.success", waypoints.size(), level, names), false);
        }
        return waypoints.size();
    }
}
