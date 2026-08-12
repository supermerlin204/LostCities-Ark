package merlin204.lostcitiesark.commands;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import merlin204.lostcitiesark.config.ProfileSetup;
import merlin204.lostcitiesark.config.LostCityProfile;
import merlin204.lostcitiesark.varia.ComponentFactory;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;

public class CommandSaveProfile implements Command<CommandSourceStack> {

    private static final CommandSaveProfile CMD = new CommandSaveProfile();

    public static ArgumentBuilder<CommandSourceStack, ?> register(CommandDispatcher<CommandSourceStack> dispatcher) {
        return Commands.literal("saveprofile")
                .requires(cs -> cs.hasPermission(0))
                .then(Commands.argument("profile", StringArgumentType.word())
                    .executes(CMD));
    }


    @Override
    public int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        String name = context.getArgument("profile", String.class);
        LostCityProfile profile = ProfileSetup.STANDARD_PROFILES.get(name);
        if (profile == null) {
            context.getSource().sendSuccess(() -> ComponentFactory.translatable("command.lostcities_ark.profile_not_found", name).withStyle(ChatFormatting.RED), true);
            return 0;
        }
        JsonObject jsonObject = profile.toJson(false);
        Gson gson = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
        try {
            try (PrintWriter writer = new PrintWriter(new File(name + ".json"))) {
                writer.print(gson.toJson(jsonObject));
                writer.flush();
            }
        } catch (FileNotFoundException e) {
            context.getSource().sendSuccess(() -> ComponentFactory.translatable("command.lostcities_ark.profile_save_error", name).withStyle(ChatFormatting.RED), true);
            return 0;
        }
        context.getSource().sendSuccess(() -> ComponentFactory.translatable("command.lostcities_ark.profile_saved", name).withStyle(ChatFormatting.GREEN), true);
        return 0;
    }
}
