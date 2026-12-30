package dev.arcanecombat;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

public final class ModItems {
    public static final Item IRON_LONGSWORD = sword("iron_longsword", ToolMaterial.IRON, 4.0F, -2.7F);
    public static final Item KNIGHT_SWORD = sword("knight_sword", ToolMaterial.IRON, 4.5F, -2.6F);
    public static final Item GREATSWORD = sword("greatsword", ToolMaterial.DIAMOND, 6.0F, -3.1F);

    private static Item sword(String name, ToolMaterial material, float damage, float speed) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, ArcaneCombat.id(name));
        Item item = new Item(new Item.Properties().setId(key).sword(material, damage, speed));
        return Registry.register(BuiltInRegistries.ITEM, key, item);
    }

    public static void register() {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register(entries -> {
            entries.accept(IRON_LONGSWORD);
            entries.accept(KNIGHT_SWORD);
            entries.accept(GREATSWORD);
        });
    }
}
