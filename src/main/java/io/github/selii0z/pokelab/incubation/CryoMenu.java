package io.github.selii0z.pokelab.incubation;
import io.github.selii0z.pokelab.LabContent;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

public final class CryoMenu extends AbstractContainerMenu {
    private final Container machine;
    private final DataSlot[] timerLow=new DataSlot[EmbryoReport.STORAGE_SLOTS],timerHigh=new DataSlot[EmbryoReport.STORAGE_SLOTS];
    private static final int SIZE=EmbryoReport.STORAGE_SLOTS;
    public CryoMenu(int id,Inventory inventory){this(id,inventory,new SimpleContainer(SIZE));}
    public CryoMenu(int id,Inventory inventory,Container machine){
        super(LabContent.CRYO_MENU.get(),id);checkContainerSize(machine,SIZE);this.machine=machine;machine.startOpen(inventory.player);
        for(int i=0;i<SIZE;i++)addSlot(new Slot(machine,i,12+(i%9)*18,45+(i/9)*18){
            @Override public boolean mayPlace(ItemStack stack){return EggTimer.accepts(stack);}
            @Override public int getMaxStackSize(){return 1;}
        });
        for(int i=0;i<SIZE;i++){
            final int slot=i;
            timerLow[i]=machine instanceof CryoEntity?new DataSlot(){
                public int get(){return IncubatorTier.lowWord(EggTimer.remaining(machine.getItem(slot)));}
                public void set(int value){}
            }:DataSlot.standalone();
            timerHigh[i]=machine instanceof CryoEntity?new DataSlot(){
                public int get(){return IncubatorTier.highWord(EggTimer.remaining(machine.getItem(slot)));}
                public void set(int value){}
            }:DataSlot.standalone();
            if(!(machine instanceof CryoEntity)){timerLow[i].set(-1);timerHigh[i].set(-1);}
            addDataSlot(timerLow[i]);addDataSlot(timerHigh[i]);
        }
        for(int r=0;r<3;r++)for(int c=0;c<9;c++)addSlot(new Slot(inventory,9+r*9+c,12+c*18,126+r*18));
        for(int c=0;c<9;c++)addSlot(new Slot(inventory,c,12+c*18,184));
    }
    public int remaining(int index){
        if(!EmbryoReport.validSlot(index)||!getSlot(index).hasItem())return -1;
        return Math.max(-1,IncubatorTier.joinWords(timerLow[index].get(),timerHigh[index].get()));
    }
    public int nextOccupied(int start,int step){
        for(int i=1;i<=SIZE;i++){int slot=Math.floorMod(start+step*i,SIZE);if(getSlot(slot).hasItem())return slot;}
        return -1;
    }
    public int occupied(){int count=0;for(int i=0;i<SIZE;i++)if(getSlot(i).hasItem())count++;return count;}
    public int ready(){int count=0;for(int i=0;i<SIZE;i++)if(remaining(i)==0)count++;return count;}
    @Override public boolean stillValid(Player p){return machine.stillValid(p);}
    @Override public void removed(Player p){super.removed(p);machine.stopOpen(p);}
    @Override public ItemStack quickMoveStack(Player player,int index){
        if(index<0||index>=slots.size())return ItemStack.EMPTY;
        Slot slot=slots.get(index);if(!slot.hasItem()||!slot.mayPickup(player))return ItemStack.EMPTY;
        ItemStack stack=slot.getItem(),original=stack.copy();
        if(index<SIZE){if(!moveItemStackTo(stack,SIZE,SIZE+36,true))return ItemStack.EMPTY;}
        else if(!EggTimer.accepts(stack)||!moveItemStackTo(stack,0,SIZE,false))return ItemStack.EMPTY;
        if(stack.getCount()==original.getCount())return ItemStack.EMPTY;
        if(stack.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();
        slot.onTake(player,stack);return original;
    }
}
