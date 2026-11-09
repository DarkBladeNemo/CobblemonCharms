package com.darkbladenemo.cobblemoncharms.init;

import com.darkbladenemo.cobblemoncharms.CobblemonCharmsMod;
import com.darkbladenemo.cobblemoncharms.common.component.*;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModDataComponents {
    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, CobblemonCharmsMod.MOD_ID);

    public static final Supplier<DataComponentType<ExpCharmData>> EXP_CHARM_DATA =
            DATA_COMPONENTS.register("exp_charm_data", () ->
                    DataComponentType.<ExpCharmData>builder()
                            .persistent(ExpCharmData.CODEC)
                            .build()
            );

    public static final Supplier<DataComponentType<CatchCharmData>> CATCH_CHARM_DATA =
            DATA_COMPONENTS.register("catch_charm_data", () ->
                    DataComponentType.<CatchCharmData>builder()
                            .persistent(CatchCharmData.CODEC)
                            .build()
            );

    public static final Supplier<DataComponentType<ShinyCharmData>> SHINY_CHARM_DATA =
            DATA_COMPONENTS.register("shiny_charm_data", () ->
                    DataComponentType.<ShinyCharmData>builder()
                            .persistent(ShinyCharmData.CODEC)
                            .build()
            );

    public static final Supplier<DataComponentType<TypeCharmData>> TYPE_CHARM_DATA =
            DATA_COMPONENTS.register("type_charm_data", () ->
                    DataComponentType.<TypeCharmData>builder()
                            .persistent(TypeCharmData.CODEC)
                            .build()
            );

    public static final Supplier<DataComponentType<MultiCharmData>> MULTI_CHARM_DATA =
            DATA_COMPONENTS.register("multi_charm_data", () ->
                    DataComponentType.<MultiCharmData>builder()
                            .persistent(MultiCharmData.CODEC)
                            .build()
            );

    public static final Supplier<DataComponentType<EVItemData>> EV_ITEM_DATA =
            DATA_COMPONENTS.register("ev_item_data", () ->
                    DataComponentType.<EVItemData>builder()
                            .persistent(EVItemData.CODEC)
                            .build()
            );

    public static final Supplier<DataComponentType<IVItemData>> IV_ITEM_DATA =
            DATA_COMPONENTS.register("iv_item_data", () ->
                    DataComponentType.<IVItemData>builder()
                            .persistent(IVItemData.CODEC)
                            .build()
            );

    public static final Supplier<DataComponentType<OvalCharmData>> OVAL_CHARM_DATA =
            DATA_COMPONENTS.register("oval_charm_data", () ->
                    DataComponentType.<OvalCharmData>builder().persistent(OvalCharmData.CODEC).build());
}