package com.example.nightterror;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(NightTerror.MODID)
public class NightTerror {
    public static final String MODID = "nightterror";

    public NightTerror() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModEntities.ENTITIES.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModTabs.TABS.register(modBus);
        MinecraftForge.EVENT_BUS.register(new HorrorEvents());
        MinecraftForge.EVENT_BUS.register(new StoryEvents());
    }
}
