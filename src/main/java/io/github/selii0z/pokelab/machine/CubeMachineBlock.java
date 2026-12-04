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

/** Single-anchor 2x2x2 prototype. All eight cells must be in the same loaded chunk. */
public abstract class CubeMachineBlock extends BaseEntityBlock {
    public static final IntegerProperty PART=IntegerProperty.create("part",0,8);
    public static final DirectionProperty FACING=BlockStateProperties.HORIZONTAL_FACING;
    protected CubeMachineBlock(Properties properties){
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(PART,0).setValue(FACING,Direction.NORTH));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder){
        super.createBlockStateDefinition(builder);builder.add(PART,FACING);
    }
    protected abstract boolean expands(BlockState state);
    protected final boolean satellite(BlockState state){return state.getValue(PART)>1;}
    private BlockPos cell(BlockPos anchor,BlockState state,int part){
        Direction front=state.getValue(FACING);
        var o=CubeFootprint.offset(part,front.getStepX(),front.getStepZ());
        return anchor.offset(o.x(),o.y(),o.z());
    }
    private BlockPos anchor(BlockPos pos,BlockState state){
        Direction front=state.getValue(FACING);
        var o=CubeFootprint.offset(state.getValue(PART),front.getStepX(),front.getStepZ());
        return pos.offset(-o.x(),-o.y(),-o.z());
    }
    private boolean matches(Level level,BlockPos pos,BlockState reference,int part){
        if(!level.hasChunkAt(pos))return false;
        BlockState s=level.getBlockState(pos);
        return s.is(this)&&s.getValue(PART)==part&&s.getValue(FACING)==reference.getValue(FACING);
    }
    private boolean fits(BlockPos anchor,BlockState state){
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
        BlockState main=compact.setValue(PART,1).setValue(FACING,context.getHorizontalDirection().getOpposite());
        BlockPos at=context.getClickedPos();
        if(!fits(at,main))return null;
        for(int p=2;p<=8;p++)if(!space(context.getLevel(),cell(at,main,p),main.setValue(PART,p),context.getPlayer()))return null;
        return main;
    }
    @Override public void setPlacedBy(Level level,BlockPos pos,BlockState state,LivingEntity placer,ItemStack stack){
        super.setPlacedBy(level,pos,state,placer,stack);
        if(level.isClientSide||state.getValue(PART)!=1)return;
        Player player=placer instanceof Player p?p:null;
        boolean valid=fits(pos,state)&&matches(level,pos,state,1);
        for(int p=2;valid&&p<=8;p++)valid=space(level,cell(pos,state,p),state.setValue(PART,p),player);
        int placed=1;
        for(int p=2;valid&&p<=8;p++){
            BlockPos target=cell(pos,state,p);
            BlockState part=state.setValue(PART,p);
            if(!matches(level,pos,state,1)||!space(level,target,part,player)){valid=false;break;}
            boolean changed=level.setBlock(target,part,Block.UPDATE_ALL);
            if(matches(level,target,state,p))placed=p;
            valid=changed&&matches(level,target,state,p);
        }
        for(int p=1;valid&&p<=8;p++)valid=matches(level,cell(pos,state,p),state,p);
        if(!valid){
            // Preserve a successfully placed anchor as compact before removing our partial shell.
            // Never replace an unrelated block if another mod changed the footprint.
            if(matches(level,pos,state,1))level.setBlock(pos,level.getBlockState(pos).setValue(PART,0),Block.UPDATE_ALL);
            for(int p=2;p<=placed;p++){
                BlockPos target=cell(pos,state,p);
                if(matches(level,target,state,p))level.removeBlock(target,false);
            }
        }
    }
    public final BlockPos machinePosition(Level level,BlockPos pos,BlockState state){
        if(state.getValue(PART)==0)return pos;
        BlockPos main=anchor(pos,state);
        return fits(main,state)&&matches(level,main,state,1)?main:null;
    }
    @Override protected void onRemove(BlockState state,Level level,BlockPos pos,BlockState next,boolean moving){
        if(!level.isClientSide&&!state.is(next.getBlock())&&state.getValue(PART)>0){
            BlockPos main=anchor(pos,state);
            if(fits(main,state)){
                if(state.getValue(PART)==1){
                    for(int p=2;p<=8;p++){
                        BlockPos target=cell(main,state,p);
                        if(matches(level,target,state,p))level.removeBlock(target,false);
                    }
                }else if(matches(level,main,state,1)){
                    // Only the anchor removes the remaining shell. The removed cell is already gone.
                    level.removeBlock(main,false);
                }
            }
        }
        super.onRemove(state,level,pos,next,moving);
    }
    /** Mirror only the presentation state to the upper instrument head, not its inventory or ticker. */
    public final void updateHead(Level level,BlockPos pos,BlockState state,net.minecraft.world.level.block.state.properties.BooleanProperty active){
        if(level.isClientSide||state.getValue(PART)!=1)return;
        BlockPos head=cell(pos,state,5);
        if(matches(level,head,state,5)){
            BlockState current=level.getBlockState(head);
            if(current.getValue(active)!=state.getValue(active))level.setBlock(head,current.setValue(active,state.getValue(active)),Block.UPDATE_ALL);
        }
    }
    /** Synchronize the whole shell, while leaving its controller and storage unchanged. */
    public final void updateShell(Level level,BlockPos pos,BlockState state,net.minecraft.world.level.block.state.properties.BooleanProperty active){
        if(level.isClientSide||state.getValue(PART)!=1||!matches(level,pos,state,1))return;
        for(int p=2;p<=8;p++){
            BlockPos target=cell(pos,state,p);
            if(!matches(level,target,state,p))continue;
            BlockState current=level.getBlockState(target);
            if(current.getValue(active)!=state.getValue(active))
                level.setBlock(target,current.setValue(active,state.getValue(active)),Block.UPDATE_CLIENTS);
        }
    }
    @Override protected BlockState rotate(BlockState state,Rotation rotation){
        return state.setValue(FACING,rotation.rotate(state.getValue(FACING)));
    }
}
