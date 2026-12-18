package com.heartblade;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class ModItems {
	public static final Item BLOOD_BLADE = register("blood_blade", new BloodBladeItem(BloodBladeItem.createSettings()));
	public static final Item HEART = register("heart", new HeartItem(new Item.Settings().maxCount(16)));

	private ModItems() {}

	private static Item register(String name, Item item) {
		return Registry.register(Registries.ITEM, Identifier.of(HeartBladeMod.MOD_ID, name), item);
	}

	public static void init() {
		ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(entries -> entries.add(BLOOD_BLADE));
		ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(entries -> entries.add(HEART));
	}
}
