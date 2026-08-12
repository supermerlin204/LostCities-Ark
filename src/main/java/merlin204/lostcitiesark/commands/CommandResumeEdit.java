package merlin204.lostcitiesark.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import merlin204.lostcitiesark.editor.EditModeData;
import merlin204.lostcitiesark.editor.Editor;
import merlin204.lostcitiesark.setup.Registration;
import merlin204.lostcitiesark.varia.ChunkCoord;
import merlin204.lostcitiesark.varia.ComponentFactory;
import merlin204.lostcitiesark.worldgen.IDimensionInfo;
import merlin204.lostcitiesark.worldgen.lost.cityassets.AssetRegistries;
import merlin204.lostcitiesark.worldgen.lost.cityassets.BuildingPart;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;

public class CommandResumeEdit implements Command<CommandSourceStack> {

    private static final CommandResumeEdit CMD = new CommandResumeEdit();

    public static ArgumentBuilder<CommandSourceStack, ?> register(CommandDispatcher<CommandSourceStack> dispatcher) {
        return Commands.literal("resumeedit")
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
        for (EditModeData.PartData data : EditModeData.getData().getPartData(new ChunkCoord(level.dimension(), cp.x, cp.z))) {
            BuildingPart part = AssetRegistries.PARTS.get(level, data.partName());
            if (part == null) {
                context.getSource().sendFailure(ComponentFactory.translatable("command.lostcities_ark.unknown_part", data.partName()));
                return 0;
            }
            if (data.y() <= start.getY() && start.getY() < data.y() + part.getSliceCount()) {
                context.getSource().sendSuccess(() -> ComponentFactory.translatable("command.lostcities_ark.editing_part", data.partName()), false);
                Editor.startEditing(part, player, new BlockPos(start.getX(), data.y(), start.getZ()), level, dimInfo, false);
                return 0;
            }
        }

        context.getSource().sendFailure(ComponentFactory.translatable("command.lostcities_ark.no_editable_part"));
        return 0;
    }
}
