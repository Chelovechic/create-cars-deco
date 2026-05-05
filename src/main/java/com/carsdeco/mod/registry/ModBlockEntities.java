package com.carsdeco.mod.registry;

import com.carsdeco.mod.CarsDecoMod;
import com.carsdeco.mod.content.CarsDecoAnimatedCopycatBlockEntity;
import com.carsdeco.mod.content.CarsDecoCopycatBlockEntity;
import com.carsdeco.mod.content.HoodCollisionBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, CarsDecoMod.MODID);

    public static final RegistryObject<BlockEntityType<CarsDecoCopycatBlockEntity>> HATCH =
            BLOCK_ENTITY_TYPES.register("hatch",
                    () -> BlockEntityType.Builder.of(CarsDecoCopycatBlockEntity::new, ModBlocks.HATCH.get()).build(null));

    public static final RegistryObject<BlockEntityType<CarsDecoAnimatedCopycatBlockEntity>> ANIMATED_COPYCAT =
            BLOCK_ENTITY_TYPES.register("animated_copycat",
                    () -> BlockEntityType.Builder.of(CarsDecoAnimatedCopycatBlockEntity::new,
                            ModBlocks.CAR_DOOR.get(),
                            ModBlocks.HOOD_BASE.get(),
                            ModBlocks.HOOD.get())
                            .build(null));

    public static final RegistryObject<BlockEntityType<HoodCollisionBlockEntity>> HOOD_COLLISION =
            BLOCK_ENTITY_TYPES.register("hood_collision",
                    () -> BlockEntityType.Builder.of(HoodCollisionBlockEntity::new, ModBlocks.HOOD_COLLISION.get()).build(null));

    private ModBlockEntities() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCK_ENTITY_TYPES.register(modEventBus);
    }
}
