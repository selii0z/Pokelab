package fr.pokelab.docs;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.*;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
@Mod(DatabaseMod.ID)
public final class DatabaseMod {
 public static final String ID="pokelabdocs";
 public static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks(ID);
 public static final DeferredRegister.Items ITEMS=DeferredRegister.createItems(ID);
 public static final DeferredBlock<TerminalBlock> DESK=BLOCKS.register("desk_terminal",()->new TerminalBlock(BlockBehaviour.Properties.of().strength(2).noOcclusion(),false));
 public static final DeferredBlock<TerminalBlock> KIOSK=BLOCKS.register("kiosk",()->new TerminalBlock(BlockBehaviour.Properties.of().strength(2).noOcclusion(),true));
 public static final DeferredBlock<TerminalBlock> WALL=BLOCKS.register("wall_screen",()->new TerminalBlock(BlockBehaviour.Properties.of().strength(2).noOcclusion(),2));
 public static final DeferredItem<BlockItem> WALL_ITEM=ITEMS.registerSimpleBlockItem("wall_screen",WALL);
 public static final DeferredItem<BlockItem> DESK_ITEM=ITEMS.registerSimpleBlockItem("desk_terminal",DESK);
 public static final DeferredItem<BlockItem> KIOSK_ITEM=ITEMS.registerSimpleBlockItem("kiosk",KIOSK);
 public static final DeferredItem<Item> TABLET=ITEMS.register("tablet",()->new Item(new Item.Properties().stacksTo(1)));
 public static final DeferredBlock<DisplayBlock> COMPACT=BLOCKS.register("display_compact",()->new DisplayBlock(BlockBehaviour.Properties.of().strength(2).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK),1));
 public static final DeferredBlock<DisplayBlock> WIDE=BLOCKS.register("display_wide",()->new DisplayBlock(BlockBehaviour.Properties.of().strength(2).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK),2));
 public static final DeferredBlock<DisplayBlock> WALL_XL=BLOCKS.register("display_wall_xl",()->new DisplayBlock(BlockBehaviour.Properties.of().strength(2).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK),3));
 public static final DeferredBlock<DisplayBlock> WALL_SQUARE=BLOCKS.register("display_wall_square",()->new DisplayBlock(BlockBehaviour.Properties.of().strength(2).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK),4));
 public static final DeferredBlock<DisplayBlock> WALL_LANDSCAPE=BLOCKS.register("display_wall_landscape",()->new DisplayBlock(BlockBehaviour.Properties.of().strength(2).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK),5));
 public static final DeferredBlock<DisplayBlock> MINI=BLOCKS.register("display_mini",()->new DisplayBlock(BlockBehaviour.Properties.of().strength(2).noOcclusion().dynamicShape().pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK),6));
 public static final DeferredItem<WallDisplayItem> WALL_DISPLAY_ITEM=ITEMS.register("display_wall",()->new WallDisplayItem(WALL_XL.get(),new Item.Properties()));
 public static final DeferredItem<BlockItem> MINI_ITEM=ITEMS.registerSimpleBlockItem("display_mini",MINI);
 public static final DeferredItem<BlockItem> COMPACT_ITEM=ITEMS.registerSimpleBlockItem("display_compact",COMPACT);
 public static final DeferredItem<BlockItem> WIDE_ITEM=ITEMS.registerSimpleBlockItem("display_wide",WIDE);
 public static final DeferredRegister<net.minecraft.world.level.block.entity.BlockEntityType<?>> ENTITIES=DeferredRegister.create(net.minecraft.core.registries.Registries.BLOCK_ENTITY_TYPE,ID);
 public static final java.util.function.Supplier<net.minecraft.world.level.block.entity.BlockEntityType<DisplayConfig>> DISPLAY_CONFIG=ENTITIES.register("display_config",()->net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(DisplayConfig::new,COMPACT.get(),WIDE.get(),WALL_XL.get(),WALL_SQUARE.get(),WALL_LANDSCAPE.get(),MINI.get()).build(null));
 public DatabaseMod(IEventBus bus){BLOCKS.register(bus);ITEMS.register(bus);ENTITIES.register(bus);bus.addListener(this::tabs);bus.addListener(DisplayPacket::register);}
 private void tabs(BuildCreativeModeTabContentsEvent e){if(e.getTabKey()==CreativeModeTabs.FUNCTIONAL_BLOCKS){e.accept(COMPACT_ITEM.get());e.accept(WIDE_ITEM.get());e.accept(WALL_DISPLAY_ITEM.get());e.accept(MINI_ITEM.get());}}
}
