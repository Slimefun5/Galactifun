package io.github.addoncommunity.galactifun.api.items.spacesuit;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import io.github.thebusybiscuit.slimefun5.api.items.ItemGroup;
import io.github.thebusybiscuit.slimefun5.api.items.SlimefunItemStack;
import io.github.thebusybiscuit.slimefun5.api.recipes.RecipeType;
import io.github.thebusybiscuit.slimefun5.core.attributes.NotPlaceable;
import io.github.thebusybiscuit.slimefun5.core.handlers.ItemUseHandler;
import io.github.thebusybiscuit.slimefun5.utils.compatibility.InventoryCompat;

import io.github.addoncommunity.galactifun.util.MaterialCompat;

public final class SpaceSuitHelmet extends SpaceSuit implements NotPlaceable {

    /**
     * Keep in mind you need 1 oxygen per second irl
     *
     */
    public SpaceSuitHelmet(ItemGroup category, SlimefunItemStack item, RecipeType recipeType, ItemStack[] recipe, int maxUpgrades, int maxOxygen) {
        super(category, item, recipeType, recipe, maxUpgrades, maxOxygen);
        addItemHandler(getItemHandler());
    }

    public ItemUseHandler getItemHandler() {
        return e -> {
            e.cancel();

            Player p = e.getPlayer();
            PlayerInventory inventory = p.getInventory();
            ItemStack existing = inventory.getHelmet();
            inventory.setHelmet(e.getItem().asOne());
            InventoryCompat.consumeHeldItem(p, e.getHand(), 1, true);

            if (existing != null && !MaterialCompat.isAir(existing.getType())) {
                for (ItemStack stack : inventory.addItem(existing).values()) {
                    p.getWorld().dropItemNaturally(p.getLocation(), stack);
                }
            }
        };
    }

}

