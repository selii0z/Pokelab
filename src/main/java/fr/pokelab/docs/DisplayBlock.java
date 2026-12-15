package fr.pokelab.docs;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.shapes.*;

public final class DisplayBlock extends Block implements net.minecraft.world.level.block.EntityBlock {
 public static final DirectionProperty FACING=BlockStateProperties.HORIZONTAL_FACING;
 public static final IntegerProperty PART=IntegerProperty.create("part",0,5);
 public static final IntegerProperty DOC=IntegerProperty.create("doc",1,38);
 public static final BooleanProperty AUTO=BooleanProperty.create("auto");
 public static final IntegerProperty BRIGHTNESS=IntegerProperty.create("brightness",0,2);
 private final int span;
 public DisplayBlock(Properties props,int span){super(props);this.span=span;registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(PART,0).setValue(DOC,1).setValue(AUTO,false).setValue(BRIGHTNESS,2));}
 @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,PART,DOC,AUTO,BRIGHTNESS);}
 @Override public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new DisplayConfig(pos,state);}
 public boolean mounted(){return span>=3;}
 public int columns(){return switch(span){case 3->3;case 1,6->1;default->2;};}
 public int rows(){return span>=5?1:2;}
 private int stride(){return span==3?3:2;}
 private boolean validPart(int part){return part>=0&&part/stride()<rows()&&part%stride()<columns();}
 private boolean support(Level l,BlockPos p,Direction face){if(!mounted())return l.getBlockState(p.below()).isFaceSturdy(l,p.below(),Direction.UP);BlockPos back=p.relative(face.getOpposite());if(!l.hasChunkAt(back))return false;var s=l.getBlockState(back);return s.isFaceSturdy(l,back,face)||(span==6&&!s.isAir()&&(s.getBlock() instanceof net.minecraft.world.level.block.FenceBlock||s.getBlock() instanceof net.minecraft.world.level.block.WallBlock||s.getBlock() instanceof net.minecraft.world.level.block.IronBarsBlock||s.getBlock() instanceof net.minecraft.world.level.block.SignBlock||!s.getCollisionShape(l,back).isEmpty()));}
 public int span(){return span;}
 public static BlockPos anchor(BlockPos pos,BlockState state){int part=state.getValue(PART),stride=((DisplayBlock)state.getBlock()).stride();return pos.relative(state.getValue(FACING).getCounterClockWise().getOpposite(),part%stride).below(part/stride);}
 private BlockPos cell(BlockPos base,Direction facing,int part){return base.relative(facing.getCounterClockWise(),part%stride()).above(part/stride());}
 private boolean owns(BlockState s,Direction face,int part){return s.is(this)&&s.getValue(FACING)==face&&s.getValue(PART)==part;}
 @Override public BlockState getStateForPlacement(BlockPlaceContext c){
 Level l=c.getLevel();BlockPos base=c.getClickedPos();Direction face=mounted()?c.getClickedFace():c.getHorizontalDirection().getOpposite();if(!face.getAxis().isHorizontal())return null;BlockState state=defaultBlockState().setValue(FACING,face);
 for(int i=0;i<6;i++){if(!validPart(i))continue;BlockPos p=cell(base,face,i);
 if(l.isOutsideBuildHeight(p)||!l.getWorldBorder().isWithinBounds(p)||!l.hasChunkAt(p)||!(i==0?l.getBlockState(p).canBeReplaced(c):l.getBlockState(p).canBeReplaced()))return null;
 if((mounted()||i<2)&&!support(l,p,face))return null;
 if(!l.isUnobstructed(state.setValue(PART,i),p,CollisionContext.empty()))return null;
 }return state;
 }
 @Override public void setPlacedBy(Level l,BlockPos pos,BlockState state,LivingEntity placer,ItemStack stack){
 super.setPlacedBy(l,pos,state,placer,stack);if(l.isClientSide)return;Direction f=state.getValue(FACING);
 for(int i=1;i<6;i++)if(validPart(i))l.setBlock(cell(pos,f,i),state.setValue(PART,i),Block.UPDATE_ALL);
 }
 @Override protected void onRemove(BlockState old,Level l,BlockPos pos,BlockState next,boolean moving){
 if(!old.is(next.getBlock())&&!l.isClientSide){BlockPos base=anchor(pos,old);Direction f=old.getValue(FACING);
 for(int i=0;i<6;i++)if(validPart(i)){BlockPos p=cell(base,f,i);if(!p.equals(pos)&&l.hasChunkAt(p)&&owns(l.getBlockState(p),f,i))l.setBlock(p,Blocks.AIR.defaultBlockState(),Block.UPDATE_ALL);}
 }super.onRemove(old,l,pos,next,moving);
 }
 public String checkAndRepair(ServerLevel l,BlockPos pos,BlockState current,net.minecraft.server.level.ServerPlayer player){
 BlockPos base=anchor(pos,current);Direction f=current.getValue(FACING);
 if(!l.hasChunkAt(base)||!owns(l.getBlockState(base),f,0))return "socle absent ou mal orienté";
 BlockState root=l.getBlockState(base);
 for(int i=0;i<6;i++)if(validPart(i)){
 BlockPos p=cell(base,f,i);
 if(!l.hasChunkAt(p))return "une partie de l’écran est dans un chunk non chargé";
 if(!l.mayInteract(player,p)||!player.mayBuild())return "zone protégée";
 BlockState existing=l.getBlockState(p);
 if(!owns(existing,f,i)){
 if(i==0||!existing.isAir()||l.isOutsideBuildHeight(p)||!l.getWorldBorder().isWithinBounds(p))return "partie "+i+" absente, occupée ou mal orientée";
 if((mounted()||i<2)&&!support(l,p,f))return "support manquant";
 BlockState upper=root.setValue(PART,i);
 if(!l.isUnobstructed(upper,p,CollisionContext.empty()))return "emplacement de la partie manquante obstrué";
 if(!l.setBlock(p,upper,Block.UPDATE_ALL))return "impossible de restaurer la partie manquante";
 }
 }
 return null;
 }
 public boolean configure(ServerLevel l,BlockPos pos,BlockState current,int doc,int mode,int category,int seconds,int brightness,long mask,boolean rear,boolean fill,Crop crop){
 if((mounted()&&rear)||crop==null||!crop.valid()||!Catalog.validId(doc)||mode<0||mode>3||brightness<0||brightness>2||!DisplayConfig.validCategory(category)||!DisplayConfig.validMask(mask)||!DisplayConfig.validDuration(seconds))return false;BlockPos base=anchor(pos,current);Direction f=current.getValue(FACING);
 for(int i=0;i<6;i++)if(validPart(i)){BlockPos p=cell(base,f,i);if(!l.hasChunkAt(p)||!owns(l.getBlockState(p),f,i))return false;}
 if(DisplayConfig.documents(category,mask).stream().noneMatch(d->d.id()==doc))return false;
 if(!(l.getBlockEntity(base) instanceof DisplayConfig)){l.setBlockEntity(new DisplayConfig(base,l.getBlockState(base)));}
 if(!(l.getBlockEntity(base) instanceof DisplayConfig config))return false;
 config.crop(rear,mode==0&&fill?crop.clamp(Crop.ratio(span),Catalog.ratio(doc)):Crop.NONE);
 if(rear){config.rear(new DisplayConfig.Face(doc,mode,category,seconds,brightness,mask,fill,l.getGameTime()+seconds*20L));}
 else{config.settings(mode,category,seconds,mask,l.getGameTime()+seconds*20L);config.selected(doc);config.frontFill(fill);apply(l,base,f,mode==3?30:doc,mode==1,brightness);}
 BlockState after=l.getBlockState(base);l.sendBlockUpdated(base,after,after,Block.UPDATE_CLIENTS);
 if(mode==1||config.rear().mode()==1||l.getBlockState(base).getValue(AUTO))l.scheduleTick(base,this,20);return true;
 }
 private void apply(ServerLevel l,BlockPos base,Direction f,int doc,boolean auto,int brightness){
 for(int i=0;i<6;i++)if(validPart(i)){BlockPos p=cell(base,f,i);BlockState s=l.getBlockState(p);if(owns(s,f,i))l.setBlock(p,s.setValue(DOC,doc).setValue(AUTO,auto).setValue(BRIGHTNESS,brightness),Block.UPDATE_CLIENTS);}
 }
 @Override protected void tick(BlockState state,ServerLevel l,BlockPos pos,RandomSource random){
 if(state.getValue(PART)!=0)return;Direction f=state.getValue(FACING);
 for(int i=0;i<6;i++)if(validPart(i)){BlockPos p=cell(pos,f,i);if(!l.hasChunkAt(p)){l.scheduleTick(pos,this,20);return;}if(!owns(l.getBlockState(p),f,i))return;}
 if(l.getBlockEntity(pos) instanceof DisplayConfig config){
 if(state.getValue(AUTO)){if(config.due()==0){config.settings(1,0,30,DisplayConfig.ALL_MASK,l.getGameTime()+600);}
 if(l.getGameTime()>=config.due()){int next=DisplayConfig.next(state.getValue(DOC),config.category(),config.mask(),1);apply(l,pos,f,next,true,state.getValue(BRIGHTNESS));config.selected(next);config.due(l.getGameTime()+config.seconds()*20L);}}
 var rear=config.rear();if(rear.mode()==1&&l.getGameTime()>=rear.due()){int next=DisplayConfig.next(rear.doc(),rear.category(),rear.mask(),1);config.rear(new DisplayConfig.Face(next,1,rear.category(),rear.seconds(),rear.brightness(),rear.mask(),rear.fill(),l.getGameTime()+rear.seconds()*20L));BlockState current=l.getBlockState(pos);l.sendBlockUpdated(pos,current,current,Block.UPDATE_CLIENTS);}
 if(!state.getValue(AUTO)&&config.rear().mode()!=1)return;
 }else{if(!state.getValue(AUTO))return;apply(l,pos,f,state.getValue(DOC)%29+1,true,state.getValue(BRIGHTNESS));l.scheduleTick(pos,this,600);return;}
 l.scheduleTick(pos,this,20);
 }
 @Override protected void neighborChanged(BlockState s,Level level,BlockPos pos,Block neighbor,BlockPos neighborPos,boolean moved){
 super.neighborChanged(s,level,pos,neighbor,neighborPos,moved);
 if(!level.isClientSide&&(mounted()||s.getValue(PART)<2)&&!support(level,pos,s.getValue(FACING)))level.destroyBlock(pos,true);
 }
 @Override protected VoxelShape getCollisionShape(BlockState state,BlockGetter level,BlockPos pos,CollisionContext ctx){return getShape(state,level,pos,ctx);}
 @Override protected VoxelShape getShape(BlockState state,BlockGetter level,BlockPos pos,CollisionContext ctx){
 int part=state.getValue(PART);Direction f=state.getValue(FACING);if(!validPart(part))return Shapes.empty();if(span==6){var cfg=level.getBlockEntity(pos) instanceof DisplayConfig d?d:null;return miniShape(f,cfg==null?0:cfg.tilt(),cfg==null?0:cfg.swivel());}if(mounted()){int col=part%stride(),row=part/stride();double x0=col==columns()-1?.5:0,x1=col==0?15.5:16,y0=row==0?.5:0,y1=row==rows()-1?15.5:16;return rotated(f,x0,y0,span==6?13:15,x1,y1,16);}
 boolean upper=part>=2;
 double x0=span==1?0.5:(part%2==0?0:0.5),x1=span==1?15.5:(part%2==0?15.5:16);
 double y0=upper?0:(span==2?10.3:5),y1=upper?15.5:16;
 VoxelShape panel=rotated(f,x0,y0,7,x1,y1,9);
 if(upper)return panel;
 return Shapes.or(panel,rotated(f,x0,0,4,x1,1,12),rotated(f,6,1,7,10,span==2?10.3:5,10));
 }
 private static VoxelShape miniShape(Direction f,int pitch,int yaw){
  VoxelShape shape=rotated(f,6,6,8,10,10,16);
  double half=MiniGeometry.HALF,d=MiniGeometry.DEPTH;
  for(int i=0;i<4;i++)for(int j=0;j<4;j++){
   double x0=-half+2*half*i/4,x1=-half+2*half*(i+1)/4,y0=-half+2*half*j/4,y1=-half+2*half*(j+1)/4;
   double[] lo={1,1,1},hi={0,0,0};
   for(double x:new double[]{x0,x1})for(double y:new double[]{y0,y1})for(double z:new double[]{-d,d}){double[] p=MiniGeometry.point(x,y,z,pitch,yaw);for(int k=0;k<3;k++){lo[k]=Math.min(lo[k],p[k]);hi[k]=Math.max(hi[k],p[k]);}}
   shape=Shapes.or(shape,rotated(f,16*Math.max(0,lo[0]),16*Math.max(0,lo[1]),16*Math.max(0,lo[2]),16*Math.min(1,hi[0]),16*Math.min(1,hi[1]),16*Math.min(1,hi[2])));
  }return shape.optimize();
 }
 private static VoxelShape rotated(Direction f,double x0,double y0,double z0,double x1,double y1,double z1){
 return switch(f){case EAST->Block.box(16-z1,y0,x0,16-z0,y1,x1);case SOUTH->Block.box(16-x1,y0,16-z1,16-x0,y1,16-z0);case WEST->Block.box(z0,y0,16-x1,z1,y1,16-x0);default->Block.box(x0,y0,z0,x1,y1,z1);};
 }
}
