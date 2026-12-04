package io.github.selii0z.pokelab.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;

/** Single-anchor 2x2 prototype. All four cells must be in the same loaded chunk. */
public abstract class SquareMachineBlock extends BaseEntityBlock {
    public static final IntegerProperty PART=IntegerProperty.create("part",0,6);
    public static final DirectionProperty FACING=BlockStateProperties.HORIZONTAL_FACING;
    protected SquareMachineBlock(Properties properties){
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(PART,0).setValue(FACING,Direction.NORTH));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder){
        super.createBlockStateDefinition(builder);builder.add(PART,FACING);
    }
    protected abstract boolean expands(BlockState state);
    protected boolean verticalPlacement(BlockState state){return false;}
    private static int first(int part){return part>=5?5:1;}
    private static int last(int part){return part>=5?6:4;}
    protected final boolean satellite(BlockState state){int p=state.getValue(PART);return p>0&&p!=first(p);}
    private BlockPos cell(BlockPos anchor,BlockState state,int part){
        if(part>=5)return anchor.above(part-5);
        Direction front=state.getValue(FACING);
        var o=SquareFootprint.offset(part,front.getStepX(),front.getStepZ());
        return anchor.offset(o.x(),0,o.z());
    }
    private BlockPos anchor(BlockPos pos,BlockState state){
        if(state.getValue(PART)>=5)return pos.below(state.getValue(PART)-5);
        Direction front=state.getValue(FACING);
        var o=SquareFootprint.offset(state.getValue(PART),front.getStepX(),front.getStepZ());
        return pos.offset(-o.x(),0,-o.z());
    }
    private boolean matches(Level level,BlockPos pos,BlockState reference,int part){
        if(!level.hasChunkAt(pos))return false;
        BlockState s=level.getBlockState(pos);
        return s.is(this)&&s.getValue(PART)==part&&s.getValue(FACING)==reference.getValue(FACING);
    }
    private boolean fits(BlockPos anchor,BlockState state){
        if(state.getValue(PART)>=5)return true;
        Direction f=state.getValue(FACING);
        return SquareFootprint.fitsChunk(anchor.getX(),anchor.getZ(),f.getStepX(),f.getStepZ());
    }
    private boolean space(Level level,BlockPos pos,BlockState state,Player player){
        return !level.isOutsideBuildHeight(pos)&&level.getWorldBorder().isWithinBounds(pos)&&level.hasChunkAt(pos)
            &&(player==null||level.mayInteract(player,pos))&&level.isEmptyBlock(pos)
            &&level.isUnobstructed(state,pos,CollisionContext.empty());
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext context){
        BlockState compact=defaultBlockState().setValue(FACING,context.getHorizontalDirection().getOpposite());
        if(!expands(compact))return compact;
        int first=verticalPlacement(compact)?5:1;
        BlockState main=compact.setValue(PART,first);
        BlockPos at=context.getClickedPos();
        if(!fits(at,main))return null;
        for(int p=first+1;p<=last(first);p++)if(!space(context.getLevel(),cell(at,main,p),main.setValue(PART,p),context.getPlayer()))return null;
        return main;
    }
    @Override public void setPlacedBy(Level level,BlockPos pos,BlockState state,LivingEntity placer,ItemStack stack){
        super.setPlacedBy(level,pos,state,placer,stack);
        int first=first(state.getValue(PART)),last=last(first);
        if(level.isClientSide||state.getValue(PART)!=first)return;
        Player player=placer instanceof Player p?p:null;
        boolean valid=fits(pos,state)&&matches(level,pos,state,first);
        for(int p=first+1;valid&&p<=last;p++)valid=space(level,cell(pos,state,p),state.setValue(PART,p),player);
        int placed=first;
        for(int p=first+1;valid&&p<=last;p++){
            BlockPos target=cell(pos,state,p);
            BlockState part=state.setValue(PART,p);
            if(!matches(level,pos,state,first)||!space(level,target,part,player)){valid=false;break;}
            boolean changed=level.setBlock(target,part,Block.UPDATE_ALL);
            if(matches(level,target,state,p))placed=p;
            valid=changed&&matches(level,target,state,p);
        }
        for(int p=first;valid&&p<=last;p++)valid=matches(level,cell(pos,state,p),state,p);
        if(!valid){
            // Preserve a successfully placed anchor as compact before removing our partial shell.
            // Never replace an unrelated block if another mod changed the footprint.
            if(matches(level,pos,state,first))level.setBlock(pos,level.getBlockState(pos).setValue(PART,0),Block.UPDATE_ALL);
            for(int p=first+1;p<=placed;p++){
                BlockPos target=cell(pos,state,p);
                if(matches(level,target,state,p))level.removeBlock(target,false);
            }
        }
    }
    protected final BlockPos machinePosition(Level level,BlockPos pos,BlockState state){
        if(state.getValue(PART)==0)return pos;
        BlockPos main=anchor(pos,state);
        return fits(main,state)&&matches(level,main,state,first(state.getValue(PART)))?main:null;
    }
    @Override protected void onRemove(BlockState state,Level level,BlockPos pos,BlockState next,boolean moving){
        if(!level.isClientSide&&!state.is(next.getBlock())&&state.getValue(PART)>0){
            BlockPos main=anchor(pos,state);
            if(fits(main,state)){
                int first=first(state.getValue(PART));
                if(state.getValue(PART)==first){
                    for(int p=first+1;p<=last(first);p++){
                        BlockPos target=cell(main,state,p);
                        if(matches(level,target,state,p))level.removeBlock(target,false);
                    }
                }else if(matches(level,main,state,first)){
                    // Only the anchor removes the remaining shell. The removed cell is already gone.
                    level.removeBlock(main,false);
                }
            }
        }
        super.onRemove(state,level,pos,next,moving);
    }
    @Override protected BlockState rotate(BlockState state,Rotation rotation){
        return state.setValue(FACING,rotation.rotate(state.getValue(FACING)));
    }
}
