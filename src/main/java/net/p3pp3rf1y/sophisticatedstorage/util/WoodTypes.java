package net.p3pp3rf1y.sophisticatedstorage.util;

import com.mojang.serialization.Codec;
import net.minecraft.world.level.block.state.properties.WoodType;
import org.jspecify.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Stream;

/**
 * 26.4 port: vanilla WoodType lost its name registry, CODEC and values(). This replaces them with the vanilla wood types
 * (same order as the 26.3 registry).
 */
public final class WoodTypes {
	private static final Map<String, WoodType> TYPES = new LinkedHashMap<>();

	static {
		for (WoodType woodType : new WoodType[] {WoodType.OAK, WoodType.SPRUCE, WoodType.BIRCH, WoodType.ACACIA, WoodType.CHERRY, WoodType.JUNGLE,
				WoodType.DARK_OAK, WoodType.PALE_OAK, WoodType.POPLAR, WoodType.CRIMSON, WoodType.WARPED, WoodType.MANGROVE, WoodType.BAMBOO}) {
			TYPES.put(woodType.name(), woodType);
		}
	}

	public static final Codec<WoodType> CODEC = Codec.stringResolver(WoodType::name, TYPES::get);

	private WoodTypes() {
	}

	public static Stream<WoodType> values() {
		return TYPES.values().stream();
	}

	public static @Nullable WoodType get(String name) {
		return TYPES.get(name);
	}
}
