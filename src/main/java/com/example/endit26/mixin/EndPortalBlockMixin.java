package com.example.endit26.mixin;

import com.example.endit26.Endit26Config;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.EndPortalBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Redirects ServerLevel.END_SPAWN_POINT lookups inside EndPortalBlock.getPortalDestination
 * so both players and entities entering the End arrive at the configured coordinates.
 *
 * Note: Signature verified against MC 26.3:
 * EndPortalBlock.getPortalDestination(ServerLevel, Entity, BlockPos)
 * If a future patch moves the END_SPAWN_POINT field read into a helper method, update the
 * `method` target below (or move this @Redirect into that helper method).
 */
@Mixin(EndPortalBlock.class)
public abstract class EndPortalBlockMixin {
    @Redirect(
            method = "getPortalDestination",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/server/level/ServerLevel;END_SPAWN_POINT:Lnet/minecraft/core/BlockPos;"
            )
    )
    private BlockPos endit26$redirectEndSpawnPoint() {
        return Endit26Config.getSpawnPos();
    }
}
