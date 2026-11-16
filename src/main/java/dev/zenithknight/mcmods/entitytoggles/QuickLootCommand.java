package dev.zenithknight.mcmods.entitytoggles;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceOrIdArgument;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;

import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import java.util.List;

public class QuickLootCommand {
    static int register(final CommandDispatcher<CommandSourceStack> dispatcher, final CommandBuildContext context) {

        dispatcher.register(Commands.literal("lootgive").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
            .then(
                Commands.argument("loot_table", ResourceOrIdArgument.lootTable(context))
                    .executes(c -> {
                        CommandSourceStack source = c.getSource();
                        LootParams lootParams = new LootParams.Builder(source.getLevel())
                                .withOptionalParameter(LootContextParams.THIS_ENTITY, source.getEntity())
                                .withParameter(LootContextParams.ORIGIN, source.getPosition())
                                .create(LootContextParamSets.CHEST);
                        List<ItemStack> drops = ResourceOrIdArgument.getLootTable(c, "loot_table").value().getRandomItems(lootParams);
                        playerGive(source.getPlayer(), drops);
                        return Command.SINGLE_SUCCESS;
                    })
            )
        );
        return 1;

    }
    private static void playerGive(final ServerPlayer player, final List<ItemStack> drops) {
        for (ItemStack drop : drops) {
            player.getInventory().add(drop.copy());
        }
    }
}
