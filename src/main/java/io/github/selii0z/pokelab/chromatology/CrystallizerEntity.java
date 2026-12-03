package io.github.selii0z.pokelab.chromatology;
import io.github.selii0z.pokelab.LabContent;
import io.github.selii0z.pokelab.security.*;
import io.github.selii0z.pokelab.automation.AutomationConfig;
import io.github.selii0z.pokelab.energy.LabEnergyStorage;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import io.github.selii0z.pokelab.chromatology.CrystallizationRules.Recipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class CrystallizerEntity extends BlockEntity implements WorldlyContainer,MenuProvider,SecuredMachine {
    private final MachineAccess security=new MachineAccess();
    @Override public MachineAccess security(){return security;}
    @Override public boolean productionResearch(net.minecraft.server.level.ServerPlayer player){return CrystallizerBlock.allowed(player);}
    private final NonNullList<ItemStack> items=NonNullList.withSize(4,ItemStack.EMPTY),snapshot=NonNullList.withSize(3,ItemStack.EMPTY);
    private final LabEnergyStorage energy=new LabEnergyStorage(CrystallizationRules.CAPACITY,160,0,this::setChanged);
    private int progress;
    private boolean running,powered,automatic;
    private final AutomationConfig configuration=new AutomationConfig();
    private int recipeFilter;
    private Recipe activeRecipe;
    public CrystallizerEntity(BlockPos pos,BlockState state){super(LabContent.CRYSTALLIZER_ENTITY.get(),pos,state);}
    public static boolean accepts(int slot,ItemStack stack){
        if(stack.isEmpty())return false;
        return switch(slot){case 0->recipe(stack)!=null;case 1->stack.is(LabContent.SAMPLE.get());case 2->stack.is(Items.AMETHYST_SHARD)||stack.is(Items.ECHO_SHARD)||stack.is(LabContent.GENETIC_REAGENT.get());default->false;};
    }
    public static Recipe recipe(ItemStack primary){
        return primary.is(LabContent.RAW_CHROMATIC_ESSENCE.get())?Recipe.PURIFY:primary.is(LabContent.PURIFIED_CHROMATIC_ESSENCE.get())?Recipe.CRYSTALLIZE:primary.is(LabContent.CHROMATIC_CRYSTAL.get())?Recipe.STABILIZE:null;
    }
    public static boolean matchesReagent(Recipe recipe,ItemStack stack){
        return recipe!=null&&switch(recipe){case PURIFY->stack.is(Items.AMETHYST_SHARD);case CRYSTALLIZE->stack.is(Items.ECHO_SHARD);case STABILIZE->stack.is(LabContent.GENETIC_REAGENT.get());};
    }
    public int recipeFilter(){return recipeFilter;}
    public void cycleRecipeFilter(){recipeFilter=io.github.selii0z.pokelab.automation.RecipeFilter.next(recipeFilter,3);setChanged();}
    private boolean filtered(int slot,ItemStack stack){
        if(recipeFilter==0)return true;
        Recipe selected=Recipe.values()[recipeFilter-1];
        return switch(slot){case 0->recipe(stack)==selected;case 1->true;case 2->matchesReagent(selected,stack);default->false;};
    }
    private boolean autoRecipeAllowed(){Recipe selected=recipe(items.get(0));return selected!=null&&io.github.selii0z.pokelab.automation.RecipeFilter.allows(recipeFilter,selected.ordinal()+1);}
    public int faceMask(){return configuration.faces();}
    public int redstoneMode(){return configuration.redstone();}
    public void cycleFace(int index){configuration.cycle(index);setChanged();}
    public void cycleRedstone(){configuration.cycleRedstone();setChanged();}
    public boolean signalPermits(){return level!=null&&configuration.permits(level.hasNeighborSignal(worldPosition));}
    public boolean automatic(){return automatic;}
    public void toggleAutomatic(){automatic=!automatic;setChanged();}
    private boolean automationLive(){return level!=null&&!level.isClientSide&&!isRemoved()&&level.hasChunkAt(worldPosition)&&level.getBlockEntity(worldPosition)==this;}
    public net.neoforged.neoforge.items.IItemHandler itemPort(Direction side){return side==null?null:new io.github.selii0z.pokelab.automation.AutomationPort(this,this,side,3);}
    @Override public int[] getSlotsForFace(Direction side){
        return side==null||!security.external()?new int[0]:configuration.slots(automatic,side.ordinal(),3);
    }
    @Override public boolean canPlaceItemThroughFace(int slot,ItemStack stack,Direction side){
        return side!=null&&security.external()&&automationLive()&&configuration.role(side.ordinal())==AutomationConfig.INPUT&&io.github.selii0z.pokelab.automation.AutomationRules.input(automatic,running,false,slot,3)&&canPlaceItem(slot,stack)&&filtered(slot,stack);
    }
    @Override public boolean canTakeItemThroughFace(int slot,ItemStack stack,Direction side){
        return side!=null&&security.external()&&automationLive()&&configuration.role(side.ordinal())==AutomationConfig.OUTPUT&&io.github.selii0z.pokelab.automation.AutomationRules.output(automatic,true,slot,3);
    }
    public LabEnergyStorage energy(){return energy;}
    public int progress(){return progress;}
    public int status(){return running?(powered?1:2):0;}
    private int count(int slot){return accepts(slot,items.get(slot))?items.get(slot).getCount():0;}
    private boolean ready(Recipe recipe){return recipe!=null&&recipe==recipe(items.get(0))&&recipe.ready(count(0),count(1),count(2),matchesReagent(recipe,items.get(2)),items.get(3).isEmpty());}
    private boolean unchanged(){for(int i=0;i<3;i++)if(!ItemStack.matches(items.get(i),snapshot.get(i)))return false;return true;}
    private void reset(){running=powered=false;progress=0;activeRecipe=null;snapshot.clear();setChanged();}
    public boolean start(){
        if(security.productionHeld())return false;
        Recipe recipe=recipe(items.get(0));if(running||!ready(recipe))return false;
        activeRecipe=recipe;
        for(int i=0;i<3;i++)snapshot.set(i,items.get(i).copy());running=true;progress=0;setChanged();return true;
    }
    public static void tick(Level level,BlockPos pos,BlockState state,CrystallizerEntity machine){
        if(level.isClientSide)return;
        if(io.github.selii0z.pokelab.automation.AutomationRules.shouldStart(machine.automatic,machine.running,level.getGameTime())&&machine.signalPermits()&&machine.autoRecipeAllowed())machine.start();
        if(machine.running&&(!machine.ready(machine.activeRecipe)||!machine.unchanged()))machine.reset();
        machine.powered=machine.running&&machine.activeRecipe!=null&&machine.energy.consume(machine.activeRecipe.cost);
        if(machine.powered){
            if(machine.progress==0)io.github.selii0z.pokelab.sound.LabSounds.start(level,pos,1.3f);
            machine.progress=machine.activeRecipe.advance(machine.progress,true);machine.setChanged();
            if(machine.progress>=machine.activeRecipe.ticks){
                if(machine.ready(machine.activeRecipe)&&machine.unchanged()){
                    for(int i=0;i<3;i++)machine.items.get(i).shrink(machine.activeRecipe.required(i));
                    machine.items.set(3,new ItemStack(switch(machine.activeRecipe){case PURIFY->LabContent.PURIFIED_CHROMATIC_ESSENCE.get();case CRYSTALLIZE->LabContent.CHROMATIC_CRYSTAL.get();case STABILIZE->LabContent.CHROMATIC_REAGENT.get();}));
                io.github.selii0z.pokelab.sound.LabSounds.complete(level,pos,1.3f);
                }
                machine.reset();
            }
        }
        io.github.selii0z.pokelab.sound.LabSounds.ambient(level,pos,machine.powered,io.github.selii0z.pokelab.sound.LabSounds.CRYSTALLIZER,1.3f);
        BlockState appearance=state.setValue(CrystallizerBlock.ACTIVE,machine.powered);
        if(!appearance.equals(state))level.setBlock(pos,appearance,3);
        if(state.getBlock() instanceof CrystallizerBlock block)block.updateHead(level,pos,appearance,CrystallizerBlock.ACTIVE);
    }
    @Override public int getContainerSize(){return items.size();}
    @Override public boolean isEmpty(){return items.stream().allMatch(ItemStack::isEmpty);}
    @Override public ItemStack getItem(int i){return items.get(i);}
    @Override public ItemStack removeItem(int i,int amount){ItemStack out=ContainerHelper.removeItem(items,i,amount);if(!out.isEmpty()){if(i<3)reset();else setChanged();}return out;}
    @Override public ItemStack removeItemNoUpdate(int i){ItemStack out=ContainerHelper.takeItem(items,i);if(!out.isEmpty()){if(i<3)reset();else setChanged();}return out;}
    @Override public void setItem(int i,ItemStack stack){if(i<3&&!ItemStack.matches(items.get(i),stack))reset();items.set(i,stack);stack.limitSize(Math.min(getMaxStackSize(),stack.getMaxStackSize()));setChanged();}
    @Override public boolean canPlaceItem(int i,ItemStack stack){return accepts(i,stack);}
    @Override public boolean stillValid(Player p){return Container.stillValidBlockEntity(this,p)&&(p.level().isClientSide||security.accesses(p));}
    @Override public void clearContent(){items.clear();reset();}
    @Override public Component getDisplayName(){return Component.translatable("block.pokelab.chromatic_crystallizer");}
    @Override public AbstractContainerMenu createMenu(int id,Inventory inv,Player player){return new CrystallizerMenu(id,inv,this);}
    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider lookup){super.saveAdditional(tag,lookup);security.save(tag);ContainerHelper.saveAllItems(tag,items,lookup);tag.putInt("energy",energy.getEnergyStored());tag.putBoolean("automatic",automatic);tag.putInt("automationFaces",configuration.faces());tag.putInt("automationRedstone",configuration.redstone());tag.putInt("recipeFilter",recipeFilter);io.github.selii0z.pokelab.machine.SavedCycle.save(tag,lookup,running,progress,snapshot);}
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider lookup){super.loadAdditional(tag,lookup);security.load(tag);items.clear();ContainerHelper.loadAllItems(tag,items,lookup);energy.restore(tag.getInt("energy"));automatic=tag.getBoolean("automatic");configuration.restore(tag.contains("automationFaces")?tag.getInt("automationFaces"):AutomationConfig.DEFAULT_FACES,tag.getInt("automationRedstone"));recipeFilter=io.github.selii0z.pokelab.automation.RecipeFilter.restore(tag.getInt("recipeFilter"),3);reset();Recipe selected=recipe(items.get(0));int restored=io.github.selii0z.pokelab.machine.SavedCycle.restore(tag,lookup,selected==null?0:selected.ticks,ready(selected),items,snapshot);if(restored>=0){running=true;progress=restored;activeRecipe=selected;}}
}
