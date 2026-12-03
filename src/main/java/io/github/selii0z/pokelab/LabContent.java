package io.github.selii0z.pokelab;

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import io.github.selii0z.pokelab.research.ResearchData;
import io.github.selii0z.pokelab.research.Technology;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class LabContent {
    public static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks("pokelab");
    public static final DeferredRegister.Items ITEMS=DeferredRegister.createItems("pokelab");
    public static final net.neoforged.neoforge.registries.DeferredBlock<Block> BENCH=BLOCKS.registerSimpleBlock("scientific_bench",BlockBehaviour.Properties.of().strength(3.5f).requiresCorrectToolForDrops());
    public static final net.neoforged.neoforge.registries.DeferredBlock<Block> TERMINAL=BLOCKS.registerSimpleBlock("research_terminal",BlockBehaviour.Properties.of().strength(3.5f).requiresCorrectToolForDrops());
    public static final net.neoforged.neoforge.registries.DeferredItem<BlockItem> BENCH_ITEM=ITEMS.registerSimpleBlockItem(BENCH);
    public static final net.neoforged.neoforge.registries.DeferredItem<BlockItem> TERMINAL_ITEM=ITEMS.registerSimpleBlockItem(TERMINAL);
    public static final net.neoforged.neoforge.registries.DeferredItem<Item> CIRCUIT=ITEMS.registerSimpleItem("scientific_circuit");
    public static final net.neoforged.neoforge.registries.DeferredItem<Item> SAMPLE=ITEMS.registerSimpleItem("sample_vial");
    public static final net.neoforged.neoforge.registries.DeferredItem<Item> SCANNER=ITEMS.registerSimpleItem("field_scanner",new Item.Properties().stacksTo(1));
    public static final net.neoforged.neoforge.registries.DeferredItem<Item> TABLET=ITEMS.registerSimpleItem("research_tablet",new Item.Properties().stacksTo(1));
    public static final net.neoforged.neoforge.registries.DeferredBlock<io.github.selii0z.pokelab.machine.SynthesizerBlock> SYNTHESIZER=BLOCKS.register("thermal_synthesizer",()->new io.github.selii0z.pokelab.machine.SynthesizerBlock(BlockBehaviour.Properties.of().strength(4.0f).requiresCorrectToolForDrops().lightLevel(s->s.getValue(io.github.selii0z.pokelab.machine.SynthesizerBlock.ACTIVE)?7:0)));
    public static final net.neoforged.neoforge.registries.DeferredItem<BlockItem> SYNTHESIZER_ITEM=ITEMS.registerSimpleBlockItem(SYNTHESIZER);
    public static final net.neoforged.neoforge.registries.DeferredItem<Item> THERMAL_CATALYST=ITEMS.registerSimpleItem("thermal_catalyst");
    public static final net.neoforged.neoforge.registries.DeferredBlock<io.github.selii0z.pokelab.energy.GeneratorBlock> GENERATOR=BLOCKS.register("thermal_generator",()->new io.github.selii0z.pokelab.energy.GeneratorBlock(BlockBehaviour.Properties.of().strength(4f).requiresCorrectToolForDrops().lightLevel(s->s.getValue(io.github.selii0z.pokelab.energy.GeneratorBlock.ACTIVE)?9:0)));
    public static final net.neoforged.neoforge.registries.DeferredItem<BlockItem> GENERATOR_ITEM=ITEMS.registerSimpleBlockItem(GENERATOR);
    public static final net.neoforged.neoforge.registries.DeferredBlock<io.github.selii0z.pokelab.energy.CableBlock> CABLE=BLOCKS.register("energy_cable",()->new io.github.selii0z.pokelab.energy.CableBlock(BlockBehaviour.Properties.of().strength(1.5f).noOcclusion()));
    public static final net.neoforged.neoforge.registries.DeferredBlock<io.github.selii0z.pokelab.energy.BatteryBlock> BATTERY=BLOCKS.register("energy_battery",()->new io.github.selii0z.pokelab.energy.BatteryBlock(BlockBehaviour.Properties.of().strength(4f).requiresCorrectToolForDrops()));
    public static final net.neoforged.neoforge.registries.DeferredItem<BlockItem> CABLE_ITEM=ITEMS.registerSimpleBlockItem(CABLE);
    public static final net.neoforged.neoforge.registries.DeferredItem<BlockItem> BATTERY_ITEM=ITEMS.registerSimpleBlockItem(BATTERY);
    public static final net.neoforged.neoforge.registries.DeferredBlock<io.github.selii0z.pokelab.incubation.IncubatorBlock> INCUBATOR=BLOCKS.register("incubator_mk1",()->new io.github.selii0z.pokelab.incubation.IncubatorBlock(BlockBehaviour.Properties.of().strength(4f).requiresCorrectToolForDrops().noOcclusion().lightLevel(s->s.getValue(io.github.selii0z.pokelab.incubation.IncubatorBlock.ACTIVE)?8:0)));
    public static final net.neoforged.neoforge.registries.DeferredItem<BlockItem> INCUBATOR_ITEM=ITEMS.registerSimpleBlockItem(INCUBATOR);
    public static final net.neoforged.neoforge.registries.DeferredBlock<io.github.selii0z.pokelab.incubation.IncubatorBlock> INCUBATOR_2=BLOCKS.register("incubator_mk2",()->new io.github.selii0z.pokelab.incubation.IncubatorBlock(BlockBehaviour.Properties.of().strength(4f).requiresCorrectToolForDrops().noOcclusion().lightLevel(s->s.getValue(io.github.selii0z.pokelab.incubation.IncubatorBlock.ACTIVE)?8:0)));
    public static final net.neoforged.neoforge.registries.DeferredItem<BlockItem> INCUBATOR_2_ITEM=ITEMS.registerSimpleBlockItem(INCUBATOR_2);
    public static final net.neoforged.neoforge.registries.DeferredBlock<io.github.selii0z.pokelab.incubation.IncubatorBlock> INCUBATOR_3=BLOCKS.register("incubator_mk3",()->new io.github.selii0z.pokelab.incubation.IncubatorBlock(BlockBehaviour.Properties.of().strength(4f).requiresCorrectToolForDrops().noOcclusion().lightLevel(s->s.getValue(io.github.selii0z.pokelab.incubation.IncubatorBlock.ACTIVE)?8:0)));
    public static final net.neoforged.neoforge.registries.DeferredItem<BlockItem> INCUBATOR_3_ITEM=ITEMS.registerSimpleBlockItem(INCUBATOR_3);
    public static final net.neoforged.neoforge.registries.DeferredBlock<io.github.selii0z.pokelab.incubation.CryoBlock> CRYO=BLOCKS.register("cryostorage",()->new io.github.selii0z.pokelab.incubation.CryoBlock(BlockBehaviour.Properties.of().strength(4f).requiresCorrectToolForDrops().noOcclusion()));
    public static final net.neoforged.neoforge.registries.DeferredItem<BlockItem> CRYO_ITEM=ITEMS.registerSimpleBlockItem(CRYO);
    public static final net.neoforged.neoforge.registries.DeferredItem<Item> EMBRYO_SCANNER=ITEMS.registerSimpleItem("embryo_scanner",new Item.Properties().stacksTo(1));
    public static final net.neoforged.neoforge.registries.DeferredBlock<io.github.selii0z.pokelab.ecology.RadarBlock> RADAR=BLOCKS.register("radar_mk1",()->new io.github.selii0z.pokelab.ecology.RadarBlock(BlockBehaviour.Properties.of().strength(4f).requiresCorrectToolForDrops().noOcclusion().lightLevel(s->s.getValue(io.github.selii0z.pokelab.ecology.RadarBlock.ACTIVE)?6:0)));
    public static final net.neoforged.neoforge.registries.DeferredItem<BlockItem> RADAR_ITEM=ITEMS.registerSimpleBlockItem(RADAR);
    public static final net.neoforged.neoforge.registries.DeferredBlock<io.github.selii0z.pokelab.ecology.RadarBlock> RADAR_2=BLOCKS.register("radar_mk2",()->new io.github.selii0z.pokelab.ecology.RadarBlock(BlockBehaviour.Properties.of().strength(4f).requiresCorrectToolForDrops().noOcclusion().lightLevel(s->s.getValue(io.github.selii0z.pokelab.ecology.RadarBlock.ACTIVE)?6:0)));
    public static final net.neoforged.neoforge.registries.DeferredItem<BlockItem> RADAR_2_ITEM=ITEMS.registerSimpleBlockItem(RADAR_2);
    public static final net.neoforged.neoforge.registries.DeferredBlock<io.github.selii0z.pokelab.ecology.RadarBlock> RADAR_3=BLOCKS.register("radar_mk3",()->new io.github.selii0z.pokelab.ecology.RadarBlock(BlockBehaviour.Properties.of().strength(4f).requiresCorrectToolForDrops().noOcclusion().lightLevel(s->s.getValue(io.github.selii0z.pokelab.ecology.RadarBlock.ACTIVE)?6:0)));
    public static final net.neoforged.neoforge.registries.DeferredItem<BlockItem> RADAR_3_ITEM=ITEMS.registerSimpleBlockItem(RADAR_3);
    public static final net.neoforged.neoforge.registries.DeferredBlock<io.github.selii0z.pokelab.embryo.AnalyzerBlock> ANALYZER=BLOCKS.register("embryo_analyzer",()->new io.github.selii0z.pokelab.embryo.AnalyzerBlock(BlockBehaviour.Properties.of().strength(4f).requiresCorrectToolForDrops().noOcclusion().lightLevel(s->s.getValue(io.github.selii0z.pokelab.embryo.AnalyzerBlock.ACTIVE)?8:0)));
    public static final net.neoforged.neoforge.registries.DeferredItem<BlockItem> ANALYZER_ITEM=ITEMS.registerSimpleBlockItem(ANALYZER);
    public static final net.neoforged.neoforge.registries.DeferredBlock<io.github.selii0z.pokelab.ecology.radio.RadioBlock> ANTENNA=BLOCKS.register("radio_antenna",()->new io.github.selii0z.pokelab.ecology.radio.RadioBlock(BlockBehaviour.Properties.of().strength(4f).requiresCorrectToolForDrops().noOcclusion().lightLevel(s->s.getValue(io.github.selii0z.pokelab.ecology.radio.RadioBlock.ACTIVE)?5:0)));
    public static final net.neoforged.neoforge.registries.DeferredItem<BlockItem> ANTENNA_ITEM=ITEMS.registerSimpleBlockItem(ANTENNA);
    public static final net.neoforged.neoforge.registries.DeferredBlock<io.github.selii0z.pokelab.ecology.radio.RadioBlock> RELAY=BLOCKS.register("radio_relay",()->new io.github.selii0z.pokelab.ecology.radio.RadioBlock(BlockBehaviour.Properties.of().strength(4f).requiresCorrectToolForDrops().noOcclusion().lightLevel(s->s.getValue(io.github.selii0z.pokelab.ecology.radio.RadioBlock.ACTIVE)?5:0)));
    public static final net.neoforged.neoforge.registries.DeferredItem<BlockItem> RELAY_ITEM=ITEMS.registerSimpleBlockItem(RELAY);
    public static final net.neoforged.neoforge.registries.DeferredItem<Item> RADIO_LINKER=ITEMS.registerSimpleItem("radio_linker",new Item.Properties().stacksTo(1));
    public static final net.neoforged.neoforge.registries.DeferredBlock<io.github.selii0z.pokelab.paleontology.FossilStationBlock> FOSSIL_STATION=BLOCKS.register("fossil_research_station",()->new io.github.selii0z.pokelab.paleontology.FossilStationBlock(BlockBehaviour.Properties.of().strength(4f).requiresCorrectToolForDrops().noOcclusion().lightLevel(s->s.getValue(io.github.selii0z.pokelab.paleontology.FossilStationBlock.ACTIVE)?6:0)));
    public static final net.neoforged.neoforge.registries.DeferredItem<BlockItem> FOSSIL_STATION_ITEM=ITEMS.registerSimpleBlockItem(FOSSIL_STATION);
    public static final net.neoforged.neoforge.registries.DeferredBlock<Block> SEDIMENT=BLOCKS.registerSimpleBlock("fossiliferous_sediment",BlockBehaviour.Properties.of().strength(3f).requiresCorrectToolForDrops());
    public static final net.neoforged.neoforge.registries.DeferredBlock<Block> DEEP_SEDIMENT=BLOCKS.registerSimpleBlock("deep_fossiliferous_sediment",BlockBehaviour.Properties.of().strength(4.5f).requiresCorrectToolForDrops());
    public static final net.neoforged.neoforge.registries.DeferredItem<BlockItem> SEDIMENT_ITEM=ITEMS.registerSimpleBlockItem(SEDIMENT);
    public static final net.neoforged.neoforge.registries.DeferredItem<BlockItem> DEEP_SEDIMENT_ITEM=ITEMS.registerSimpleBlockItem(DEEP_SEDIMENT);
    public static final net.neoforged.neoforge.registries.DeferredItem<Item> RAW_SEDIMENT=ITEMS.registerSimpleItem("raw_sediment");
    public static final net.neoforged.neoforge.registries.DeferredItem<Item> RAW_DEEP_SEDIMENT=ITEMS.registerSimpleItem("raw_deep_sediment");
    public static final net.neoforged.neoforge.registries.DeferredItem<Item> ANCIENT_FRAGMENT=ITEMS.registerSimpleItem("ancient_fragment");
    public static final net.neoforged.neoforge.registries.DeferredItem<Item> PRESERVED_BIOMATERIAL=ITEMS.registerSimpleItem("preserved_biomaterial");
    public static final net.neoforged.neoforge.registries.DeferredBlock<io.github.selii0z.pokelab.paleontology.CleanerBlock> CLEANER=BLOCKS.register("sediment_cleaner",()->new io.github.selii0z.pokelab.paleontology.CleanerBlock(BlockBehaviour.Properties.of().strength(4f).requiresCorrectToolForDrops().noOcclusion().lightLevel(s->s.getValue(io.github.selii0z.pokelab.paleontology.CleanerBlock.ACTIVE)?6:0)));
    public static final net.neoforged.neoforge.registries.DeferredItem<BlockItem> CLEANER_ITEM=ITEMS.registerSimpleBlockItem(CLEANER);
    public static final net.neoforged.neoforge.registries.DeferredItem<Item> PURIFIED_BIOMATERIAL=ITEMS.registerSimpleItem("purified_biomaterial");
    public static final net.neoforged.neoforge.registries.DeferredBlock<io.github.selii0z.pokelab.biochemistry.PurifierBlock> PURIFIER=BLOCKS.register("biomaterial_purifier",()->new io.github.selii0z.pokelab.biochemistry.PurifierBlock(BlockBehaviour.Properties.of().strength(4f).requiresCorrectToolForDrops().noOcclusion().lightLevel(s->s.getValue(io.github.selii0z.pokelab.biochemistry.PurifierBlock.ACTIVE)?7:0)));
    public static final net.neoforged.neoforge.registries.DeferredItem<BlockItem> PURIFIER_ITEM=ITEMS.registerSimpleBlockItem(PURIFIER);
    public static final net.neoforged.neoforge.registries.DeferredItem<Item> DNA_CONCENTRATE=ITEMS.registerSimpleItem("dna_concentrate");
    public static final net.neoforged.neoforge.registries.DeferredItem<Item> GENETIC_REAGENT=ITEMS.registerSimpleItem("genetic_reagent");
    public static final net.neoforged.neoforge.registries.DeferredBlock<io.github.selii0z.pokelab.genetics.ExtractorBlock> EXTRACTOR=BLOCKS.register("dna_extractor",()->new io.github.selii0z.pokelab.genetics.ExtractorBlock(BlockBehaviour.Properties.of().strength(4f).requiresCorrectToolForDrops().noOcclusion().lightLevel(s->s.getValue(io.github.selii0z.pokelab.genetics.ExtractorBlock.ACTIVE)?8:0)));
    public static final net.neoforged.neoforge.registries.DeferredItem<BlockItem> EXTRACTOR_ITEM=ITEMS.registerSimpleBlockItem(EXTRACTOR);
    public static final net.neoforged.neoforge.registries.DeferredBlock<io.github.selii0z.pokelab.genetics.GeneticStationBlock> GENETIC_STATION=BLOCKS.register("genetic_station",()->new io.github.selii0z.pokelab.genetics.GeneticStationBlock(BlockBehaviour.Properties.of().strength(4f).requiresCorrectToolForDrops().noOcclusion()));
    public static final net.neoforged.neoforge.registries.DeferredItem<BlockItem> GENETIC_STATION_ITEM=ITEMS.registerSimpleBlockItem(GENETIC_STATION);
    private static final DeferredRegister<net.minecraft.world.level.block.entity.BlockEntityType<?>> ENTITIES=DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE,"pokelab");
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.level.block.entity.BlockEntityType<?>,net.minecraft.world.level.block.entity.BlockEntityType<io.github.selii0z.pokelab.machine.SynthesizerEntity>> SYNTHESIZER_ENTITY=ENTITIES.register("thermal_synthesizer",()->net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(io.github.selii0z.pokelab.machine.SynthesizerEntity::new,SYNTHESIZER.get()).build(null));
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.level.block.entity.BlockEntityType<?>,net.minecraft.world.level.block.entity.BlockEntityType<io.github.selii0z.pokelab.energy.GeneratorEntity>> GENERATOR_ENTITY=ENTITIES.register("thermal_generator",()->net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(io.github.selii0z.pokelab.energy.GeneratorEntity::new,GENERATOR.get()).build(null));
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.level.block.entity.BlockEntityType<?>,net.minecraft.world.level.block.entity.BlockEntityType<io.github.selii0z.pokelab.energy.BatteryEntity>> BATTERY_ENTITY=ENTITIES.register("energy_battery",()->net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(io.github.selii0z.pokelab.energy.BatteryEntity::new,BATTERY.get()).build(null));
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.level.block.entity.BlockEntityType<?>,net.minecraft.world.level.block.entity.BlockEntityType<io.github.selii0z.pokelab.incubation.IncubatorEntity>> INCUBATOR_ENTITY=ENTITIES.register("incubator_mk1",()->net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(io.github.selii0z.pokelab.incubation.IncubatorEntity::new,INCUBATOR.get(),INCUBATOR_2.get(),INCUBATOR_3.get()).build(null));
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.level.block.entity.BlockEntityType<?>,net.minecraft.world.level.block.entity.BlockEntityType<io.github.selii0z.pokelab.incubation.CryoEntity>> CRYO_ENTITY=ENTITIES.register("cryostorage",()->net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(io.github.selii0z.pokelab.incubation.CryoEntity::new,CRYO.get()).build(null));
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.level.block.entity.BlockEntityType<?>,net.minecraft.world.level.block.entity.BlockEntityType<io.github.selii0z.pokelab.ecology.RadarEntity>> RADAR_ENTITY=ENTITIES.register("radar_mk1",()->net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(io.github.selii0z.pokelab.ecology.RadarEntity::new,RADAR.get(),RADAR_2.get(),RADAR_3.get()).build(null));
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.level.block.entity.BlockEntityType<?>,net.minecraft.world.level.block.entity.BlockEntityType<io.github.selii0z.pokelab.embryo.AnalyzerEntity>> ANALYZER_ENTITY=ENTITIES.register("embryo_analyzer",()->net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(io.github.selii0z.pokelab.embryo.AnalyzerEntity::new,ANALYZER.get()).build(null));
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.level.block.entity.BlockEntityType<?>,net.minecraft.world.level.block.entity.BlockEntityType<io.github.selii0z.pokelab.ecology.radio.RadioEntity>> RADIO_ENTITY=ENTITIES.register("radio_node",()->net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(io.github.selii0z.pokelab.ecology.radio.RadioEntity::new,ANTENNA.get(),RELAY.get()).build(null));
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.level.block.entity.BlockEntityType<?>,net.minecraft.world.level.block.entity.BlockEntityType<io.github.selii0z.pokelab.paleontology.FossilStationEntity>> FOSSIL_STATION_ENTITY=ENTITIES.register("fossil_research_station",()->net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(io.github.selii0z.pokelab.paleontology.FossilStationEntity::new,FOSSIL_STATION.get()).build(null));
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.level.block.entity.BlockEntityType<?>,net.minecraft.world.level.block.entity.BlockEntityType<io.github.selii0z.pokelab.paleontology.CleanerEntity>> CLEANER_ENTITY=ENTITIES.register("sediment_cleaner",()->net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(io.github.selii0z.pokelab.paleontology.CleanerEntity::new,CLEANER.get()).build(null));
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.level.block.entity.BlockEntityType<?>,net.minecraft.world.level.block.entity.BlockEntityType<io.github.selii0z.pokelab.biochemistry.PurifierEntity>> PURIFIER_ENTITY=ENTITIES.register("biomaterial_purifier",()->net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(io.github.selii0z.pokelab.biochemistry.PurifierEntity::new,PURIFIER.get()).build(null));
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.level.block.entity.BlockEntityType<?>,net.minecraft.world.level.block.entity.BlockEntityType<io.github.selii0z.pokelab.genetics.ExtractorEntity>> EXTRACTOR_ENTITY=ENTITIES.register("dna_extractor",()->net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(io.github.selii0z.pokelab.genetics.ExtractorEntity::new,EXTRACTOR.get()).build(null));
    private static final DeferredRegister<net.minecraft.world.inventory.MenuType<?>> MENUS=DeferredRegister.create(Registries.MENU,"pokelab");
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.inventory.MenuType<?>,net.minecraft.world.inventory.MenuType<io.github.selii0z.pokelab.machine.SynthesizerMenu>> SYNTHESIZER_MENU=MENUS.register("thermal_synthesizer",()->new net.minecraft.world.inventory.MenuType<>(io.github.selii0z.pokelab.machine.SynthesizerMenu::new,net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS));
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.inventory.MenuType<?>,net.minecraft.world.inventory.MenuType<io.github.selii0z.pokelab.incubation.IncubatorMenu>> INCUBATOR_MENU=MENUS.register("incubator_mk1",()->new net.minecraft.world.inventory.MenuType<>(io.github.selii0z.pokelab.incubation.IncubatorMenu::new,net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS));
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.inventory.MenuType<?>,net.minecraft.world.inventory.MenuType<io.github.selii0z.pokelab.incubation.IncubatorMenu>> INCUBATOR_2_MENU=MENUS.register("incubator_mk2",()->new net.minecraft.world.inventory.MenuType<>((id,inventory)->new io.github.selii0z.pokelab.incubation.IncubatorMenu(id,inventory,io.github.selii0z.pokelab.incubation.IncubatorTier.MK2),net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS));
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.inventory.MenuType<?>,net.minecraft.world.inventory.MenuType<io.github.selii0z.pokelab.incubation.IncubatorMenu>> INCUBATOR_3_MENU=MENUS.register("incubator_mk3",()->new net.minecraft.world.inventory.MenuType<>((id,inventory)->new io.github.selii0z.pokelab.incubation.IncubatorMenu(id,inventory,io.github.selii0z.pokelab.incubation.IncubatorTier.MK3),net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS));
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.inventory.MenuType<?>,net.minecraft.world.inventory.MenuType<io.github.selii0z.pokelab.incubation.CryoMenu>> CRYO_MENU=MENUS.register("cryostorage",()->new net.minecraft.world.inventory.MenuType<>(io.github.selii0z.pokelab.incubation.CryoMenu::new,net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS));
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.inventory.MenuType<?>,net.minecraft.world.inventory.MenuType<io.github.selii0z.pokelab.ecology.RadarMenu>> RADAR_MENU=MENUS.register("radar_mk1",()->new net.minecraft.world.inventory.MenuType<>(io.github.selii0z.pokelab.ecology.RadarMenu::new,net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS));
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.inventory.MenuType<?>,net.minecraft.world.inventory.MenuType<io.github.selii0z.pokelab.ecology.RadarMenu>> RADAR_2_MENU=MENUS.register("radar_mk2",()->new net.minecraft.world.inventory.MenuType<>((id,inventory)->new io.github.selii0z.pokelab.ecology.RadarMenu(id,inventory,io.github.selii0z.pokelab.ecology.RadarTier.MK2),net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS));
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.inventory.MenuType<?>,net.minecraft.world.inventory.MenuType<io.github.selii0z.pokelab.ecology.RadarMenu>> RADAR_3_MENU=MENUS.register("radar_mk3",()->new net.minecraft.world.inventory.MenuType<>((id,inventory)->new io.github.selii0z.pokelab.ecology.RadarMenu(id,inventory,io.github.selii0z.pokelab.ecology.RadarTier.MK3),net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS));
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.inventory.MenuType<?>,net.minecraft.world.inventory.MenuType<io.github.selii0z.pokelab.embryo.AnalyzerMenu>> ANALYZER_MENU=MENUS.register("embryo_analyzer",()->new net.minecraft.world.inventory.MenuType<>(io.github.selii0z.pokelab.embryo.AnalyzerMenu::new,net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS));
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.inventory.MenuType<?>,net.minecraft.world.inventory.MenuType<io.github.selii0z.pokelab.research.JournalMenu>> JOURNAL_MENU=MENUS.register("research_journal",()->new net.minecraft.world.inventory.MenuType<>(io.github.selii0z.pokelab.research.JournalMenu::new,net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS));
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.inventory.MenuType<?>,net.minecraft.world.inventory.MenuType<io.github.selii0z.pokelab.paleontology.FossilStationMenu>> FOSSIL_STATION_MENU=MENUS.register("fossil_research_station",()->new net.minecraft.world.inventory.MenuType<>(io.github.selii0z.pokelab.paleontology.FossilStationMenu::new,net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS));
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.inventory.MenuType<?>,net.minecraft.world.inventory.MenuType<io.github.selii0z.pokelab.paleontology.CleanerMenu>> CLEANER_MENU=MENUS.register("sediment_cleaner",()->new net.minecraft.world.inventory.MenuType<>(io.github.selii0z.pokelab.paleontology.CleanerMenu::new,net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS));
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.inventory.MenuType<?>,net.minecraft.world.inventory.MenuType<io.github.selii0z.pokelab.biochemistry.PurifierMenu>> PURIFIER_MENU=MENUS.register("biomaterial_purifier",()->new net.minecraft.world.inventory.MenuType<>(io.github.selii0z.pokelab.biochemistry.PurifierMenu::new,net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS));
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.inventory.MenuType<?>,net.minecraft.world.inventory.MenuType<io.github.selii0z.pokelab.genetics.ExtractorMenu>> EXTRACTOR_MENU=MENUS.register("dna_extractor",()->new net.minecraft.world.inventory.MenuType<>(io.github.selii0z.pokelab.genetics.ExtractorMenu::new,net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS));
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.inventory.MenuType<?>,net.minecraft.world.inventory.MenuType<io.github.selii0z.pokelab.genetics.GeneticMenu>> GENETIC_MENU=MENUS.register("genetic_station",()->new net.minecraft.world.inventory.MenuType<>(io.github.selii0z.pokelab.genetics.GeneticMenu::new,net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS));
    private static final DeferredRegister<CreativeModeTab> TABS=DeferredRegister.create(Registries.CREATIVE_MODE_TAB,"pokelab");
    static {
        TABS.register("scientific",()->CreativeModeTab.builder().title(Component.translatable("itemGroup.pokelab")).icon(()->new ItemStack(SCANNER.get())).displayItems((params,out)->{
            out.accept(BENCH_ITEM.get());out.accept(TERMINAL_ITEM.get());out.accept(CIRCUIT.get());out.accept(SAMPLE.get());out.accept(SCANNER.get());out.accept(TABLET.get());out.accept(SYNTHESIZER_ITEM.get());out.accept(THERMAL_CATALYST.get());out.accept(GENERATOR_ITEM.get());out.accept(BATTERY_ITEM.get());out.accept(CABLE_ITEM.get());out.accept(INCUBATOR_ITEM.get());out.accept(INCUBATOR_2_ITEM.get());out.accept(INCUBATOR_3_ITEM.get());out.accept(CRYO_ITEM.get());out.accept(ANALYZER_ITEM.get());out.accept(RADAR_ITEM.get());out.accept(RADAR_2_ITEM.get());out.accept(RADAR_3_ITEM.get());out.accept(ANTENNA_ITEM.get());out.accept(RELAY_ITEM.get());out.accept(RADIO_LINKER.get());out.accept(FOSSIL_STATION_ITEM.get());out.accept(SEDIMENT_ITEM.get());out.accept(DEEP_SEDIMENT_ITEM.get());out.accept(RAW_SEDIMENT.get());out.accept(RAW_DEEP_SEDIMENT.get());out.accept(ANCIENT_FRAGMENT.get());out.accept(PRESERVED_BIOMATERIAL.get());out.accept(CLEANER_ITEM.get());out.accept(PURIFIER_ITEM.get());out.accept(PURIFIED_BIOMATERIAL.get());out.accept(EXTRACTOR_ITEM.get());out.accept(DNA_CONCENTRATE.get());out.accept(GENETIC_REAGENT.get());out.accept(GENETIC_STATION_ITEM.get());
        }).build());
    }
    private LabContent(){}
    public static void register(IEventBus bus){BLOCKS.register(bus);ITEMS.register(bus);ENTITIES.register(bus);MENUS.register(bus);TABS.register(bus);bus.addListener(LabContent::registerEnergy);}
    private static void registerEnergy(net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent event){
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK,SYNTHESIZER_ENTITY.get(),(be,side)->be.energy());
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK,GENERATOR_ENTITY.get(),(be,side)->be.energy());
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK,BATTERY_ENTITY.get(),(be,side)->be.port(side));
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK,INCUBATOR_ENTITY.get(),(be,side)->be.energy());
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK,RADAR_ENTITY.get(),(be,side)->be.energy());
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK,RADIO_ENTITY.get(),(be,side)->be.energy());
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK,FOSSIL_STATION_ENTITY.get(),(be,side)->be.energy());
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK,CLEANER_ENTITY.get(),(be,side)->be.energy());
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK,PURIFIER_ENTITY.get(),(be,side)->be.energy());
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK,EXTRACTOR_ENTITY.get(),(be,side)->be.energy());
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK,ANALYZER_ENTITY.get(),(be,side)->be.energy());
    }
    public static void scan(PlayerInteractEvent.EntityInteract event){
        if(event.getHand()!=InteractionHand.MAIN_HAND || !event.getItemStack().is(SCANNER.get()) || !(event.getTarget() instanceof PokemonEntity target))return;
        event.setCancellationResult(InteractionResult.SUCCESS);event.setCanceled(true);
        if(!(event.getEntity() instanceof ServerPlayer player))return;
        if(player.distanceToSqr(target)>25 || !player.hasLineOfSight(target) || player.getCooldowns().isOnCooldown(SCANNER.get()))return;
        player.getCooldowns().addCooldown(SCANNER.get(),20);
        var pokemon=target.getPokemon();
        String id=pokemon.getSpecies().getResourceIdentifier().toString();
        var research=ResearchData.get(player.serverLevel().getServer());
        boolean first=research.observe(player.getUUID(),id,pokemon.getLevel(),player.serverLevel().getServer().overworld().getGameTime());
        research.recordSpecimen(player.getUUID(),id,pokemon.getUuid(),player.getUUID().equals(pokemon.getOwnerUUID()));
        var form=pokemon.getForm();
        if(form!=null)research.recordVariant(player.getUUID(),id,form==pokemon.getSpecies().getStandardForm()?io.github.selii0z.pokelab.research.VariantLog.STANDARD:form.getName(),pokemon.getShiny());
        if(player.serverLevel().hasChunkAt(target.blockPosition()))player.serverLevel().getBiome(target.blockPosition()).unwrapKey().ifPresent(key->research.recordHabitat(player.getUUID(),id,key.location().toString()));
        player.sendSystemMessage(Component.translatable("pokelab.scan.result",id,pokemon.getLevel(),first?Component.translatable("pokelab.scan.new"):Component.translatable("pokelab.scan.known")));
    }
    public static void openTablet(PlayerInteractEvent.RightClickItem event){
        if(event.getHand()!=InteractionHand.MAIN_HAND || !event.getItemStack().is(TABLET.get()))return;
        if(event.getEntity() instanceof ServerPlayer player)io.github.selii0z.pokelab.research.JournalMenu.open(player,net.minecraft.world.inventory.ContainerLevelAccess.NULL,true);
        event.setCancellationResult(InteractionResult.SUCCESS);event.setCanceled(true);
    }
    public static void openStation(PlayerInteractEvent.RightClickBlock event){
        if(event.getHand()!=InteractionHand.MAIN_HAND || event.getEntity().isShiftKeyDown())return;
        var state=event.getLevel().getBlockState(event.getPos());
        if(!state.is(BENCH.get())&&!state.is(TERMINAL.get()))return;
        if(event.getEntity() instanceof ServerPlayer player){
            if(state.is(TERMINAL.get()))io.github.selii0z.pokelab.research.JournalMenu.open(player,net.minecraft.world.inventory.ContainerLevelAccess.create(event.getLevel(),event.getPos()),false);
            else showProfile(player);
        }
        event.setCancellationResult(InteractionResult.SUCCESS);event.setCanceled(true);
    }
    private static void showProfile(ServerPlayer player){
        var data=ResearchData.get(player.serverLevel().getServer());var p=data.read(player.getUUID());
        player.sendSystemMessage(Component.translatable("pokelab.profile",p.level(),p.xp(),p.points()));
        player.sendSystemMessage(Component.translatable("pokelab.observations",data.observedCount(player.getUUID())));
        player.sendSystemMessage(Component.translatable("pokelab.commands.hint"));
    }
}
