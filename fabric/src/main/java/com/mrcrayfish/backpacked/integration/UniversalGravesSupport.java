package com.mrcrayfish.backpacked.integration;

import com.mrcrayfish.backpacked.BackpackHelper;
import eu.pb4.graves.GravesApi;
import eu.pb4.graves.grave.GraveInventoryMask;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class UniversalGravesSupport
{
    public static void init()
    {
        GravesApi.registerInventoryMask(Identifier.fromNamespaceAndPath("backpacked", "universal-graves"), new UniversalGravesCompat());
    }

    private record UniversalGravesCompat() implements GraveInventoryMask {

        @Override
        public void addToGrave(ServerPlayer serverPlayer, ItemConsumer itemConsumer) {
            var playerbackpacks = BackpackHelper.getBackpacks(serverPlayer);

            var slot = 0;
            for (ItemStack backpack : playerbackpacks) {
                itemConsumer.addItem(backpack, slot);
            }

            BackpackHelper.removeAllBackpacks(serverPlayer);
        }

        @Override
        public boolean moveToPlayerExactly(ServerPlayer serverPlayer, ItemStack itemStack, int i, @Nullable Tag tag) {
            // This implementation do not respect backpack ordering
            return BackpackHelper.equipBackpack(serverPlayer, itemStack);
        }

        /**
         * Return false to delegate backpack handling to the default GraveInventoyMask 'VanillaInventoryMask'
         * @see eu.pb4.graves.grave.Grave#quickEquip
         * @see eu.pb4.graves.other.VanillaInventoryMask
         */
        @Override
        public boolean moveToPlayerClosest(ServerPlayer serverPlayer, ItemStack itemStack, int i, @Nullable Tag tag) {
            return false;
        }
    }
}
