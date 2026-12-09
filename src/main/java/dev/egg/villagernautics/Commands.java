package dev.egg.villagernautics;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;

public class Commands {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher){
        dispatcher.register(net.minecraft.commands.Commands.literal("villagernautics")
                .then(net.minecraft.commands.Commands.literal("assemble")
                        .then(net.minecraft.commands.Commands.argument("entities", EntityArgument.entities())
                                .executes(Commands::AssembleVillagers))));
    }

    private static int AssembleVillagers(CommandContext<CommandSourceStack> commandSourceStackCommandContext) {
        return 0;
    }

}
