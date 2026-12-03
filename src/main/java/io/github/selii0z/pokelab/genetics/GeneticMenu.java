package io.github.selii0z.pokelab.genetics;
import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.battles.BattleRegistry;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.cobblemon.mod.common.pokemon.activestate.InactivePokemonState;
import com.cobblemon.mod.common.api.pokemon.stats.*;
import io.github.selii0z.pokelab.LabContent;
import io.github.selii0z.pokelab.research.Technology;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import java.util.*;

public final class GeneticMenu extends AbstractContainerMenu {
    private static final Stats[] STATS={Stats.HP,Stats.ATTACK,Stats.DEFENCE,Stats.SPECIAL_ATTACK,Stats.SPECIAL_DEFENCE,Stats.SPEED};
    private static final String MARKER="pokelab_genetic_edits";
    private static final int TEXT=64,BASE=18,HISTORY=BASE+TEXT,FIELDS=HISTORY+OptimizationRules.LIMIT*3;
    private final ContainerData data=new SimpleContainerData(FIELDS);
    private final Player viewer;
    private final ServerPlayer server;
    private final ContainerLevelAccess access;
    private int slot=-1,stat=-1,expected=-1,result;
    private UUID selected;
    private final EditConfirmation confirmation=new EditConfirmation();
    public GeneticMenu(int id,Inventory inv){this(id,inv,null,ContainerLevelAccess.NULL);}
    public GeneticMenu(int id,Inventory inv,ServerPlayer server,ContainerLevelAccess access){
        super(LabContent.GENETIC_MENU.get(),id);viewer=inv.player;this.server=server;this.access=access;addDataSlots(data);
        if(server!=null)refresh();
    }
    private Pokemon pokemon(int slot){return slot<0||slot>=6?null:Cobblemon.INSTANCE.getStorage().getParty(server).get(slot);}
    private Pokemon selectedPokemon(){Pokemon p=pokemon(slot);return p!=null&&Objects.equals(p.getUuid(),selected)&&p.belongsTo(server)?p:null;}
    private static int iv(Pokemon p,int stat){if(p==null||stat<0||stat>=6)return -1;Integer value=p.getIvs().get(STATS[stat]);return value==null?-1:value;}
    private int reagentSlot(){
        for(int i=0;i<36;i++)if(server.getInventory().getItem(i).is(LabContent.GENETIC_REAGENT.get()))return i;
        return -1;
    }
    private boolean safe(Pokemon p){return p!=null&&!p.isBattleClone()&&!p.isFainted()&&p.getEntity()==null&&p.getState() instanceof InactivePokemonState&&BattleRegistry.getBattleByParticipatingPlayer(server)==null;}
    private int used(Pokemon p,OptimizationLedger ledger){return OptimizationRules.used(ledger.count(p.getUuid()),p.getPersistentData().getInt(MARKER));}
    private boolean ready(Pokemon p){
        if(p==null||stat<0||iv(p,stat)!=expected||!safe(p)||reagentSlot()<0||!GeneticStationBlock.allowed(server,Technology.GENETIC_OPTIMIZATION))return false;
        var ledger=OptimizationLedger.get(server.serverLevel().getServer());return ledger.capacity(p.getUuid())&&OptimizationRules.canApply(stat,expected,used(p,ledger));
    }
    private long now(){return server.serverLevel().getServer().overworld().getGameTime();}
    private EditConfirmation.Selection selection(Pokemon p){
        return p==null?null:new EditConfirmation.Selection(p.getUuid(),stat,iv(p,stat),used(p,OptimizationLedger.get(server.serverLevel().getServer())));
    }
    private void refresh(){
        var p=selectedPokemon();
        if(confirmation.token()!=0&&(!ready(p)||!confirmation.valid(selection(p),now()))){confirmation.cancel();result=2;}
        data.set(0,slot+1);data.set(1,stat+1);data.set(2,result);
        for(int i=0;i<6;i++)data.set(3+i,pokemon(i)!=null?1:0);
        for(int i=0;i<6;i++)data.set(9+i,iv(p,i)+1);
        data.set(15,p==null?0:used(p,OptimizationLedger.get(server.serverLevel().getServer())));
        data.set(16,ready(p)&&(!confirmation.exhausted()||confirmation.token()!=0)?1:0);data.set(17,confirmation.token());
        var ledger=OptimizationLedger.get(server.serverLevel().getServer());
        for(int i=0;i<OptimizationRules.LIMIT;i++){
            EditRecord e=p==null?null:ledger.record(p.getUuid(),i+1);int offset=HISTORY+i*3;
            data.set(offset,e==null?0:e.stat()+1);data.set(offset+1,e==null?0:e.before()+1);data.set(offset+2,e==null?0:e.status());
        }
        String name=p==null?"":p.getSpecies().getResourceIdentifier().toString();
        for(int i=0;i<TEXT;i++)data.set(BASE+i,i<name.length()?name.charAt(i):0);
    }
    @Override public void broadcastChanges(){if(server!=null){if(!stillValid(server)){confirmation.cancel();return;}refresh();}super.broadcastChanges();}
    @Override public boolean clickMenuButton(Player player,int id){
        if(server==null||player!=viewer||player.isSpectator()||!stillValid(player)||!GeneticStationBlock.allowed(server,Technology.GENETICS))return false;
        if(confirmation.token()!=0&&id!=22&&(id<EditConfirmation.FIRST||id>EditConfirmation.LAST))return false;
        if(id>=0&&id<6){
            Pokemon p=pokemon(id);slot=id;selected=p!=null&&p.belongsTo(server)?p.getUuid():null;stat=-1;expected=-1;confirmation.cancel();result=0;
        }else if(id>=10&&id<16){
            Pokemon p=selectedPokemon();if(p==null)return false;
            stat=id-10;expected=iv(p,stat);confirmation.cancel();result=0;
        }else if(id==20){
            Pokemon p=selectedPokemon();if(!ready(p))return false;
            if(confirmation.arm(selection(p),now())==0){result=4;refresh();return true;}result=0;
        }else if(id>=EditConfirmation.FIRST&&id<=EditConfirmation.LAST){
            Pokemon p=selectedPokemon();
            if(!confirmation.consume(id,selection(p),now()))return false;
            if(!ready(p)){result=2;refresh();return true;}
            var ledger=OptimizationLedger.get(server.serverLevel().getServer());int before=used(p,ledger),item=reagentSlot();
            if(item<0){result=2;refresh();return true;}
            EditRecord reserved=ledger.reserve(p.getUuid(),before,stat,expected,server.getUUID(),now());
            if(reserved==null){result=2;refresh();return true;}
            boolean success=false;
            try{
                server.getInventory().getItem(item).shrink(1);server.getInventory().setChanged();
                p.getPersistentData().putInt(MARKER,reserved.index());
                p.setIV(STATS[stat],OptimizationRules.next(expected));
                Cobblemon.INSTANCE.getStorage().getParty(server).onPokemonChanged(p);
                success=iv(p,stat)==expected+1;result=success?1:3;
                if(!success)GeneticLog.failed(new IllegalStateException("Native IV did not match requested value"));
            }catch(RuntimeException ex){result=3;GeneticLog.failed(ex);}
            finally{ledger.finish(p.getUuid(),reserved,success);}
            stat=-1;expected=-1;
        }else if(id==22){confirmation.cancel();}else return false;
        refresh();return true;
    }
    public int slot(){return data.get(0)-1;}
    public int stat(){return data.get(1)-1;}
    public int result(){return data.get(2);}
    public boolean occupied(int i){return data.get(3+i)!=0;}
    public int iv(int i){return data.get(9+i)-1;}
    public int used(){return data.get(15);}
    public boolean ready(){return data.get(16)!=0;}
    public boolean confirming(){return token()!=0;}
    public int token(){return data.get(17);}
    public int historyStat(int i){return data.get(HISTORY+i*3)-1;}
    public int historyBefore(int i){return data.get(HISTORY+i*3+1)-1;}
    public int historyStatus(int i){return data.get(HISTORY+i*3+2);}
    public String species(){StringBuilder s=new StringBuilder();for(int i=0;i<TEXT;i++){int c=data.get(BASE+i)&65535;if(c==0)break;s.append((char)c);}return s.toString();}
    @Override public boolean stillValid(Player p){
        return server==null||io.github.selii0z.pokelab.security.PhysicalSession.valid(viewer,p,access,LabContent.GENETIC_STATION.get(),null)&&GeneticStationBlock.allowed(server,Technology.GENETICS);
    }
    @Override public void removed(Player p){confirmation.cancel();super.removed(p);}
    @Override public ItemStack quickMoveStack(Player p,int i){return ItemStack.EMPTY;}
}
