package dev.zenithknight.mcmods.entitytoggles;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.item.FunctionArgument;
import net.minecraft.resources.Identifier;
import net.minecraft.server.ServerFunctionManager;

import com.google.common.collect.Iterables;

public class WarpCommand {
    static int register(final CommandDispatcher<CommandSourceStack> dispatcher, final CommandBuildContext context) {
        dispatcher.register(Commands.literal("warp").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
            .then(Commands.argument("name", FunctionArgument.functions()).suggests(SUGGEST_FUNCTION)
                .executes(c -> {
                    CommandSourceStack source = c.getSource();
                    // There has got to be a better way to do this, I was just too lazy to do it properly
                    String command = FunctionArgument.getFunctionCollection(c, "name").getFirst().toString();
                    source.getServer().getCommands().performPrefixedCommand(source, "function " + command);
                    return 1;
                })));
        return 1;
    }
    public static final SuggestionProvider<CommandSourceStack> SUGGEST_FUNCTION = (c, p) -> {
        ServerFunctionManager manager = c.getSource().getServer().getFunctions();
        Iterable<Identifier> warps = Iterables.filter(manager.getFunctionNames(), func -> func.toString().contains("warp/"));
        return SharedSuggestionProvider.suggestResource(warps, p);
    };
}
