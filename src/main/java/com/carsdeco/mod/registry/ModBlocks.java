package com.carsdeco.mod.registry;

import com.carsdeco.mod.CarsDecoMod;
import com.carsdeco.mod.content.CopycatCarDoorBlock;
import com.carsdeco.mod.content.CopycatHatchBlock;
import com.carsdeco.mod.content.CopycatHoodBlock;
import com.carsdeco.mod.content.HoodCollisionBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, CarsDecoMod.MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, CarsDecoMod.MODID);

    public static final RegistryObject<CopycatHatchBlock> HATCH = BLOCKS.register("hatch",
            () -> new CopycatHatchBlock(
                    BlockBehaviour.Properties.copy(Blocks.OAK_TRAPDOOR)
                            .noOcclusion()
                            .isValidSpawn((state, level, pos, entity) -> false),
                    BlockSetType.OAK
            ));

    public static final RegistryObject<CopycatCarDoorBlock> CAR_DOOR = BLOCKS.register("car_door",
            () -> new CopycatCarDoorBlock(
                    BlockBehaviour.Properties.copy(Blocks.OAK_TRAPDOOR)
                            .noOcclusion()
                            .isValidSpawn((state, level, pos, entity) -> false),
                    BlockSetType.OAK
            ));

    public static final RegistryObject<CopycatHoodBlock> HOOD_BASE = BLOCKS.register("hood_base",
            () -> new CopycatHoodBlock(
                    BlockBehaviour.Properties.copy(Blocks.OAK_TRAPDOOR)
                            .noOcclusion()
                            .isValidSpawn((state, level, pos, entity) -> false),
                    BlockSetType.OAK,
                    true
            ));

    public static final RegistryObject<CopycatHoodBlock> HOOD = BLOCKS.register("hood",
            () -> new CopycatHoodBlock(
                    BlockBehaviour.Properties.copy(Blocks.OAK_TRAPDOOR)
                            .noOcclusion()
                            .isValidSpawn((state, level, pos, entity) -> false),
                    BlockSetType.OAK,
                    false
            ));

    public static final RegistryObject<HoodCollisionBlock> HOOD_COLLISION = BLOCKS.register("hood_collision",
            () -> new HoodCollisionBlock(
                    BlockBehaviour.Properties.copy(Blocks.BARRIER)
                            .noLootTable()
                            .noOcclusion()
                            .isValidSpawn((state, level, pos, entity) -> false)
            ));

    public static final RegistryObject<Item> HATCH_ITEM = ITEMS.register("hatch",
            () -> new BlockItem(HATCH.get(), new Item.Properties()));

    public static final RegistryObject<Item> CAR_DOOR_ITEM = ITEMS.register("car_door",
            () -> new BlockItem(CAR_DOOR.get(), new Item.Properties()));

    public static final RegistryObject<Item> HOOD_BASE_ITEM = ITEMS.register("hood_base",
            () -> new BlockItem(HOOD_BASE.get(), new Item.Properties()));

    public static final RegistryObject<Item> HOOD_ITEM = ITEMS.register("hood",
            () -> new BlockItem(HOOD.get(), new Item.Properties()));

    private ModBlocks() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
    }
}
