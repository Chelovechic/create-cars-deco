package com.carsdeco.mod.registry;

import com.carsdeco.mod.CarsDecoMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CarsDecoMod.MODID);

    public static final RegistryObject<CreativeModeTab> MAIN = CREATIVE_MODE_TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.cars_deco.main"))
                    .icon(() -> new ItemStack(ModBlocks.HATCH_ITEM.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModBlocks.HATCH_ITEM.get());
                        output.accept(ModBlocks.CAR_DOOR_ITEM.get());
                        output.accept(ModBlocks.HOOD_BASE_ITEM.get());
                        output.accept(ModBlocks.HOOD_ITEM.get());
                    })
                    .build());

    private ModCreativeTabs() {
    }

    public static void register(IEventBus modEventBus) {
        CREATIVE_MODE_TABS.register(modEventBus);
    }
}
