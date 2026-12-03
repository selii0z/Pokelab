package io.github.selii0z.pokelab.automation;
import net.minecraft.core.Direction;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.IItemHandler;

/** Live, sided capability. No references to mutable internal stacks are exposed. */
public final class AutomationPort implements IItemHandler {
    private final BlockEntity owner;
    private final WorldlyContainer inventory;
    private final Direction side;
    private final int output;
    public AutomationPort(BlockEntity owner,WorldlyContainer inventory,Direction side,int output){
        this.owner=owner;this.inventory=inventory;this.side=side;this.output=output;
    }
    private boolean live(){
        var level=owner.getLevel();
        return side!=null&&level!=null&&!level.isClientSide&&!owner.isRemoved()&&level.hasChunkAt(owner.getBlockPos())&&level.getBlockEntity(owner.getBlockPos())==owner;
    }
    // Slot numbering never changes when a cached capability's face is reconfigured.
    @Override public int getSlots(){return output+1;}
    private int actual(int slot){return slot<0||slot>=getSlots()?-1:slot;}
    private boolean exposed(int slot){for(int i:inventory.getSlotsForFace(side))if(i==slot)return true;return false;}
    @Override public ItemStack getStackInSlot(int slot){
        int i=actual(slot);return i<0||!live()||!exposed(i)?ItemStack.EMPTY:inventory.getItem(i).copy();
    }
    @Override public int getSlotLimit(int slot){return actual(slot)<0?0:inventory.getMaxStackSize();}
    @Override public boolean isItemValid(int slot,ItemStack stack){
        int i=actual(slot);return i>=0&&i!=output&&!stack.isEmpty()&&live()&&exposed(i)&&inventory.canPlaceItem(i,stack);
    }
    @Override public ItemStack insertItem(int slot,ItemStack stack,boolean simulate){
        int i=actual(slot);
        if(i<0||i==output||stack.isEmpty()||!live()||!exposed(i)||!inventory.canPlaceItemThroughFace(i,stack,side))return stack;
        ItemStack old=inventory.getItem(i);
        int limit=Math.min(getSlotLimit(slot),stack.getMaxStackSize());
        int n=AutomationRules.accepted(old.getCount(),limit,stack.getCount(),old.isEmpty()||ItemStack.isSameItemSameComponents(old,stack));
        if(n==0)return stack;
        if(!simulate)inventory.setItem(i,stack.copyWithCount(old.getCount()+n));
        return n==stack.getCount()?ItemStack.EMPTY:stack.copyWithCount(stack.getCount()-n);
    }
    @Override public ItemStack extractItem(int slot,int amount,boolean simulate){
        int i=actual(slot);
        if(i<0||i!=output||amount<=0||!live()||!exposed(i))return ItemStack.EMPTY;
        ItemStack old=inventory.getItem(i);
        if(old.isEmpty()||!inventory.canTakeItemThroughFace(i,old,side))return ItemStack.EMPTY;
        int n=Math.min(Math.min(amount,old.getCount()),old.getMaxStackSize());
        return simulate?old.copyWithCount(n):inventory.removeItem(i,n);
    }
}
