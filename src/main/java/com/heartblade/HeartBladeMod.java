package com.heartblade;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;

public class HeartBladeMod implements ModInitializer {
	public static final String MOD_ID = "heartblade";

	@Override
	public void onInitialize() {
		ModComponents.init();
		ModItems.init();
		HeartManager.init();

		// 1) Sword levels up when its holder takes damage.
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damageTaken, blocked) -> {
			if (!(entity instanceof ServerPlayerEntity player) || damageTaken <= 0) return;
			for (Hand hand : Hand.values()) {
				ItemStack stack = player.getStackInHand(hand);
				if (stack.getItem() instanceof BloodBladeItem) {
					BloodBladeItem.addDamage(player, stack, damageTaken);
				}
			}
		});

		// 2) Player killed by another player: victim loses a heart, and it drops as an item.
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			if (!(entity instanceof ServerPlayerEntity victim)) return;
			if (!(source.getAttacker() instanceof ServerPlayerEntity killer) || killer == victim) return;
			if (!HeartManager.loseHeart(victim)) return; // already at the minimum, nothing to drop

			ItemStack heart = new ItemStack(ModItems.HEART);
			heart.set(ModComponents.HEART_OWNER, victim.getGameProfile().getName());

			ServerWorld world = victim.getServerWorld();
			ItemEntity drop = new ItemEntity(world, victim.getX(), victim.getY() + 0.5, victim.getZ(), heart);
			drop.setToDefaultPickupDelay();
			drop.setInvulnerable(true);
			world.spawnEntity(drop);

			victim.sendMessage(Text.translatable("message.heartblade.heart_lost", HeartManager.getHearts(victim)), false);
		});

		// 3) Re-apply max health after joining / respawning.
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> HeartManager.apply(handler.player));
		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
			HeartManager.apply(newPlayer);
			if (!alive) newPlayer.setHealth(newPlayer.getMaxHealth());
		});
	}
}
