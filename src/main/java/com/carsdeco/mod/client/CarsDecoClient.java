package com.carsdeco.mod.client;

import com.carsdeco.mod.CarsDecoMod;
import com.carsdeco.mod.registry.ModBlockEntities;
import com.carsdeco.mod.registry.ModBlocks;
import com.copycatsplus.copycats.content.copycat.trapdoor.CopycatTrapdoorModelCore;
import com.copycatsplus.copycats.foundation.copycat.model.CopycatModelCore;
import com.simibubi.create.CreateClient;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = CarsDecoMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class CarsDecoClient {
    private CarsDecoClient() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.HATCH.get(), RenderType.cutoutMipped());
            registerCopycatModel(ModBlocks.HATCH.get());
        });
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.ANIMATED_COPYCAT.get(), CarsDecoAnimatedCopycatRenderer::new);
    }

    private static void registerCopycatModel(Block block) {
        ResourceLocation blockId = ForgeRegistries.BLOCKS.getKey(block);
        if (blockId == null) {
            CarsDecoMod.LOGGER.warn("Could not register copycat model for block {}", block);
            return;
        }

        CreateClient.MODEL_SWAPPER.getCustomBlockModels()
                .register(blockId, original -> CopycatModelCore.createModel(original, new CopycatTrapdoorModelCore()));
    }
}
