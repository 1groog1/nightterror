package com.example.nightterror;

import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Tiers;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, NightTerror.MODID);

    public static final RegistryObject<Item> STALKER_SPAWN_EGG = ITEMS.register("stalker_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.STALKER, 0x0A0A0A, 0x8B0000, new Item.Properties()));

    public static final RegistryObject<Item> SHADOW_ESSENCE = ITEMS.register("shadow_essence",
            () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));

    public static final RegistryObject<Item> STALKER_FANG = ITEMS.register("stalker_fang",
            () -> new StalkerFangItem(Tiers.DIAMOND, 3, -2.4F, new Item.Properties().rarity(Rarity.RARE)));

    public static final RegistryObject<Item> OLD_JOURNAL = ITEMS.register("old_journal",
            () -> new JournalItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> SHADOW_HELMET = ITEMS.register("shadow_helmet",
            () -> new ArmorItem(ModArmorMaterial.SHADOW, ArmorItem.Type.HELMET, new Item.Properties()));

    public static final RegistryObject<Item> SHADOW_CHESTPLATE = ITEMS.register("shadow_chestplate",
            () -> new ArmorItem(ModArmorMaterial.SHADOW, ArmorItem.Type.CHESTPLATE, new Item.Properties()));

    public static final RegistryObject<Item> SHADOW_LEGGINGS = ITEMS.register("shadow_leggings",
            () -> new ArmorItem(ModArmorMaterial.SHADOW, ArmorItem.Type.LEGGINGS, new Item.Properties()));

    public static final RegistryObject<Item> SHADOW_BOOTS = ITEMS.register("shadow_boots",
            () -> new ArmorItem(ModArmorMaterial.SHADOW, ArmorItem.Type.BOOTS, new Item.Properties()));
}
