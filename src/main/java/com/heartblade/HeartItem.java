package com.heartblade;

import net.minecraft.client.item.TooltipType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.List;

public class HeartItem extends Item {
	public HeartItem(Settings settings) {
		super(settings);
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		if (world.isClient || !(user instanceof ServerPlayerEntity player)) {
			return TypedActionResult.success(stack);
		}

		if (!HeartManager.gainHeart(player)) {
			player.sendMessage(Text.translatable("message.heartblade.max_hearts").formatted(Formatting.RED), true);
			return TypedActionResult.fail(stack);
		}

		player.setHealth(Math.min(player.getMaxHealth(), player.getHealth() + 2.0f));
		world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1.0f, 1.3f);
		((ServerWorld) world).spawnParticles(ParticleTypes.HEART,
				player.getX(), player.getY() + 1.0, player.getZ(), 8, 0.4, 0.4, 0.4, 0.02);
		player.sendMessage(Text.translatable("message.heartblade.heart_gained", HeartManager.getHearts(player))
				.formatted(Formatting.RED), true);

		if (!player.isCreative()) {
			stack.decrement(1);
		}
		return TypedActionResult.success(stack);
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
		String owner = stack.get(ModComponents.HEART_OWNER);
		if (owner != null) {
			tooltip.add(Text.translatable("tooltip.heartblade.heart_owner", owner).formatted(Formatting.RED));
		}
		tooltip.add(Text.translatable("tooltip.heartblade.heart_use").formatted(Formatting.GRAY));
	}
}
