package com.ziver.tab_layouts;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(CreativeTabLayouts.MOD_ID)
public final class CreativeTabLayouts {
    public static final String MOD_ID = "tab_layouts";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public CreativeTabLayouts(IEventBus modEventBus, ModContainer modContainer) {}
}
