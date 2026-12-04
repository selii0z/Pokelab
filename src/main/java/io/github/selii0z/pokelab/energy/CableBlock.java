package io.github.selii0z.pokelab.energy;
import net.minecraft.core.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.*;

public final class CableBlock extends Block {
    private static final BooleanProperty DOWN=BooleanProperty.create("down"),UP=BooleanProperty.create("up"),NORTH=BooleanProperty.create("north"),SOUTH=BooleanProperty.create("south"),WEST=BooleanProperty.create("west"),EAST=BooleanProperty.create("east");
    private static final VoxelShape CORE=Block.box(6,6,6,10,10,10);
    public CableBlock(Properties p){super(p);BlockState state=stateDefinition.any();for(Direction dir:Direction.values())state=state.setValue(property(dir),false);registerDefaultState(state);}
    private static BooleanProperty property(Direction dir){return switch(dir){case DOWN->DOWN;case UP->UP;case NORTH->NORTH;case SOUTH->SOUTH;case WEST->WEST;case EAST->EAST;};}
    private static boolean connects(BlockState state){return state.getBlock() instanceof CableBlock || state.hasBlockEntity() || MachineEnergyPorts.supported(state.getBlock());}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(DOWN,UP,NORTH,SOUTH,WEST,EAST);}
    @Override public BlockState getStateForPlacement(BlockPlaceContext context){
        BlockState state=defaultBlockState();
        for(Direction dir:Direction.values())state=state.setValue(property(dir),connects(context.getLevel().getBlockState(context.getClickedPos().relative(dir))));
        return state;
    }
    @Override protected BlockState updateShape(BlockState state,Direction dir,BlockState neighbor,LevelAccessor level,BlockPos pos,BlockPos neighborPos){
        return state.setValue(property(dir),connects(neighbor));
    }
    @Override protected VoxelShape getShape(BlockState state,BlockGetter level,BlockPos pos,CollisionContext context){
        VoxelShape shape=CORE;
        for(Direction dir:Direction.values())if(state.getValue(property(dir)))shape=Shapes.or(shape,switch(dir){
            case DOWN->Block.box(6,0,6,10,6,10);
            case UP->Block.box(6,10,6,10,16,10);
            case NORTH->Block.box(6,6,0,10,10,6);
            case SOUTH->Block.box(6,6,10,10,10,16);
            case WEST->Block.box(0,6,6,6,10,10);
            case EAST->Block.box(10,6,6,16,10,10);
        });
        return shape;
    }
}
