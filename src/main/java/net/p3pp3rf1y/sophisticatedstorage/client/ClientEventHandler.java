package net.p3pp3rf1y.sophisticatedstorage.client;

import net.neoforged.neoforge.client.model.UnbakedModelLoader;
import net.neoforged.neoforge.client.model.block.CustomUnbakedBlockStateModel;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.core.registries.ClientRegistries;
import net.neoforged.neoforge.client.registries.NeoForgeClientRegistries;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.pip.OversizedItemRenderer;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.gui.pip.OversizedItemRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.util.ARGB;
import net.minecraft.util.TriState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.VanillaHudLayers;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.p3pp3rf1y.sophisticatedcore.client.render.BlockHighlightRenderHelper;
import net.p3pp3rf1y.sophisticatedcore.util.VoxelOutliner;
import net.p3pp3rf1y.sophisticatedstorage.SophisticatedStorage;
import net.p3pp3rf1y.sophisticatedstorage.block.*;
import net.p3pp3rf1y.sophisticatedstorage.client.gui.PaintbrushOverlay;
import net.p3pp3rf1y.sophisticatedstorage.client.gui.ToolInfoOverlay;
import net.p3pp3rf1y.sophisticatedstorage.client.init.ModBlockColors;
import net.p3pp3rf1y.sophisticatedstorage.client.init.ModParticles;
import net.p3pp3rf1y.sophisticatedstorage.client.init.StorageTintSources;
import net.p3pp3rf1y.sophisticatedstorage.client.render.*;
import net.p3pp3rf1y.sophisticatedstorage.init.ModBlocks;
import net.p3pp3rf1y.sophisticatedstorage.init.ModItems;
import net.p3pp3rf1y.sophisticatedstorage.item.ChestBlockItem;
import net.p3pp3rf1y.sophisticatedstorage.item.LinkedStorageTooltip;
import net.p3pp3rf1y.sophisticatedstorage.item.PaintbrushItem;
import net.p3pp3rf1y.sophisticatedstorage.item.StorageContentsTooltip;
import net.p3pp3rf1y.sophisticatedstorage.item.TankBlockItem;
import net.p3pp3rf1y.sophisticatedstorage.network.RequestPlayerSettingsPayload;
import net.p3pp3rf1y.sophisticatedstorage.network.ScrolledToolPayload;
import net.p3pp3rf1y.sophisticatedstorage.util.GenericWoodStorageHelper;

public class ClientEventHandler {
	private static final int PAINTBRUSH_CAN_APPLY_HIGHLIGHT_COLOR = 0x69c53b;
	private static final int PAINTBRUSH_MISSING_ITEMS_HIGHLIGHT_COLOR = 0xc53b3b;

	private ClientEventHandler() {
	}

	private static final Identifier CHEST_RL = Identifier.fromNamespaceAndPath(SophisticatedStorage.MOD_ID, "chest");
	private static final Identifier CHEST_LEFT_RL = Identifier.fromNamespaceAndPath(SophisticatedStorage.MOD_ID, "chest_left");
	private static final Identifier CHEST_RIGHT_RL = Identifier.fromNamespaceAndPath(SophisticatedStorage.MOD_ID, "chest_right");
	public static final ModelLayerLocation CHEST_LAYER = new ModelLayerLocation(CHEST_RL, "main");
	public static final ModelLayerLocation CHEST_LEFT_LAYER = new ModelLayerLocation(CHEST_LEFT_RL, "main");
	public static final ModelLayerLocation CHEST_RIGHT_LAYER = new ModelLayerLocation(CHEST_RIGHT_RL, "main");
	public static final ModelLayerLocation CHEST_LOCK_LAYER = new ModelLayerLocation(CHEST_RL, "lock");
	public static final ModelLayerLocation CHEST_LOCK_LEFT_LAYER = new ModelLayerLocation(CHEST_LEFT_RL, "lock");
	public static final ModelLayerLocation CHEST_LOCK_RIGHT_LAYER = new ModelLayerLocation(CHEST_RIGHT_RL, "lock");

