package com.undoo.client.items;

import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = "undoo")
public class UndooItemModels {

    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        Item item = UndooItems.UNDOO_POTION;

        ModelLoader.setCustomModelResourceLocation(
            item,
            0,
            new ModelResourceLocation(
                item.getRegistryName(),
                "inventory"
            )
        );
    }
}
