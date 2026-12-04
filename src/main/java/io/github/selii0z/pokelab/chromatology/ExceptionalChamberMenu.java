package io.github.selii0z.pokelab.chromatology;

import io.github.selii0z.pokelab.LabContent;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

/** Each viewer has independent page and catalogue selection. Server owns mutations. */
public final class ExceptionalChamberMenu extends AbstractContainerMenu {
    public static final int PAGE_SIZE=54, INPUTS=108, OUTPUT=108, MACHINE_SLOTS=109, CAPACITY=5_000_000;
    private final ExceptionalChamberEntity machine;
    private final Player viewer;
    private final SimpleContainer display;
    private final ContainerData data=new SimpleContainerData(17);
    private final ExceptionalConfirmation confirmation=new ExceptionalConfirmation();
    private static final int ARM_START=0,ARM_CANCEL=30,DISMISS=31,POWER_ON=12,POWER_OFF=13;
    private ExceptionalConfirmation.Action armedAction=ExceptionalConfirmation.Action.CANCEL;
    private ExceptionalConfirmation.Selection currentSelection(){
        return new ExceptionalConfirmation.Selection(armedAction,selection(),machine.reservationRevision());
    }
    private void refreshConfirmation(){
        var decision=machine.startDecision(viewer,selection());
        boolean allowed=armedAction==ExceptionalConfirmation.Action.CANCEL?machine.canRecover(viewer):decision==ExceptionalProductionPolicy.Decision.READY&&getCarried().isEmpty();
        if(!allowed||!confirmation.valid(currentSelection(),viewer.level().getGameTime()))confirmation.clear();
        data.set(11,decision.ordinal());
        data.set(12,machine.activeIndex()+1);
        data.set(13,machine.cycleState());
        data.set(14,armedAction==ExceptionalConfirmation.Action.START?1:0);
        data.set(8,machine.canRecover(viewer)?1:0);
        data.set(15,machine.powerEnabled()?1:0);
        data.set(16,machine.canConfigurePower(viewer)?1:0);
        data.set(9,confirmation.token());
        data.set(10,confirmation.remaining(viewer.level().getGameTime()));
    }
    public boolean powerEnabled(){return data.get(15)!=0;}
    public boolean canConfigurePower(){return data.get(16)!=0;}
    public boolean canRecover(){return data.get(8)!=0;}
    public int confirmationToken(){return data.get(9);}
    public int confirmationTicks(){return data.get(10);}
    public ExceptionalChamberMenu(int id,Inventory inventory){this(id,inventory,null);}
    public ExceptionalChamberMenu(int id,Inventory inventory,ExceptionalChamberEntity machine){
        super(LabContent.EXCEPTIONAL_CHAMBER_MENU.get(),id);
        this.machine=machine;viewer=inventory.player;
        display=machine==null?new SimpleContainer(MACHINE_SLOTS):new SimpleContainer(MACHINE_SLOTS){
            @Override public ItemStack getItem(int index){return machine.item(index);}
        };
        addDataSlots(data);
        for(int i=0;i<INPUTS;i++){
            final int index=i;
            int local=i%PAGE_SIZE;
            addSlot(new Slot(display,i,8+(local%9)*18,52+(local/9)*18){
                @Override public boolean isActive(){return index/PAGE_SIZE==page();}
                @Override public boolean mayPlace(ItemStack s){return isActive()&&!locked();}
                @Override public boolean mayPickup(Player p){return isActive()&&!locked();}
            });
        }
        addSlot(new Slot(display,OUTPUT,242,149){
            @Override public boolean mayPlace(ItemStack s){return false;}
            @Override public boolean mayPickup(Player p){return !locked();}
        });
        for(int row=0;row<3;row++)for(int col=0;col<9;col++)
            addSlot(new Slot(inventory,9+row*9+col,8+col*18,172+row*18));
        for(int col=0;col<9;col++)addSlot(new Slot(inventory,col,8+col*18,230));
    }
    public int page(){return Math.max(0,Math.min(1,data.get(0)));}
    public int selection(){return Math.max(0,Math.min(2,data.get(1)));}
    public int energy(){return Math.min(CAPACITY,ExceptionalCycle.fromWords(data.get(2),data.get(3)));}
    public int progress(){return ExceptionalCycle.fromWords(data.get(4),data.get(5));}
    public boolean locked(){return data.get(6)!=0;}
    public boolean researched(){return data.get(7)!=0;}
    public ExceptionalProductionPolicy.Decision decision(){
        var values=ExceptionalProductionPolicy.Decision.values();int n=data.get(11);
        return n>=0&&n<values.length?values[n]:ExceptionalProductionPolicy.Decision.DENIED;
    }
    public boolean productionEnabled(){return decision()==ExceptionalProductionPolicy.Decision.READY;}
    public boolean startArmed(){return confirmationToken()!=0&&data.get(14)==1;}
    public int activeRecipeIndex(){return data.get(12)-1;}
    public int cycleState(){return data.get(13);}
    public ExceptionalRecipeGuide.Summary preview(){
        var counts=new java.util.HashMap<String,Integer>();
        for(int i=0;i<INPUTS;i++){
            // Count both pages, not the player cursor or output.
            ItemStack stack=getSlot(i).getItem();
            if(!stack.isEmpty())counts.merge(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).toString(),stack.getCount(),Integer::sum);
        }
        return ExceptionalRecipeGuide.describe(ExceptionalRecipeGuide.PREVIEW.get(selection()),counts,ExceptionalChamberMenu::registered);
    }
    private static boolean registered(String id){
        var key=net.minecraft.resources.ResourceLocation.tryParse(id);
        return key!=null&&net.minecraft.core.registries.BuiltInRegistries.ITEM.containsKey(key)
            &&net.minecraft.core.registries.BuiltInRegistries.ITEM.get(key)!=net.minecraft.world.item.Items.AIR;
    }
    /** Read-only client preview, never a production decision. */
    public int qualifiedCount(String id){
        int count=0;
        for(int i=0;i<INPUTS;i++){
            ItemStack stack=getSlot(i).getItem();
            if(ExceptionalNativeIngredients.check(id,stack)==ExceptionalIngredientPolicy.Result.ELIGIBLE)
                count+=stack.getCount();
        }
        return count;
    }
    public int occupiedInputs(){
        int n=0;for(int i=0;i<INPUTS;i++)if(getSlot(i).hasItem())n++;return n;
    }
    @Override public boolean stillValid(Player p){return p==viewer&&(machine==null?p.level().isClientSide:machine.canInspect(p));}
    @Override public void broadcastChanges(){
        if(machine!=null){
            if(!stillValid(viewer))return;
            int e=machine.energy(),p=machine.progress();
            data.set(2,ExceptionalCycle.lowWord(e));data.set(3,ExceptionalCycle.highWord(e));
            data.set(4,ExceptionalCycle.lowWord(p));data.set(5,ExceptionalCycle.highWord(p));
            data.set(6,machine.locked()?1:0);
            data.set(7,viewer instanceof net.minecraft.server.level.ServerPlayer server&&machine.productionResearch(server)?1:0);
            refreshConfirmation();
        }
        super.broadcastChanges();
    }
    @Override public boolean clickMenuButton(Player p,int id){
        if(machine==null||!stillValid(p))return false;
        if(id==POWER_ON||id==POWER_OFF){boolean ok=machine.setPower(p,id==POWER_ON);if(ok)confirmation.clear();broadcastChanges();return ok;}
        if(id==10||id==11){confirmation.clear();data.set(0,id-10);broadcastChanges();return true;}
        if(id>=20&&id<=22){confirmation.clear();data.set(1,id-20);broadcastChanges();return true;}
        if(id==DISMISS){confirmation.clear();broadcastChanges();return true;}
        if(id==ARM_CANCEL||id==ARM_START){
            if(confirmation.token()!=0)return false;
            if(id==ARM_CANCEL&&!machine.canRecover(p))return false;
            if(id==ARM_START&&(!getCarried().isEmpty()||machine.startDecision(p,selection())!=ExceptionalProductionPolicy.Decision.READY))return false;
            armedAction=id==ARM_START?ExceptionalConfirmation.Action.START:ExceptionalConfirmation.Action.CANCEL;
            int token=confirmation.arm(currentSelection(),p.level().getGameTime());
            broadcastChanges();return token!=0;
        }
        if(id>=ExceptionalConfirmation.FIRST&&id<=ExceptionalConfirmation.LAST){
            var selection=currentSelection();
            boolean valid=confirmation.consume(id,selection,p.level().getGameTime());
            boolean accepted=valid&&(selection.action()==ExceptionalConfirmation.Action.CANCEL?machine.recover(p,selection.revision()):getCarried().isEmpty()&&machine.startCycle(p,selection.recipe(),selection.revision()));
            broadcastChanges();return accepted;
        }
        // All other actions fail closed.
        return false;
    }
    private boolean writeInput(int slot,ItemStack stack){
        if(machine!=null)return machine.setInput(viewer,slot,stack);
        display.setItem(slot,stack);return true;
    }
    private ItemStack takeOutput(int count){
        if(machine!=null)return machine.takeOutput(viewer,count);
        return display.removeItem(OUTPUT,count);
    }
    @Override public void clicked(int index,int button,ClickType type,Player p){
        if(!stillValid(p))return;
        if(index>=slots.size()||(index<0&&index!=-999))return;
        // Quick move is explicit: never use vanilla moveItemStackTo on detached machine copies.
        if(type==ClickType.QUICK_MOVE){if(index>=0&&button>=0&&button<=1)quickMoveStack(p,index);return;}
        // Drag, double-click and hotbar swaps remain disabled until game tests.
        if(type!=ClickType.PICKUP||button<0||button>1)return;
        if(index==-999||index>=MACHINE_SLOTS){super.clicked(index,button,type,p);return;}
        if(locked()||(machine!=null&&machine.locked())||!getSlot(index).isActive())return;
        ItemStack stored=getSlot(index).getItem().copy(),held=getCarried().copy();
        if(index==OUTPUT){
            if(stored.isEmpty()||(!held.isEmpty()&&!ItemStack.isSameItemSameComponents(stored,held)))return;
            int available=held.isEmpty()?stored.getMaxStackSize():held.getMaxStackSize()-held.getCount();
            int amount=Math.min(available,button==0?stored.getCount():(stored.getCount()+1)/2);
            if(amount<=0)return;
            ItemStack taken=takeOutput(amount);
            if(taken.isEmpty())return;
            if(held.isEmpty())held=taken;else held.grow(taken.getCount());
            setCarried(held);return;
        }
        if(held.isEmpty()){
            if(stored.isEmpty())return;
            ItemStack taken=stored.split(button==0?stored.getCount():(stored.getCount()+1)/2);
            if(writeInput(index,stored))setCarried(taken);
        }else if(stored.isEmpty()||ItemStack.isSameItemSameComponents(held,stored)){
            int capacity=held.getMaxStackSize()-(stored.isEmpty()?0:stored.getCount());
            int amount=Math.min(capacity,button==0?held.getCount():1);
            if(amount<=0)return;
            ItemStack next=stored.isEmpty()?held.copyWithCount(amount):stored.copy();
            if(!stored.isEmpty())next.grow(amount);
            held.shrink(amount);
            if(writeInput(index,next))setCarried(held.isEmpty()?ItemStack.EMPTY:held);
        }else if(button==0&&held.getCount()<=held.getMaxStackSize()){
            if(writeInput(index,held))setCarried(stored);
        }
    }
    @Override public void removed(Player p){confirmation.clear();super.removed(p);}
    private ExceptionalTransfer.Plan transferPlan(ItemStack source,int first,int end,boolean intoMachine){
        var targets=new java.util.ArrayList<ExceptionalTransfer.Target>();
        for(int i=first;i<end;i++){
            Slot slot=getSlot(i);ItemStack existing=slot.getItem();
            // The input range intentionally includes both pages; only the shift-deposit
            // operation may fill hidden slots. No hidden-slot extraction is allowed.
            if(!intoMachine&&!slot.mayPlace(source))continue;
            if(!existing.isEmpty()&&!ItemStack.isSameItemSameComponents(source,existing))continue;
            int limit=Math.min(source.getMaxStackSize(),slot.getMaxStackSize(source));
            targets.add(new ExceptionalTransfer.Target(i,Math.max(0,limit-existing.getCount()),existing.isEmpty()));
        }
        return ExceptionalTransfer.plan(source.getCount(),targets);
    }
    private static ItemStack merged(ItemStack existing,ItemStack source,int count){
        if(existing.isEmpty())return source.copyWithCount(count);
        ItemStack result=existing.copy();result.grow(count);return result;
    }
    @Override public ItemStack quickMoveStack(Player p,int index){
        if(!stillValid(p)||index<0||index>=slots.size()||locked()||(machine!=null&&machine.locked())
                ||!getCarried().isEmpty())return ItemStack.EMPTY;
        Slot origin=getSlot(index);
        if(!origin.isActive()||!origin.mayPickup(p)||!origin.hasItem())return ItemStack.EMPTY;
        ItemStack source=origin.getItem().copy();
        if(index>=MACHINE_SLOTS){
            var plan=transferPlan(source,0,INPUTS,true);
            int moved=0;
            for(var move:plan.moves()){
                ItemStack next=merged(getSlot(move.slot()).getItem(),source,move.count());
                if(!writeInput(move.slot(),next))break;
                moved+=move.count();
            }
            if(moved==0)return ItemStack.EMPTY;
            origin.set(source.copyWithCount(source.getCount()-moved));origin.setChanged();
            return source;
        }
        var plan=transferPlan(source,MACHINE_SLOTS,slots.size(),false);
        if(plan.moved()==0)return ItemStack.EMPTY;
        // Detach from the unique source before giving the exact planned quantity to player slots.
        if(index==OUTPUT){
            ItemStack taken=takeOutput(plan.moved());
            if(taken.getCount()!=plan.moved())return ItemStack.EMPTY;
        }else if(!writeInput(index,source.copyWithCount(source.getCount()-plan.moved())))return ItemStack.EMPTY;
        for(var move:plan.moves()){
            Slot target=getSlot(move.slot());
            target.set(merged(target.getItem(),source,move.count()));target.setChanged();
        }
        return source;
    }
}