	public static void registerHandlers(IEventBus modBus) {
		UNBAKED_MODEL_LOADERS.register(modBus);
		BLOCK_STATE_MODEL_TYPES.register(modBus);
		ITEM_MODEL_TYPES.register(modBus);
		SPECIAL_MODEL_RENDERER_TYPES.register(modBus);
		BLOCK_ENTITY_RENDERERS.register(modBus);
		modBus.addListener(ClientEventHandler::registerLayer);
		modBus.addListener(ClientEventHandler::registerTooltipComponent);
		modBus.addListener(ClientEventHandler::registerOverlay);
		ModParticles.registerProviders(modBus);
		StorageTintSources.register(modBus);
		modBus.addListener(ModBlockColors::registerBlockColorHandlers);
		modBus.addListener(ClientEventHandler::registerStorageLayerLoader);
		modBus.addListener(ClientEventHandler::onRegisterReloadListeners);
		modBus.addListener(ClientEventHandler::registerStorageClientExtensions);
		modBus.addListener(ClientEventHandler::registerRenderPipelines);
		modBus.addListener(ClientEventHandler::registerPictureInPictuterRenderers);
		IEventBus eventBus = NeoForge.EVENT_BUS;
		eventBus.addListener(ClientStorageContentsTooltip::onWorldLoad);
		eventBus.addListener(ClientEventHandler::onLimitedBarrelClicked);
		eventBus.addListener(ClientEventHandler::onMouseScrolled);
		eventBus.addListener(ClientEventHandler::onExtractBlockOutline);
		eventBus.addListener(ClientEventHandler::onPlayerLoggingIn);
		eventBus.addListener(ClientEventHandler::onTick);
	}

	private static void onTick(ClientTickEvent.Pre event) {
		ControllerTargetHighlighter.highlightTargets();
	}

	private static void registerPictureInPictuterRenderers(RegisterPictureInPictureRenderersEvent event) {
		event.register(OversizedItemRenderState.class, OversizedItemRenderer::new);
		event.register(DecorationTablePreviewRenderState.class, DecorationTablePreviewRenderer::new);
		event.register(StorageBlockPreviewRenderState.class, StorageBlockPreviewPipRenderer::new);
	}

	private static void registerRenderPipelines(RegisterRenderPipelinesEvent event) {
		// no custom pipeline needed for temporary lines fallback
	}

	private static final DeferredRegister<MapCodec<? extends CustomUnbakedBlockStateModel>> BLOCK_STATE_MODEL_TYPES = DeferredRegister.create(NeoForgeClientRegistries.Keys.BLOCK_STATE_MODEL_TYPE, SophisticatedStorage.MOD_ID);
	private static final DeferredRegister<UnbakedModelLoader<?>> UNBAKED_MODEL_LOADERS = DeferredRegister.create(NeoForgeClientRegistries.Keys.UNBAKED_MODEL_LOADER, SophisticatedStorage.MOD_ID);
	private static final DeferredRegister<MapCodec<? extends ItemModel.Unbaked>> ITEM_MODEL_TYPES = DeferredRegister.create(ClientRegistries.ITEM_MODEL_TYPE, SophisticatedStorage.MOD_ID);
	private static final DeferredRegister<MapCodec<? extends SpecialModelRenderer.Unbaked<?>>> SPECIAL_MODEL_RENDERER_TYPES = DeferredRegister.create(ClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, SophisticatedStorage.MOD_ID);
	private static final DependentDeferredRegister.BlockEntityRenderers BLOCK_ENTITY_RENDERERS = DependentDeferredRegister.createBlockEntityRenderers(SophisticatedStorage.MOD_ID);

