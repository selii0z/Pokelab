package io.github.selii0z.pokelab.energy;
import io.github.selii0z.pokelab.LabContent;
import io.github.selii0z.pokelab.research.Technology;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import java.util.*;

public final class ControllerMenu extends AbstractContainerMenu{
    private static final int BASE=18,TEXT=48,STRIDE=TEXT+9,HISTORY=BASE+MonitorMath.ROWS*STRIDE;
    private final ContainerData data=new SimpleContainerData(HISTORY+MonitorHistory.LIMIT*4);
    private final MonitorHistory history=new MonitorHistory();
    private final Player viewer;private final ServerPlayer server;private final ContainerLevelAccess access;
    private MonitorNetwork.Snapshot snapshot;
    private BlockPos origin=BlockPos.ZERO;
    private long sampled=Long.MIN_VALUE;
    private int page,production=-1,consumption=-1,filter;
    private boolean historyView;
    public ControllerMenu(int id,Inventory inv){this(id,inv,null,ContainerLevelAccess.NULL);}
    public ControllerMenu(int id,Inventory inv,ServerPlayer server,ContainerLevelAccess access){
        super(LabContent.CONTROLLER_MENU.get(),id);viewer=inv.player;this.server=server;this.access=access;addDataSlots(data);
        if(server!=null)sample();
    }
    private void put32(int index,int value){data.set(index,value&65535);data.set(index+1,(value>>>16)&65535);}
    private int get32(int index){return (data.get(index)&65535)|((data.get(index+1)&65535)<<16);}
    private void sample(){
        access.execute((level,pos)->{
            origin=pos;long now=level.getGameTime();var next=MonitorNetwork.read(level,pos);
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
    private void refresh(){
        if(snapshot==null)return;var machines=snapshot.machines();
        var visible=machines.stream().filter(machine->filter==0||filter==1&&machine.status()==MonitorNetwork.PAUSED||filter==2&&MonitorMath.low(machine.stored(),machine.capacity())).toList();
        page=Math.max(0,Math.min(MonitorMath.pages(visible.size())-1,page));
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
            int index=page*MonitorMath.ROWS+i;if(historyView||index>=visible.size())continue;var m=visible.get(index);
            for(int j=0;j<Math.min(TEXT,m.id().length());j++)data.set(offset+j,m.id().charAt(j));
            put32(offset+TEXT,m.stored());put32(offset+TEXT+2,m.capacity());data.set(offset+TEXT+4,m.status());
            data.set(offset+TEXT+5,m.pos().getX()-origin.getX());data.set(offset+TEXT+6,m.pos().getY()-origin.getY());data.set(offset+TEXT+7,m.pos().getZ()-origin.getZ());
        }
    }
    @Override public void broadcastChanges(){if(server!=null&&stillValid(server)&&server.serverLevel().getGameTime()-sampled>=MonitorMath.PERIOD)sample();super.broadcastChanges();}
    @Override public boolean clickMenuButton(Player p,int id){
        if(server==null||p!=viewer||!stillValid(p)||p.isSpectator())return false;
        switch(id){
            case 0,1->{if(historyView)return false;page+=id==0?-1:1;}
            case 2->{if(historyView)return false;filter=(filter+1)%3;page=0;}
            case 3->{historyView=!historyView;}
            default->{return false;}
        }
        refresh();return true;
    }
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
    @Override public boolean stillValid(Player p){return server==null||p==viewer&&p.isAlive()&&!p.isSpectator()&&ControllerBlock.allowed(server,Technology.ENGINEERING)&&access.evaluate((level,pos)->level.hasChunkAt(pos)&&level.getBlockState(pos).is(LabContent.CONTROLLER.get())&&p.distanceToSqr(pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5)<=64,false);}
    @Override public ItemStack quickMoveStack(Player p,int i){return ItemStack.EMPTY;}
}
