package io.github.selii0z.pokelab.chromatology;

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

/**
 * Unregistered base for the exceptional chamber. A compact part 0 is an inert
 * fallback after failed placement; part 2 is the sole full-volume controller.
 * Concrete block must supply the entity, ticker, access checks and loot table.
 */
public abstract class ExceptionalChamberBlockBase extends BaseEntityBlock {
    public static final IntegerProperty PART=IntegerProperty.create("part",0,ExceptionalChamberFootprint.PARTS);
    public static final DirectionProperty FACING=BlockStateProperties.HORIZONTAL_FACING;
    private static final int MAIN=ExceptionalChamberFootprint.CONTROLLER, PARTS=ExceptionalChamberFootprint.PARTS;

    protected ExceptionalChamberBlockBase(Properties properties){
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(PART,0).setValue(FACING,Direction.NORTH));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder){
        super.createBlockStateDefinition(builder);builder.add(PART,FACING);
    }
    public static boolean controller(BlockState state){return state.getValue(PART)==MAIN;}
    public static boolean compact(BlockState state){return state.getValue(PART)==0;}
    private BlockPos cell(BlockPos main,BlockState reference,int part){
        Direction f=reference.getValue(FACING);
        var o=ExceptionalChamberFootprint.offset(part,f.getStepX(),f.getStepZ());
        return main.offset(o.x(),o.y(),o.z());
    }
    private BlockPos anchor(BlockPos pos,BlockState state){
        Direction f=state.getValue(FACING);
        var o=ExceptionalChamberFootprint.offset(state.getValue(PART),f.getStepX(),f.getStepZ());
        return pos.offset(-o.x(),-o.y(),-o.z());
    }
    private boolean fits(BlockPos main,BlockState state){
        Direction f=state.getValue(FACING);
        return ExceptionalChamberFootprint.fitsChunk(main.getX(),main.getZ(),f.getStepX(),f.getStepZ());
    }
    private boolean matches(Level level,BlockPos pos,BlockState reference,int part){
        if(!level.hasChunkAt(pos))return false;
        BlockState state=level.getBlockState(pos);
        return state.is(this)&&state.getValue(PART)==part&&state.getValue(FACING)==reference.getValue(FACING);
    }
    private boolean free(Level level,BlockPos pos,BlockState state,Player player){
        return !level.isOutsideBuildHeight(pos)&&level.getWorldBorder().isWithinBounds(pos)&&level.hasChunkAt(pos)
            &&(player==null||level.mayInteract(player,pos))&&level.isEmptyBlock(pos)
            &&level.isUnobstructed(state,pos,CollisionContext.empty());
    }
    /** Resolves even a damaged structure for permission and break checks. */
    public final BlockPos controllerPosition(Level level,BlockPos pos,BlockState state){
        if(!state.is(this)||compact(state))return null;
        BlockPos main=anchor(pos,state);
        return fits(main,state)&&matches(level,main,state,MAIN)?main:null;
    }
    /** Required before production, menu opening and any capability mutation. */
    public final boolean complete(Level level,BlockPos main,BlockState state){
        if(!state.is(this)||!controller(state)||!fits(main,state))return false;
        for(int p=1;p<=PARTS;p++)if(!matches(level,cell(main,state,p),state,p))return false;
        return true;
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext context){
        BlockState main=defaultBlockState().setValue(PART,MAIN)
                .setValue(FACING,context.getHorizontalDirection().getOpposite());
        BlockPos pos=context.getClickedPos();Level level=context.getLevel();
        if(!fits(pos,main)||level.isOutsideBuildHeight(pos)||!level.getWorldBorder().isWithinBounds(pos)
                ||!level.hasChunkAt(pos)||(context.getPlayer()!=null&&!level.mayInteract(context.getPlayer(),pos)))return null;
        for(int p=1;p<=PARTS;p++)if(p!=MAIN&&!free(level,cell(pos,main,p),main.setValue(PART,p),context.getPlayer()))return null;
        return main;
    }
    @Override public void setPlacedBy(Level level,BlockPos pos,BlockState state,LivingEntity placer,ItemStack stack){
        super.setPlacedBy(level,pos,state,placer,stack);
        if(level.isClientSide||!controller(state))return;
        Player player=placer instanceof Player p?p:null;
        boolean valid=fits(pos,state)&&matches(level,pos,state,MAIN);
        for(int p=1;valid&&p<=PARTS;p++)if(p!=MAIN)
            valid=free(level,cell(pos,state,p),state.setValue(PART,p),player);
        var placed=new java.util.ArrayList<Integer>(PARTS-1);
        for(int p=1;valid&&p<=PARTS;p++){
            if(p==MAIN)continue;
            BlockPos target=cell(pos,state,p);
            BlockState part=state.setValue(PART,p);
            if(!matches(level,pos,state,MAIN)||!free(level,target,part,player)){valid=false;break;}
            boolean changed=level.setBlock(target,part,Block.UPDATE_ALL);
            if(matches(level,target,state,p))placed.add(p);
            valid=changed&&matches(level,target,state,p);
        }
        if(valid&&complete(level,pos,state))return;
        // First disable the controller. Removing our own shell must not
        // recursively remove the compact fallback or replace unrelated blocks.
        if(matches(level,pos,state,MAIN))
            level.setBlock(pos,level.getBlockState(pos).setValue(PART,0),Block.UPDATE_ALL);
        for(int p:placed){
            BlockPos target=cell(pos,state,p);
            if(matches(level,target,state,p))level.removeBlock(target,false);
        }
    }
    @Override protected void onRemove(BlockState state,Level level,BlockPos pos,BlockState next,boolean moving){
        if(!level.isClientSide&&!state.is(next.getBlock())&&!compact(state)){
            BlockPos main=anchor(pos,state);
            if(fits(main,state)){
                if(controller(state)){
                    for(int p=1;p<=PARTS;p++){
                        if(p==MAIN)continue;
                        BlockPos target=cell(main,state,p);
                        if(matches(level,target,state,p))level.removeBlock(target,false);
                    }
                }else if(matches(level,main,state,MAIN)){
                    // Only the controller owns the other cells. No satellite
                    // has its own inventory or drops a machine item.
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
