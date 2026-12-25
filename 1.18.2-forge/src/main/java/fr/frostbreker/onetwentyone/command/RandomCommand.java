package fr.frostbreker.onetwentyone.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.Util;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.RangeArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import javax.annotation.Nullable;

/** /random, as in 1.20.2. */
final class RandomCommand {
    private static final SimpleCommandExceptionType TOO_LARGE = new SimpleCommandExceptionType(new TranslatableComponent("commands.random.error.range_too_large"));
    private static final SimpleCommandExceptionType TOO_SMALL = new SimpleCommandExceptionType(new TranslatableComponent("commands.random.error.range_too_small"));

    private RandomCommand() {
    }

    static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> reset = Commands.literal("reset").requires(source -> source.hasPermission(2));
        reset.then(seeds(Commands.literal("*").executes(context -> resetAll(context, 0, true, true)), RandomCommand::resetAll));
        reset.then(seeds(Commands.argument("sequence", ResourceLocationArgument.id())
                .suggests((context, builder) -> SharedSuggestionProvider.suggestResource(RandomSequences.of(context.getSource().getServer()).names(), builder))
                .executes(context -> {
                    ResourceLocation name = ResourceLocationArgument.getId(context, "sequence");
                    RandomSequences.of(context.getSource().getServer()).reset(name);
                    return done(context, name);
                }), RandomCommand::reset));
        dispatcher.register(Commands.literal("random").then(draw("value", false)).then(draw("roll", true)).then(reset));
    }

    private interface Reset {
        int run(CommandContext<CommandSourceStack> context, int seed, boolean world, boolean name);
    }

    private static ArgumentBuilder<CommandSourceStack, ?> seeds(ArgumentBuilder<CommandSourceStack, ?> builder, Reset reset) {
        return builder.then(Commands.argument("seed", IntegerArgumentType.integer())
                .executes(context -> reset.run(context, IntegerArgumentType.getInteger(context, "seed"), true, true))
                .then(Commands.argument("includeWorldSeed", BoolArgumentType.bool())
                        .executes(context -> reset.run(context, IntegerArgumentType.getInteger(context, "seed"), BoolArgumentType.getBool(context, "includeWorldSeed"), true))
                        .then(Commands.argument("includeSequenceId", BoolArgumentType.bool())
                                .executes(context -> reset.run(context, IntegerArgumentType.getInteger(context, "seed"),
                                        BoolArgumentType.getBool(context, "includeWorldSeed"), BoolArgumentType.getBool(context, "includeSequenceId"))))));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> draw(String name, boolean told) {
        return Commands.literal(name).then(Commands.argument("range", RangeArgument.intRange())
                .executes(context -> draw(context, null, told))
                .then(Commands.argument("sequence", ResourceLocationArgument.id()).requires(source -> source.hasPermission(2))
                        .suggests((context, builder) -> SharedSuggestionProvider.suggestResource(RandomSequences.of(context.getSource().getServer()).names(), builder))
                        .executes(context -> draw(context, ResourceLocationArgument.getId(context, "sequence"), told))));
    }

    private static int draw(CommandContext<CommandSourceStack> context, @Nullable ResourceLocation sequence, boolean told) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        MinMaxBounds.Ints range = RangeArgument.Ints.getRange(context, "range");
        int min = range.getMin() == null ? Integer.MIN_VALUE : range.getMin();
        int max = range.getMax() == null ? Integer.MAX_VALUE : range.getMax();
        long size = (long) max - min;
        if (size == 0L) {
            throw TOO_SMALL.create();
        }
        if (size >= Integer.MAX_VALUE) {
            throw TOO_LARGE.create();
        }
        int number = min + (sequence == null ? source.getLevel().random.nextInt((int) size + 1) : RandomSequences.of(source.getServer()).next(sequence, (int) size + 1));
        if (told) {
            for (ServerPlayer player : source.getServer().getPlayerList().getPlayers()) {
                player.sendMessage(new TranslatableComponent("commands.random.roll", source.getDisplayName(), number, min, max), Util.NIL_UUID);
            }
        } else {
            source.sendSuccess(new TranslatableComponent("commands.random.sample.success", number), false);
        }
        return number;
    }

    private static int reset(CommandContext<CommandSourceStack> context, int seed, boolean world, boolean id) {
        ResourceLocation name = ResourceLocationArgument.getId(context, "sequence");
        RandomSequences.of(context.getSource().getServer()).reset(name, seed, world, id);
        return done(context, name);
    }

    private static int done(CommandContext<CommandSourceStack> context, ResourceLocation name) {
        context.getSource().sendSuccess(new TranslatableComponent("commands.random.reset.success", name.toString()), false);
        return 1;
    }

    private static int resetAll(CommandContext<CommandSourceStack> context, int seed, boolean world, boolean id) {
        int count = RandomSequences.of(context.getSource().getServer()).resetAll(seed, world, id);
        context.getSource().sendSuccess(new TranslatableComponent("commands.random.reset.all.success", count), false);
        return count;
    }
}
