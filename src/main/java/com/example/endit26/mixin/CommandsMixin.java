package com.example.endit26.mixin;

import com.example.endit26.Endit26Commands;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Registers Endit26 commands directly into vanilla's Commands dispatcher so no Fabric API
 * dependency is needed.
 */
@Mixin(Commands.class)
public abstract class CommandsMixin {
    @Shadow
    @Final
    private CommandDispatcher<CommandSourceStack> dispatcher;

    // Signature verified against MC 26.3: public Commands(Commands.CommandSelection, CommandBuildContext)
    @Inject(method = "<init>", at = @At("TAIL"))
    private void endit26$registerCommands(
            Commands.CommandSelection selection,
            CommandBuildContext context,
            CallbackInfo ci
    ) {
        Endit26Commands.register(this.dispatcher);
    }
}
