package io.github.selii0z.pokelab.security;
import io.github.selii0z.pokelab.LabContent;
import io.github.selii0z.pokelab.energy.*;
import io.github.selii0z.pokelab.research.Technology;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import java.util.*;

public final class CollaboratorMenu extends AbstractContainerMenu {
    public static final int ROWS=6,TEXT=40;
    private static final int BASE=9,OWNER=BASE,MACHINE=OWNER+TEXT,TYPE=MACHINE+TEXT,ROWS_BASE=TYPE+TEXT,STRIDE=TEXT*3+3;
    private final ContainerData data=new SimpleContainerData(ROWS_BASE+ROWS*STRIDE);
    private final Player viewer;
    private final ServerPlayer server;
    private final ContainerLevelAccess access;
    private final LabEnergyStorage identity;
    private final BlockPos target;
    private final MemberActions actions=new MemberActions();
    private int page,tab,result,auditFilter;
    private long checked=Long.MIN_VALUE;
    private boolean connected=true;
    public CollaboratorMenu(int id,Inventory inv){this(id,inv,null,ContainerLevelAccess.NULL,null,BlockPos.ZERO);}
    public CollaboratorMenu(int id,Inventory inv,ServerPlayer server,ContainerLevelAccess access,LabEnergyStorage identity,BlockPos target){
        super(LabContent.COLLABORATOR_MENU.get(),id);viewer=inv.player;this.server=server;this.access=access;this.identity=identity;this.target=target;
        addDataSlots(data);if(server!=null)refresh();
    }
    private record Row(UUID uuid,String name,boolean online){}
    private MonitorNetwork.Machine live(){
        if(server==null)return null;
        return access.evaluate((level,pos)->{
            if(level!=server.serverLevel()||!level.hasChunkAt(pos)||!level.hasChunkAt(target)||!level.getBlockState(pos).is(LabContent.CONTROLLER.get()))return null;
            return MonitorNetwork.read(level,pos,server).machines().stream().filter(m->m.source()==identity&&m.pos().equals(target)&&m.secure()!=null&&m.secure().security().owner()!=null&&m.secure().security().manages(server)&&level.getBlockEntity(target)==m.secure()).findFirst().orElse(null);
        },null);
    }
    private ServerPlayer online(UUID id){return server.serverLevel().getServer().getPlayerList().getPlayer(id);}
    private Row row(UUID id){var p=online(id);return new Row(id,p==null?id.toString():p.getGameProfile().getName(),p!=null);}
    private void write(int offset,String name){for(int i=0;i<TEXT;i++)data.set(offset+i,i<name.length()?name.charAt(i):0);}
    private String read(int offset){StringBuilder s=new StringBuilder();for(int i=0;i<TEXT;i++){int c=data.get(offset+i)&65535;if(c==0)break;s.append((char)c);}return s.toString();}
    private int offset(int row){return ROWS_BASE+row*STRIDE;}
    private void refresh(){
        var m=live();checked=server.serverLevel().getGameTime();
        if(m==null){connected=false;actions.retain(List.of());for(int i=0;i<data.getCount();i++)data.set(i,0);return;}
        connected=true;var a=m.secure().security();var trusted=a.trusted();
        if(tab==2){refreshAudit(m);return;}
        List<Row> rows;
        if(tab==0)rows=trusted.stream().map(this::row).sorted(Comparator.comparing(Row::name,String.CASE_INSENSITIVE_ORDER).thenComparing(Row::uuid)).toList();
        else rows=server.serverLevel().getServer().getPlayerList().getPlayers().stream().filter(p->!p.getUUID().equals(a.owner())&&!p.isSpectator()&&!trusted.contains(p.getUUID())).map(p->new Row(p.getUUID(),p.getGameProfile().getName(),true)).sorted(Comparator.comparing(Row::name,String.CASE_INSENSITIVE_ORDER).thenComparing(Row::uuid)).toList();
        page=Math.max(0,Math.min(Math.max(0,(rows.size()-1)/ROWS),page));
        int end=Math.min(rows.size(),(page+1)*ROWS);
        var visible=rows.subList(page*ROWS,end);
        List<MemberActions.Action> offers=visible.stream().filter(r->MemberActions.allowed(a.owner(),r.uuid(),trusted.contains(r.uuid()),r.online(),tab==1,trusted.size())).map(r->new MemberActions.Action(r.uuid(),tab==1)).toList();
        actions.retain(offers);
        data.set(0,tab);data.set(1,page);data.set(2,Math.min(rows.size(),32767));data.set(3,trusted.size());data.set(4,result);
        data.set(5,a.shared()?1:0);data.set(6,a.external()?1:0);data.set(7,actions.exhausted()?1:0);
        write(OWNER,row(a.owner()).name());write(MACHINE,a.label());write(TYPE,m.id());
        for(int i=0;i<ROWS;i++){
            int off=offset(i);for(int j=0;j<STRIDE;j++)data.set(off+j,0);
            if(i>=visible.size())continue;var r=visible.get(i);write(off,r.name());data.set(off+TEXT,r.online()?1:0);
            var offer=new MemberActions.Action(r.uuid(),tab==1);if(offers.contains(offer))data.set(off+TEXT+1,actions.token(offer));
        }
    }
    private void refreshAudit(MonitorNetwork.Machine m){
        var a=m.secure().security();var log=a.audit().newest(auditFilter);
        page=Math.max(0,Math.min(Math.max(0,(log.size()-1)/ROWS),page));actions.retain(List.of());
        data.set(0,2);data.set(1,page);data.set(2,log.size());data.set(3,a.trusted().size());data.set(4,0);data.set(5,a.shared()?1:0);data.set(6,a.external()?1:0);data.set(7,0);data.set(8,auditFilter);
        write(OWNER,row(a.owner()).name());write(MACHINE,a.label());write(TYPE,m.id());
        for(int i=0;i<ROWS;i++){
            int off=offset(i);for(int j=0;j<STRIDE;j++)data.set(off+j,0);
            int index=page*ROWS+i;if(index>=log.size())continue;var e=log.get(index);
            write(off,e.name().isEmpty()?e.actor().toString():e.name());data.set(off+TEXT+2,e.kind().ordinal()+1);
            write(off+TEXT+3,e.detail());write(off+TEXT*2+3,Long.toString(e.tick()));
        }
    }
    @Override public void broadcastChanges(){
        if(server!=null){if(!stillValid(server))return;if(server.serverLevel().getGameTime()-checked>=20)refresh();if(!connected)return;}
        super.broadcastChanges();
    }
    @Override public boolean clickMenuButton(Player p,int id){
        if(server==null||p!=viewer||!stillValid(p))return false;
        var m=live();if(m==null){connected=false;return false;}
        if(id==5){tab=2;page=0;result=0;refresh();return true;}
        if(id==6&&tab==2){auditFilter=(auditFilter+1)%4;page=0;refresh();return true;}
        if(id==0||id==1){tab=id;page=0;result=0;refresh();return true;}
        if(id==2||id==3){page+=id==2?-1:1;refresh();return true;}
        if(id==4){
            server.openMenu(new SimpleMenuProvider((menuId,inv,player)->new ControllerMenu(menuId,inv,server,access),Component.translatable("block.pokelab.lab_controller")));return true;
        }
        if(tab==2)return false;
        var action=actions.consume(id);if(action==null||action.grant()!=(tab==1))return false;
        var a=m.secure().security();var trusted=a.trusted();var candidate=online(action.player());
        if(!MemberActions.allowed(a.owner(),action.player(),trusted.contains(action.player()),candidate!=null&&!candidate.isSpectator(),action.grant(),trusted.size())){result=3;refresh();return false;}
        boolean ok=action.grant()?a.trust(action.player()):a.revoke(action.player());
        if(ok){a.record(server,action.grant()?MachineAudit.Kind.GRANT:MachineAudit.Kind.REVOKE,candidate==null?action.player().toString():candidate.getGameProfile().getName());access.execute((level,pos)->{var be=level.getBlockEntity(target);if(be==m.secure())be.setChanged();});result=action.grant()?1:2;}else result=3;
        refresh();return ok;
    }
    public int auditFilter(){return data.get(8);}
    public int auditKind(int i){return data.get(offset(i)+TEXT+2)-1;}
    public String auditDetail(int i){return read(offset(i)+TEXT+3);}
    public String auditTick(int i){return read(offset(i)+TEXT*2+3);}
    public int tab(){return data.get(0);}
    public int page(){return data.get(1);}
    public int count(){return data.get(2);}
    public int trusted(){return data.get(3);}
    public int result(){return data.get(4);}
    public boolean shared(){return data.get(5)!=0;}
    public boolean pipes(){return data.get(6)!=0;}
    public boolean exhausted(){return data.get(7)!=0;}
    public String owner(){return read(OWNER);}
    public String machine(){return read(MACHINE);}
    public String type(){return read(TYPE);}
    public String name(int row){return read(offset(row));}
    public boolean online(int row){return data.get(offset(row)+TEXT)!=0;}
    public int token(int row){return data.get(offset(row)+TEXT+1);}
    @Override public boolean stillValid(Player p){
        return server==null||p==viewer&&connected&&p.isAlive()&&!p.isSpectator()&&ControllerBlock.allowed(server,Technology.ENGINEERING)&&access.evaluate((level,pos)->{
            if(level!=server.serverLevel()||!level.hasChunkAt(pos)||!level.hasChunkAt(target)||!level.getBlockState(pos).is(LabContent.CONTROLLER.get())||p.distanceToSqr(pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5)>64)return false;
            return level.getBlockEntity(target) instanceof SecuredMachine s&&s.security().owner()!=null&&s.security().manages(server);
        },false);
    }
    @Override public ItemStack quickMoveStack(Player p,int i){return ItemStack.EMPTY;}
}
