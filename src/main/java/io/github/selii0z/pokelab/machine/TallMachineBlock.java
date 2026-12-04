package io.github.selii0z.pokelab.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;

/**
 * Two-cell vertical shell. Only LOWER (or legacy COMPACT) owns a block entity.
 * A normal break drops the item from the broken cell; its partner is removed
 * without block loot. The lower block's existing onRemove owns content drops.
 */
public abstract class TallMachineBlock extends OrientedEntityBlock {
    public static final EnumProperty<MachineSection> SECTION=EnumProperty.create("section",MachineSection.class);
    protected TallMachineBlock(Properties properties){
        super(properties);
        registerDefaultState(defaultBlockState().setValue(SECTION,MachineSection.COMPACT));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder){
        super.createBlockStateDefinition(builder);builder.add(SECTION);
    }
    protected final boolean upper(BlockState state){return state.getValue(SECTION)==MachineSection.UPPER;}
    /** Defaults to a vertical pair; horizontal instruments override these geometry hooks. */
    protected BlockState placementState(BlockPlaceContext context){return super.getStateForPlacement(context);}
    protected BlockPos pairedPosition(BlockPos pos,BlockState state){
        return upper(state)?pos.below():pos.above();
    }
    protected boolean sameOrientation(BlockState first,BlockState second){return first.getValue(FACING)==second.getValue(FACING);}
    protected boolean footprintAllowed(BlockPos anchor,BlockPos other){return true;}
    private boolean space(Level level,BlockPos pos,BlockState upperState){
        return !level.isOutsideBuildHeight(pos)&&level.getWorldBorder().isWithinBounds(pos)
            &&level.hasChunkAt(pos)&&level.isEmptyBlock(pos)
            &&level.isUnobstructed(upperState,pos,CollisionContext.empty());
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext context){
        BlockState lower=placementState(context).setValue(SECTION,MachineSection.LOWER);
        BlockPos anchor=context.getClickedPos(),other=pairedPosition(anchor,lower);
        return footprintAllowed(anchor,other)&&space(context.getLevel(),other,lower.setValue(SECTION,MachineSection.UPPER))?lower:null;
    }
    @Override public void setPlacedBy(Level level,BlockPos pos,BlockState state,LivingEntity placer,ItemStack stack){
        super.setPlacedBy(level,pos,state,placer,stack);
        if(level.isClientSide||state.getValue(SECTION)!=MachineSection.LOWER)return;
        BlockState top=state.setValue(SECTION,MachineSection.UPPER);
        BlockPos above=pairedPosition(pos,state);
        // Recheck after the lower placement (other mods may have changed the world).
        if(!footprintAllowed(pos,above)||!space(level,above,top)||!level.setBlock(above,top,Block.UPDATE_ALL)){
            if(level.getBlockState(pos).is(this))level.setBlock(pos,state.setValue(SECTION,MachineSection.COMPACT),Block.UPDATE_ALL);
        }
    }
    protected final BlockPos machinePosition(Level level,BlockPos pos,BlockState state){
        MachineSection section=state.getValue(SECTION);
        if(section!=MachineSection.UPPER)return pos;
        BlockPos below=pairedPosition(pos,state);
        if(!level.hasChunkAt(below))return null;
        BlockState lower=level.getBlockState(below);
        return lower.is(this)&&lower.getValue(SECTION)==MachineSection.LOWER&&sameOrientation(state,lower)?below:null;
    }
    @Override protected void onRemove(BlockState state,Level level,BlockPos pos,BlockState next,boolean moving){
        if(!level.isClientSide&&!state.is(next.getBlock())){
            MachineSection section=state.getValue(SECTION);
            if(section!=MachineSection.COMPACT){
                BlockPos other=pairedPosition(pos,state);
                MachineSection expected=section==MachineSection.UPPER?MachineSection.LOWER:MachineSection.UPPER;
                if(level.hasChunkAt(other)){
                    BlockState partner=level.getBlockState(other);
                    if(partner.is(this)&&partner.getValue(SECTION)==expected&&sameOrientation(state,partner)){
                        // onRemove sees the replacement at pos, so partner removal cannot recurse back.
                        level.removeBlock(other,false);
                    }
                }
            }
        }
        super.onRemove(state,level,pos,next,moving);
    }
}
