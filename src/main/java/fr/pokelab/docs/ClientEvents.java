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
 var facing=s.getValue(DisplayBlock.FACING);
 var clicked=e.getHitVec().getDirection();
 boolean rear=clicked==facing.getOpposite()||(clicked!=facing&&((e.getEntity().getX()-(e.getPos().getX()+.5))*facing.getStepX()+(e.getEntity().getZ()-(e.getPos().getZ()+.5))*facing.getStepZ()<0));
 int doc=s.getValue(DisplayBlock.DOC),brightness=s.getValue(DisplayBlock.BRIGHTNESS),mode=s.getValue(DisplayBlock.AUTO)?1:cfg!=null?cfg.mode():0,category=cfg!=null?cfg.category():0,seconds=cfg!=null?cfg.seconds():30,mask=cfg!=null?cfg.mask():DisplayConfig.ALL_MASK;
 boolean fill=cfg!=null&&cfg.frontFill();
 if(rear&&cfg!=null){var r=cfg.rear();doc=r.visibleDoc();mode=r.mode();category=r.category();seconds=r.seconds();mask=r.mask();brightness=r.brightness();fill=r.fill();}
 if(e.getEntity().isShiftKeyDown())mc.setScreen(new DisplaySettings(e.getPos(),doc,mode==1,brightness,cfg,rear));
 else {
 LibraryScreen lib=new LibraryScreen(e.getPos(),brightness,rear,fill);
 if(doc==30)mc.setScreen(lib);
 else if(mode==2){var list=DisplayConfig.documents(category,mask);int index=0;for(int i=0;i<list.size();i++)if(list.get(i).id()==doc){index=i;break;}mc.setScreen(new PosterScreen(lib,list,index,e.getPos(),category,seconds,brightness,mask,true,rear,fill));}
 else mc.setScreen(new PosterScreen(lib,Catalog.DOCS,doc-1,e.getPos(),0,30,brightness,DisplayConfig.ALL_MASK,false,rear,fill));
 }
 }else if(s.getBlock() instanceof TerminalBlock||e.getItemStack().is(DatabaseMod.TABLET.get())){
 e.setCancellationResult(InteractionResult.SUCCESS);e.setCanceled(true);open();}
 }
 @SubscribeEvent public static void onItem(PlayerInteractEvent.RightClickItem e){
 if(!e.getLevel().isClientSide||e.getHand()!=InteractionHand.MAIN_HAND||!e.getItemStack().is(DatabaseMod.TABLET.get()))return;
 e.setCancellationResult(InteractionResult.SUCCESS);e.setCanceled(true);open();
 }
 private static void open(){Minecraft mc=Minecraft.getInstance();if(mc.screen==null)mc.setScreen(new LibraryScreen());}
}
