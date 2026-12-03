package io.github.selii0z.pokelab.energy;
import io.github.selii0z.pokelab.LabContent;
import io.github.selii0z.pokelab.research.Technology;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import java.util.*;
import io.github.selii0z.pokelab.security.MachineAudit;

public final class ControllerMenu extends AbstractContainerMenu{
    private static final int BASE=34,TEXT=48,STRIDE=TEXT+9+LabNames.LIMIT,HISTORY=BASE+MonitorMath.ROWS*STRIDE,NAMES=HISTORY+MonitorHistory.LIMIT*4;
    private final ContainerData data=new SimpleContainerData(NAMES+LabNames.LIMIT);
    private final MonitorHistory history=new MonitorHistory();
    private final Player viewer;private final ServerPlayer server;private final ContainerLevelAccess access;
    private MonitorNetwork.Snapshot snapshot;
    private BlockPos origin=BlockPos.ZERO;
    private long sampled=Long.MIN_VALUE;
    private int page,production=-1,consumption=-1,filter;
    private boolean historyView,bulkView,profileView;
    private int profileIndex;
    private Map<LabEnergyStorage,Boolean> profilePreview=new IdentityHashMap<>();
    private int groupScope;
    private final BulkPlan<LabEnergyStorage> bulk=new BulkPlan<>();
    private LabEnergyStorage selected;
    private final ControlTokens<LabEnergyStorage> tokens=new ControlTokens<>();
    public ControllerMenu(int id,Inventory inv){this(id,inv,null,ContainerLevelAccess.NULL);}
    public ControllerMenu(int id,Inventory inv,ServerPlayer server,ContainerLevelAccess access){
        super(LabContent.CONTROLLER_MENU.get(),id);viewer=inv.player;this.server=server;this.access=access;addDataSlots(data);
        if(server!=null)sample();
    }
    private void put32(int index,int value){data.set(index,value&65535);data.set(index+1,(value>>>16)&65535);}
    private int get32(int index){return (data.get(index)&65535)|((data.get(index+1)&65535)<<16);}
    private void sample(){
        access.execute((level,pos)->{
            origin=pos;long now=level.getGameTime();var next=MonitorNetwork.read(level,pos,server);
            production=consumption=-1;
            if(snapshot!=null&&now>sampled&&snapshot.machines().size()==next.machines().size()&&snapshot.limited()==next.limited()&&snapshot.unloaded()==next.unloaded()&&snapshot.cables()==next.cables()){
                var old=new HashMap<BlockPos,MonitorNetwork.Machine>();for(var machine:snapshot.machines())old.put(machine.pos(),machine);
                long gen=0,use=0;boolean stable=true;
                for(var machine:next.machines()){
                    var previous=old.get(machine.pos());
                    if(previous==null||previous.source()!=machine.source()||machine.generated()<previous.generated()||machine.consumed()<previous.consumed()){stable=false;break;}
                    gen=saturate(gen,machine.generated()-previous.generated());use=saturate(use,machine.consumed()-previous.consumed());
                }
                if(stable){production=MonitorMath.rate10(gen,now-sampled);consumption=MonitorMath.rate10(use,now-sampled);}
            }
            history.add(production,consumption);
            snapshot=next;sampled=now;refresh();
        });
    }
    private static long saturate(long a,long b){return a>Long.MAX_VALUE-b?Long.MAX_VALUE:a+b;}
    private MonitorNetwork.Machine selectedMachine(){return snapshot==null||selected==null?null:snapshot.machines().stream().filter(m->m.source()==selected&&m.secure()!=null).findFirst().orElse(null);}
    private boolean canOperate(MonitorNetwork.Machine m){return m!=null&&m.secure()!=null&&m.secure().security().configures(server)&&m.secure().productionResearch(server);}
    private boolean canManage(MonitorNetwork.Machine m){return m!=null&&m.secure()!=null&&m.secure().security().owner()!=null&&m.secure().security().manages(server);}
    private List<MonitorNetwork.Machine> groupTargets(MonitorNetwork.Snapshot source){
        return source==null?List.of():source.machines().stream().filter(this::canOperate).filter(x->ProductionGroups.matches(groupScope,x.secure().security().productionGroup())).toList();
    }
    private List<LabEnergyStorage> changedTargets(List<MonitorNetwork.Machine> machines,boolean hold){
        return machines.stream().filter(x->x.secure().security().collectiveHeld()!=hold).map(MonitorNetwork.Machine::source).toList();
    }
    private int profileMask(){return ProductionProfiles.mask(profileIndex,GroupNamesData.get(server.serverLevel().getServer()).profile(server.getUUID(),profileIndex));}
    private Map<LabEnergyStorage,Boolean> profileChanges(MonitorNetwork.Snapshot source,int mask){
        Map<LabEnergyStorage,Boolean> result=new IdentityHashMap<>();
        if(source!=null)for(var x:source.machines())if(canOperate(x)){
            var a=x.secure().security();boolean hold=ProductionProfiles.held(mask,a.productionGroup());
            if(a.collectiveHeld()!=hold)result.put(x.source(),hold);
        }
        return result;
    }
    private void cancelPlan(){bulk.cancel();profilePreview.clear();}
    private long now(){return server.serverLevel().getGameTime();}
    private void writeName(int offset,String name){
        for(int i=0;i<LabNames.LIMIT;i++)data.set(offset+i,i<name.length()?name.charAt(i):0);
    }
    private String readName(int offset){
        StringBuilder s=new StringBuilder();for(int i=0;i<LabNames.LIMIT;i++){int c=data.get(offset+i)&65535;if(c==0)break;s.append((char)c);}return s.toString();
    }
    private void refresh(){
        if(snapshot==null)return;var machines=snapshot.machines();
        var visible=machines.stream().filter(machine->filter==0||filter==1&&machine.status()==MonitorNetwork.PAUSED||filter==2&&MonitorMath.low(machine.stored(),machine.capacity())).toList();
        page=Math.max(0,Math.min(MonitorMath.pages(visible.size())-1,page));
        var detail=selectedMachine();if(detail==null)selected=null;
        int permissions=0;if(detail!=null){var s=detail.secure().security();permissions=(canOperate(detail)?1:0)|(canManage(detail)?2:0)|(s.individualHeld()?4:0)|(s.shared()?8:0)|(s.external()?16:0)|(s.collectiveHeld()?32:0);}
        data.set(18,detail==null?0:1);data.set(19,permissions);
        var targets=groupTargets(snapshot);
        int stopped=(int)targets.stream().filter(x->x.secure().security().collectiveHeld()).count();
        var changes=profileView?profileChanges(snapshot,profileMask()):Map.<LabEnergyStorage,Boolean>of();
        if(bulk.ticket()!=0){
            boolean valid=profileView?profilePreview.equals(changes)&&bulk.valid(0,changes.keySet(),now()):bulk.valid(groupScope,changedTargets(targets,bulk.hold()),now());
            if(!valid)cancelPlan();
        }
        data.set(29,profileView?1:0);data.set(30,profileIndex);data.set(31,profileMask());
        data.set(32,(int)changes.values().stream().filter(Boolean::booleanValue).count());data.set(33,changes.size()-data.get(32));
        data.set(20,groupScope);data.set(21,targets.size());data.set(22,stopped);data.set(23,bulkView?1:0);
        data.set(24,bulk.ticket()==0?0:profileView?3:bulk.hold()?1:2);data.set(25,bulk.ticket());data.set(26,bulk.count());
        data.set(27,detail==null?0:detail.secure().security().productionGroup());data.set(28,bulk.exhausted()?1:0);
        int group=detail!=null?detail.secure().security().productionGroup():groupScope;
        writeName(NAMES,GroupNamesData.get(server.serverLevel().getServer()).name(server.getUUID(),group));
        int stored=0,capacity=0,active=0,paused=0,low=0;
        for(var machine:machines){stored+=machine.stored();capacity+=machine.capacity();if(machine.status()==MonitorNetwork.ACTIVE)active++;if(machine.status()==MonitorNetwork.PAUSED)paused++;if(MonitorMath.low(machine.stored(),machine.capacity()))low++;}
        data.set(0,page);data.set(1,machines.size());data.set(2,snapshot.cables());data.set(3,(snapshot.limited()?1:0)|(snapshot.unloaded()?2:0));put32(4,stored);put32(6,capacity);
        put32(8,production);put32(10,consumption);data.set(12,active);data.set(13,paused);data.set(14,low);data.set(15,visible.size());data.set(16,filter);data.set(17,historyView?1:0);
        var samples=history.samples();
        // Negative values mark empty sample positions; no history is transmitted until requested.
        for(int i=0;i<MonitorHistory.LIMIT;i++){
            var s=historyView&&i<samples.size()?samples.get(i):null;
            put32(HISTORY+i*4,s==null?-1:s.production());put32(HISTORY+i*4+2,s==null?-1:s.consumption());
        }
        for(int i=0;i<MonitorMath.ROWS;i++){
            int offset=BASE+i*STRIDE;for(int j=0;j<STRIDE;j++)data.set(offset+j,0);
            int index=page*MonitorMath.ROWS+i;if(historyView||bulkView||detail!=null&&i!=0||detail==null&&index>=visible.size())continue;var m=detail!=null?detail:visible.get(index);
            for(int j=0;j<Math.min(TEXT,m.id().length());j++)data.set(offset+j,m.id().charAt(j));
            put32(offset+TEXT,m.stored());put32(offset+TEXT+2,m.capacity());data.set(offset+TEXT+4,m.status());
            data.set(offset+TEXT+5,m.pos().getX()-origin.getX());data.set(offset+TEXT+6,m.pos().getY()-origin.getY());data.set(offset+TEXT+7,m.pos().getZ()-origin.getZ());
            data.set(offset+TEXT+8,m.secure()!=null?tokens.token(m.source()):0);
            if(m.secure()!=null)writeName(offset+TEXT+9,m.secure().security().label());
        }
    }
    @Override public void broadcastChanges(){if(server!=null){if(!stillValid(server))return;if(server.serverLevel().getGameTime()-sampled>=MonitorMath.PERIOD)sample();}super.broadcastChanges();}
    @Override public boolean clickMenuButton(Player p,int id){
        if(server==null||p!=viewer||!stillValid(p)||p.isSpectator())return false;
        if(id>=BulkPlan.FIRST&&id<=BulkPlan.LAST){
            if(!bulkView)return false;
            if(profileView){
                boolean ok=access.evaluate((level,pos)->{
                    var live=MonitorNetwork.read(level,pos,server);var changes=profileChanges(live,profileMask());
                    if(!profilePreview.equals(changes)){cancelPlan();return false;}
                    if(!bulk.consume(id,0,changes.keySet(),now()))return false;
                    profilePreview.clear();
                    for(var x:live.machines())if(changes.containsKey(x.source())&&level.getBlockEntity(x.pos())!=x.secure())return false;
                    for(var x:live.machines())if(changes.containsKey(x.source())){x.secure().security().setCollectiveHeld(changes.get(x.source()));x.secure().security().record(server,MachineAudit.Kind.PROFILE,profileIndex+":"+(changes.get(x.source())?1:0));level.getBlockEntity(x.pos()).setChanged();}
                    server.sendSystemMessage(net.minecraft.network.chat.Component.translatable("pokelab.control.bulk_done",changes.size()));return true;
                },false);sample();return ok;
            }
            boolean ok=access.evaluate((level,pos)->{
                var live=groupTargets(MonitorNetwork.read(level,pos,server));
                boolean hold=bulk.hold();
                var changed=changedTargets(live,hold);
                if(!bulk.consume(id,groupScope,changed,now()))return false;
                for(var x:live)if(x.secure().security().collectiveHeld()!=hold&&level.getBlockEntity(x.pos())!=x.secure())return false;
                for(var x:live)if(x.secure().security().collectiveHeld()!=hold){
                    x.secure().security().setCollectiveHeld(hold);x.secure().security().record(server,MachineAudit.Kind.COLLECTIVE,hold?"1":"0");level.getBlockEntity(x.pos()).setChanged();
                }
                server.sendSystemMessage(net.minecraft.network.chat.Component.translatable("pokelab.control.bulk_done",changed.size()));return true;
            },false);sample();return ok;
        }
        if(id==11){if(historyView||selected!=null||bulkView)return false;bulkView=true;profileView=false;cancelPlan();sample();return true;}
        if(id==17&&selected!=null&&!bulkView&&!historyView){
            var machine=access.evaluate((level,pos)->MonitorNetwork.read(level,pos,server).machines().stream().filter(x->x.source()==selected&&canManage(x)).findFirst().orElse(null),null);
            if(machine==null){sample();return false;}
            server.openMenu(new net.minecraft.world.SimpleMenuProvider((menuId,inv,player)->new io.github.selii0z.pokelab.security.CollaboratorMenu(menuId,inv,server,access,machine.source(),machine.pos()),net.minecraft.network.chat.Component.translatable("pokelab.members.title")));
            return true;
        }
        if(id==17){if(!bulkView||bulk.ticket()!=0)return false;profileView=!profileView;cancelPlan();sample();return true;}
        if(profileView&&bulkView&&id!=4){
            if(id==18&&bulk.ticket()==0){profileIndex=(profileIndex+1)%ProductionProfiles.COUNT;sample();return true;}
            if(id>=12&&id<=16&&bulk.ticket()==0&&ProductionProfiles.custom(profileIndex)){
                GroupNamesData.get(server.serverLevel().getServer()).toggleProfile(server.getUUID(),profileIndex,id-12);refresh();return true;
            }
            if(id==19&&bulk.ticket()==0){
                boolean armed=access.evaluate((level,pos)->{
                    var changes=profileChanges(MonitorNetwork.read(level,pos,server),profileMask());
                    if(!bulk.arm(0,true,changes.keySet(),now()))return false;
                    profilePreview=new IdentityHashMap<>(changes);return true;
                },false);sample();return armed;
            }
            if(id==15&&bulk.ticket()!=0){cancelPlan();refresh();return true;}
            return false;
        }
        if(id>=12&&id<=15){
            if(!bulkView)return false;
            if(id==12){bulk.cancel();groupScope=ProductionGroups.next(groupScope);sample();return true;}
            if(id==15){bulk.cancel();refresh();return true;}
            if(bulk.ticket()!=0)return false;
            boolean armed=access.evaluate((level,pos)->bulk.arm(groupScope,id==13,changedTargets(groupTargets(MonitorNetwork.read(level,pos,server)),id==13),now()),false);
            sample();return armed;
        }
        if(id==16){
            if(selected==null||historyView||bulkView)return false;
            boolean changed=access.evaluate((level,pos)->{
                var target=MonitorNetwork.read(level,pos,server).machines().stream().filter(x->x.source()==selected&&x.secure()!=null).findFirst().orElse(null);
                if(!canOperate(target)||level.getBlockEntity(target.pos())!=target.secure())return false;
                target.secure().security().cycleProductionGroup();target.secure().security().record(server,MachineAudit.Kind.GROUP,Integer.toString(target.secure().security().productionGroup()));level.getBlockEntity(target.pos()).setChanged();return true;
            },false);sample();return changed;
        }
        if(bulkView&&id!=4)return false;
        if(id>=ControlTokens.FIRST&&id<=ControlTokens.LAST){
            if(historyView||selected!=null)return false;
            var target=tokens.target(id);if(target==null)return false;
            // Revalidate the live network and identity before selecting.
            boolean ok=access.evaluate((level,pos)->MonitorNetwork.read(level,pos,server).machines().stream().anyMatch(x->x.source()==target&&x.secure()!=null),false);
            if(!ok){sample();return false;}selected=target;sample();return true;
        }
        if(id>=5&&id<=10){
            if(selected==null||historyView)return false;
            boolean changed=access.evaluate((level,pos)->{
                var target=MonitorNetwork.read(level,pos,server).machines().stream().filter(x->x.source()==selected&&x.secure()!=null).findFirst().orElse(null);
                if(target==null)return false;
                var be=level.getBlockEntity(target.pos());if(be!=target.secure())return false;
                var s=target.secure().security();
                if(id<=6){if(!canOperate(target))return false;s.setProductionHeld(id==5);s.record(server,MachineAudit.Kind.HOLD,id==5?"1":"0");}
                else {if(!canManage(target))return false;if(id<=8){s.setShared(id==8);s.record(server,MachineAudit.Kind.ACCESS,id==8?"1":"0");}else{s.setExternal(id==10);s.record(server,MachineAudit.Kind.PIPES,id==10?"1":"0");}}
                be.setChanged();return true;
            },false);sample();return changed;
        }
        switch(id){
            case 4->{selected=null;bulkView=false;profileView=false;cancelPlan();}
            case 0,1->{if(historyView||selected!=null)return false;page+=id==0?-1:1;}
            case 2->{if(historyView||selected!=null)return false;filter=(filter+1)%3;page=0;}
            case 3->{if(selected!=null)return false;historyView=!historyView;}
            default->{return false;}
        }
        refresh();return true;
    }
    public boolean profileView(){return data.get(29)!=0;}
    public int profileIndex(){return data.get(30);}
    public int profileMaskValue(){return data.get(31);}
    public int profileStops(){return data.get(32);}
    public int profileResumes(){return data.get(33);}
    public String machineLabel(int row){return readName(offset(row)+TEXT+9);}
    public String groupLabel(){return readName(NAMES);}
    public boolean bulkView(){return data.get(23)!=0;}
    public int groupScope(){return data.get(20);}
    public int groupCount(){return data.get(21);}
    public int groupHeld(){return data.get(22);}
    public int bulkAction(){return data.get(24);}
    public int bulkTicket(){return data.get(25);}
    public int bulkCount(){return data.get(26);}
    public int machineGroup(){return data.get(27);}
    public boolean bulkExhausted(){return data.get(28)!=0;}
    public boolean collectiveHeld(){return (data.get(19)&32)!=0;}
    public boolean detailView(){return data.get(18)!=0;}
    public boolean canOperate(){return (data.get(19)&1)!=0;}
    public boolean canManage(){return (data.get(19)&2)!=0;}
    public boolean held(){return (data.get(19)&4)!=0;}
    public boolean shared(){return (data.get(19)&8)!=0;}
    public boolean pipes(){return (data.get(19)&16)!=0;}
    public int rowToken(int row){return data.get(offset(row)+TEXT+8);}
    public int page(){return data.get(0);}
    public int count(){return data.get(1);}
    public int visibleCount(){return data.get(15);}
    public int filter(){return data.get(16);}
    public boolean historyView(){return data.get(17)!=0;}
    public int historyProduction(int i){return get32(HISTORY+i*4);}
    public int historyConsumption(int i){return get32(HISTORY+i*4+2);}
    public int cables(){return data.get(2);}
    public int flags(){return data.get(3);}
    public int stored(){return get32(4);}
    public int capacity(){return get32(6);}
    public int production(){return get32(8);}
    public int consumption(){return get32(10);}
    public int active(){return data.get(12);}
    public int paused(){return data.get(13);}
    public int low(){return data.get(14);}
    private int offset(int row){return BASE+row*STRIDE;}
    public String name(int row){StringBuilder s=new StringBuilder();for(int i=0;i<TEXT;i++){int c=data.get(offset(row)+i)&65535;if(c==0)break;s.append((char)c);}return s.toString();}
    public int stored(int row){return get32(offset(row)+TEXT);}
    public int capacity(int row){return get32(offset(row)+TEXT+2);}
    public int status(int row){return data.get(offset(row)+TEXT+4);}
    public int dx(int row){return (short)data.get(offset(row)+TEXT+5);}
    public int dy(int row){return (short)data.get(offset(row)+TEXT+6);}
    public int dz(int row){return (short)data.get(offset(row)+TEXT+7);}
    @Override public boolean stillValid(Player p){return server==null||p==viewer&&p.isAlive()&&!p.isSpectator()&&ControllerBlock.allowed(server,Technology.ENGINEERING)&&access.evaluate((level,pos)->level==server.serverLevel()&&level.hasChunkAt(pos)&&level.getBlockState(pos).is(LabContent.CONTROLLER.get())&&p.distanceToSqr(pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5)<=64,false);}
    @Override public ItemStack quickMoveStack(Player p,int i){return ItemStack.EMPTY;}
}
