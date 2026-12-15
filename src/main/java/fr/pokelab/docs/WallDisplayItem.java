package fr.pokelab.docs;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
public final class WallDisplayItem extends BlockItem{
 public WallDisplayItem(DisplayBlock block,Properties props){super(block,props);}
 private int format(ItemStack stack){return Math.floorMod(stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getInt("WallFormat"),3);}
 private static String label(int f){return new String[]{"3 × 2","2 × 2","2 × 1"}[f];}
 private void cycle(ItemStack stack,Player player){int f=(format(stack)+1)%3;CompoundTag t=stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();t.putInt("WallFormat",f);stack.set(DataComponents.CUSTOM_DATA,CustomData.of(t));player.displayClientMessage(Component.literal("PokéLab : format "+label(f)),true);}
 @Override public Component getName(ItemStack stack){return Component.literal("Écran mural documentaire · "+label(format(stack)));}
 @Override protected BlockState getPlacementState(BlockPlaceContext c){DisplayBlock b=switch(format(c.getItemInHand())){case 1->DatabaseMod.WALL_SQUARE.get();case 2->DatabaseMod.WALL_LANDSCAPE.get();default->DatabaseMod.WALL_XL.get();};return b.getStateForPlacement(c);}
 @Override public InteractionResult useOn(UseOnContext c){if(c.getPlayer()!=null&&c.getPlayer().isShiftKeyDown()){if(!c.getLevel().isClientSide)cycle(c.getItemInHand(),c.getPlayer());return InteractionResult.sidedSuccess(c.getLevel().isClientSide);}return super.useOn(c);}
 @Override public InteractionResultHolder<ItemStack> use(Level l,Player p,InteractionHand hand){ItemStack stack=p.getItemInHand(hand);if(p.isShiftKeyDown()){if(!l.isClientSide)cycle(stack,p);return InteractionResultHolder.sidedSuccess(stack,l.isClientSide);}return InteractionResultHolder.pass(stack);}
}