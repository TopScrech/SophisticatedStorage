package net.p3pp3rf1y.sophisticatedstorage.client.init;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.p3pp3rf1y.sophisticatedstorage.SophisticatedStorage;
import net.p3pp3rf1y.sophisticatedstorage.client.particle.CustomTintTerrainParticle;

public class ModParticles {
	private static final DependentDeferredRegister.ParticleProviders PARTICLE_PROVIDERS = DependentDeferredRegister.createParticleProviders(SophisticatedStorage.MOD_ID);

	static {
		PARTICLE_PROVIDERS.registerProvider(net.p3pp3rf1y.sophisticatedstorage.init.ModParticles.TERRAIN_PARTICLE, CustomTintTerrainParticle.Factory::new);
	}

	private ModParticles() {
	}

	public static void registerProviders(IEventBus modBus) {
		PARTICLE_PROVIDERS.register(modBus);
	}
}
