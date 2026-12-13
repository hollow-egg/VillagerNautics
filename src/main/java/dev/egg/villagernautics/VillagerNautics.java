package dev.egg.villagernautics;

import com.mojang.logging.LogUtils;
import dev.egg.villagernautics.block.*;
import dev.egg.villagernautics.compat.SimulatedCompat;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;

@Mod(VillagerNautics.MODID)
public class VillagerNautics {
    public static final String MODID = "villagernautics";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public VillagerNautics(IEventBus modEventBus, ModContainer modContainer) {
        final IEventBus neoBus = NeoForge.EVENT_BUS;
        neoBus.register(Events.class);

        BLOCKS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        ITEMS.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);

        if (LoaderPlatform.INSTANCE.getEnvironment().isClient())
        {
            modEventBus.addListener(VillagerNautics::onRegisterRenderers);
        }

        if (LoaderPlatform.INSTANCE.isModLoaded("simulated")) {
            SimulatedCompat.register();
        }
    }

    public static class Events {
        @SubscribeEvent
        public static void registerCommands(RegisterCommandsEvent event){
            Commands.register(event.getDispatcher());
        }
    }

    public static final DeferredBlock<NitwitBlock> NITWIT_BLOCK =
            BLOCKS.register("nitwit_block",
                () -> new NitwitBlock(BlockBehaviour.Properties.of()
                        .noOcclusion()
                        .mapColor(MapColor.COLOR_BROWN)
                ));

    public static final DeferredBlock<VillagerBlock> VILLAGER_BLOCK =
            BLOCKS.register("villager_block",
                () -> new VillagerSail(BlockBehaviour.Properties.ofFullCopy(NITWIT_BLOCK.get())));

    public static final DeferredBlock<VillagerBlock> VILLAGER_SAIL =
            BLOCKS.register("villager_sail",
                () -> new VillagerSail(BlockBehaviour.Properties.ofFullCopy(NITWIT_BLOCK.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VillagerBlockEntity>> VILLAGER_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("villager_block", () -> BlockEntityType.Builder
                    .of(VillagerBlockEntity::new, VILLAGER_BLOCK.get(), VILLAGER_SAIL.get())
                    .build(null));

    public static final DeferredItem<BlockItem> NITWIT_BLOCK_ITEM =
            ITEMS.registerSimpleBlockItem("nitwit_block", NITWIT_BLOCK);

    public static final DeferredItem<BlockItem> VILLAGER_BLOCK_ITEM =
            ITEMS.registerSimpleBlockItem("villager_block", VILLAGER_BLOCK);

    public static final DeferredItem<BlockItem> VILLAGER_SAIL_ITEM =
            ITEMS.registerSimpleBlockItem("villager_sail", VILLAGER_SAIL);

    public static DeferredHolder<CreativeModeTab, CreativeModeTab> CREATIVE_TAB = CREATIVE_MODE_TABS.register(
            "villagernautics", () -> CreativeModeTab
                    .builder()
                    .title(Component.translatable("itemGroup.villagernautics"))
                    .withTabsBefore(CreativeModeTabs.COMBAT)
                    .icon(VILLAGER_BLOCK_ITEM::toStack)
                    .displayItems(
                            (parameters, output) -> {
                                output.accept(NITWIT_BLOCK_ITEM.get());
                                output.accept(VILLAGER_BLOCK_ITEM.get());
                                output.accept(VILLAGER_SAIL_ITEM.get());
                            }
                    )
                    .build()
        );

    private static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(VILLAGER_BLOCK_ENTITY.get(), VillagerBlockEntityRenderer::new);
    }
}
