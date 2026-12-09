package dev.egg.villagernautics;

import dev.egg.villagernautics.block.VillagerBlock;
import dev.egg.villagernautics.block.VillagerBlockEntity;
import dev.egg.villagernautics.block.VillagerBlockEntityRenderer;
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

@Mod(VillagerNautics.MODID)
public class VillagerNautics {
    public static final String MODID = "villagernautics";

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
    }

    public static class Events {
        @SubscribeEvent
        public static void registerCommands(RegisterCommandsEvent event){
            Commands.register(event.getDispatcher());
        }
    }

    public static final DeferredBlock<VillagerBlock> VILLAGER_BLOCK =
            BLOCKS.register("villager_block",
            () -> new VillagerBlock(BlockBehaviour.Properties.of()
                    .noOcclusion()
                    .mapColor(MapColor.COLOR_BROWN)
            ));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VillagerBlockEntity>> VILLAGER_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("villager_block", () -> BlockEntityType.Builder
                    .of(VillagerBlockEntity::new, VILLAGER_BLOCK.get())
                    .build(null));

    public static final DeferredItem<BlockItem> VILLAGER_ITEM =
            ITEMS.registerSimpleBlockItem("villager_block", VILLAGER_BLOCK);

    public static DeferredHolder<CreativeModeTab, CreativeModeTab> CREATIVE_TAB = CREATIVE_MODE_TABS.register(
            "villagernautics", () -> CreativeModeTab
                    .builder()
                    .title(Component.translatable("itemGroup.villagernautics"))
                    .withTabsBefore(CreativeModeTabs.COMBAT)
                    .icon(VILLAGER_ITEM::toStack)
                    .displayItems(
                            (parameters, output) -> {
                                output.accept( VILLAGER_ITEM.get() );
                            }
                    )
                    .build()
        );

    private static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(VILLAGER_BLOCK_ENTITY.get(), VillagerBlockEntityRenderer::new);
    }
}
