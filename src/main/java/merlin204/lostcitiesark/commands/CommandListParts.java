package merlin204.lostcitiesark.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import merlin204.lostcitiesark.editor.EditModeData;
import merlin204.lostcitiesark.setup.Registration;
import merlin204.lostcitiesark.varia.ChunkCoord;
import merlin204.lostcitiesark.varia.ComponentFactory;
import merlin204.lostcitiesark.worldgen.IDimensionInfo;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;

import java.util.List;

public class CommandListParts implements Command<CommandSourceStack> {

    private static final CommandListParts CMD = new CommandListParts();

    public static ArgumentBuilder<CommandSourceStack, ?> register(CommandDispatcher<CommandSourceStack> dispatcher) {
        return Commands.literal("listparts")
                .requires(cs -> cs.hasPermission(1)).executes(CMD);
    }


    @Override
    public int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        BlockPos start = player.blockPosition();

        ServerLevel level = (ServerLevel) player.level();
        IDimensionInfo dimInfo = Registration.LOSTCITY_FEATURE.get().getDimensionInfo(level);
        if (dimInfo == null) {
            context.getSource().sendFailure(ComponentFactory.translatable("command.lostcities_ark.unsupported_dimension"));
            return 0;
        }
        if (!dimInfo.getProfile().EDITMODE) {
            context.getSource().sendFailure(ComponentFactory.translatable("command.lostcities_ark.edit_mode_disabled"));
            return 0;
        }

        ChunkPos cp = new ChunkPos(start);
        List<EditModeData.PartData> data = EditModeData.getData().getPartData(new ChunkCoord(level.dimension(), cp.x, cp.z));
        for (EditModeData.PartData pd : data) {
            context.getSource().sendSuccess(() -> ComponentFactory.translatable("command.lostcities_ark.found_part", pd.partName(), pd.y()), false);
        }
        return 0;
    }
}
