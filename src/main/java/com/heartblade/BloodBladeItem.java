package com.heartblade;

import net.minecraft.client.item.TooltipType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterials;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Rarity;

import java.util.List;

public class BloodBladeItem extends SwordItem {
	public static final int MAX_LEVEL = 10;

	public BloodBladeItem(Settings settings) {
		super(ToolMaterials.NETHERITE, settings);
	}

	public static Settings createSettings() {
		return new Item.Settings()
				.rarity(Rarity.EPIC)
				.fireproof()
				.attributeModifiers(SwordItem.createAttributeModifiers(ToolMaterials.NETHERITE, 3, -2.4f));
	}

	/** Damage needed to go from (level - 1) to level: Sharpness 1 = 30, Sharpness 2 = 40, Sharpness 3 = 50 ... */
	public static int costForLevel(int level) {
		return 20 + 10 * level;
	}

	public static int getSharpness(ItemStack stack) {
		ItemEnchantmentsComponent enchantments = stack.getOrDefault(DataComponentTypes.ENCHANTMENTS, ItemEnchantmentsComponent.DEFAULT);
		for (RegistryEntry<Enchantment> entry : enchantments.getEnchantments()) {
			if (entry.matchesKey(Enchantments.SHARPNESS)) {
				return enchantments.getLevel(entry);
			}
		}
		return 0;
	}

	public static void addDamage(ServerPlayerEntity player, ItemStack stack, float amount) {
		int level = getSharpness(stack);
		if (level >= MAX_LEVEL) return;

		float progress = stack.getOrDefault(ModComponents.DAMAGE_PROGRESS, 0.0f) + amount;
		boolean leveledUp = false;
		while (level < MAX_LEVEL && progress >= costForLevel(level + 1)) {
			progress -= costForLevel(level + 1);
			level++;
			leveledUp = true;
		}
		stack.set(ModComponents.DAMAGE_PROGRESS, level >= MAX_LEVEL ? 0.0f : progress);

		if (leveledUp) {
			RegistryEntry<Enchantment> sharpness = player.getServerWorld().getRegistryManager()
					.getWrapperOrThrow(RegistryKeys.ENCHANTMENT).getOrThrow(Enchantments.SHARPNESS);
			final int newLevel = level;
			EnchantmentHelper.apply(stack, builder -> builder.set(sharpness, newLevel));

			player.getWorld().playSound(null, player.getBlockPos(), SoundEvents.ENTITY_PLAYER_LEVELUP,
					SoundCategory.PLAYERS, 1.0f, 0.8f);
			player.sendMessage(Text.translatable("message.heartblade.sharpness_up", newLevel).formatted(Formatting.RED), true);
		}
	}

	@Override
	public boolean hasGlint(ItemStack stack) {
		return true;
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
		tooltip.add(Text.translatable("tooltip.heartblade.blade_info").formatted(Formatting.GRAY));
		int level = getSharpness(stack);
		if (level >= MAX_LEVEL) {
			tooltip.add(Text.translatable("tooltip.heartblade.max_level").formatted(Formatting.GOLD));
		} else {
			int progress = (int) (float) stack.getOrDefault(ModComponents.DAMAGE_PROGRESS, 0.0f);
			tooltip.add(Text.translatable("tooltip.heartblade.progress", progress, costForLevel(level + 1)).formatted(Formatting.DARK_RED));
		}
	}
}
