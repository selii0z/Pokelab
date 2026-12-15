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

public final class DisplayBlock extends Block {
 public static final DirectionProperty FACING=BlockStateProperties.HORIZONTAL_FACING;
 public static final IntegerProperty PART=IntegerProperty.create("part",0,3);
 public static final IntegerProperty DOC=IntegerProperty.create("doc",1,29);
 public static final BooleanProperty AUTO=BooleanProperty.create("auto");
 private final int span;
 public DisplayBlock(Properties props,int span){super(props);this.span=span;registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(PART,0).setValue(DOC,1).setValue(AUTO,false));}
 @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,PART,DOC,AUTO);}
 private boolean validPart(int part){return span==2||part%2==0;}
 public static BlockPos anchor(BlockPos pos,BlockState state){int part=state.getValue(PART);return pos.relative(state.getValue(FACING).getCounterClockWise().getOpposite(),part%2).below(part/2);}
 private BlockPos cell(BlockPos base,Direction facing,int part){return base.relative(facing.getCounterClockWise(),part%2).above(part/2);}
 private boolean owns(BlockState s,Direction face,int part){return s.is(this)&&s.getValue(FACING)==face&&s.getValue(PART)==part;}
 @Override public BlockState getStateForPlacement(BlockPlaceContext c){
 Level l=c.getLevel();BlockPos base=c.getClickedPos();Direction face=c.getHorizontalDirection().getOpposite();BlockState state=defaultBlockState().setValue(FACING,face);
 for(int i=0;i<4;i++){if(!validPart(i))continue;BlockPos p=cell(base,face,i);
 if(l.isOutsideBuildHeight(p)||!l.getWorldBorder().isWithinBounds(p)||!l.hasChunkAt(p)||!(i==0?l.getBlockState(p).canBeReplaced(c):l.getBlockState(p).canBeReplaced()))return null;
 if(i<2&&!l.getBlockState(p.below()).isFaceSturdy(l,p.below(),Direction.UP))return null;
 if(!l.isUnobstructed(state.setValue(PART,i),p,CollisionContext.empty()))return null;
 }return state;
 }
 @Override public void setPlacedBy(Level l,BlockPos pos,BlockState state,LivingEntity placer,ItemStack stack){
 super.setPlacedBy(l,pos,state,placer,stack);if(l.isClientSide)return;Direction f=state.getValue(FACING);
 for(int i=1;i<4;i++)if(validPart(i))l.setBlock(cell(pos,f,i),state.setValue(PART,i),Block.UPDATE_ALL);
 }
 @Override protected void onRemove(BlockState old,Level l,BlockPos pos,BlockState next,boolean moving){
 if(!old.is(next.getBlock())&&!l.isClientSide){BlockPos base=anchor(pos,old);Direction f=old.getValue(FACING);
 for(int i=0;i<4;i++)if(validPart(i)){BlockPos p=cell(base,f,i);if(!p.equals(pos)&&l.hasChunkAt(p)&&owns(l.getBlockState(p),f,i))l.setBlock(p,Blocks.AIR.defaultBlockState(),Block.UPDATE_ALL);}
 }super.onRemove(old,l,pos,next,moving);
 }
 public boolean configure(ServerLevel l,BlockPos pos,BlockState current,int doc,boolean auto){
 if(doc<1||doc>29)return false;BlockPos base=anchor(pos,current);Direction f=current.getValue(FACING);
 for(int i=0;i<4;i++)if(validPart(i)){BlockPos p=cell(base,f,i);if(!l.hasChunkAt(p)||!owns(l.getBlockState(p),f,i))return false;}
 apply(l,base,f,doc,auto);if(auto)l.scheduleTick(base,this,600);return true;
 }
 private void apply(ServerLevel l,BlockPos base,Direction f,int doc,boolean auto){
 for(int i=0;i<4;i++)if(validPart(i)){BlockPos p=cell(base,f,i);BlockState s=l.getBlockState(p);if(owns(s,f,i))l.setBlock(p,s.setValue(DOC,doc).setValue(AUTO,auto),Block.UPDATE_CLIENTS);}
 }
 @Override protected void tick(BlockState state,ServerLevel l,BlockPos pos,RandomSource random){
 if(state.getValue(PART)!=0||!state.getValue(AUTO))return;Direction f=state.getValue(FACING);
 for(int i=0;i<4;i++)if(validPart(i)){BlockPos p=cell(pos,f,i);if(!l.hasChunkAt(p)){l.scheduleTick(pos,this,600);return;}if(!owns(l.getBlockState(p),f,i))return;}
 apply(l,pos,f,state.getValue(DOC)%29+1,true);l.scheduleTick(pos,this,600);
 }
 @Override protected VoxelShape getShape(BlockState state,BlockGetter level,BlockPos pos,CollisionContext ctx){
 int part=state.getValue(PART);Direction f=state.getValue(FACING);boolean upper=part>=2;
 double x0=span==1?0.5:(part%2==0?0:0.5),x1=span==1?15.5:(part%2==0?15.5:16);
 double y0=upper?0:5,y1=upper?15.5:16;
 VoxelShape panel=rotated(f,x0,y0,7,x1,y1,9);
 if(upper)return panel;
 return Shapes.or(panel,rotated(f,x0,0,4,x1,1,12),rotated(f,6,1,7,10,5,10));
 }
 private static VoxelShape rotated(Direction f,double x0,double y0,double z0,double x1,double y1,double z1){
 return switch(f){case EAST->Block.box(16-z1,y0,x0,16-z0,y1,x1);case SOUTH->Block.box(16-x1,y0,16-z1,16-x0,y1,16-z0);case WEST->Block.box(z0,y0,16-x1,z1,y1,16-x0);default->Block.box(x0,y0,z0,x1,y1,z1);};
 }
}
