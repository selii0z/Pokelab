package io.github.selii0z.pokelab.incubation;
import io.github.selii0z.pokelab.LabContent;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

public final class IncubatorMenu extends AbstractContainerMenu {
    private final Container machine;
    private final IncubatorTier tier;
    private final DataSlot energyLow,energyHigh,boost,processing;
    private final DataSlot[] timerLow,timerHigh;
    public IncubatorMenu(int id,Inventory inventory){this(id,inventory,IncubatorTier.MK1);}
    public IncubatorMenu(int id,Inventory inventory,IncubatorTier tier){
        this(id,inventory,tier,new SimpleContainer(tier.eggs+1),DataSlot.standalone(),DataSlot.standalone(),DataSlot.standalone());
    }
    private static MenuType<IncubatorMenu> type(IncubatorTier tier){return switch(tier){
        case MK1->LabContent.INCUBATOR_MENU.get();
        case MK2->LabContent.INCUBATOR_2_MENU.get();
        case MK3->LabContent.INCUBATOR_3_MENU.get();
    };}
    public IncubatorMenu(int id,Inventory inventory,IncubatorTier tier,Container machine,DataSlot energyLow,DataSlot energyHigh,DataSlot boost){
        super(type(tier),id);checkContainerSize(machine,tier.eggs+1);
        this.machine=machine;this.tier=tier;this.energyLow=energyLow;this.energyHigh=energyHigh;this.boost=boost;
        machine.startOpen(inventory.player);
        timerLow=new DataSlot[tier.eggs];timerHigh=new DataSlot[tier.eggs];
        processing=machine instanceof IncubatorEntity entity?new DataSlot(){
            public int get(){return entity.runningMask();}
            public void set(int value){}
        }:DataSlot.standalone();
        for(int i=0;i<tier.eggs;i++){
            addSlot(new Slot(machine,tier.eggSlot(i),eggX(i),eggY(i)){
                @Override public boolean mayPlace(ItemStack stack){return EggTimer.accepts(stack);}
                @Override public int getMaxStackSize(){return 1;}
            });
        }
        addSlot(new Slot(machine,1,250,151){@Override public boolean mayPlace(ItemStack stack){return stack.is(LabContent.THERMAL_CATALYST.get());}});
        for(int row=0;row<3;row++)for(int col=0;col<9;col++)addSlot(new Slot(inventory,9+row*9+col,17+col*18,148+row*18));
        for(int col=0;col<9;col++)addSlot(new Slot(inventory,col,17+col*18,205));
        addDataSlot(energyLow);addDataSlot(energyHigh);addDataSlot(boost);addDataSlot(processing);
        // Full signed 32-bit timer for each egg, independent of ItemStack component sync.
        for(int i=0;i<tier.eggs;i++){
            final int slot=tier.eggSlot(i);
            timerLow[i]=machine instanceof IncubatorEntity?new DataSlot(){
                public int get(){return IncubatorTier.lowWord(EggTimer.remaining(machine.getItem(slot)));}
                public void set(int value){}
            }:DataSlot.standalone();
            timerHigh[i]=machine instanceof IncubatorEntity?new DataSlot(){
                public int get(){return IncubatorTier.highWord(EggTimer.remaining(machine.getItem(slot)));}
                public void set(int value){}
            }:DataSlot.standalone();
            if(!(machine instanceof IncubatorEntity)){timerLow[i].set(-1);timerHigh[i].set(-1);}
            addDataSlot(timerLow[i]);addDataSlot(timerHigh[i]);
        }
    }
    public IncubatorTier tier(){return tier;}
    public int eggX(int index){return tier.eggs==1?92:33+(index%3)*59;}
    public int eggY(int index){return tier.eggs<=3?46:27+(index/3)*43;}
    public int energy(){return Math.max(0,Math.min(tier.capacity,IncubatorTier.joinWords(energyLow.get(),energyHigh.get())));}
    public int boost(){return IncubationMath.restoreBoost(boost.get());}
    public int remaining(int index){
        if(index<0||index>=tier.eggs||!getSlot(index).hasItem())return -1;
        return Math.max(-1,IncubatorTier.joinWords(timerLow[index].get(),timerHigh[index].get()));
    }
    public boolean running(int index){return index>=0&&index<tier.eggs&&(processing.get()&(1<<index))!=0;}
    public int catalystCount(){var stack=getSlot(tier.eggs).getItem();return stack.is(LabContent.THERMAL_CATALYST.get())?stack.getCount():0;}
    public long estimatedTicks(int index){return IncubationMath.estimatedTicks(remaining(index),tier.speed,tier.boostSpeed,boost(),catalystCount());}
    @Override public boolean stillValid(Player p){return machine.stillValid(p);}
    @Override public void removed(Player p){super.removed(p);machine.stopOpen(p);}
    @Override public ItemStack quickMoveStack(Player player,int index){
        if(index<0||index>=slots.size())return ItemStack.EMPTY;
        Slot slot=slots.get(index);if(!slot.hasItem()||!slot.mayPickup(player))return ItemStack.EMPTY;
        ItemStack stack=slot.getItem(),original=stack.copy();
        int machineSlots=tier.eggs+1;
        if(index<machineSlots){if(!moveItemStackTo(stack,machineSlots,machineSlots+36,true))return ItemStack.EMPTY;}
        else if(EggTimer.accepts(stack)){if(!moveItemStackTo(stack,0,tier.eggs,false))return ItemStack.EMPTY;}
        else if(stack.is(LabContent.THERMAL_CATALYST.get())){if(!moveItemStackTo(stack,tier.eggs,machineSlots,false))return ItemStack.EMPTY;}
        else return ItemStack.EMPTY;
        if(stack.getCount()==original.getCount())return ItemStack.EMPTY;
        if(stack.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();
        slot.onTake(player,stack);return original;
    }
}
