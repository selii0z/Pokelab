package io.github.selii0z.pokelab.incubation;
import io.github.selii0z.pokelab.LabContent;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

public final class IncubatorMenu extends AbstractContainerMenu {
    private final Container machine;
    private final DataSlot energy,boost;
    public IncubatorMenu(int id,Inventory inventory){this(id,inventory,new SimpleContainer(2),DataSlot.standalone(),DataSlot.standalone());}
    public IncubatorMenu(int id,Inventory inventory,Container machine,DataSlot energy,DataSlot boost){
        super(LabContent.INCUBATOR_MENU.get(),id);checkContainerSize(machine,2);this.machine=machine;this.energy=energy;this.boost=boost;machine.startOpen(inventory.player);
        addSlot(new Slot(machine,0,35,31){
            @Override public boolean mayPlace(ItemStack stack){return EggTimer.accepts(stack);}
            @Override public int getMaxStackSize(){return 1;}
        });
        addSlot(new Slot(machine,1,125,31){@Override public boolean mayPlace(ItemStack stack){return stack.is(LabContent.THERMAL_CATALYST.get());}});
        for(int row=0;row<3;row++)for(int col=0;col<9;col++)addSlot(new Slot(inventory,9+row*9+col,8+col*18,100+row*18));
        for(int col=0;col<9;col++)addSlot(new Slot(inventory,col,8+col*18,158));
        addDataSlot(energy);addDataSlot(boost);
    }
    public int energy(){return Math.max(0,Math.min(IncubatorEntity.CAPACITY,energy.get()));}
    public int boost(){return IncubationMath.restoreBoost(boost.get());}
    public int remaining(){return EggTimer.remaining(getSlot(0).getItem());}
    @Override public boolean stillValid(Player p){return machine.stillValid(p);}
    @Override public void removed(Player p){super.removed(p);machine.stopOpen(p);}
    @Override public ItemStack quickMoveStack(Player player,int index){
        if(index<0||index>=slots.size())return ItemStack.EMPTY;
        Slot slot=slots.get(index);if(!slot.hasItem()||!slot.mayPickup(player))return ItemStack.EMPTY;
        ItemStack stack=slot.getItem(),original=stack.copy();
        if(index<2){if(!moveItemStackTo(stack,2,38,true))return ItemStack.EMPTY;}
        else if(EggTimer.accepts(stack)){if(!moveItemStackTo(stack,0,1,false))return ItemStack.EMPTY;}
        else if(stack.is(LabContent.THERMAL_CATALYST.get())){if(!moveItemStackTo(stack,1,2,false))return ItemStack.EMPTY;}
        else return ItemStack.EMPTY;
        if(stack.getCount()==original.getCount())return ItemStack.EMPTY;
        if(stack.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();
        slot.onTake(player,stack);return original;
    }
}
