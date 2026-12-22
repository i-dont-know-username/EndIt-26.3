package com.example.endit26;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

public final class Endit26Commands {
    private Endit26Commands() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        // Note: Minecraft 1.21.11+/26.x replaced CommandSourceStack.hasPermission(int) with
        // Commands.hasPermission(Commands.LEVEL_GAMEMASTERS) (equivalent to operator level 2+).
        dispatcher.register(Commands.literal("setendspawn")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.argument("x", IntegerArgumentType.integer())
                        .then(Commands.argument("y", IntegerArgumentType.integer())
                                .then(Commands.argument("z", IntegerArgumentType.integer())
                                        .executes(ctx -> setEndSpawn(
                                                ctx.getSource(),
                                                IntegerArgumentType.getInteger(ctx, "x"),
                                                IntegerArgumentType.getInteger(ctx, "y"),
                                                IntegerArgumentType.getInteger(ctx, "z")
                                        ))))));

        dispatcher.register(Commands.literal("getendspawn")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .executes(ctx -> getEndSpawn(ctx.getSource())));

        dispatcher.register(Commands.literal("resetendspawn")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .executes(ctx -> resetEndSpawn(ctx.getSource())));
    }

    private static int setEndSpawn(CommandSourceStack source, int x, int y, int z) {
        MinecraftServer server = source.getServer();
        ServerLevel endLevel = server.getLevel(Level.END);

        if (endLevel == null) {
            source.sendFailure(Component.literal("The End dimension is not loaded on this server.")
                    .withStyle(ChatFormatting.RED));
            return 0;
        }

        BlockPos pos = new BlockPos(x, y, z);

        // Validate against End world border
        if (!endLevel.getWorldBorder().isWithinBounds(pos)) {
            source.sendFailure(Component.literal(
                    String.format("Invalid End spawn (%d, %d, %d): outside the End world border.", x, y, z))
                    .withStyle(ChatFormatting.RED));
            return 0;
        }

        // Validate against End build height (also ensure obsidian platform at y - 1 stays in bounds)
        int minY = endLevel.getMinY();
        int maxY = endLevel.getMaxY();
        if (y - 1 < minY || y > maxY) {
            source.sendFailure(Component.literal(
                    String.format("Invalid End spawn Y=%d: must be between %d and %d (so the platform at Y-1 stays in build height).",
                            y, minY + 1, maxY))
                    .withStyle(ChatFormatting.RED));
            return 0;
        }

        Endit26Config.set(x, y, z);
        source.sendSuccess(
                () -> Component.literal(String.format(
                        "End spawn set to (%d, %d, %d) [platform at Y=%d] and saved to config/endit26.json.",
                        x, y, z, y - 1
                )).withStyle(ChatFormatting.GREEN),
                true
        );
        return 1;
    }

    private static int getEndSpawn(CommandSourceStack source) {
        BlockPos pos = Endit26Config.getSpawnPos();
        source.sendSuccess(
                () -> Component.literal(String.format(
                        "Current End spawn: (%d, %d, %d) [platform at Y=%d].",
                        pos.getX(), pos.getY(), pos.getZ(), pos.getY() - 1
                )).withStyle(ChatFormatting.AQUA),
                false
        );
        return 1;
    }

    private static int resetEndSpawn(CommandSourceStack source) {
        Endit26Config.reset();
        BlockPos pos = Endit26Config.getSpawnPos();
        source.sendSuccess(
                () -> Component.literal(String.format(
                        "End spawn reset to default (%d, %d, %d) [platform at Y=%d].",
                        pos.getX(), pos.getY(), pos.getZ(), pos.getY() - 1
                )).withStyle(ChatFormatting.YELLOW),
                true
        );
        return 1;
    }
}
