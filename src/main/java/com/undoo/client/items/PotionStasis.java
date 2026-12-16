
package com.undoo.client.items;

import net.minecraft.item.ItemSplashPotion;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.util.ResourceLocation;

public class PotionStasis extends ItemSplashPotion {

    public PotionStasis() {
        setRegistryName(new ResourceLocation("undoo", "undoo_potion"));
        setUnlocalizedName("undoo_potion");
        setCreativeTab(CreativeTabs.BREWING);
        setMaxStackSize(16);
    }
}