	static {
		BLOCK_STATE_MODEL_TYPES.register(BarrelUnbakedModelBase.UnbakedBlockStateModel.ID.getPath(), () -> BarrelUnbakedModelBase.UnbakedBlockStateModel.CODEC);
		BLOCK_STATE_MODEL_TYPES.register(ChestBlockStateModel.Unbaked.ID.getPath(), () -> ChestBlockStateModel.Unbaked.CODEC);
		BLOCK_STATE_MODEL_TYPES.register(ShulkerBoxBlockStateModel.Unbaked.ID.getPath(), () -> ShulkerBoxBlockStateModel.Unbaked.CODEC);
		BLOCK_STATE_MODEL_TYPES.register(SimpleMaterialModel.UnbakedBlockStateModel.ID.getPath(), () -> SimpleMaterialModel.UnbakedBlockStateModel.CODEC);

		SPECIAL_MODEL_RENDERER_TYPES.register("tank", () -> TankItemRenderer.Unbaked.MAP_CODEC);
		SPECIAL_MODEL_RENDERER_TYPES.register(ModBlocks.CHEST_ITEM.getId().getPath(), () -> ChestItemRenderer.Unbaked.MAP_CODEC);
		SPECIAL_MODEL_RENDERER_TYPES.register(ModBlocks.SHULKER_BOX_ITEM.getId().getPath(), () -> ShulkerBoxItemRenderer.Unbaked.MAP_CODEC);

		UNBAKED_MODEL_LOADERS.register("barrel", () -> BarrelUnbakedModel.Loader.INSTANCE);
		UNBAKED_MODEL_LOADERS.register("limited_barrel", () -> LimitedBarrelUnbakedModel.Loader.INSTANCE);
		UNBAKED_MODEL_LOADERS.register("simple_composite", () -> SimpleCompositeUnbakedModel.Loader.INSTANCE);
		UNBAKED_MODEL_LOADERS.register("simple_material", () -> SimpleMaterialModel.Loader.INSTANCE);

		ITEM_MODEL_TYPES.register("barrel", () -> BarrelItemModel.Unbaked.MAP_CODEC);
		ITEM_MODEL_TYPES.register("simple_material", () -> SimpleMaterialModel.SimpleMaterialItemModel.Unbaked.MAP_CODEC);

		BLOCK_ENTITY_RENDERERS.registerRenderer(ModBlocks.TANK_BLOCK_ENTITY_TYPE, TankRenderer::new);
		BLOCK_ENTITY_RENDERERS.registerRenderer(ModBlocks.BARREL_BLOCK_ENTITY_TYPE, BarrelRenderer::new);
		BLOCK_ENTITY_RENDERERS.registerRenderer(ModBlocks.LIMITED_BARREL_BLOCK_ENTITY_TYPE, LimitedBarrelRenderer::new);
		BLOCK_ENTITY_RENDERERS.registerRenderer(ModBlocks.CHEST_BLOCK_ENTITY_TYPE, ChestRenderer::new);
		BLOCK_ENTITY_RENDERERS.registerRenderer(ModBlocks.SHULKER_BOX_BLOCK_ENTITY_TYPE, ShulkerBoxRenderer::new);
		BLOCK_ENTITY_RENDERERS.registerRenderer(ModBlocks.CONTROLLER_BLOCK_ENTITY_TYPE, context -> new ControllerRenderer());
		BLOCK_ENTITY_RENDERERS.registerRenderer(ModBlocks.STORAGE_LINK_BLOCK_ENTITY_TYPE, context -> new SimpleMaterialOverlayRenderer<>());
		BLOCK_ENTITY_RENDERERS.registerRenderer(ModBlocks.STORAGE_IO_BLOCK_ENTITY_TYPE, context -> new SimpleMaterialOverlayRenderer<>());
		BLOCK_ENTITY_RENDERERS.registerRenderer(ModBlocks.STORAGE_INPUT_BLOCK_ENTITY_TYPE, context -> new SimpleMaterialOverlayRenderer<>());
		BLOCK_ENTITY_RENDERERS.registerRenderer(ModBlocks.STORAGE_OUTPUT_BLOCK_ENTITY_TYPE, context -> new SimpleMaterialOverlayRenderer<>());
		BLOCK_ENTITY_RENDERERS.registerRenderer(ModBlocks.STORAGE_CONNECTOR_BLOCK_ENTITY_TYPE, context -> new SimpleMaterialOverlayRenderer<>());
		BLOCK_ENTITY_RENDERERS.registerRenderer(ModBlocks.DECORATION_TABLE_BLOCK_ENTITY_TYPE, DecorationTableRenderer::new);
	}

