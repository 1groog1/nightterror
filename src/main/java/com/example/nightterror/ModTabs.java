package com.example.nightterror;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, NightTerror.MODID);

    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.nightterror"))
                    .icon(() -> new ItemStack(ModItems.STALKER_FANG.get()))
                    .displayItems((params, output) -> {
                        output.accept(ModItems.STALKER_SPAWN_EGG.get());
                        output.accept(ModItems.OLD_JOURNAL.get());
                        output.accept(ModItems.SHADOW_ESSENCE.get());
                        output.accept(ModItems.STALKER_FANG.get());
                        output.accept(ModItems.SHADOW_HELMET.get());
                        output.accept(ModItems.SHADOW_CHESTPLATE.get());
                        output.accept(ModItems.SHADOW_LEGGINGS.get());
                        output.accept(ModItems.SHADOW_BOOTS.get());
                    })
                    .build());
}
