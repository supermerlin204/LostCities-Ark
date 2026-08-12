package merlin204.lostcitiesark.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.tree.LiteralCommandNode;
import merlin204.lostcitiesark.LostCitiesArk;
import merlin204.lostcitiesark.worldgen.lost.cityassets.AssetRegistries;
import merlin204.lostcitiesark.worldgen.lost.cityassets.Building;
import merlin204.lostcitiesark.worldgen.lost.cityassets.BuildingPart;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;

import javax.annotation.Nonnull;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public class ModCommands {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralCommandNode<CommandSourceStack> commands = dispatcher.register(
                Commands.literal(LostCitiesArk.MODID)
                        .then(CommandCreateBuilding.register(dispatcher))
                        .then(CommandDebug.register(dispatcher))
                        .then(CommandStats.register(dispatcher))
                        .then(CommandMap.register(dispatcher))
                        .then(CommandSaveProfile.register(dispatcher))
                        .then(CommandCreatePart.register(dispatcher))
                        .then(CommandLocatePart.register(dispatcher))
                        .then(CommandLocate.register(dispatcher))
                        .then(CommandEditPart.register(dispatcher))
                        .then(CommandResumeEdit.register(dispatcher))
                        .then(CommandListParts.register(dispatcher))
                        .then(CommandExportPart.register(dispatcher))
        );

        dispatcher.register(Commands.literal("lcark").redirect(commands));
        // @todo 1.21
//        ResetChunksCommand.register(dispatcher);
    }

    @Nonnull
    static SuggestionProvider<CommandSourceStack> getPartSuggestionProvider() {
        return (context, builder) -> {
            Stream<BuildingPart> stream = StreamSupport.stream(AssetRegistries.PARTS.getIterable().spliterator(), false);
            return SharedSuggestionProvider.suggest(stream.map(b -> b.getId().toString()), builder);
        };
    }

    @Nonnull
    static SuggestionProvider<CommandSourceStack> getBuildingSuggestionProvider() {
        return (context, builder) -> {
            Stream<Building> stream = StreamSupport.stream(AssetRegistries.BUILDINGS.getIterable().spliterator(), false);
            return SharedSuggestionProvider.suggest(stream.map(b -> b.getId().toString()), builder);
        };
    }
}
