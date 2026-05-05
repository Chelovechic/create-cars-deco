package com.carsdeco.mod.client;

import com.copycatsplus.copycats.foundation.copycat.model.CopycatModelCore;
import com.copycatsplus.copycats.foundation.copycat.model.kinetic.ICopycatPartialModel;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.level.block.state.properties.Property;

public enum CarsDecoPartialModels implements ICopycatPartialModel {
    CAR_DOOR(new CarsDecoCarDoorModelCore()),
    HOOD(new CarsDecoHoodModelCore());

    private static final Property<?>[] NO_PROPERTIES = new Property[0];

    private final BakedModel model;

    CarsDecoPartialModels(CopycatModelCore core) {
        this.model = ICopycatPartialModel.modelOf(core);
    }

    @Override
    public BakedModel getModel() {
        return model;
    }

    @Override
    public Property<?>[] getProperties() {
        return NO_PROPERTIES;
    }
}
