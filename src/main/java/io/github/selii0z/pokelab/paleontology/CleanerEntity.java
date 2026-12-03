package io.github.selii0z.pokelab.paleontology;
import io.github.selii0z.pokelab.LabContent;
import io.github.selii0z.pokelab.security.*;
import io.github.selii0z.pokelab.automation.AutomationConfig;
import io.github.selii0z.pokelab.energy.LabEnergyStorage;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import java.util.*;

public final class CleanerEntity extends BlockEntity implements WorldlyContainer,MenuProvider,SecuredMachine {
    private final MachineAccess security=new MachineAccess();
    @Override public MachineAccess security(){return security;}
    @Override public boolean productionResearch(net.minecraft.server.level.ServerPlayer player){return CleanerBlock.allowed(player);}
    private final NonNullList<ItemStack> items=NonNullList.withSize(2,ItemStack.EMPTY);
    private final LabEnergyStorage energy=new LabEnergyStorage(CleaningRules.CAPACITY,80,0,this::setChanged);
    private int progress;
    private boolean running,powered,automatic;
    private final AutomationConfig configuration=new AutomationConfig();
    private int recipeFilter;
    private ItemStack snapshot=ItemStack.EMPTY;
    public CleanerEntity(BlockPos pos,BlockState state){super(LabContent.CLEANER_ENTITY.get(),pos,state);}
    public static boolean accepts(ItemStack stack){return !stack.isEmpty()&&(stack.is(LabContent.RAW_SEDIMENT.get())||stack.is(LabContent.RAW_DEEP_SEDIMENT.get()));}
    public int recipeFilter(){return recipeFilter;}
    public void cycleRecipeFilter(){recipeFilter=io.github.selii0z.pokelab.automation.RecipeFilter.next(recipeFilter,2);setChanged();}
    private boolean filtered(int slot,ItemStack stack){
        if(slot!=0)return false;
        int recipe=stack.is(LabContent.RAW_SEDIMENT.get())?1:stack.is(LabContent.RAW_DEEP_SEDIMENT.get())?2:0;
        return io.github.selii0z.pokelab.automation.RecipeFilter.allows(recipeFilter,recipe);
    }
    private boolean autoRecipeAllowed(){return filtered(0,items.get(0));}
    public int faceMask(){return configuration.faces();}
    public int redstoneMode(){return configuration.redstone();}
    public void cycleFace(int index){configuration.cycle(index);setChanged();}
    public void cycleRedstone(){configuration.cycleRedstone();setChanged();}
    public boolean signalPermits(){return level!=null&&configuration.permits(level.hasNeighborSignal(worldPosition));}
    public boolean automatic(){return automatic;}
    public void toggleAutomatic(){automatic=!automatic;setChanged();}
    private boolean automationLive(){return level!=null&&!level.isClientSide&&!isRemoved()&&level.hasChunkAt(worldPosition)&&level.getBlockEntity(worldPosition)==this;}
    public net.neoforged.neoforge.items.IItemHandler itemPort(Direction side){return side==null?null:new io.github.selii0z.pokelab.automation.AutomationPort(this,this,side,1);}
    @Override public int[] getSlotsForFace(Direction side){
        return side==null||!security.external()?new int[0]:configuration.slots(automatic,side.ordinal(),1);
    }
    @Override public boolean canPlaceItemThroughFace(int slot,ItemStack stack,Direction side){
        return side!=null&&security.external()&&automationLive()&&configuration.role(side.ordinal())==AutomationConfig.INPUT&&io.github.selii0z.pokelab.automation.AutomationRules.input(automatic,running,false,slot,1)&&canPlaceItem(slot,stack)&&filtered(slot,stack);
    }
    @Override public boolean canTakeItemThroughFace(int slot,ItemStack stack,Direction side){
        return side!=null&&security.external()&&automationLive()&&configuration.role(side.ordinal())==AutomationConfig.OUTPUT&&io.github.selii0z.pokelab.automation.AutomationRules.output(automatic,true,slot,1);
    }
    public LabEnergyStorage energy(){return energy;}
    public int progress(){return progress;}
    public int status(){return running?(powered?1:2):0;}
    private boolean ready(){return accepts(items.get(0))&&items.get(1).isEmpty();}
    private void reset(){running=powered=false;progress=0;snapshot=ItemStack.EMPTY;setChanged();}
    public boolean start(){
        if(security.productionHeld())return false;
        if(running||!ready())return false;
        snapshot=items.get(0).copy();running=true;progress=0;setChanged();return true;
    }
    private static ItemStack output(Level level,boolean deep){
        return switch(CleaningRules.choose(deep,level.random.nextInt(1000))){
            case BIOMATERIAL->new ItemStack(LabContent.PRESERVED_BIOMATERIAL.get());
            case FRAGMENT->new ItemStack(LabContent.ANCIENT_FRAGMENT.get());
            case FOSSIL->{
                List<Item> available=new ArrayList<>();
                for(String path:CleaningRules.FOSSILS){
                    Item item=BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("cobblemon",path));
                    if(item!=Items.AIR&&FossilReport.accepts(new ItemStack(item)))available.add(item);
                }
                yield available.isEmpty()?new ItemStack(LabContent.ANCIENT_FRAGMENT.get()):new ItemStack(available.get(level.random.nextInt(available.size())));
            }
        };
    }
    public static void tick(Level level,BlockPos pos,BlockState state,CleanerEntity machine){
        if(level.isClientSide)return;
        if(io.github.selii0z.pokelab.automation.AutomationRules.shouldStart(machine.automatic,machine.running,level.getGameTime())&&machine.signalPermits()&&machine.autoRecipeAllowed())machine.start();
        if(machine.running&&(!machine.ready()||!ItemStack.matches(machine.items.get(0),machine.snapshot)))machine.reset();
        machine.powered=machine.running&&machine.energy.consume(CleaningRules.COST);
        if(machine.powered){
            if(machine.progress==0)io.github.selii0z.pokelab.sound.LabSounds.start(level,pos,0.8f);
            machine.progress=CleaningRules.advance(machine.progress,true);machine.setChanged();
            if(machine.progress>=CleaningRules.TICKS){
                // Exactly one draw, after all powered ticks. No preview, no input returned after output.
                if(machine.ready()&&ItemStack.matches(machine.items.get(0),machine.snapshot)){
                    ItemStack result=output(level,machine.items.get(0).is(LabContent.RAW_DEEP_SEDIMENT.get()));
                    machine.items.get(0).shrink(1);machine.items.set(1,result);
                io.github.selii0z.pokelab.sound.LabSounds.complete(level,pos,0.8f);
                }
                machine.reset();
            }
        }
        io.github.selii0z.pokelab.sound.LabSounds.ambient(level,pos,machine.powered,io.github.selii0z.pokelab.sound.LabSounds.CLEANER,0.8f);
        if(state.getValue(CleanerBlock.ACTIVE)!=machine.powered)level.setBlock(pos,state.setValue(CleanerBlock.ACTIVE,machine.powered),3);
    }
    @Override public int getContainerSize(){return items.size();}
    @Override public boolean isEmpty(){return items.stream().allMatch(ItemStack::isEmpty);}
    @Override public ItemStack getItem(int i){return items.get(i);}
    @Override public ItemStack removeItem(int i,int amount){ItemStack out=ContainerHelper.removeItem(items,i,amount);if(!out.isEmpty()){if(i==0)reset();else setChanged();}return out;}
    @Override public ItemStack removeItemNoUpdate(int i){ItemStack out=ContainerHelper.takeItem(items,i);if(!out.isEmpty()){if(i==0)reset();else setChanged();}return out;}
    @Override public void setItem(int i,ItemStack stack){if(i==0&&!ItemStack.matches(items.get(i),stack))reset();items.set(i,stack);stack.limitSize(Math.min(getMaxStackSize(),stack.getMaxStackSize()));setChanged();}
    @Override public boolean canPlaceItem(int i,ItemStack stack){return i==0&&accepts(stack);}
    @Override public boolean stillValid(Player p){return Container.stillValidBlockEntity(this,p)&&(p.level().isClientSide||security.accesses(p));}
    @Override public void clearContent(){items.clear();reset();}
    @Override public Component getDisplayName(){return Component.translatable("block.pokelab.sediment_cleaner");}
    @Override public AbstractContainerMenu createMenu(int id,Inventory inv,Player player){return new CleanerMenu(id,inv,this);}
    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider lookup){super.saveAdditional(tag,lookup);security.save(tag);ContainerHelper.saveAllItems(tag,items,lookup);tag.putInt("energy",energy.getEnergyStored());tag.putBoolean("automatic",automatic);tag.putInt("automationFaces",configuration.faces());tag.putInt("automationRedstone",configuration.redstone());tag.putInt("recipeFilter",recipeFilter);var savedInputs=NonNullList.withSize(1,ItemStack.EMPTY);savedInputs.set(0,snapshot);io.github.selii0z.pokelab.machine.SavedCycle.save(tag,lookup,running,progress,savedInputs);}
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider lookup){super.loadAdditional(tag,lookup);security.load(tag);items.clear();ContainerHelper.loadAllItems(tag,items,lookup);energy.restore(tag.getInt("energy"));automatic=tag.getBoolean("automatic");configuration.restore(tag.contains("automationFaces")?tag.getInt("automationFaces"):AutomationConfig.DEFAULT_FACES,tag.getInt("automationRedstone"));recipeFilter=io.github.selii0z.pokelab.automation.RecipeFilter.restore(tag.getInt("recipeFilter"),2);reset();var savedInputs=NonNullList.withSize(1,ItemStack.EMPTY);int restored=io.github.selii0z.pokelab.machine.SavedCycle.restore(tag,lookup,CleaningRules.TICKS,ready(),items,savedInputs);if(restored>=0){running=true;progress=restored;snapshot=savedInputs.get(0);}}
}
