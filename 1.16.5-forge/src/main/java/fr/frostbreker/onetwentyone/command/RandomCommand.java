package fr.frostbreker.onetwentyone.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.advancements.criterion.MinMaxBounds;
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.command.ISuggestionProvider;
import net.minecraft.command.arguments.IRangeArgument;
import net.minecraft.command.arguments.ResourceLocationArgument;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Util;
import net.minecraft.util.text.TranslationTextComponent;

import javax.annotation.Nullable;

/** /random, as in 1.20.2. */
final class RandomCommand {
    private static final SimpleCommandExceptionType TOO_LARGE = new SimpleCommandExceptionType(new TranslationTextComponent("commands.random.error.range_too_large"));
    private static final SimpleCommandExceptionType TOO_SMALL = new SimpleCommandExceptionType(new TranslationTextComponent("commands.random.error.range_too_small"));

    private RandomCommand() {
    }

    static void register(CommandDispatcher<CommandSource> dispatcher) {
        LiteralArgumentBuilder<CommandSource> reset = Commands.literal("reset").requires(source -> source.hasPermission(2));
        reset.then(seeds(Commands.literal("*").executes(context -> resetAll(context, 0, true, true)), RandomCommand::resetAll));
        reset.then(seeds(Commands.argument("sequence", ResourceLocationArgument.id())
                .suggests((context, builder) -> ISuggestionProvider.suggestResource(RandomSequences.of(context.getSource().getServer()).names(), builder))
                .executes(context -> {
                    ResourceLocation name = ResourceLocationArgument.getId(context, "sequence");
                    RandomSequences.of(context.getSource().getServer()).reset(name);
                    return done(context, name);
                }), RandomCommand::reset));
        dispatcher.register(Commands.literal("random").then(draw("value", false)).then(draw("roll", true)).then(reset));
    }

    private interface Reset {
        int run(CommandContext<CommandSource> context, int seed, boolean world, boolean name);
    }

    private static ArgumentBuilder<CommandSource, ?> seeds(ArgumentBuilder<CommandSource, ?> builder, Reset reset) {
        return builder.then(Commands.argument("seed", IntegerArgumentType.integer())
                .executes(context -> reset.run(context, IntegerArgumentType.getInteger(context, "seed"), true, true))
                .then(Commands.argument("includeWorldSeed", BoolArgumentType.bool())
                        .executes(context -> reset.run(context, IntegerArgumentType.getInteger(context, "seed"), BoolArgumentType.getBool(context, "includeWorldSeed"), true))
                        .then(Commands.argument("includeSequenceId", BoolArgumentType.bool())
                                .executes(context -> reset.run(context, IntegerArgumentType.getInteger(context, "seed"),
                                        BoolArgumentType.getBool(context, "includeWorldSeed"), BoolArgumentType.getBool(context, "includeSequenceId"))))));
    }

    private static LiteralArgumentBuilder<CommandSource> draw(String name, boolean told) {
        return Commands.literal(name).then(Commands.argument("range", IRangeArgument.intRange())
                .executes(context -> draw(context, null, told))
                .then(Commands.argument("sequence", ResourceLocationArgument.id()).requires(source -> source.hasPermission(2))
                        .suggests((context, builder) -> ISuggestionProvider.suggestResource(RandomSequences.of(context.getSource().getServer()).names(), builder))
                        .executes(context -> draw(context, ResourceLocationArgument.getId(context, "sequence"), told))));
    }

    private static int draw(CommandContext<CommandSource> context, @Nullable ResourceLocation sequence, boolean told) throws CommandSyntaxException {
        CommandSource source = context.getSource();
        MinMaxBounds.IntBound range = IRangeArgument.IntRange.getRange(context, "range");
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
            for (ServerPlayerEntity player : source.getServer().getPlayerList().getPlayers()) {
                player.sendMessage(new TranslationTextComponent("commands.random.roll", source.getDisplayName(), number, min, max), Util.NIL_UUID);
            }
        } else {
            source.sendSuccess(new TranslationTextComponent("commands.random.sample.success", number), false);
        }
        return number;
    }

    private static int reset(CommandContext<CommandSource> context, int seed, boolean world, boolean id) {
        ResourceLocation name = ResourceLocationArgument.getId(context, "sequence");
        RandomSequences.of(context.getSource().getServer()).reset(name, seed, world, id);
        return done(context, name);
    }

    private static int done(CommandContext<CommandSource> context, ResourceLocation name) {
        context.getSource().sendSuccess(new TranslationTextComponent("commands.random.reset.success", name.toString()), false);
        return 1;
    }

    private static int resetAll(CommandContext<CommandSource> context, int seed, boolean world, boolean id) {
        int count = RandomSequences.of(context.getSource().getServer()).resetAll(seed, world, id);
        context.getSource().sendSuccess(new TranslationTextComponent("commands.random.reset.all.success", count), false);
        return count;
    }
}
