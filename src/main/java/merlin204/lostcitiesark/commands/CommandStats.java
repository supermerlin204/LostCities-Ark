package merlin204.lostcitiesark.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import merlin204.lostcitiesark.setup.Registration;
import merlin204.lostcitiesark.varia.ComponentFactory;
import merlin204.lostcitiesark.varia.Statistics;
import merlin204.lostcitiesark.worldgen.IDimensionInfo;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.WorldGenLevel;

public class CommandStats implements Command<CommandSourceStack> {

    private static final CommandStats CMD = new CommandStats();

    public static ArgumentBuilder<CommandSourceStack, ?> register(CommandDispatcher<CommandSourceStack> dispatcher) {
        return Commands.literal("stats")
                .requires(cs -> cs.hasPermission(0))
                .executes(CMD);
    }


    @Override
    public int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        IDimensionInfo dimInfo = Registration.LOSTCITY_FEATURE.get().getDimensionInfo((WorldGenLevel) player.level());
        if (dimInfo != null) {
            Statistics statistics = dimInfo.getFeature().getStatistics();
            float averageTime = statistics.getAverageTime();
            long minTime = statistics.getMinTime();
            long maxTime = statistics.getMaxTime();
            context.getSource().sendSuccess(() -> ComponentFactory.translatable("command.lostcities_ark.stats.average", averageTime).withStyle(ChatFormatting.YELLOW), false);
            context.getSource().sendSuccess(() -> ComponentFactory.translatable("command.lostcities_ark.stats.minimum", minTime).withStyle(ChatFormatting.YELLOW), false);
            context.getSource().sendSuccess(() -> ComponentFactory.translatable("command.lostcities_ark.stats.maximum", maxTime).withStyle(ChatFormatting.YELLOW), false);
        } else {
            context.getSource().sendFailure(ComponentFactory.translatable("command.lostcities_ark.stats.no_dimension_info").withStyle(ChatFormatting.RED));
        }
        return 0;
    }
}
