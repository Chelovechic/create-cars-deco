package com.carsdeco.mod;

import com.carsdeco.mod.registry.ModBlockEntities;
import com.carsdeco.mod.registry.ModBlocks;
import com.carsdeco.mod.registry.ModCreativeTabs;
import com.mojang.logging.LogUtils;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(CarsDecoMod.MODID)
public class CarsDecoMod {
    public static final String MODID = "cars_deco";
    public static final Logger LOGGER = LogUtils.getLogger();

    public CarsDecoMod(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();

        ModCreativeTabs.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModBlockEntities.register(modEventBus);
    }
}
