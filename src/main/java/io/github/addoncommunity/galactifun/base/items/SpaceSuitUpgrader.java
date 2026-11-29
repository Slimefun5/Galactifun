package io.github.addoncommunity.galactifun.base.items;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import org.bukkit.Material;
import io.github.thebusybiscuit.slimefun5.libraries.xseries.XMaterial;
import io.github.addoncommunity.galactifun.util.MaterialCompat;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import io.github.addoncommunity.galactifun.api.items.spacesuit.SpaceSuit;
import io.github.addoncommunity.galactifun.api.items.spacesuit.SpaceSuitUpgrade;
import io.github.thebusybiscuit.slimefun5.api.items.ItemGroup;
import io.github.thebusybiscuit.slimefun5.api.items.SlimefunItem;
import io.github.thebusybiscuit.slimefun5.api.items.SlimefunItemStack;
import io.github.thebusybiscuit.slimefun5.api.recipes.RecipeType;
import me.mrCookieSlime.Slimefun.Objects.SlimefunItem.abstractItems.AContainer;
import me.mrCookieSlime.Slimefun.Objects.SlimefunItem.abstractItems.MachineRecipe;
import me.mrCookieSlime.Slimefun.api.inventory.BlockMenu;

public final class SpaceSuitUpgrader extends AContainer {

    public SpaceSuitUpgrader(ItemGroup category, SlimefunItemStack item, RecipeType recipeType, ItemStack[] recipe) {
        super(category, item, recipeType, recipe);
    }

    /**
     * @implNote Inputs are taken by slot: on 1.8 to 1.10 a live menu stack set to amount 0 stays in the slot, so
     *           the suit was upgraded and kept (see core's {@code InventoryCompat#consumeSlot}).
     */
    @Nullable
    @Override
    protected MachineRecipe findNextRecipe(BlockMenu inv) {
        ItemStack suitStack = null;
        SpaceSuit suit = null;
        SpaceSuitUpgrade upgrade = null;
        ItemStack upgradeStack = null;
        int suitSlot = -1;
        int upgradeSlot = -1;

        for (int slot : getInputSlots()) {
            ItemStack item = inv.getItemInSlot(slot);

            if (item != null && item.hasItemMeta()) {
                SlimefunItem sfItem = SlimefunItem.getByItem(item);

                if (suit == null && sfItem instanceof SpaceSuit) {
                    suit = (SpaceSuit) sfItem;
                    suitStack = item;
                    suitSlot = slot;
                } else if (upgrade == null && sfItem instanceof SpaceSuitUpgrade) {
                    upgrade = (SpaceSuitUpgrade) sfItem;
                    upgradeStack = item;
                    upgradeSlot = slot;
                }

                if (suit != null && upgrade != null) {
                    ItemMeta meta = suitStack.getItemMeta();
                    if (upgrade.addTo(meta, suit.maxUpgrades())) {
                        ItemStack newSuit = suitStack.clone();
                        newSuit.setItemMeta(meta);
                        ItemStack consumedUpgrade = upgradeStack.clone();
                        consumedUpgrade.setAmount(1);
                        inv.consumeItem(upgradeSlot);
                        inv.replaceExistingItem(suitSlot, null, false);
                        return new MachineRecipe(5 / getSpeed(), new ItemStack[] {consumedUpgrade}, new ItemStack[] {newSuit});
                    }
                }
            }
        }

        return null;
    }

    @Override
    public ItemStack getProgressBar() {
        return new ItemStack(MaterialCompat.safe(XMaterial.ANVIL));
    }

    @Nonnull
    @Override
    public String getMachineIdentifier() {
        return "SPACE_SUIT_UPGRADER";
    }

}

