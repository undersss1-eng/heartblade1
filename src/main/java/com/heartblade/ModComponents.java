package com.heartblade;

import com.mojang.serialization.Codec;
import net.minecraft.component.ComponentType;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class ModComponents {
	/** Damage accumulated by the sword towards the next Sharpness level. */
	public static final ComponentType<Float> DAMAGE_PROGRESS = Registry.register(
			Registries.DATA_COMPONENT_TYPE,
			Identifier.of(HeartBladeMod.MOD_ID, "damage_progress"),
			ComponentType.<Float>builder().codec(Codec.FLOAT).packetCodec(PacketCodecs.FLOAT).build());

	/** Name of the player the heart item belongs to. */
	public static final ComponentType<String> HEART_OWNER = Registry.register(
			Registries.DATA_COMPONENT_TYPE,
			Identifier.of(HeartBladeMod.MOD_ID, "heart_owner"),
			ComponentType.<String>builder().codec(Codec.STRING).packetCodec(PacketCodecs.STRING).build());

	private ModComponents() {}

	public static void init() {}
}