	private static void onPlayerLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
		ClientPacketDistributor.sendToServer(new RequestPlayerSettingsPayload());
	}

	private static void onExtractBlockOutline(ExtractBlockOutlineRenderStateEvent event) {
		Minecraft minecraft = Minecraft.getInstance();
		LocalPlayer player = minecraft.player;
		if (player == null || minecraft.gui.screen() != null) {
			return;
		}

		ItemStack stack = player.getMainHandItem();
		CollisionContext collisionContext = CollisionContext.of(event.getCamera().entity());
		if (stack.getItem() instanceof ChestBlockItem && ChestBlockItem.isDoubleChest(stack)) {
			BlockHitResult hitresult = event.getHitResult();
			BlockPos otherPos = hitresult.getBlockPos().relative(player.getDirection().getClockWise());
			Level level = player.level();
			BlockState blockState = level.getBlockState(otherPos);
			if (!blockState.isAir() && level.getWorldBorder().isWithinBounds(otherPos)) {
				event.addCustomRenderer((blockOutlineRenderState, submitNodeCollector, poseStack, levelRenderState) -> {
					Vec3 cameraPos = levelRenderState.cameraRenderState.pos;
					poseStack.pushPose();
					poseStack.translate(otherPos.getX() - cameraPos.x, otherPos.getY() - cameraPos.y, otherPos.getZ() - cameraPos.z);
					submitNodeCollector.submitShapeOutline(poseStack, blockState.getShape(level, otherPos, collisionContext), RenderTypes.lines(),
							ARGB.colorFromFloat(0.4F, 0, 0, 0), minecraft.getWindow().getAppropriateLineWidth(), blockOutlineRenderState.isTranslucent());
					poseStack.popPose();
					return false;
				});
			}
		}

		if (stack.getItem() instanceof PaintbrushItem) {
			BlockHitResult hitresult = event.getHitResult();
			Level level = player.level();
			BlockPos pos = hitresult.getBlockPos();
			BlockState blockState = level.getBlockState(pos);

			if (blockState.getBlock() instanceof StorageBlockBase || blockState.getBlock() == ModBlocks.CONTROLLER.get()
					|| level.getBlockEntity(pos) instanceof ISimpleMaterialHolder) {
				PaintbrushOverlay.getItemRequirementsFor(stack, player, level, pos).ifPresent(itemRequirements -> {
					event.addCustomRenderer((blockOutlineRenderState, submitNodeCollector, poseStack, levelRenderState) -> {
						int color = itemRequirements.itemsMissing().isEmpty() ? PAINTBRUSH_CAN_APPLY_HIGHLIGHT_COLOR : PAINTBRUSH_MISSING_ITEMS_HIGHLIGHT_COLOR;
						Vec3 cameraPos = levelRenderState.cameraRenderState.pos;
						poseStack.pushPose();
						poseStack.translate(pos.getX() - cameraPos.x, pos.getY() - cameraPos.y, pos.getZ() - cameraPos.z);
						BlockHighlightRenderHelper.submitThickEdges(submitNodeCollector, poseStack, color,
								VoxelOutliner.linesFromVoxelShapeSimplified(blockState.getShape(level, pos, collisionContext), pos), pos);
						poseStack.popPose();
						return true;
					});
				});
			}
		}
	}

	private static void onMouseScrolled(InputEvent.MouseScrollingEvent evt) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.gui.screen() != null) {
			return;
		}
		LocalPlayer player = mc.player;
		if (player == null || !player.isShiftKeyDown()) {
			return;
		}
		ItemStack stack = player.getMainHandItem();
		if (stack.getItem() != ModItems.STORAGE_TOOL.get() && !(stack.getItem() instanceof TankBlockItem)) {
			return;
		}
		ClientPacketDistributor.sendToServer(new ScrolledToolPayload(evt.getScrollDeltaY() > 0));
		evt.setCanceled(true);
	}

	private static void onLimitedBarrelClicked(PlayerInteractEvent.LeftClickBlock event) {
		Player player = event.getEntity();

		BlockPos pos = event.getPos();
		Level level = event.getLevel();
		BlockState state = level.getBlockState(pos);
		if (!(state.getBlock() instanceof LimitedBarrelBlock limitedBarrel)) {
			return;
		}
		if (event.getFace() == limitedBarrel.getFacing(state)) {
			if (player.isCreative()) {
				event.setCanceled(true);
			} else {
				event.setUseItem(TriState.FALSE);
				Minecraft.getInstance().gameMode.destroyDelay = 5;
			}
		}
	}

	private static void registerStorageLayerLoader(AddClientReloadListenersEvent event) {
		event.addListener(SophisticatedStorage.getIdentifier("chest_texture_manager"), StorageTextureManager.INSTANCE);
	}

	private static void onRegisterReloadListeners(AddClientReloadListenersEvent event) {
		event.addListener(SophisticatedStorage.getIdentifier("barrel_cache_invalidation"),
				(ResourceManagerReloadListener) ClientEventHandler::invalidateBarrelCache);
	}

	private static void invalidateBarrelCache(ResourceManager resourceManager) {
		GenericWoodStorageHelper.invalidateCache();
		BarrelUnbakedModelBase.invalidateCache();
		BarrelBlockStateModelBase.invalidateCache();
	}

	public static void registerLayer(EntityRenderersEvent.RegisterLayerDefinitions event) {
		event.registerLayerDefinition(CHEST_LAYER, ChestRenderer::createSingleBodyLayer);
		event.registerLayerDefinition(CHEST_LEFT_LAYER, ChestRenderer::createDoubleBodyLeftLayer);
		event.registerLayerDefinition(CHEST_RIGHT_LAYER, ChestRenderer::createDoubleBodyRightLayer);
		event.registerLayerDefinition(CHEST_LOCK_LAYER, ChestRenderer::createSingleLockLayer);
		event.registerLayerDefinition(CHEST_LOCK_LEFT_LAYER, ChestRenderer::createDoubleLockLeftLayer);
		event.registerLayerDefinition(CHEST_LOCK_RIGHT_LAYER, ChestRenderer::createDoubleLockRightLayer);
	}

	private static void registerTooltipComponent(RegisterClientTooltipComponentFactoriesEvent event) {
		event.register(LinkedStorageTooltip.class, ClientLinkedStorageTooltip::new);
		event.register(StorageContentsTooltip.class, ClientStorageContentsTooltip::new);
	}

	private static void registerOverlay(RegisterHudLayersEvent event) {
		event.registerAbove(VanillaHudLayers.HOTBAR, Identifier.fromNamespaceAndPath(SophisticatedStorage.MOD_ID, "storage_tool_info"),
				ToolInfoOverlay.HUD_TOOL_INFO);
		event.registerAbove(VanillaHudLayers.HOTBAR, Identifier.fromNamespaceAndPath(SophisticatedStorage.MOD_ID, "paintbrush_info"),
				PaintbrushOverlay.HUD_PAINTBRUSH_INFO);
	}

	private static void registerStorageClientExtensions(RegisterClientExtensionsEvent event) {
		registerBarrelClientExtensions(event, ModBlocks.BARREL.get(), ModBlocks.COPPER_BARREL.get(), ModBlocks.IRON_BARREL.get(), ModBlocks.GOLD_BARREL.get(),
				ModBlocks.DIAMOND_BARREL.get(), ModBlocks.NETHERITE_BARREL.get(), ModBlocks.LIMITED_BARREL_1.get(), ModBlocks.LIMITED_COPPER_BARREL_1.get(),
				ModBlocks.LIMITED_IRON_BARREL_1.get(), ModBlocks.LIMITED_GOLD_BARREL_1.get(), ModBlocks.LIMITED_DIAMOND_BARREL_1.get(),
				ModBlocks.LIMITED_NETHERITE_BARREL_1.get(), ModBlocks.LIMITED_BARREL_2.get(), ModBlocks.LIMITED_COPPER_BARREL_2.get(),
				ModBlocks.LIMITED_IRON_BARREL_2.get(), ModBlocks.LIMITED_GOLD_BARREL_2.get(), ModBlocks.LIMITED_DIAMOND_BARREL_2.get(),
				ModBlocks.LIMITED_NETHERITE_BARREL_2.get(), ModBlocks.LIMITED_BARREL_3.get(), ModBlocks.LIMITED_COPPER_BARREL_3.get(),
				ModBlocks.LIMITED_IRON_BARREL_3.get(), ModBlocks.LIMITED_GOLD_BARREL_3.get(), ModBlocks.LIMITED_DIAMOND_BARREL_3.get(),
				ModBlocks.LIMITED_NETHERITE_BARREL_3.get(), ModBlocks.LIMITED_BARREL_4.get(), ModBlocks.LIMITED_COPPER_BARREL_4.get(),
				ModBlocks.LIMITED_IRON_BARREL_4.get(), ModBlocks.LIMITED_GOLD_BARREL_4.get(), ModBlocks.LIMITED_DIAMOND_BARREL_4.get(),
				ModBlocks.LIMITED_NETHERITE_BARREL_4.get());
	}

	private static void registerBarrelClientExtensions(RegisterClientExtensionsEvent event, BarrelBlock... barrelBlocks) {
		for (BarrelBlock barrelBlock : barrelBlocks) {
			event.registerBlock(new BarrelBlockClientExtensions(barrelBlock), barrelBlock);
		}
	}

}
