package fr.pokelab.docs;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.shapes.*;
public final class TerminalBlock extends Block {
 public static final DirectionProperty FACING=BlockStateProperties.HORIZONTAL_FACING;
 private final int kind;
 public TerminalBlock(Properties props,boolean kiosk){this(props,kiosk?1:0);}
 public TerminalBlock(Properties props,int kind){super(props);this.kind=kind;registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH));}
 @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder){builder.add(FACING);}
 @Override public BlockState getStateForPlacement(BlockPlaceContext c){return defaultBlockState().setValue(FACING,kind==2&&c.getClickedFace().getAxis().isHorizontal()?c.getClickedFace():c.getHorizontalDirection().getOpposite());}
 @Override protected BlockState rotate(BlockState state,Rotation rotation){return state.setValue(FACING,rotation.rotate(state.getValue(FACING)));}
 @Override protected BlockState mirror(BlockState state,Mirror mirror){return rotate(state,mirror.getRotation(state.getValue(FACING)));}
 @Override protected VoxelShape getShape(BlockState state,BlockGetter level,BlockPos pos,CollisionContext ctx){
 if(kind==2){return switch(state.getValue(FACING)){case EAST->Block.box(0,2,1,3,14,15);case SOUTH->Block.box(1,2,0,15,14,3);case WEST->Block.box(13,2,1,16,14,15);default->Block.box(1,2,13,15,14,16);};}
 return kind==1?Block.box(2,0,2,14,16,14):Block.box(1,0,1,15,13,15);
 }
}
