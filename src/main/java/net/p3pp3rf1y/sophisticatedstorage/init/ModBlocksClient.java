package net.p3pp3rf1y.sophisticatedstorage.init;

import net.minecraft.core.Holder;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.p3pp3rf1y.sophisticatedstorage.SophisticatedStorage;
import net.p3pp3rf1y.sophisticatedstorage.client.gui.*;
import net.p3pp3rf1y.sophisticatedstorage.common.gui.TankContainerMenu;

public class ModBlocksClient {
	private static final DependentDeferredRegister.MenuScreen MENU_SCREENS = DependentDeferredRegister.createMenuScreens(SophisticatedStorage.MOD_ID);

	static {
		MENU_SCREENS.<TankContainerMenu, TankScreen<TankContainerMenu>>registerScreen(ModBlocks.TANK_CONTAINER_TYPE, TankScreen::new);
		MENU_SCREENS.registerScreen(ModBlocks.STORAGE_CONTAINER_TYPE, StorageScreen::constructScreen);
		registerLoose(ModBlocks.SETTINGS_CONTAINER_TYPE, StorageSettingsScreen::constructScreen);
		registerLoose(ModBlocks.LIMITED_BARREL_CONTAINER_TYPE, LimitedBarrelScreen::new);
		registerLoose(ModBlocks.LIMITED_BARREL_SETTINGS_CONTAINER_TYPE, LimitedBarrelSettingsScreen::new);
		MENU_SCREENS.registerScreen(ModBlocks.DECORATION_TABLE_CONTAINER_TYPE, DecorationTableScreen::new);
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private static <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void registerLoose(DeferredHolder<MenuType<?>, ? extends MenuType<?>> holder,
			MenuScreens.ScreenConstructor<M, U> constructor) {
		MENU_SCREENS.register((Holder) holder, () -> (MenuScreens.ScreenConstructor) constructor);
	}

	private ModBlocksClient() {
	}

	public static void init(IEventBus modBus) {
		MENU_SCREENS.register(modBus);
	}
}
