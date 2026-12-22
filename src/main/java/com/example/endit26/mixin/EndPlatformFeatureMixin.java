package com.example.endit26.mixin;

import com.example.endit26.Endit26Config;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.feature.EndPlatformFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Relocates the obsidian End arrival platform when generated for the default End spawn point.
 *
 * If Minecraft 26.3 changes the method name or parameter order of
 * EndPlatformFeature.createEndPlatform(ServerLevelAccessor, BlockPos, boolean),
 * update the `method` selector or `ordinal` below to match.
 */
@Mixin(EndPlatformFeature.class)
public abstract class EndPlatformFeatureMixin {
    @ModifyVariable(
            method = "createEndPlatform",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0
    )
    private static BlockPos endit26$modifyPlatformOrigin(BlockPos origin) {
        // Only relocate the vanilla End spawn platform (100, 48, 0), leaving other callers untouched.
        if (origin != null && origin.equals(ServerLevel.END_SPAWN_POINT.below())) {
            return Endit26Config.getPlatformPos();
        }
        return origin;
    }
}
