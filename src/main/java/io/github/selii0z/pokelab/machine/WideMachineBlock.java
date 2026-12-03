package io.github.selii0z.pokelab.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;

/** One anchor and a right-hand wing, both at the same height. */
public abstract class WideMachineBlock extends TallMachineBlock {
    public static final DirectionProperty FACING=BlockStateProperties.HORIZONTAL_FACING;
    protected WideMachineBlock(Properties properties){
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING,Direction.NORTH));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder){
        super.createBlockStateDefinition(builder);builder.add(FACING);
    }
    @Override protected BlockState placementState(BlockPlaceContext context){
        return defaultBlockState().setValue(FACING,context.getHorizontalDirection().getOpposite());
    }
    @Override protected BlockPos pairedPosition(BlockPos pos,BlockState state){
        Direction right=state.getValue(FACING).getClockWise();
        return pos.relative(upper(state)?right.getOpposite():right);
    }
    @Override protected boolean sameOrientation(BlockState first,BlockState second){
        return first.getValue(FACING)==second.getValue(FACING);
    }
    @Override protected boolean footprintAllowed(BlockPos anchor,BlockPos other){
        return anchor.getY()==other.getY()&&PairFootprint.adjacentInChunk(anchor.getX(),anchor.getZ(),other.getX(),other.getZ());
    }
    @Override protected BlockState rotate(BlockState state,Rotation rotation){
        return state.setValue(FACING,rotation.rotate(state.getValue(FACING)));
    }
}
