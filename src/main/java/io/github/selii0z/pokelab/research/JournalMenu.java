package io.github.selii0z.pokelab.research;
import io.github.selii0z.pokelab.LabContent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import java.util.*;
import io.github.selii0z.pokelab.paleontology.*;
import io.github.selii0z.pokelab.chromatology.*;

public final class JournalMenu extends AbstractContainerMenu {
    private final ContainerData data=new SimpleContainerData(JournalRules.FIELDS+8+CraftingPlan.ROWS*2+CraftingTree.STOCK_LIMIT*2);
    private final Player viewer;
    private final ServerPlayer server;
    private final ContainerLevelAccess access;
    private final boolean portable;
    private int page,tab=LabApplication.HOME_TAB,result,observationPage,chromaticPage,planQuantity=1;
    private int harvestQuantity=100,resourceReturn;
    private boolean harvestDeep,treeComponents=true;
    private int treePage;
    private static final int TREE=JournalRules.FIELDS+5+CraftingPlan.ROWS*2;
    private static final int HARVEST=JournalRules.FIELDS+3+CraftingPlan.ROWS*2;
    private String chromaticSpecies="";
    private String selectedSpecies="",selectedForm=VariantLog.STANDARD;
    private Technology selected=Technology.FOUNDATIONS;
    private long refreshed=Long.MIN_VALUE;
    public JournalMenu(int id,Inventory inventory){this(id,inventory,null,ContainerLevelAccess.NULL,true);}
    private JournalMenu(int id,Inventory inventory,ServerPlayer server,ContainerLevelAccess access,boolean portable){
        super(LabContent.JOURNAL_MENU.get(),id);viewer=inventory.player;this.server=server;this.access=access;this.portable=portable;addDataSlots(data);
        if(server!=null)refresh();
    }
    public static void open(ServerPlayer player,ContainerLevelAccess access,boolean portable){
        player.openMenu(new SimpleMenuProvider((id,inventory,p)->new JournalMenu(id,inventory,player,access,portable),Component.translatable("pokelab.os.title")));
    }
    private void put32(int index,int value){data.set(index,JournalRules.low(value));data.set(index+1,JournalRules.high(value));}
    private int get32(int index){return JournalRules.join(data.get(index),data.get(index+1));}
    private NotificationSummary notifications(ResearchData research,UUID id,ResearchProfile profile){
        return NotificationSummary.read(profile,research.missions(id),research.observedCount(id),research.fossilDiscoveries(id).size(),research.fossilMilestones(id),research.chromatic(id).speciesCount(),research.chromaticMilestones(id),research.essenceClaims(id));
    }
    private int inventoryCount(String id){
        var key=net.minecraft.resources.ResourceLocation.tryParse(id);if(key==null)return 0;
        var item=net.minecraft.core.registries.BuiltInRegistries.ITEM.get(key);
        if(item==net.minecraft.world.item.Items.AIR)return 0;
        long count=0;var inv=server.getInventory();
        for(int i=0;i<36;i++){var stack=inv.getItem(i);if(!stack.isEmpty()&&stack.is(item))count+=stack.getCount();}
        return (int)Math.min(Integer.MAX_VALUE,count);
    }
    private void refresh(){
        var research=ResearchData.get(server.serverLevel().getServer());UUID id=server.getUUID();var profile=research.read(id);
        var prefs=OsPreferencesData.get(server.serverLevel().getServer()).read(id);
        data.set(JournalRules.FIELDS,prefs.theme());data.set(JournalRules.FIELDS+1,prefs.favorites());
        if((tab==3||tab==4)&&!profile.unlocked().contains(Technology.BIOLOGY)){tab=0;page=observationPage;}
        if((tab==5||tab==6)&&!profile.unlocked().contains(Technology.PALEONTOLOGY)){tab=0;page=0;}
        if(tab>=7&&tab<=9&&!profile.unlocked().contains(Technology.CHROMATOLOGY)){tab=0;page=0;}
        ChromaticLog chromatic=tab>=7&&tab<=9?research.chromatic(id):null;
        List<String> chromaticRows=tab==7?chromatic.species():tab==9?chromatic.forms(chromaticSpecies):List.of();
        Set<String> fossilDiscoveries=tab==5||tab==6?research.fossilDiscoveries(id):Set.of();
        FossilCatalog.View catalog=tab==5?FossilCatalog.read(fossilDiscoveries):null;
        List<String> species=tab==0?research.observedSpecies(id):List.of();
        int count=tab==0?species.size():tab==1?ResearchBranch.values().length:tab==2?Mission.values().length:tab==5?catalog.rows().size():tab==6?FossilMilestone.values().length:tab==7||tab==9?chromaticRows.size():tab==8?ChromaticMilestone.values().length:1;
        page=tab==ResourceEntry.TAB?ResourceEntry.at(page).ordinal():tab==WikiEntry.TAB||tab==CraftingPlan.TAB||tab==CraftingTree.TAB?Math.max(0,Math.min(WikiEntry.values().length-1,page)):tab==0||tab==5||tab==7||tab==9?JournalRules.page(page,count):tab==1?ResearchBranch.at(page).ordinal():0;
        data.set(JournalRules.FIELDS+2,tab==CraftingPlan.TAB||tab==CraftingTree.TAB?planQuantity:1);
        for(int i=0;i<CraftingPlan.ROWS;i++)put32(JournalRules.FIELDS+3+i*2,0);
        if(tab==CraftingPlan.TAB){
            var rows=CraftingPlan.requirements(WikiEntry.at(page),planQuantity,this::inventoryCount);
            for(int i=0;i<rows.size();i++)put32(JournalRules.FIELDS+3+i*2,rows.get(i).owned());
        }
        data.set(HARVEST,harvestQuantity);data.set(HARVEST+1,harvestDeep?1:0);
        for(int i=0;i<CraftingTree.STOCK_LIMIT;i++)put32(TREE+3+i*2,0);
        if(tab==CraftingTree.TAB){
            var entry=WikiEntry.at(page);var items=CraftingTree.stockItems(entry);var stocks=new HashMap<String,Integer>();
            for(int i=0;i<items.size();i++){int owned=inventoryCount(items.get(i));stocks.put(items.get(i),owned);put32(TREE+3+i*2,owned);}
            var tree=CraftingTree.plan(entry,planQuantity,k->stocks.getOrDefault(k,0));
            treePage=CraftingTree.page(treePage,tree.rows(treeComponents).size());
        }
        data.set(TREE,tab==CraftingTree.TAB?treePage:0);data.set(TREE+1,treeComponents?1:0);data.set(TREE+2,0);
        MissionProgress missions=tab==2?research.missions(id):null;
        if(tab==1&&!ResearchBranch.at(page).contains(selected))selected=ResearchBranch.at(page).nodes.get(0);
        data.set(0,tab);put32(1,page);put32(3,count);data.set(5,profile.level());put32(6,(int)profile.xp());put32(8,(int)profile.points());put32(10,JournalRules.technologyMask(profile));data.set(12,selected.ordinal());data.set(13,result);
        for(int i=JournalRules.VARIANT;i<JournalRules.FIELDS;i++)data.set(i,0);
        if(tab==LabApplication.HOME_TAB){
            put32(JournalRules.STUDY+1,research.completedStudies(id));put32(JournalRules.STUDY+3,research.observedCount(id));
            put32(JournalRules.FOSSIL,research.fossilDiscoveries(id).size());put32(JournalRules.FOSSIL+2,research.chromatic(id).speciesCount());
        }
        NotificationSummary notice=tab==LabApplication.HOME_TAB||tab==NotificationSummary.TAB?notifications(research,id,profile):null;
        if(notice!=null)put32(JournalRules.FOSSIL+4,notice.total());
        // Reuse catalogue-only fields; no additional menu data packets.
        if(chromatic!=null){
            put32(JournalRules.FOSSIL,chromatic.speciesCount());put32(JournalRules.FOSSIL+2,chromatic.formCount());
            if(tab==9){
                String name=JournalRules.bounded(chromaticSpecies);
                for(int i=0;i<name.length();i++)data.set(JournalRules.VARIANT+i,name.charAt(i));
            }
        }
        if(tab==5||tab==6){
            put32(JournalRules.FOSSIL,fossilDiscoveries.size());
            if(catalog!=null){put32(JournalRules.FOSSIL+2,catalog.active());put32(JournalRules.FOSSIL+4,catalog.identified());data.set(JournalRules.FOSSIL+6,catalog.registryAvailable()?1:0);}
        }
        if(tab==3){
            var log=research.variants(id,selectedSpecies);var forms=log.forms();
            int index=forms.indexOf(selectedForm);if(index<0){selectedForm=VariantLog.STANDARD;index=0;}
            for(int i=0;i<selectedForm.length()&&i<JournalRules.TEXT;i++)data.set(JournalRules.VARIANT+i,selectedForm.charAt(i));
            data.set(JournalRules.VARIANT+JournalRules.TEXT,index);
            data.set(JournalRules.VARIANT+JournalRules.TEXT+1,forms.size());
            data.set(JournalRules.VARIANT+JournalRules.TEXT+2,log.flags(selectedForm));
        }
        if(tab==0){
            put32(JournalRules.STUDY+1,research.completedStudies(id));put32(JournalRules.STUDY+3,research.observedCount(id));
        }else if(tab==3||tab==4)data.set(JournalRules.STUDY,research.studyPercent(id,selectedSpecies));
        List<String> habitats=tab==3||tab==4?research.habitats(id,selectedSpecies):List.of();
        SpeciesStudy study=tab==4?research.study(id,selectedSpecies):null;
        VariantLog variants=tab==4?research.variants(id,selectedSpecies):null;
        for(int row=0;row<JournalRules.ROWS;row++){
            int index=page*JournalRules.ROWS+row,offset=JournalRules.HEADER+row*JournalRules.STRIDE;
            for(int j=0;j<JournalRules.STRIDE;j++)data.set(offset+j,0);
            if(tab==NotificationSummary.TAB){
                if(row<NotificationSummary.Category.values().length)put32(offset+JournalRules.TEXT,notice.count(NotificationSummary.Category.values()[row]));
                continue;
            }
            if(tab==7||tab==9){
                if(index>=count)continue;
                String value=chromaticRows.get(index),name=JournalRules.bounded(value);
                for(int j=0;j<name.length();j++)data.set(offset+j,name.charAt(j));
                if(tab==7)put32(offset+JournalRules.TEXT,chromatic.formsCount(value));
                data.set(offset+JournalRules.TEXT+4,2);continue;
            }
            if(tab==8){
                ChromaticMilestone goal=ChromaticMilestone.at(row);
                if(goal!=null){
                    int flags=research.chromaticMilestones(id),essence=research.essenceClaims(id);
                    data.set(offset+JournalRules.TEXT+2,(essence&goal.bit())!=0?2:goal.eligible(chromatic.speciesCount(),essence)?3:4);
                    put32(offset+JournalRules.TEXT,Math.min(goal.target,chromatic.speciesCount()));
                    data.set(offset+JournalRules.TEXT+4,(flags&goal.bit())!=0?2:goal.eligible(chromatic.speciesCount(),flags)&&profile.xp()<ResearchProfile.MAX?3:4);
                }
                continue;
            }
            if(tab==5){
                if(index>=count)continue;
                var entry=catalog.rows().get(index);
                String name=JournalRules.bounded(entry.id());
                String target=JournalRules.bounded(entry.species());
                for(int j=0;j<name.length();j++)data.set(offset+j,name.charAt(j));
                for(int j=0;j<target.length();j++)data.set(JournalRules.FOSSIL_TEXT+row*JournalRules.TEXT+j,target.charAt(j));
                data.set(offset+JournalRules.TEXT+2,Math.min(32767,entry.ingredients()));
                data.set(offset+JournalRules.TEXT+4,!entry.available()?3:entry.known()?2:1);
                continue;
            }
            if(tab==6){
                FossilMilestone goal=FossilMilestone.at(row);
                if(goal!=null){
                    int flags=research.fossilMilestones(id);
                    put32(offset+JournalRules.TEXT,Math.min(goal.target,fossilDiscoveries.size()));
                    data.set(offset+JournalRules.TEXT+4,(flags&goal.bit())!=0?2:goal.eligible(fossilDiscoveries.size(),flags)&&profile.xp()<ResearchProfile.MAX?3:4);
                }
                continue;
            }
            if(tab==4){
                StudyGoal goal=StudyGoal.at(row);
                if(row==0){String text=JournalRules.bounded(selectedSpecies);for(int j=0;j<text.length();j++)data.set(offset+j,text.charAt(j));}
                if(goal!=null){
                    int progress=study.progress(goal,habitats.size(),variants);put32(offset+JournalRules.TEXT,progress);
                    data.set(offset+JournalRules.TEXT+4,study.claimed(goal)?2:progress>=goal.target&&profile.xp()<ResearchProfile.MAX?3:4);
                }
                continue;
            }
            if(tab==3){
                String text=row==0?selectedSpecies:row<=habitats.size()?habitats.get(row-1):"";
                if(row==0){
                    Observation o=research.observation(id,selectedSpecies);
                    put32(offset+JournalRules.TEXT,o.count());data.set(offset+JournalRules.TEXT+2,o.minimum());data.set(offset+JournalRules.TEXT+3,o.maximum());
                }
                text=JournalRules.bounded(text);for(int j=0;j<text.length();j++)data.set(offset+j,text.charAt(j));
                continue;
            }
            if(tab==2){
                Mission mission=Mission.at(row);
                if(mission!=null){
                    int progress=missions.progress(mission,research.observedCount(id));
                    put32(offset+JournalRules.TEXT,progress);
                    data.set(offset+JournalRules.TEXT+4,missions.claimed(mission)?2:progress>=mission.target&&profile.xp()<ResearchProfile.MAX?3:4);
                }
                continue;
            }
            if(tab!=0||index>=count)continue;
            String name=JournalRules.bounded(species.get(index));Observation o=research.observation(id,species.get(index));
            put32(offset+JournalRules.TEXT,o.count());data.set(offset+JournalRules.TEXT+2,o.minimum());data.set(offset+JournalRules.TEXT+3,o.maximum());
            data.set(offset+JournalRules.TEXT+4,o.count()==0?0:1);
            for(int j=0;j<name.length();j++)data.set(offset+j,name.charAt(j));
        }
        refreshed=server.serverLevel().getGameTime();
    }
    @Override public void broadcastChanges(){
        if(server!=null){if(!stillValid(server))return;if(server.serverLevel().getGameTime()-refreshed>=20)refresh();}
        super.broadcastChanges();
    }
    @Override public boolean clickMenuButton(Player player,int id){
        if(server==null||player!=viewer||!stillValid(player))return false;
        if(player.isSpectator())return false;
        if(id==WikiEntry.OPEN&&tab==LabApplication.HOME_TAB){tab=WikiEntry.TAB;page=0;result=0;refresh();return true;}
        if(tab==WikiEntry.TAB&&id==ResourceEntry.OPEN){tab=ResourceEntry.TAB;resourceReturn=page;page=0;refresh();return true;}
        if(tab==ResourceEntry.TAB&&id!=LabApplication.HOME_BUTTON){
            switch(id){
                case ResourceEntry.PREVIOUS->page=ResourceEntry.at(page-1).ordinal();
                case ResourceEntry.NEXT->page=ResourceEntry.at(page+1).ordinal();
                case ResourceEntry.LINK->{var link=ResourceEntry.at(page).linked();if(link==null)return false;tab=WikiEntry.TAB;page=link.ordinal();}
                case ResourceEntry.CALCULATOR->{tab=HarvestEstimate.TAB;page=0;harvestQuantity=100;harvestDeep=false;}
                case HarvestEstimate.BACK->{tab=WikiEntry.TAB;page=resourceReturn;}
                default->{return false;}
            }
            refresh();return true;
        }
        if(tab==HarvestEstimate.TAB&&id!=LabApplication.HOME_BUTTON){
            switch(id){
                case HarvestEstimate.SWITCH->harvestDeep=!harvestDeep;
                case HarvestEstimate.MINUS->harvestQuantity=HarvestEstimate.adjust(harvestQuantity,-10);
                case HarvestEstimate.PLUS->harvestQuantity=HarvestEstimate.adjust(harvestQuantity,10);
                case HarvestEstimate.MINUS_LARGE->harvestQuantity=HarvestEstimate.adjust(harvestQuantity,-100);
                case HarvestEstimate.PLUS_LARGE->harvestQuantity=HarvestEstimate.adjust(harvestQuantity,100);
                case HarvestEstimate.BACK->{tab=ResourceEntry.TAB;page=ResourceEntry.PRESERVED_BIOMATERIAL.ordinal();}
                default->{return false;}
            }
            refresh();return true;
        }
        if(tab==WikiEntry.TAB&&id==CraftingPlan.OPEN){tab=CraftingPlan.TAB;planQuantity=1;refresh();return true;}
        if(tab==CraftingPlan.TAB&&id==CraftingTree.OPEN){tab=CraftingTree.TAB;treePage=0;treeComponents=true;refresh();return true;}
        if(tab==CraftingTree.TAB&&id!=LabApplication.HOME_BUTTON){
            switch(id){
                case CraftingTree.BACK->tab=CraftingPlan.TAB;
                case CraftingTree.VIEW->{treeComponents=!treeComponents;treePage=0;}
                case CraftingTree.PREV->treePage=Math.max(0,treePage-1);
                case CraftingTree.NEXT->treePage=Math.min(CraftingTree.STOCK_LIMIT,treePage+1);
                default->{return false;}
            }
            refresh();return true;
        }
        if(tab==CraftingPlan.TAB&&id!=LabApplication.HOME_BUTTON){
            switch(id){
                case CraftingPlan.BACK->tab=WikiEntry.TAB;
                case CraftingPlan.MINUS->planQuantity=CraftingPlan.adjust(planQuantity,-1);
                case CraftingPlan.PLUS->planQuantity=CraftingPlan.adjust(planQuantity,1);
                case CraftingPlan.MINUS_EIGHT->planQuantity=CraftingPlan.adjust(planQuantity,-8);
                case CraftingPlan.PLUS_EIGHT->planQuantity=CraftingPlan.adjust(planQuantity,8);
                case CraftingPlan.RESET->planQuantity=1;
                default->{return false;}
            }
            refresh();return true;
        }
        if(tab==WikiEntry.TAB&&id!=LabApplication.HOME_BUTTON){
            WikiEntry entry=WikiEntry.at(id-WikiEntry.SELECT);
            if(id==WikiEntry.LINK){var current=WikiEntry.at(page);entry=current==null?null:current.linked();}
            if(entry==null)return false;
            page=entry.ordinal();refresh();return true;
        }
        if(id==OsPreferences.OPEN&&tab==LabApplication.HOME_TAB){tab=OsPreferences.TAB;page=0;result=0;refresh();return true;}
        if(tab==OsPreferences.TAB&&id!=LabApplication.HOME_BUTTON){
            var preferences=OsPreferencesData.get(server.serverLevel().getServer());UUID playerId=server.getUUID();
            var old=preferences.read(playerId);OsPreferences value;
            if(id==OsPreferences.NEXT_THEME)value=old.nextTheme();
            else if(id==OsPreferences.RESET)value=OsPreferences.DEFAULT;
            else if(id>=OsPreferences.FAVORITE_FIRST&&id<=OsPreferences.FAVORITE_LAST)value=old.toggle(id-OsPreferences.FAVORITE_FIRST);
            else return false;
            preferences.set(playerId,value);refresh();return true;
        }
        if(id==NotificationSummary.OPEN&&tab==LabApplication.HOME_TAB){tab=NotificationSummary.TAB;page=0;result=0;refresh();return true;}
        if(id>=NotificationSummary.FIRST&&id<=NotificationSummary.LAST){
            if(tab!=NotificationSummary.TAB)return false;
            var research=ResearchData.get(server.serverLevel().getServer());UUID playerId=server.getUUID();
            var notice=notifications(research,playerId,research.read(playerId));var category=NotificationSummary.category(id);
            if(category==null||notice.count(category)<=0){refresh();return false;}
            page=0;result=0;
            switch(category){
                case RESEARCH->{selected=notice.first();tab=1;page=NotificationSummary.branch(selected).ordinal();}
                case MISSIONS->tab=2;
                case FOSSILS->tab=6;
                case SHINY,ESSENCE->tab=8;
            }
            refresh();return true;
        }
        if(id==LabApplication.HOME_BUTTON){tab=LabApplication.HOME_TAB;page=0;result=0;refresh();return true;}
        if(id>=LabApplication.FIRST&&id<=LabApplication.LAST){
            if(tab!=LabApplication.HOME_TAB)return false;
            LabApplication app=LabApplication.fromButton(id);
            var profile=ResearchData.get(server.serverLevel().getServer()).read(server.getUUID());
            if(app==null||!app.available(JournalRules.technologyMask(profile)))return false;
            tab=app.tab;page=app.page();result=0;
            if(app.branch!=null)selected=app.branch.nodes.get(0);
            refresh();return true;
        }
        if(tab==LabApplication.HOME_TAB||tab==NotificationSummary.TAB)return false;
        int maximum=tab==0||tab==5||tab==7||tab==9?JournalRules.pages(count())-1:tab==1?ResearchBranch.values().length-1:0;
        switch(id){
            case 0->{page=Math.max(0,page-1);result=0;}
            case 1->{page=Math.min(maximum,page+1);result=0;}
            case 2->{tab=0;page=0;result=0;}
            case 3->{tab=1;page=0;result=0;}
            case 4->{tab=2;page=0;result=0;}
            case 8,9->{if(!ResearchData.get(server.serverLevel().getServer()).read(server.getUUID()).unlocked().contains(Technology.PALEONTOLOGY))return false;tab=id==8?5:6;page=0;result=0;}
            case 10,11->{if(!ResearchData.get(server.serverLevel().getServer()).read(server.getUUID()).unlocked().contains(Technology.CHROMATOLOGY))return false;tab=id==10?7:8;page=0;result=0;}
            case 12->{if(tab!=9)return false;tab=7;page=chromaticPage;result=0;}
            case 5->{if(tab==4){tab=3;page=0;}else if(tab==3){tab=0;page=observationPage;}else return false;result=0;}
            case 7->{if(tab!=3||!ResearchData.get(server.serverLevel().getServer()).read(server.getUUID()).unlocked().contains(Technology.BIOLOGY))return false;tab=4;page=0;}
            case 6->{if(tab!=3)return false;var research=ResearchData.get(server.serverLevel().getServer());if(!research.read(server.getUUID()).unlocked().contains(Technology.BIOLOGY))return false;var forms=research.variants(server.getUUID(),selectedSpecies).forms();selectedForm=forms.get((Math.max(0,forms.indexOf(selectedForm))+1)%forms.size());}
            default->{
                if(tab==7){
                    int row=id-110;var research=ResearchData.get(server.serverLevel().getServer());
                    if(row<0||row>=JournalRules.ROWS||!research.read(server.getUUID()).unlocked().contains(Technology.CHROMATOLOGY))return false;
                    var entries=research.chromatic(server.getUUID()).species();int index=page*JournalRules.ROWS+row;
                    if(index<0||index>=entries.size())return false;
                    chromaticSpecies=entries.get(index);chromaticPage=page;page=0;tab=9;refresh();return true;
                }
                if(tab==8){
                    if(id>=104&&id<=107){
                        ChromaticMilestone goal=ChromaticMilestone.at(id-104);
                        int free=-1;for(int i=0;i<36;i++)if(server.getInventory().getItem(i).isEmpty()){free=i;break;}
                        if(free<0){server.sendSystemMessage(Component.translatable("pokelab.chromatic.essence_space"));return true;}
                        var research=ResearchData.get(server.serverLevel().getServer());
                        if(research.reserveEssence(server.getUUID(),goal)){
                            server.getInventory().setItem(free,new ItemStack(LabContent.RAW_CHROMATIC_ESSENCE.get(),goal.essence()));
                            server.getInventory().setChanged();
                            server.sendSystemMessage(Component.translatable("pokelab.chromatic.essence_received",goal.essence()));
                        }else server.sendSystemMessage(Component.translatable("pokelab.mission.not_ready",0));
                        refresh();return true;
                    }
                    ChromaticMilestone goal=ChromaticMilestone.at(id-100);if(goal==null)return false;
                    boolean ok=ResearchData.get(server.serverLevel().getServer()).claimChromaticMilestone(server.getUUID(),goal);
                    server.sendSystemMessage(Component.translatable(ok?"pokelab.mission.reward":"pokelab.mission.not_ready",goal.reward));refresh();return true;
                }
                if(tab==6){
                    FossilMilestone goal=FossilMilestone.at(id-100);if(goal==null)return false;
                    boolean ok=ResearchData.get(server.serverLevel().getServer()).claimFossilMilestone(server.getUUID(),goal);
                    server.sendSystemMessage(Component.translatable(ok?"pokelab.mission.reward":"pokelab.mission.not_ready",goal.reward));refresh();return true;
                }
                if(tab==4){
                    StudyGoal goal=StudyGoal.at(id-100);if(goal==null)return false;
                    boolean ok=ResearchData.get(server.serverLevel().getServer()).claimStudy(server.getUUID(),selectedSpecies,goal);
                    server.sendSystemMessage(Component.translatable(ok?"pokelab.mission.reward":"pokelab.mission.not_ready",goal.reward));
                    refresh();return true;
                }
                if(tab==0){
                    int row=id-110;
                    if(row<0||row>=JournalRules.ROWS)return false;
                    var research=ResearchData.get(server.serverLevel().getServer());
                    if(!research.read(server.getUUID()).unlocked().contains(Technology.BIOLOGY))return false;
                    var species=research.observedSpecies(server.getUUID());int index=page*JournalRules.ROWS+row;
                    if(index<0||index>=species.size())return false;
                    selectedSpecies=species.get(index);selectedForm=VariantLog.STANDARD;observationPage=page;tab=3;page=0;result=0;
                    refresh();return true;
                }
                if(tab==2){
                    Mission mission=Mission.at(id-100);
                    if(mission==null)return false;
                    boolean ok=ResearchData.get(server.serverLevel().getServer()).claim(server.getUUID(),mission);
                    server.sendSystemMessage(Component.translatable(ok?"pokelab.mission.reward":"pokelab.mission.not_ready",mission.reward));
                    refresh();return true;
                }
                if(tab!=1)return false;
                if(id>=JournalRules.SELECT_BASE&&id<JournalRules.UNLOCK_BASE){
                    Technology t=JournalRules.technology(id-JournalRules.SELECT_BASE);
                    if(t==null||!ResearchBranch.at(page).contains(t))return false;
                    selected=t;result=0;
                }else if(id>=JournalRules.UNLOCK_BASE){
                    Technology t=JournalRules.technology(id-JournalRules.UNLOCK_BASE);
                    if(t==null||t!=selected||!ResearchBranch.at(page).contains(t))return false;
                    // Authoritative profile verifies costs, prerequisites, XP and duplicate requests.
                    var outcome=ResearchData.get(server.serverLevel().getServer()).unlock(server.getUUID(),t);
                    result=outcome.ordinal()+1;
                }else return false;
            }
        }
        refresh();return true;
    }
    public int harvestQuantity(){return HarvestEstimate.quantity(data.get(HARVEST));}
    public boolean harvestDeep(){return data.get(HARVEST+1)!=0;}
    public boolean treeComponents(){return data.get(TREE+1)!=0;}
    public int treePage(){return Math.max(0,data.get(TREE));}
    public CraftingTree.Plan treePlan(){
        if(tab()!=CraftingTree.TAB)return CraftingTree.plan(null,1,k->0);
        var entry=WikiEntry.at(page());var items=CraftingTree.stockItems(entry);var stocks=new HashMap<String,Integer>();
        for(int i=0;i<items.size();i++)stocks.put(items.get(i),Math.max(0,get32(TREE+3+i*2)));
        return CraftingTree.plan(entry,planQuantity(),k->stocks.getOrDefault(k,0));
    }
    public int planQuantity(){return CraftingPlan.quantity(data.get(JournalRules.FIELDS+2));}
    public java.util.List<CraftingPlan.Requirement> planRequirements(){
        if(tab()!=CraftingPlan.TAB)return java.util.List.of();
        var entry=WikiEntry.at(page());if(entry==null)return java.util.List.of();
        var rows=CraftingPlan.requirements(entry,planQuantity(),id->0);
        var result=new java.util.ArrayList<CraftingPlan.Requirement>();
        for(int i=0;i<rows.size();i++){
            var row=rows.get(i);result.add(new CraftingPlan.Requirement(row.item(),row.perUnit(),row.needed(),Math.max(0,get32(JournalRules.FIELDS+3+i*2))));
        }
        return java.util.List.copyOf(result);
    }
    public OsPreferences preferences(){return new OsPreferences(data.get(JournalRules.FIELDS),data.get(JournalRules.FIELDS+1));}
    public int notificationTotal(){return Math.max(0,get32(JournalRules.FOSSIL+4));}
    public int tab(){return data.get(0);}
    public int page(){return Math.max(0,get32(1));}
    public int count(){return Math.max(0,get32(3));}
    public int level(){return data.get(5);}
    public int xp(){return get32(6);}
    public int points(){return get32(8);}
    public int known(){return Integer.bitCount(mask());}
    public int mask(){return get32(10);}
    public Technology selected(){var t=JournalRules.technology(data.get(12));return t==null?Technology.FOUNDATIONS:t;}
    public ResearchProfile.Result result(){int i=data.get(13)-1;return i>=0&&i<ResearchProfile.Result.values().length?ResearchProfile.Result.values()[i]:null;}
    public ResearchProfile.Result eligibility(Technology t){return JournalRules.eligibility(mask(),xp(),points(),t);}
    private int offset(int row){return JournalRules.HEADER+row*JournalRules.STRIDE;}
    public String name(int row){
        StringBuilder s=new StringBuilder();int offset=offset(row);for(int i=0;i<JournalRules.TEXT;i++){int c=data.get(offset+i)&65535;if(c==0)break;s.append((char)c);}return s.toString();
    }
    public String form(){
        StringBuilder s=new StringBuilder();for(int i=0;i<JournalRules.TEXT;i++){int c=data.get(JournalRules.VARIANT+i)&65535;if(c==0)break;s.append((char)c);}return s.toString();
    }
    public int formIndex(){return Math.max(0,data.get(JournalRules.VARIANT+JournalRules.TEXT));}
    public int formCount(){return Math.max(1,Math.min(VariantLog.LIMIT+1,data.get(JournalRules.VARIANT+JournalRules.TEXT+1)));}
    public int formFlags(){return data.get(JournalRules.VARIANT+JournalRules.TEXT+2)&3;}
    public int studyPercent(){return Math.max(0,Math.min(100,data.get(JournalRules.STUDY)));}
    public int completedStudies(){return Math.max(0,get32(JournalRules.STUDY+1));}
    public int studyTotal(){return Math.max(0,get32(JournalRules.STUDY+3));}
    public int fossilTotal(){return Math.max(0,get32(JournalRules.FOSSIL));}
    public int fossilActive(){return Math.max(0,get32(JournalRules.FOSSIL+2));}
    public int fossilIdentified(){return Math.max(0,get32(JournalRules.FOSSIL+4));}
    public boolean fossilRegistryAvailable(){return data.get(JournalRules.FOSSIL+6)!=0;}
    public String fossilSpecies(int row){StringBuilder s=new StringBuilder();for(int i=0;i<JournalRules.TEXT;i++){int c=data.get(JournalRules.FOSSIL_TEXT+row*JournalRules.TEXT+i)&65535;if(c==0)break;s.append((char)c);}return s.toString();}
    public int scans(int row){return get32(offset(row)+JournalRules.TEXT);}
    public int min(int row){return data.get(offset(row)+JournalRules.TEXT+2);}
    public int max(int row){return data.get(offset(row)+JournalRules.TEXT+3);}
    public int state(int row){return data.get(offset(row)+JournalRules.TEXT+4);}
    @Override public boolean stillValid(Player player){
        if(server==null)return true;
        if(player!=viewer||!player.isAlive()||player.isSpectator())return false;
        if(portable)return player.getMainHandItem().is(LabContent.TABLET.get());
        return access.evaluate((level,pos)->level==server.serverLevel()&&level.hasChunkAt(pos)&&level.getBlockState(pos).is(LabContent.TERMINAL.get())&&player.distanceToSqr(pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5)<=64,false);
    }
    @Override public ItemStack quickMoveStack(Player player,int index){return ItemStack.EMPTY;}
}
