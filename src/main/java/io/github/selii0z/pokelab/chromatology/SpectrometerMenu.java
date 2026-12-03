package io.github.selii0z.pokelab.chromatology;
import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.battles.BattleRegistry;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.cobblemon.mod.common.pokemon.activestate.InactivePokemonState;
import io.github.selii0z.pokelab.LabContent;
import io.github.selii0z.pokelab.research.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import java.util.*;

public final class SpectrometerMenu extends AbstractContainerMenu {
    private static final int TEXT=96,FORM=64,BASE=16,FIELDS=BASE+TEXT+FORM;
    private final ContainerData data=new SimpleContainerData(FIELDS);
    private final Player viewer;
    private final ServerPlayer server;
    private final ContainerLevelAccess access;
    private final ChromaticScan scan=new ChromaticScan();
    private UUID selected;
    private int slot=-1,result,completed;
    public SpectrometerMenu(int id,Inventory inv){this(id,inv,null,ContainerLevelAccess.NULL);}
    public SpectrometerMenu(int id,Inventory inv,ServerPlayer server,ContainerLevelAccess access){
        super(LabContent.SPECTROMETER_MENU.get(),id);viewer=inv.player;this.server=server;this.access=access;addDataSlots(data);
        if(server!=null)refresh();
    }
    private Pokemon pokemon(int slot){return slot<0||slot>=6?null:Cobblemon.INSTANCE.getStorage().getParty(server).get(slot);}
    private Pokemon selectedPokemon(){Pokemon p=pokemon(slot);return p!=null&&Objects.equals(p.getUuid(),selected)&&p.belongsTo(server)?p:null;}
    private ChromaticScan.Specimen specimen(Pokemon p){
        if(p==null||p.getForm()==null)return null;
        return new ChromaticScan.Specimen(p.getUuid(),p.getSpecies().getResourceIdentifier().toString(),p.getForm()==p.getSpecies().getStandardForm()?VariantLog.STANDARD:p.getForm().getName(),p.getShiny());
    }
    private boolean safe(Pokemon p){return p!=null&&!p.isBattleClone()&&!p.isFainted()&&p.getEntity()==null&&p.getState() instanceof InactivePokemonState&&BattleRegistry.getBattleByParticipatingPlayer(server)==null;}
    private long now(){return server.serverLevel().getServer().overworld().getGameTime();}
    private ResearchData research(){return ResearchData.get(server.serverLevel().getServer());}
    private void writeText(int offset,int limit,String value){for(int i=0;i<limit;i++)data.set(offset+i,i<value.length()?value.charAt(i):0);}
    private String readText(int offset,int limit){StringBuilder s=new StringBuilder();for(int i=0;i<limit;i++){int c=data.get(offset+i)&65535;if(c==0)break;s.append((char)c);}return s.toString();}
    private void refresh(){
        var p=selectedPokemon();var sample=specimen(p);var log=research().chromatic(server.getUUID());
        if(scan.running()){
            if(!safe(p)||!scan.valid(sample,now())){scan.cancel();completed=0;result=4;}
            else if(scan.progress(now())>=ChromaticLog.TICKS){
                var done=scan.complete(sample,now());
                if(done!=null){
                    var outcome=research().recordChromatic(server.getUUID(),done.species(),done.form());
                    completed=ChromaticLog.TICKS;result=switch(outcome){case NEW_SPECIES->1;case NEW_FORM->2;case KNOWN->3;case INVALID->4;};
                }
            }
        }
        data.set(0,slot+1);data.set(1,result);data.set(2,scan.running()?scan.progress(now()):completed);data.set(3,scan.running()?1:0);
        data.set(4,sample!=null&&sample.shiny()?1:0);data.set(5,safe(p)&&sample!=null&&sample.shiny()&&!scan.running()?1:0);
        data.set(6,log.speciesCount());data.set(7,log.formCount()&65535);data.set(8,(log.formCount()>>>16)&65535);
        data.set(9,sample!=null&&log.known(sample.species(),sample.form())?1:0);
        for(int i=0;i<6;i++)data.set(10+i,pokemon(i)!=null?1:0);
        writeText(BASE,TEXT,sample==null?"":sample.species());writeText(BASE+TEXT,FORM,sample==null?"":sample.form());
    }
    @Override public void broadcastChanges(){if(server!=null&&stillValid(server))refresh();else scan.cancel();super.broadcastChanges();}
    @Override public boolean clickMenuButton(Player player,int id){
        if(server==null||player!=viewer||player.isSpectator()||!stillValid(player))return false;
        if(id>=0&&id<6){
            scan.cancel();Pokemon p=pokemon(id);slot=id;selected=p!=null&&p.belongsTo(server)?p.getUuid():null;completed=0;result=0;
        }else if(id==10){
            Pokemon p=selectedPokemon();if(!safe(p)||!scan.start(specimen(p),now()))return false;completed=0;result=0;
        }else if(id==11){scan.cancel();completed=0;result=0;}else return false;
        refresh();return true;
    }
    public int slot(){return data.get(0)-1;}
    public int result(){return data.get(1);}
    public int progress(){return Math.max(0,Math.min(ChromaticLog.TICKS,data.get(2)));}
    public boolean running(){return data.get(3)!=0;}
    public boolean shiny(){return data.get(4)!=0;}
    public boolean ready(){return data.get(5)!=0;}
    public int speciesCount(){return data.get(6)&65535;}
    public int formCount(){return (data.get(7)&65535)|((data.get(8)&65535)<<16);}
    public boolean known(){return data.get(9)!=0;}
    public boolean occupied(int i){return data.get(10+i)!=0;}
    public String species(){return readText(BASE,TEXT);}
    public String form(){return readText(BASE+TEXT,FORM);}
    @Override public boolean stillValid(Player p){
        return server==null||p==viewer&&p.isAlive()&&!p.isSpectator()&&SpectrometerBlock.allowed(server,Technology.CHROMATOLOGY)&&access.evaluate((level,pos)->level.hasChunkAt(pos)&&level.getBlockState(pos).is(LabContent.SPECTROMETER.get())&&p.distanceToSqr(pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5)<=64,false);
    }
    @Override public void removed(Player p){scan.cancel();super.removed(p);}
    @Override public ItemStack quickMoveStack(Player p,int i){return ItemStack.EMPTY;}
}
