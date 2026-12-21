package com.baoer.menu;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BaoerMenuClient implements ClientModInitializer {
    public static final String MOD_ID = "baoermenu";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        LOGGER.info("宝儿1'' Premium Menu loaded!");
    }
}
