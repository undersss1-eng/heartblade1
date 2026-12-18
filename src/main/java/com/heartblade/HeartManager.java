package com.heartblade;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/** Stores and applies the number of hearts of each player. 1 heart = 2 health points. */
public final class HeartManager {
	public static final int BASE_HEARTS = 10;
	public static final int MIN_HEARTS = 1;
	public static final int MAX_HEARTS = 20;

	private static final Identifier MODIFIER_ID = Identifier.of(HeartBladeMod.MOD_ID, "heart_bonus");

	/** Difference from the default 10 hearts. Saved with the player and kept after death. */
	public static final AttachmentType<Integer> EXTRA_HEARTS = AttachmentRegistry.<Integer>builder()
			.initializer(() -> 0)
			.persistent(Codec.INT)
			.copyOnDeath()
			.buildAndRegister(Identifier.of(HeartBladeMod.MOD_ID, "extra_hearts"));

	private HeartManager() {}

	public static void init() {}

	public static int getHearts(ServerPlayerEntity player) {
		return BASE_HEARTS + player.getAttachedOrElse(EXTRA_HEARTS, 0);
	}

	public static void setHearts(ServerPlayerEntity player, int hearts) {
		hearts = MathHelper.clamp(hearts, MIN_HEARTS, MAX_HEARTS);
		player.setAttached(EXTRA_HEARTS, hearts - BASE_HEARTS);
		apply(player);
	}

	/** @return false if the player is already at the minimum. */
	public static boolean loseHeart(ServerPlayerEntity player) {
		int hearts = getHearts(player);
		if (hearts <= MIN_HEARTS) return false;
		setHearts(player, hearts - 1);
		return true;
	}

	/** @return false if the player is already at the maximum. */
	public static boolean gainHeart(ServerPlayerEntity player) {
		int hearts = getHearts(player);
		if (hearts >= MAX_HEARTS) return false;
		setHearts(player, hearts + 1);
		return true;
	}

	/** Re-applies the max health attribute from the saved value. */
	public static void apply(ServerPlayerEntity player) {
		EntityAttributeInstance attribute = player.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
		if (attribute == null) return;
		attribute.removeModifier(MODIFIER_ID);
		int extra = player.getAttachedOrElse(EXTRA_HEARTS, 0);
		if (extra != 0) {
			attribute.addTemporaryModifier(new EntityAttributeModifier(
					MODIFIER_ID, extra * 2.0, EntityAttributeModifier.Operation.ADD_VALUE));
		}
		if (player.getHealth() > player.getMaxHealth()) {
			player.setHealth(player.getMaxHealth());
		}
	}
}
