package fr.pokelab.docs;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
@EventBusSubscriber(modid=DatabaseMod.ID,value=Dist.CLIENT)
public final class ClientEvents {
 @SubscribeEvent public static void onBlock(PlayerInteractEvent.RightClickBlock e){
 if(!e.getLevel().isClientSide||e.getHand()!=InteractionHand.MAIN_HAND)return;
 BlockState s=e.getLevel().getBlockState(e.getPos());
 if(s.getBlock() instanceof DisplayBlock){
 e.setCancellationResult(InteractionResult.SUCCESS);e.setCanceled(true);
 Minecraft mc=Minecraft.getInstance();if(mc.screen!=null)return;
 var base=DisplayBlock.anchor(e.getPos(),s);
 DisplayConfig cfg=e.getLevel().getBlockEntity(base) instanceof DisplayConfig d?d:null;
 if(e.getEntity().isShiftKeyDown())mc.setScreen(new DisplaySettings(e.getPos(),s.getValue(DisplayBlock.DOC),s.getValue(DisplayBlock.AUTO),s.getValue(DisplayBlock.BRIGHTNESS),cfg));
 else if(s.getValue(DisplayBlock.DOC)==30)mc.setScreen(new LibraryScreen(e.getPos(),s.getValue(DisplayBlock.BRIGHTNESS)));
 else if(cfg!=null&&cfg.mode()==2&&!s.getValue(DisplayBlock.AUTO)){
 var list=DisplayConfig.documents(cfg.category(),cfg.mask());int index=0;for(int i=0;i<list.size();i++)if(list.get(i).id()==s.getValue(DisplayBlock.DOC)){index=i;break;}
 mc.setScreen(new PosterScreen(new LibraryScreen(e.getPos(),s.getValue(DisplayBlock.BRIGHTNESS)),list,index,e.getPos(),cfg.category(),cfg.seconds(),s.getValue(DisplayBlock.BRIGHTNESS),cfg.mask()));
 }else mc.setScreen(new PosterScreen(new LibraryScreen(e.getPos(),s.getValue(DisplayBlock.BRIGHTNESS)),Catalog.DOCS,s.getValue(DisplayBlock.DOC)-1,e.getPos(),0,30,s.getValue(DisplayBlock.BRIGHTNESS),DisplayConfig.ALL_MASK,false));
 }else if(s.getBlock() instanceof TerminalBlock||e.getItemStack().is(DatabaseMod.TABLET.get())){
 e.setCancellationResult(InteractionResult.SUCCESS);e.setCanceled(true);open();}
 }
 @SubscribeEvent public static void onItem(PlayerInteractEvent.RightClickItem e){
 if(!e.getLevel().isClientSide||e.getHand()!=InteractionHand.MAIN_HAND||!e.getItemStack().is(DatabaseMod.TABLET.get()))return;
 e.setCancellationResult(InteractionResult.SUCCESS);e.setCanceled(true);open();
 }
 private static void open(){Minecraft mc=Minecraft.getInstance();if(mc.screen==null)mc.setScreen(new LibraryScreen());}
}
