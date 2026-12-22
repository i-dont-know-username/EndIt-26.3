package com.example.endit26;

import net.fabricmc.api.ModInitializer;
import net.minecraft.core.BlockPos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Endit26Mod implements ModInitializer {
    public static final String MOD_ID = "endit26";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        Endit26Config.load();
        BlockPos spawn = Endit26Config.getSpawnPos();
        LOGGER.info(
                "Endit26 loaded. Active End spawn point: ({}, {}, {}) [platform at y={}] from {}",
                spawn.getX(),
                spawn.getY(),
                spawn.getZ(),
                spawn.getY() - 1,
                Endit26Config.getConfigPath()
        );
    }
}
