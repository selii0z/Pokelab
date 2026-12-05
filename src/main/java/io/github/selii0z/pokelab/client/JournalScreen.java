package io.github.selii0z.pokelab.client;
import io.github.selii0z.pokelab.research.*;
import io.github.selii0z.pokelab.paleontology.FossilMilestone;
import io.github.selii0z.pokelab.chromatology.ChromaticMilestone;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import java.util.Locale;

public final class JournalScreen extends AbstractContainerScreen<JournalMenu>{
    private Button home,notifications,settings,theme,reset,wiki,wikiLink,plan,planBack,minus,plus,minusEight,plusEight,planReset;
    private Button treeOpen,treeBack,treeView,treePrev,treeNext;
    private Button resources,resourcePrev,resourceNext,resourceLink,calculator,resourceBack,harvestBack,harvestType,harvestMinus,harvestPlus,harvestMinusLarge,harvestPlusLarge;
    private final Button[] wikiEntries=new Button[WikiEntry.values().length];
    private final Button[] favorites=new Button[12],quick=new Button[OsPreferences.LIMIT];
    // Frame, background, panel and header for each dark OS theme.
    private static final int[][] PALETTES={{0xff293a43,0xff11262d,0xff203b42,0xff25444c},{0xff41435d,0xff202036,0xff35334d,0xff413b59},{0xff514536,0xff292318,0xff413728,0xff51432b},{0xff354b40,0xff14291f,0xff263e30,0xff31513d}};
    private static String percent(double p){return p>=1?"100% (rounded)":String.format(Locale.ROOT,"%.2f%%",p*100);}
    private int[] palette(){return PALETTES[menu.preferences().theme()];}
    private final Button[] notices=new Button[NotificationSummary.Category.values().length];
    private final Button[] apps=new Button[LabApplication.values().length],rail=new Button[LabApplication.values().length];
    private Button prev,next,observations,technologies,unlock,missions,back,formNext,shinyToggle,studyButton,fossils,fossilGoals,chromatic,chromaticGoals,chromaticBack;
    private final Button[] chromaticClaims=new Button[ChromaticMilestone.values().length],chromaticDetails=new Button[JournalRules.ROWS],essenceClaims=new Button[ChromaticMilestone.values().length];
    private final Button[] fossilClaims=new Button[FossilMilestone.values().length];
    private final Button[] studyClaims=new Button[StudyGoal.values().length];
    private boolean shinyPreview;
    private final Button[] dossiers=new Button[JournalRules.ROWS];
    private final EmbryoPreview preview=new EmbryoPreview();
    private String cachedSpecies="",cachedForm="";
    private SpeciesDossier dossier;
    private static final String[] STATS={"hp","attack","defence","sp_attack","sp_defence","speed"};
    private final Button[] claims=new Button[Mission.values().length];
    private final Button[] nodes=new Button[5];
    public JournalScreen(JournalMenu menu,Inventory inventory,Component title){super(menu,inventory,title);imageWidth=340;imageHeight=252;}
    private void send(int id){if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);}
    private Button button(String key,int x,int y,int w,int id){
        return addRenderableWidget(LabUi.button(UiStyle.RESEARCH,Component.translatable(key),b->send(id)).bounds(leftPos+x,topPos+y,w,20).build());
    }
    private ResearchBranch branch(){return ResearchBranch.at(menu.page());}
    @Override protected void init(){
        super.init();
        home=button("pokelab.os.home",10,5,62,LabApplication.HOME_BUTTON);
        notifications=button("pokelab.notice.title",165,224,56,NotificationSummary.OPEN);
        settings=button("pokelab.os.settings",278,224,54,OsPreferences.OPEN);
        wiki=button("pokelab.wiki.title",224,224,51,WikiEntry.OPEN);
        for(var e:WikiEntry.values())wikiEntries[e.ordinal()]=button("pokelab.wiki.short."+e.id,10,53+e.ordinal()*20,110,e.button());
        wikiLink=button("pokelab.wiki.link",130,207,200,WikiEntry.LINK);
        resources=button("pokelab.resource.title",200,5,130,ResourceEntry.OPEN);
        resourcePrev=button("pokelab.journal.previous",10,225,78,ResourceEntry.PREVIOUS);
        resourceNext=button("pokelab.journal.next",252,225,78,ResourceEntry.NEXT);
        resourceLink=button("pokelab.resource.machine",10,183,155,ResourceEntry.LINK);
        calculator=button("pokelab.resource.calculator",175,183,155,ResourceEntry.CALCULATOR);
        resourceBack=button("pokelab.plan.back",112,225,116,HarvestEstimate.BACK);
        harvestBack=button("pokelab.resource.back",10,225,130,HarvestEstimate.BACK);
        harvestType=button("pokelab.resource.normal",10,52,320,HarvestEstimate.SWITCH);
        harvestMinusLarge=button("pokelab.resource.minus100",10,82,52,HarvestEstimate.MINUS_LARGE);
        harvestMinus=button("pokelab.resource.minus10",67,82,46,HarvestEstimate.MINUS);
        harvestPlus=button("pokelab.resource.plus10",227,82,46,HarvestEstimate.PLUS);
        harvestPlusLarge=button("pokelab.resource.plus100",278,82,52,HarvestEstimate.PLUS_LARGE);
        plan=button("pokelab.plan.open",246,76,80,CraftingPlan.OPEN);
        planBack=button("pokelab.plan.back",10,225,96,CraftingPlan.BACK);
        minusEight=button("pokelab.plan.minus_eight",10,72,48,CraftingPlan.MINUS_EIGHT);
        minus=button("pokelab.plan.minus",62,72,42,CraftingPlan.MINUS);
        plus=button("pokelab.plan.plus",236,72,42,CraftingPlan.PLUS);
        plusEight=button("pokelab.plan.plus_eight",282,72,48,CraftingPlan.PLUS_EIGHT);
        planReset=button("pokelab.plan.reset",240,225,90,CraftingPlan.RESET);
        treeOpen=button("pokelab.tree.open",112,225,122,CraftingTree.OPEN);
        treeBack=button("pokelab.tree.back",112,225,116,CraftingTree.BACK);
        treeView=button("pokelab.tree.components",180,5,150,CraftingTree.VIEW);
        treePrev=button("pokelab.journal.previous",10,225,96,CraftingTree.PREV);
        treeNext=button("pokelab.journal.next",234,225,96,CraftingTree.NEXT);
        theme=button("pokelab.os.theme.0",10,48,320,OsPreferences.NEXT_THEME);
        reset=button("pokelab.os.reset",176,224,154,OsPreferences.RESET);
        for(int i=0;i<favorites.length;i++)favorites[i]=button("pokelab.os.favorite",14+(i%3)*108,84+(i/3)*32,96,OsPreferences.FAVORITE_FIRST+i);
        for(int i=0;i<quick.length;i++){
            final int slot=i;quick[i]=addRenderableWidget(LabUi.button(UiStyle.RESEARCH,Component.empty(),b->{int app=menu.preferences().favoriteAt(slot);if(app>=0)send(LabApplication.values()[app].button());}).bounds(leftPos+254,topPos+159+i*17,76,15).build());
        }
        for(int i=0;i<notices.length;i++)notices[i]=button("pokelab.notice.open",250,78+i*25,78,NotificationSummary.FIRST+i);
        for(var app:LabApplication.values()){
            int i=app.ordinal(),x=73+(i%3)*59,y=57+(i/3)*39;
            apps[i]=addRenderableWidget(LabUi.application(leftPos+x,topPos+y,57,37,
                Component.translatable("pokelab.os.app."+app.name().toLowerCase(Locale.ROOT)),
                Component.translatable(app.branch!=null?"pokelab.ui.branch":"pokelab.ui.available"),
                i,app.color,b->send(app.button())));
            rail[i]=addRenderableWidget(LabUi.navigation(leftPos+7,topPos+49+i*14,61,13,
                Component.translatable("pokelab.os.app."+app.name().toLowerCase(Locale.ROOT)),i,app.color,b->send(app.button())));
            LabUi.hint(rail[i],"pokelab.os.app."+app.name().toLowerCase(Locale.ROOT));
            apps[i].setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.translatable("pokelab.os.app."+app.name().toLowerCase(Locale.ROOT))));
        }
        observations=button("pokelab.chromatic.observations_short",10,48,62,2);technologies=button("pokelab.catalog.tree_short",74,48,62,3);missions=button("pokelab.mission.tab",138,48,62,4);fossils=button("pokelab.catalog.tab",202,48,62,8);chromatic=button("pokelab.chromatic.tab",266,48,64,10);
        chromaticGoals=addRenderableWidget(LabUi.button(UiStyle.RESEARCH,Component.translatable("pokelab.catalog.goals"),b->send(menu.tab()==8?10:11)).bounds(leftPos+226,topPos+5,104,20).build());
        chromaticBack=button("pokelab.biology.back",10,227,100,12);
        for(int i=0;i<chromaticClaims.length;i++){chromaticClaims[i]=button("pokelab.chromatic.claim_points",196,90+i*26,64,100+i);essenceClaims[i]=button("pokelab.chromatic.claim_essence",264,90+i*26,64,104+i);}
        for(int i=0;i<chromaticDetails.length;i++)chromaticDetails[i]=button("pokelab.chromatic.forms",249,76+i*17,79,110+i);
        fossilGoals=addRenderableWidget(LabUi.button(UiStyle.RESEARCH,Component.translatable("pokelab.catalog.goals"),b->send(menu.tab()==6?8:9)).bounds(leftPos+226,topPos+5,104,20).build());
        for(int i=0;i<fossilClaims.length;i++)fossilClaims[i]=button("pokelab.mission.claim",249,94+i*30,79,100+i);
        prev=button("pokelab.journal.previous",10,205,70,0);next=button("pokelab.journal.next",260,205,70,1);
        for(int i=0;i<nodes.length;i++){
            int index=i;
            nodes[i]=addRenderableWidget(LabUi.button(UiStyle.RESEARCH,Component.empty(),b->{
                if(menu.tab()==1&&index<branch().nodes.size())send(JournalRules.SELECT_BASE+branch().nodes.get(index).ordinal());
            }).bounds(leftPos+19,topPos+89+i*22,137,19).build());
        }
        for(int i=0;i<claims.length;i++)claims[i]=button("pokelab.mission.claim",249,75+i*20,79,100+i);
        for(int i=0;i<dossiers.length;i++)dossiers[i]=button("pokelab.biology.view",270,77+i*17,60,110+i);
        back=button("pokelab.biology.back",10,227,100,5);
        studyButton=button("pokelab.study.goals",234,5,96,7);
        for(int i=0;i<studyClaims.length;i++)studyClaims[i]=button("pokelab.mission.claim",249,94+i*23,79,100+i);
        formNext=button("pokelab.biology.form_next",116,227,104,6);
        shinyToggle=addRenderableWidget(LabUi.button(UiStyle.RESEARCH,Component.translatable("pokelab.biology.shiny_preview"),b->shinyPreview=!shinyPreview).bounds(leftPos+226,topPos+227,104,20).build());
        unlock=addRenderableWidget(LabUi.button(UiStyle.RESEARCH,Component.translatable("pokelab.journal.unlock"),b->send(JournalRules.UNLOCK_BASE+menu.selected().ordinal())).bounds(leftPos+176,topPos+177,146,20).build());
    }
    private int pageCount(){return menu.tab()==0||menu.tab()==5||menu.tab()==7||menu.tab()==9?JournalRules.pages(menu.count()):menu.tab()==1?ResearchBranch.values().length:1;}
    @Override public void render(GuiGraphics g,int mx,int my,float dt){
        if(prev!=null){
            boolean desktop=menu.tab()==LabApplication.HOME_TAB;
            boolean inbox=menu.tab()==NotificationSummary.TAB;
            boolean prefs=menu.tab()==OsPreferences.TAB,guide=menu.tab()==WikiEntry.TAB,planning=menu.tab()==CraftingPlan.TAB;var preferences=menu.preferences();
            boolean resource=menu.tab()==ResourceEntry.TAB,harvest=menu.tab()==HarvestEstimate.TAB;
            resources.visible=resources.active=guide;
            resourcePrev.visible=resourceNext.visible=resourceBack.visible=calculator.visible=resource;
            resourcePrev.active=resource&&menu.page()>0;resourceNext.active=resource&&menu.page()<ResourceEntry.values().length-1;
            resourceBack.active=calculator.active=resource;
            resourceLink.visible=resource;resourceLink.active=resource&&ResourceEntry.at(menu.page()).linked()!=null;
            harvestBack.visible=harvestType.visible=harvestMinus.visible=harvestPlus.visible=harvestMinusLarge.visible=harvestPlusLarge.visible=harvest;
            harvestBack.active=harvestType.active=harvest;
            harvestType.setMessage(Component.translatable(menu.harvestDeep()?"pokelab.resource.deep":"pokelab.resource.normal"));
            harvestMinus.active=harvestMinusLarge.active=harvest&&menu.harvestQuantity()>1;
            harvestPlus.active=harvestPlusLarge.active=harvest&&menu.harvestQuantity()<HarvestEstimate.MAX;
            boolean treePlanning=menu.tab()==CraftingTree.TAB;
            treeOpen.visible=treeOpen.active=planning;
            treeBack.visible=treeBack.active=treeView.visible=treeView.active=treePlanning;
            treePrev.visible=treeNext.visible=treePlanning;
            treeView.setMessage(Component.translatable(menu.treeComponents()?"pokelab.tree.components":"pokelab.tree.materials"));
            treePrev.active=treePlanning&&menu.treePage()>0;
            treeNext.active=treePlanning&&menu.treePage()+1<CraftingTree.pages(menu.treePlan().rows(menu.treeComponents()).size());
            plan.visible=plan.active=guide;planBack.visible=planBack.active=planning;
            minus.visible=minusEight.visible=plus.visible=plusEight.visible=planReset.visible=planning;
            minus.active=minusEight.active=planning&&menu.planQuantity()>1;
            plus.active=plusEight.active=planning&&menu.planQuantity()<CraftingPlan.MAX_QUANTITY;planReset.active=planning&&menu.planQuantity()!=1;
            wiki.visible=wiki.active=desktop;
            for(var e:WikiEntry.values()){var b=wikiEntries[e.ordinal()];b.visible=guide;b.active=guide&&menu.page()!=e.ordinal();}
            var entry=WikiEntry.at(menu.page());wikiLink.visible=guide&&entry!=null&&entry.linked()!=null;wikiLink.active=wikiLink.visible;
            if(wikiLink.visible)wikiLink.setMessage(Component.literal(LabTypography.truncate(font,tr("pokelab.wiki.link_to",tr("block.pokelab."+entry.linked().id)),192)));
            settings.visible=settings.active=desktop;
            theme.visible=theme.active=prefs;theme.setMessage(Component.translatable("pokelab.os.theme."+preferences.theme()));
            reset.visible=reset.active=prefs;
            for(int i=0;i<favorites.length;i++){
                var app=LabApplication.values()[i];Button b=favorites[i];b.visible=prefs;b.active=prefs&&preferences.canToggle(i);
                String label=(preferences.favorite(i)?"* ":"+ ")+tr("pokelab.os.app."+app.name().toLowerCase(Locale.ROOT));
                b.setMessage(Component.literal(label));
            }
            for(int i=0;i<quick.length;i++){
                int index=preferences.favoriteAt(i);Button b=quick[i];b.visible=desktop&&index>=0;b.active=b.visible&&LabApplication.values()[index].available(menu.mask());
                if(index>=0)b.setMessage(Component.literal(LabTypography.truncate(font,tr("pokelab.os.app."+LabApplication.values()[index].name().toLowerCase(Locale.ROOT)),96)));
            }
            home.visible=home.active=!desktop;
            notifications.visible=notifications.active=desktop;notifications.setMessage(Component.translatable("pokelab.notice.badge",desktop?menu.notificationTotal():0));
            for(int i=0;i<notices.length;i++){notices[i].visible=inbox;notices[i].active=inbox&&menu.scans(i)>0;}
            for(var app:LabApplication.values()){Button b=apps[app.ordinal()];b.visible=desktop;b.active=desktop&&app.available(menu.mask());rail[app.ordinal()].visible=desktop;rail[app.ordinal()].active=b.active;}
            observations.visible=technologies.visible=missions.visible=fossils.visible=chromatic.visible=!desktop&&!inbox&&!prefs&&!guide&&!planning&&!resource&&!harvest&&!treePlanning;
            boolean tree=menu.tab()==1;
            boolean detail=menu.tab()==3;
            boolean study=menu.tab()==4;
            boolean fossilView=menu.tab()==5||menu.tab()==6;
            boolean chromaticView=menu.tab()>=7&&menu.tab()<=9;
            chromatic.active=JournalRules.known(menu.mask(),Technology.CHROMATOLOGY)&&!chromaticView;
            chromaticGoals.visible=chromaticView&&menu.tab()!=9;chromaticGoals.active=chromaticGoals.visible;chromaticGoals.setMessage(Component.translatable(menu.tab()==8?"pokelab.chromatic.tab":"pokelab.catalog.goals"));
            chromaticBack.visible=menu.tab()==9;chromaticBack.active=chromaticBack.visible;
            for(int i=0;i<chromaticClaims.length;i++){chromaticClaims[i].visible=menu.tab()==8;chromaticClaims[i].active=menu.tab()==8&&menu.state(i)==3;chromaticClaims[i].setMessage(Component.translatable(menu.state(i)==2?"pokelab.mission.claimed":"pokelab.chromatic.claim_points"));
                essenceClaims[i].visible=menu.tab()==8;essenceClaims[i].active=menu.tab()==8&&menu.min(i)==3;essenceClaims[i].setMessage(Component.translatable(menu.min(i)==2?"pokelab.mission.claimed":"pokelab.chromatic.claim_essence"));}
            for(int i=0;i<chromaticDetails.length;i++){chromaticDetails[i].visible=menu.tab()==7&&!menu.name(i).isEmpty();chromaticDetails[i].active=chromaticDetails[i].visible;}
            fossils.active=JournalRules.known(menu.mask(),Technology.PALEONTOLOGY)&&!fossilView;
            fossilGoals.visible=fossilView;fossilGoals.active=fossilView;fossilGoals.setMessage(Component.translatable(menu.tab()==6?"pokelab.catalog.tab":"pokelab.catalog.goals"));
            for(int i=0;i<fossilClaims.length;i++){fossilClaims[i].visible=menu.tab()==6;fossilClaims[i].active=menu.tab()==6&&menu.state(i)==3;fossilClaims[i].setMessage(Component.translatable(menu.state(i)==2?"pokelab.mission.claimed":"pokelab.mission.claim"));}
            prev.visible=!desktop&&!inbox&&!prefs&&!guide&&!planning&&!resource&&!harvest&&!treePlanning&&!detail&&!study;next.visible=!desktop&&!inbox&&!prefs&&!guide&&!planning&&!resource&&!harvest&&!treePlanning&&!detail&&!study;back.visible=detail||study;back.active=detail||study;
            studyButton.visible=detail;studyButton.active=detail;
            for(int i=0;i<studyClaims.length;i++){studyClaims[i].visible=study;studyClaims[i].active=study&&menu.state(i)==3;studyClaims[i].setMessage(Component.translatable(menu.state(i)==2?"pokelab.mission.claimed":"pokelab.mission.claim"));}
            prev.active=menu.page()>0;next.active=menu.page()+1<pageCount();
            for(int i=0;i<dossiers.length;i++){dossiers[i].visible=menu.tab()==0&&!menu.name(i).isEmpty();dossiers[i].active=dossiers[i].visible&&JournalRules.known(menu.mask(),Technology.BIOLOGY);}
            if(detail&&(!menu.name(0).equals(cachedSpecies)||!menu.form().equals(cachedForm))){
                cachedSpecies=menu.name(0);cachedForm=menu.form();dossier=SpeciesDossier.read(cachedSpecies,cachedForm);shinyPreview=false;
            }
            formNext.visible=detail;formNext.active=detail&&menu.formCount()>1;
            shinyToggle.visible=detail;shinyToggle.active=detail&&(menu.formFlags()&VariantLog.SHINY)!=0;
            if(!shinyToggle.active)shinyPreview=false;
            shinyToggle.setMessage(Component.translatable(shinyPreview?"pokelab.biology.normal_preview":"pokelab.biology.shiny_preview"));observations.active=menu.tab()!=0;technologies.active=!tree;missions.active=menu.tab()!=2;
            for(int i=0;i<claims.length;i++){claims[i].visible=menu.tab()==2;claims[i].active=menu.tab()==2&&menu.state(i)==3;claims[i].setMessage(Component.translatable(menu.state(i)==2?"pokelab.mission.claimed":"pokelab.mission.claim"));}
            for(int i=0;i<nodes.length;i++){
                Button b=nodes[i];b.visible=tree&&i<branch().nodes.size();
                if(b.visible){Technology t=branch().nodes.get(i);b.setMessage(Component.literal(tech(t)));b.active=t!=menu.selected();}
            }
            unlock.visible=tree;unlock.active=tree&&menu.eligibility(menu.selected())==ResearchProfile.Result.UNLOCKED;
        }
        super.render(g,mx,my,dt);renderTooltip(g,mx,my);
        if(menu.tab()==CraftingTree.TAB){
            var rows=menu.treePlan().rows(menu.treeComponents());int start=menu.treePage()*CraftingTree.ROWS;
            for(int i=0;i<CraftingTree.ROWS&&start+i<rows.size();i++){int sy=topPos+78+i*21;
                if(mx>=leftPos+12&&mx<leftPos+31&&my>=sy&&my<sy+19){var stack=wikiStack(rows.get(start+i).item());if(!stack.isEmpty())g.renderTooltip(font,stack,mx,my);return;}
            }
        }
        if(menu.tab()==CraftingPlan.TAB){
            var rows=menu.planRequirements();
            for(int i=0;i<rows.size();i++){int sy=topPos+108+i*18;
                if(mx>=leftPos+12&&mx<leftPos+31&&my>=sy&&my<sy+18){var stack=wikiStack(rows.get(i).item());if(!stack.isEmpty())g.renderTooltip(font,stack,mx,my);return;}
            }
        }
        if(menu.tab()==WikiEntry.TAB){var entry=WikiEntry.at(menu.page());if(entry!=null){
            for(int i=0;i<9;i++){int sx=leftPos+136+i%3*20,sy=topPos+75+i/3*20;if(mx>=sx&&mx<sx+19&&my>=sy&&my<sy+19){var stack=wikiStack(entry.ingredient(i));if(!stack.isEmpty())g.renderTooltip(font,stack,mx,my);return;}}
            if(mx>=leftPos+216&&mx<leftPos+237&&my>=topPos+95&&my<topPos+116){var stack=wikiStack("pokelab:"+entry.id);if(!stack.isEmpty())g.renderTooltip(font,stack,mx,my);}
        }}
    }
    @Override public boolean mouseClicked(double mx,double my,int button){
        if(button==0){
            int x=(int)(mx-leftPos),y=(int)(my-topPos);
            net.minecraft.world.item.ItemStack resource=net.minecraft.world.item.ItemStack.EMPTY;
            if(menu.tab()==ResourceEntry.TAB&&x>=17&&x<33&&y>=56&&y<72)
                resource=wikiStack("pokelab:"+ResourceEntry.at(menu.page()).id);
            if(menu.tab()==CraftingTree.TAB&&x>=12&&x<31&&y>=78){
                var rows=menu.treePlan().rows(menu.treeComponents());int i=(y-78)/21;
                int index=menu.treePage()*CraftingTree.ROWS+i;
                if(i<CraftingTree.ROWS&&index<rows.size()&&(y-78)%21<18)resource=wikiStack(rows.get(index).item());
            }
            if(menu.tab()==CraftingPlan.TAB&&x>=12&&x<31&&y>=108){
                var rows=menu.planRequirements();int i=(y-108)/18;
                if(i<rows.size())resource=wikiStack(rows.get(i).item());
            }
            if(menu.tab()==WikiEntry.TAB){
                var entry=WikiEntry.at(menu.page());
                if(entry!=null){
                    for(int i=0;i<9;i++){
                        int sx=136+i%3*20,sy=75+i/3*20;
                        if(x>=sx&&x<sx+19&&y>=sy&&y<sy+19)resource=wikiStack(entry.ingredient(i));
                    }
                    if(x>=216&&x<237&&y>=95&&y<116)resource=wikiStack("pokelab:"+entry.id);
                }
            }
            if(RecipeLinks.open(resource))return true;
        }
        return super.mouseClicked(mx,my,button);
    }
    private net.minecraft.world.item.ItemStack wikiStack(String id){
        var key=net.minecraft.resources.ResourceLocation.tryParse(id);
        if(key==null)return net.minecraft.world.item.ItemStack.EMPTY;
        var item=net.minecraft.core.registries.BuiltInRegistries.ITEM.get(key);
        return new net.minecraft.world.item.ItemStack(item);
    }
    private int color(Technology t){return switch(menu.eligibility(t)){case ALREADY_UNLOCKED->0xff6edcb5;case UNLOCKED->0xffe6c46a;default->0xff748890;};}
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my){
        int x=leftPos,y=topPos;
        int[] osPalette=palette();
        boolean os=menu.tab()==LabApplication.HOME_TAB||menu.tab()==NotificationSummary.TAB||menu.tab()==OsPreferences.TAB||menu.tab()==WikiEntry.TAB||menu.tab()==CraftingPlan.TAB||menu.tab()==ResourceEntry.TAB||menu.tab()==HarvestEstimate.TAB||menu.tab()==CraftingTree.TAB;
        LabUi.housing(g,x,y,imageWidth,imageHeight,os?UiStyle.frameAccent(menu.preferences().theme()):UiStyle.RESEARCH.accent,23,os?osPalette[3]:UiStyle.HEADER,os?osPalette[1]:UiStyle.BODY);
        LabUi.surface(g,x+10,y+23,320,21,0xff496675,os?osPalette[3]:UiStyle.HEADER,UiStyle.BODY);
        if(menu.tab()==CraftingTree.TAB){
            var rows=menu.treePlan().rows(menu.treeComponents());int start=menu.treePage()*CraftingTree.ROWS;
            for(int i=0;i<CraftingTree.ROWS&&start+i<rows.size();i++){
                var row=rows.get(start+i);int sy=y+78+i*21;
                LabUi.surface(g,x+10,sy,320,18,0xff3d5665,osPalette[2],UiStyle.BODY);
                var stack=wikiStack(row.item());if(!stack.isEmpty())g.renderItem(stack,x+13,sy+1);
                g.fill(x+32,sy+16,x+178,sy+18,0xff54646c);
                int filled=(int)(146L*row.used()/Math.max(1,row.needed()));
                g.fill(x+32,sy+16,x+32+filled,sy+18,0xff79d8bc);
            }return;
        }
        if(menu.tab()==ResourceEntry.TAB){
            LabUi.panel(g,x+10,y+50,320,125,UiStyle.RESEARCH.accent);
            var stack=wikiStack("pokelab:"+ResourceEntry.at(menu.page()).id);
            if(!stack.isEmpty())g.renderItem(stack,x+17,y+56);
            return;
        }
        if(menu.tab()==HarvestEstimate.TAB){
            LabUi.panel(g,x+10,y+108,320,103,UiStyle.RESEARCH.accent);
            g.fill(x+20,y+151,x+320,y+158,0xff54646c);
            int filled=(int)Math.floor(300*HarvestEstimate.atLeastOne(menu.harvestDeep(),menu.harvestQuantity()));
            g.fill(x+20,y+151,x+20+filled,y+158,0xff79d8bc);return;
        }
        if(menu.tab()==CraftingPlan.TAB){
            var rows=menu.planRequirements();
            for(int i=0;i<rows.size();i++){
                var row=rows.get(i);int sy=y+108+i*18;
                LabUi.surface(g,x+10,sy,320,19,0xff3d5665,osPalette[2],UiStyle.BODY);
                var stack=wikiStack(row.item());if(!stack.isEmpty())g.renderItem(stack,x+13,sy+1);
                g.fill(x+32,sy+16,x+178,sy+18,0xff54646c);
                int filled=(int)(146L*Math.min(row.owned(),row.needed())/Math.max(1,row.needed()));
                g.fill(x+32,sy+16,x+32+filled,sy+18,row.missing()==0?0xff79d8bc:0xffe6c46a);
            }
            return;
        }
        if(menu.tab()==WikiEntry.TAB){
            LabUi.panel(g,x+126,y+49,204,155,UiStyle.RESEARCH.accent);
            WikiEntry entry=WikiEntry.at(menu.page());
            if(entry!=null){
                for(int i=0;i<9;i++){
                    int sx=x+136+i%3*20,sy=y+75+i/3*20;
                    g.fill(sx,sy,sx+19,sy+19,0xff53636b);g.fill(sx+1,sy+1,sx+18,sy+18,0xff152a33);
                    var stack=wikiStack(entry.ingredient(i));if(!stack.isEmpty())g.renderItem(stack,sx+2,sy+2);
                }
                g.fill(x+216,y+95,x+237,y+116,0xff53636b);g.fill(x+217,y+96,x+236,y+115,0xff152a33);
                var output=wikiStack("pokelab:"+entry.id);if(!output.isEmpty())g.renderItem(output,x+218,y+97);
            }
            return;
        }
        if(menu.tab()==OsPreferences.TAB){
            for(var app:LabApplication.values()){
                int i=app.ordinal(),ax=x+10+(i%3)*108,ay=y+81+(i/3)*32;
                g.fill(ax,ay,ax+104,ay+28,osPalette[2]);
                g.fill(ax+1,ay+1,ax+103,ay+3,menu.preferences().favorite(i)?0xffe6c46a:app.color);
            }return;
        }
        if(menu.tab()==NotificationSummary.TAB){
            for(int i=0;i<notices.length;i++){
                int sy=y+76+i*25;LabUi.surface(g,x+10,sy,320,23,0xff3d5665,osPalette[2],UiStyle.BODY);
                g.fill(x+11,sy+1,x+14,sy+22,menu.scans(i)>0?0xffe6c46a:0xff54646c);
            }return;
        }
        if(menu.tab()==LabApplication.HOME_TAB){
            int accent=UiStyle.frameAccent(menu.preferences().theme());
            LabUi.housing(g,x,y,imageWidth,imageHeight,accent,34,osPalette[3],osPalette[1]);
            for(int i=0;i<3;i++)LabUi.surface(g,x+119+i*70,y+6,66,23,0xff506575,osPalette[2],UiStyle.BODY);
            LabUi.panel(g,x+5,y+37,65,179,accent);
            LabUi.panel(g,x+71,y+37,179,179,accent);
            LabUi.panel(g,x+251,y+37,84,179,accent);
            for(int i=0;i<3;i++)LabUi.surface(g,x+255,y+56+i*29,76,26,0xff456070,osPalette[2],UiStyle.BODY);
            LabUi.surface(g,x+5,y+220,156,26,0xff526575,osPalette[2],UiStyle.BODY);
            LabUi.bar(g,x+11,y+237,144,5,menu.known(),Technology.values().length,accent);
            return;
        }
        if(menu.tab()==0){
            for(int i=0;i<JournalRules.ROWS;i++){
                int sy=y+78+i*17;LabUi.surface(g,x+10,sy,320,16,0xff3d5665,i%2==0?0xff213b43:0xff19333b,UiStyle.BODY);
            }
        }else if(menu.tab()==7||menu.tab()==9){
            for(int i=0;i<JournalRules.ROWS;i++){int sy=y+78+i*17;LabUi.surface(g,x+10,sy,320,16,0xff54536e,i%2==0?0xff2e3449:0xff263044,UiStyle.BODY);}
        }else if(menu.tab()==8){
            for(int i=0;i<chromaticClaims.length;i++){
                int sy=y+90+i*26;var goal=ChromaticMilestone.values()[i];
                LabUi.surface(g,x+10,sy,320,24,0xff54536e,0xff2e3449,UiStyle.BODY);
                LabUi.bar(g,x+15,sy+17,173,4,menu.scans(i),goal.target,UiStyle.CHROMATIC.accent);
            }
        }else if(menu.tab()==5){
            for(int i=0;i<JournalRules.ROWS;i++){int sy=y+78+i*17;LabUi.surface(g,x+10,sy,320,16,0xff3d5665,i%2==0?0xff213b43:0xff19333b,UiStyle.BODY);}
        }else if(menu.tab()==6){
            for(int i=0;i<fossilClaims.length;i++){
                int sy=y+94+i*30;var goal=FossilMilestone.values()[i];
                LabUi.surface(g,x+10,sy,320,27,0xff665c4a,0xff35332e,UiStyle.BODY);
                LabUi.bar(g,x+154,sy+17,84,5,menu.scans(i),goal.target,UiStyle.PALEONTOLOGY.accent);
            }
        }else if(menu.tab()==3){
            LabUi.panel(g,x+10,y+73,154,145,UiStyle.GENETICS.accent);LabUi.panel(g,x+170,y+73,160,145,UiStyle.GENETICS.accent);
            if(dossier!=null)for(int i=0;i<6;i++){
                int sy=y+92+i*12;
                LabUi.bar(g,x+224,sy+3,78,4,dossier.stats()[i],255,UiStyle.GENETICS.accent);
            }
        }else if(menu.tab()==4){
            for(int i=0;i<studyClaims.length;i++){
                int sy=y+94+i*23;StudyGoal goal=StudyGoal.values()[i];
                LabUi.surface(g,x+10,sy,320,22,0xff3d5665,0xff213b43,UiStyle.BODY);
                LabUi.bar(g,x+154,sy+15,84,4,menu.scans(i),goal.target,goal.core?UiStyle.GENETICS.accent:UiStyle.ENERGY);
            }
        }else if(menu.tab()==2){
            for(int i=0;i<claims.length;i++){
                int sy=y+75+i*20;Mission mission=Mission.values()[i];
                LabUi.surface(g,x+10,sy,320,19,0xff3d5665,0xff213b43,UiStyle.BODY);
                LabUi.bar(g,x+155,sy+13,82,4,menu.scans(i),mission.target,menu.state(i)==2?0xff648c86:UiStyle.READY);
            }
        }else{
            LabUi.panel(g,x+168,y+73,162,128,color(menu.selected()));
            LabUi.panel(g,x+10,y+73,152,128,UiStyle.RESEARCH.accent);
            var list=branch().nodes;
            for(int i=0;i<list.size();i++){
                Technology t=list.get(i);int cy=y+98+i*22;
                g.fill(x+11,cy-5,x+16,cy+5,color(t));
                if(t==menu.selected())LabUi.surface(g,x+17,cy-11,141,22,UiStyle.ENERGY,0xff35444a,UiStyle.BODY);
                for(Technology p:t.prerequisites){
                    int j=list.indexOf(p);if(j<0||j>=i)continue;
                    int py=y+98+j*22,lane=x+5+(i%3)*2;
                    g.fill(lane,py,lane+1,cy+1,color(p));g.fill(lane,py,x+12,py+1,color(p));g.fill(lane,cy,x+12,cy+1,color(p));
                }
            }
        }
    }
    private void line(GuiGraphics g,String value,int x,int y,int color,int max){LabTypography.fitLeft(g,font,Component.literal(value),x,y,max,color,1f);}
    private String tr(String key,Object... values){return Component.translatable(key,values).getString();}
    private String tech(Technology t){return tr("pokelab.technology."+t.name().toLowerCase(Locale.ROOT));}
    private String speciesName(String id){
        if(id.indexOf('…')>=0)return id;
        String path=id.contains(":")?id.substring(id.indexOf(':')+1):id;
        String key="cobblemon.species."+path+".name";
        return net.minecraft.client.resources.language.I18n.exists(key)?tr(key):id;
    }
    private String outcome(ResearchProfile.Result result){return tr("pokelab.journal.outcome."+result.name().toLowerCase(Locale.ROOT));}
    private void renderDesktopLabels(GuiGraphics g){
        int accent=UiStyle.frameAccent(menu.preferences().theme());
        LabUi.heading(g,font,Component.literal("POKÉLAB"),10,7,104,UiStyle.TEXT);
        LabUi.fitted(g,font,Component.translatable("pokelab.os.terminal"),62,20,104,accent,.85f);
        String[] keys={"level","xp","points"};
        String[] values={Integer.toString(menu.level()),LabUi.amount(menu.xp()),LabUi.amount(menu.points())};
        for(int i=0;i<3;i++){
            int sx=119+i*70;
            line(g,tr("pokelab.os.metric."+keys[i]),sx+5,9,UiStyle.MUTED,56);
            line(g,values[i],sx+5,19,i==2?UiStyle.ENERGY:UiStyle.TEXT,56);
        }
        line(g,tr("pokelab.os.navigation"),8,40,accent,60);
        line(g,tr("pokelab.os.dashboard"),76,42,UiStyle.TEXT,169);
        line(g,tr("pokelab.os.research_status"),255,42,accent,77);
        String[] labels={"seen","fossils","shiny"};
        int[] counts={menu.studyTotal(),menu.fossilTotal(),menu.fossilActive()};
        int[] colors={0xffa5e3d4,0xffdfc397,0xffd0b1ed};
        for(int i=0;i<3;i++){
            int sy=60+i*29;
            line(g,tr("pokelab.os.metric."+labels[i]),260,sy,UiStyle.MUTED,66);
            line(g,LabUi.amount(counts[i]),260,sy+11,colors[i],66);
        }
        line(g,tr("pokelab.os.favorites_short"),255,148,accent,76);
        if(menu.preferences().favorites()==0)line(g,tr("pokelab.os.no_favorites"),255,163,UiStyle.MUTED,76);
        line(g,tr("pokelab.os.metric.science")+" "+menu.known()+"/"+Technology.values().length,11,225,UiStyle.TEXT,144);
    }
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        boolean desktop=menu.tab()==LabApplication.HOME_TAB;
        if(desktop){renderDesktopLabels(g);return;}
        LabUi.heading(g,font,title,80,9,140,0xffd5f3ec);
        line(g,tr("pokelab.journal.level",menu.level()),14,30,0xffa5e3d4,70);
        line(g,"XP: "+menu.xp(),desktop?123:91,30,0xffd0e7e4,desktop?96:110);
        line(g,"PR: "+menu.points(),desktop?231:210,30,0xffedcc78,desktop?97:114);
        if(menu.tab()==CraftingTree.TAB){
            var entry=WikiEntry.at(menu.page());var treePlan=menu.treePlan();var rows=treePlan.rows(menu.treeComponents());
            if(entry==null)return;
            line(g,menu.planQuantity()+" x "+tr("block.pokelab."+entry.id),10,51,0xffdceeea,320);
            line(g,tr(menu.treeComponents()?"pokelab.tree.component_header":"pokelab.tree.material_header"),10,68,0xffa5d6cb,172);
            line(g,tr("pokelab.plan.required"),184,68,0xffa5d6cb,49);
            line(g,tr("pokelab.tree.used"),236,68,0xffa5d6cb,44);
            line(g,tr(menu.treeComponents()?"pokelab.tree.make":"pokelab.plan.missing"),284,68,0xffa5d6cb,46);
            int start=menu.treePage()*CraftingTree.ROWS;
            for(int i=0;i<CraftingTree.ROWS&&start+i<rows.size();i++){
                var row=rows.get(start+i);int sy=82+i*21;var stack=wikiStack(row.item());
                line(g,stack.isEmpty()?row.item():stack.getHoverName().getString(),34,sy,0xffdceeea,145);
                line(g,Integer.toString(row.needed()),184,sy,0xffdceeea,48);
                line(g,Integer.toString(row.used()),236,sy,0xff79d8bc,44);
                line(g,Integer.toString(row.toMake()),284,sy,row.toMake()==0?0xff79d8bc:0xffe6c46a,46);
            }
            if(rows.isEmpty())line(g,tr("pokelab.tree.empty"),15,82,0xffa5d6cb,310);
            line(g,tr(treePlan.ready()?"pokelab.tree.ready":"pokelab.tree.missing",treePlan.missing()),10,207,treePlan.ready()?0xff79d8bc:0xffe6c46a,250);
            line(g,(menu.treePage()+1)+"/"+CraftingTree.pages(rows.size()),280,207,0xffa5d6cb,50);
            line(g,tr("pokelab.tree.note"),10,216,0xffa5d6cb,320);return;
        }
        if(menu.tab()==ResourceEntry.TAB){
            var entry=ResourceEntry.at(menu.page());var stack=wikiStack("pokelab:"+entry.id);
            line(g,stack.isEmpty()?entry.id:stack.getHoverName().getString(),40,60,0xffdceeea,282);
            for(int i=0;i<5;i++)line(g,tr("pokelab.resource."+entry.id+"."+i),18,85+i*16,0xffdceeea,304);
            line(g,tr("pokelab.resource.page",entry.ordinal()+1,ResourceEntry.values().length),10,211,0xffa5d6cb,320);return;
        }
        if(menu.tab()==HarvestEstimate.TAB){
            boolean deep=menu.harvestDeep();int n=menu.harvestQuantity();
            LabTypography.center(g,font,Component.literal(Integer.toString(n)),170,88,0xffe6c46a);
            line(g,tr("pokelab.resource.rate",percent(HarvestEstimate.probability(deep))),20,115,0xffdceeea,300);
            line(g,tr("pokelab.resource.mean",String.format(Locale.ROOT,"%.2f",HarvestEstimate.expected(deep,n))),20,127,0xffdceeea,300);
            line(g,tr("pokelab.resource.chance",percent(HarvestEstimate.atLeastOne(deep,n))),20,139,0xff79d8bc,300);
            line(g,tr("pokelab.resource.confidence",HarvestEstimate.forConfidence(deep,.95)),20,166,0xffdceeea,300);
            line(g,tr("pokelab.resource.energy",HarvestEstimate.energy(n)),20,178,0xffdceeea,300);
            line(g,tr("pokelab.resource.duration",HarvestEstimate.seconds(n)),20,190,0xffdceeea,300);
            line(g,tr("pokelab.resource.warning"),10,214,0xffa5d6cb,320);return;
        }
        if(menu.tab()==CraftingPlan.TAB){
            var entry=WikiEntry.at(menu.page());var rows=menu.planRequirements();
            if(entry==null)return;
            line(g,tr("block.pokelab."+entry.id),10,52,0xffdceeea,320);
            LabTypography.center(g,font,Component.literal(tr("pokelab.plan.quantity",menu.planQuantity())),170,78,0xffe6c46a);
            line(g,tr("pokelab.plan.material"),12,98,0xffa5d6cb,166);
            line(g,tr("pokelab.plan.required"),184,98,0xffa5d6cb,49);
            line(g,tr("pokelab.plan.owned"),236,98,0xffa5d6cb,44);
            line(g,tr("pokelab.plan.missing"),284,98,0xffa5d6cb,46);
            for(int i=0;i<rows.size();i++){
                var row=rows.get(i);int sy=112+i*18;var stack=wikiStack(row.item());
                line(g,stack.isEmpty()?row.item():stack.getHoverName().getString(),34,sy,0xffdceeea,145);
                line(g,Integer.toString(row.needed()),184,sy,0xffdceeea,48);
                line(g,Integer.toString(row.owned()),236,sy,0xffa5d6cb,44);
                line(g,Integer.toString(row.missing()),284,sy,row.missing()==0?0xff79d8bc:0xffe6c46a,46);
            }
            boolean ready=CraftingPlan.complete(rows);
            line(g,tr(ready?"pokelab.plan.ready":"pokelab.plan.incomplete",CraftingPlan.craftable(rows)),10,216,ready?0xff79d8bc:0xffe6c46a,320);
            if(rows.size()<=5)line(g,tr("pokelab.plan.note"),10,207,0xffa5d6cb,320);
            return;
        }
        if(menu.tab()==WikiEntry.TAB){
            var entry=WikiEntry.at(menu.page());
            if(entry!=null){
                line(g,tr("block.pokelab."+entry.id),132,54,0xffdceeea,192);
                line(g,tr("pokelab.wiki.craft"),132,65,0xffa5d6cb,192);
                line(g,"->",199,100,0xffdceeea,16);line(g,"x1",242,100,0xffdceeea,40);
                String requirement=entry.first==null?tr("pokelab.wiki.none"):tech(entry.first)+(entry.second==null?"":" + "+tech(entry.second));
                line(g,tr(entry.available(menu.mask())?"pokelab.wiki.ready":"pokelab.wiki.locked"),132,139,entry.available(menu.mask())?0xff79d8bc:0xffe6c46a,192);
                line(g,requirement,132,150,0xffdceeea,192);
                for(int i=0;i<4;i++)line(g,tr("pokelab.wiki."+entry.id+"."+i),132,162+i*10,0xffdceeea,192);
            }
            line(g,tr("pokelab.wiki.default_note"),10,238,0xffa5d6cb,320);return;
        }
        if(menu.tab()==OsPreferences.TAB){
            line(g,tr("pokelab.os.favorites",Integer.bitCount(menu.preferences().favorites()),OsPreferences.LIMIT),10,72,0xffe6c46a,320);
            line(g,tr("pokelab.os.pref_note"),10,211,0xffa5d6cb,320);
            line(g,tr("pokelab.os.saved"),10,230,0xffa5d6cb,158);return;
        }
        if(menu.tab()==NotificationSummary.TAB){
            line(g,tr("pokelab.notice.total",menu.notificationTotal()),10,53,0xffe6c46a,320);
            for(var category:NotificationSummary.Category.values()){
                int i=category.ordinal(),y=82+i*25;
                line(g,tr("pokelab.notice.category."+category.name().toLowerCase(Locale.ROOT)),19,y,0xffdceeea,172);
                line(g,tr("pokelab.notice.count",menu.scans(i)),192,y,menu.scans(i)>0?0xffe6c46a:0xffa5d6cb,54);
            }
            line(g,tr(menu.notificationTotal()==0?"pokelab.notice.empty":"pokelab.notice.note"),10,216,0xffa5d6cb,320);return;
        }
        if(menu.tab()==0){
            for(int i=0;i<JournalRules.ROWS;i++){
                String name=menu.name(i);if(name.isEmpty())continue;
                int y=82+i*17,state=menu.state(i);
                line(g,speciesName(name),15,y,0xffdceeea,126);
                line(g,state==0?tr("pokelab.journal.legacy"):tr("pokelab.journal.scans",menu.scans(i)),133,y,0xff9ec6c5,68);
                line(g,state==0?"—":tr("pokelab.journal.range",menu.min(i),menu.max(i)),205,y,0xffb3d3dd,63);
            }
            if(menu.count()==0)line(g,tr("pokelab.journal.empty"),15,82,0xffa4c4c6,306);
            line(g,tr("pokelab.journal.total",menu.count()),10,184,0xffa5d6cb,320);
            if(!JournalRules.known(menu.mask(),Technology.BIOLOGY))line(g,tr("pokelab.biology.locked"),10,195,0xffe6c46a,320);
            else line(g,tr("pokelab.study.summary",menu.completedStudies(),menu.studyTotal()),10,237,0xffa5d6cb,320);
        }else if(menu.tab()==7||menu.tab()==9){
            boolean forms=menu.tab()==9;
            if(forms)line(g,speciesName(menu.form()),10,69,0xffcfb3ed,320);
            for(int i=0;i<JournalRules.ROWS;i++){
                String name=menu.name(i);if(name.isEmpty())continue;int y=82+i*17;
                line(g,forms?(VariantLog.STANDARD.equals(name)?tr("pokelab.biology.standard"):name):speciesName(name),15,y,0xffdceeea,180);
                line(g,forms?tr("pokelab.catalog.known"):tr("pokelab.chromatic.form_total",menu.scans(i)),forms?220:190,y,0xffcfb3ed,forms?105:58);
            }
            if(menu.count()==0)line(g,tr("pokelab.chromatic.empty"),15,82,0xffa4c4c6,306);
            line(g,tr("pokelab.chromatic.collection",menu.fossilTotal(),menu.fossilActive()),10,184,0xffcfb3ed,320);
        }else if(menu.tab()==8){
            line(g,tr("pokelab.chromatic.collection",menu.fossilTotal(),menu.fossilActive()),10,76,0xffcfb3ed,320);
            for(int i=0;i<chromaticClaims.length;i++){
                var goal=ChromaticMilestone.values()[i];int y=94+i*26;
                line(g,menu.scans(i)+"/"+goal.target+" | +"+goal.reward+" PR | x"+goal.essence(),15,y,0xffdceeea,175);
            }
        }else if(menu.tab()==5){
            for(int i=0;i<JournalRules.ROWS;i++){
                String id=menu.name(i);if(id.isEmpty())continue;
                String species=menu.fossilSpecies(i);int state=menu.state(i),y=82+i*17;
                line(g,id,15,y,0xffc7d7d9,113);
                line(g,species.isEmpty()?"—":speciesName(species),130,y,0xffdceeea,82);
                line(g,state==3?"—":Integer.toString(menu.min(i)),217,y,0xffa5d6cb,21);
                line(g,tr(state==2?"pokelab.catalog.known":state==3?"pokelab.catalog.archived":"pokelab.catalog.unknown"),241,y,state==2?0xff6edcb5:0xff9aafb6,85);
            }
            if(menu.fossilRegistryAvailable())line(g,tr("pokelab.catalog.progress",menu.fossilIdentified(),menu.fossilActive()),10,184,0xffa5d6cb,320);
            else line(g,tr("pokelab.catalog.unavailable"),10,184,0xffe6c46a,320);
            line(g,tr("pokelab.catalog.lifetime",menu.fossilTotal()),10,237,0xffa5d6cb,320);
        }else if(menu.tab()==6){
            line(g,tr("pokelab.catalog.lifetime",menu.fossilTotal()),10,76,0xffa5d6cb,320);
            for(int i=0;i<fossilClaims.length;i++){
                var goal=FossilMilestone.values()[i];int y=98+i*30;
                line(g,tr("pokelab.catalog.milestone",goal.target),15,y,0xffdceeea,135);
                line(g,menu.scans(i)+"/"+goal.target,154,y,0xffa5d6cb,42);
                line(g,"+"+goal.reward+" PR",194,y,0xffedcc78,50);
            }
        }else if(menu.tab()==3){
            renderDossier(g,mx,my);
        }else if(menu.tab()==4){
            line(g,speciesName(menu.name(0)),10,75,0xffdceeea,160);
            line(g,tr("pokelab.study.percent",menu.studyPercent()),176,75,0xff6edcb5,150);
            for(int i=0;i<studyClaims.length;i++){
                StudyGoal goal=StudyGoal.values()[i];int y=98+i*23;
                line(g,tr("pokelab.study."+goal.name().toLowerCase(Locale.ROOT)),15,y,goal.core?0xffdceeea:0xffe6c46a,135);
                line(g,menu.scans(i)+"/"+goal.target,154,y,0xffa5e3d4,42);
                line(g,"+"+goal.reward+" PR",194,y,0xffedcc78,50);
            }
            line(g,tr("pokelab.study.optional"),10,213,0xffa5d6cb,320);
        }else if(menu.tab()==2){
            for(int i=0;i<claims.length;i++){
                Mission mission=Mission.values()[i];int y=78+i*20;
                line(g,tr("pokelab.mission."+mission.name().toLowerCase(Locale.ROOT)),15,y,0xffdceeea,135);
                line(g,menu.scans(i)+"/"+mission.target,155,y,0xffa5e3d4,46);
                line(g,"+"+mission.reward+" PR",198,y,0xffedcc78,48);
            }
            line(g,tr("pokelab.mission.reset"),10,199,0xffa5d6cb,320);
        }else{
            line(g,tr("pokelab.branch."+branch().name().toLowerCase(Locale.ROOT)),10,75,0xffa5e3d4,150);
            Technology t=menu.selected();
            line(g,tech(t),176,78,0xffdceeea,146);
            line(g,tr("pokelab.journal.cost",t.cost),176,92,menu.points()>=t.cost?0xffdceeea:0xffe58e7c,146);
            line(g,tr("pokelab.journal.xp_required",t.minXp),176,104,menu.xp()>=t.minXp?0xffdceeea:0xffe58e7c,146);
            line(g,tr("pokelab.journal.requirements"),176,118,0xffa5d6cb,146);
            if(t.prerequisites.isEmpty())line(g,tr("pokelab.journal.none"),176,130,0xffa5d6cb,146);
            for(int i=0;i<t.prerequisites.size();i++){
                Technology p=t.prerequisites.get(i);
                line(g,(JournalRules.known(menu.mask(),p)?"[+] ":"[-] ")+tech(p),176,130+i*12,JournalRules.known(menu.mask(),p)?0xff6edcb5:0xffe58e7c,146);
            }
            var result=menu.result();
            line(g,result!=null?outcome(result):outcome(menu.eligibility(t)),176,158,color(t),146);
        }
        if(menu.tab()!=3&&menu.tab()!=4)LabTypography.center(g,font,Component.literal(tr("pokelab.journal.page",menu.page()+1,pageCount())),170,211,0xffc7e9df);
    }

    private String localized(String key,String fallback){return net.minecraft.client.resources.language.I18n.exists(key)?tr(key):fallback;}
    private String type(String raw){return localized("cobblemon.type."+raw,raw);}
    private String ability(SpeciesDossier.Ability a){return localized("cobblemon.ability."+a.id(),a.id())+(a.hidden()?" [H]":"");}
    private void renderDossier(GuiGraphics g,int mx,int my){
        String id=menu.name(0);
        line(g,speciesName(id),15,78,0xffe5f4ed,145);
        String form=menu.form();
        line(g,(VariantLog.STANDARD.equals(form)?tr("pokelab.biology.standard"):form)+" ("+(menu.formIndex()+1)+"/"+menu.formCount()+")",15,90,0xffa5d6cb,145);
        if(dossier!=null){
            preview.render(g,id,VariantLog.STANDARD.equals(form)?"":form,"",Boolean.toString(shinyPreview),17,103);
            String types=type(dossier.primary())+(dossier.secondary().isEmpty()?"":" / "+type(dossier.secondary()));
            line(g,types,68,103,0xffdceeea,91);
            line(g,tr("pokelab.biology.height",String.format(Locale.ROOT,"%.1f",dossier.heightDm()/10.0)),68,115,0xffdceeea,91);
            line(g,tr("pokelab.biology.weight",String.format(Locale.ROOT,"%.1f",dossier.weightHg()/10.0)),68,127,0xffdceeea,91);
            line(g,tr("pokelab.biology.stats"),175,78,0xffa5e3d4,150);
            for(int i=0;i<6;i++){int v=dossier.stats()[i];line(g,tr("pokelab.analyzer.stat."+STATS[i]),175,92+i*12,0xffdceeea,48);line(g,v<0?"?":Integer.toString(v),305,92+i*12,0xffdceeea,23);}
            line(g,tr("pokelab.biology.total",dossier.total()<0?"?":Integer.toString(dossier.total())),175,164,0xffa5e3d4,150);
            line(g,tr("pokelab.biology.abilities"),175,176,0xffa5e3d4,150);
            String abilities=dossier.abilities().isEmpty()?"?":String.join(", ",dossier.abilities().stream().map(this::ability).toList());
            line(g,abilities,175,188,0xffdceeea,150);
            if(mx>=leftPos+170&&mx<leftPos+330&&my>=topPos+176&&my<topPos+198){
                g.pose().pushPose();g.pose().translate(-leftPos,-topPos,0);
                g.renderTooltip(font,Component.literal(abilities),mx,my);g.pose().popPose();
            }
            String evolutions=dossier.evolutions().isEmpty()?tr("pokelab.biology.no_evolution"):String.join(", ",dossier.evolutions().stream().map(e->speciesName(e.species())+(e.form().isEmpty()?"":" ("+e.form()+")")).toList());
            line(g,tr("pokelab.biology.evolutions"),175,199,0xffa5e3d4,150);
            line(g,evolutions,175,209,0xffdceeea,150);
            if(mx>=leftPos+170&&mx<leftPos+330&&my>=topPos+198&&my<topPos+219){g.pose().pushPose();g.pose().translate(-leftPos,-topPos,0);g.renderTooltip(font,Component.literal(evolutions),mx,my);g.pose().popPose();}
        }else line(g,tr("pokelab.biology.unavailable"),15,110,0xffe6c46a,145);
        line(g,tr("pokelab.biology.habitats"),15,143,0xffa5e3d4,145);
        boolean any=false;
        for(int i=1;i<JournalRules.ROWS;i++){
            String biome=menu.name(i);if(biome.isEmpty())continue;any=true;
            String key="biome."+biome.replace(':','.');
            line(g,localized(key,biome),15,143+i*9,0xffdceeea,145);
        }
        if(!any)line(g,tr("pokelab.biology.no_habitats"),15,155,0xffa4c4c6,145);
        int flags=menu.formFlags();
        String status=flags==0?tr("pokelab.biology.form_unknown"):flags==3?tr("pokelab.biology.both_seen"):flags==VariantLog.SHINY?tr("pokelab.biology.shiny_seen"):tr("pokelab.biology.normal_seen");
        line(g,status,15,201,flags==0?0xffa4c4c6:0xffe6c46a,145);
        line(g,menu.scans(0)>0?tr("pokelab.journal.scans",menu.scans(0))+" | "+tr("pokelab.journal.range",menu.min(0),menu.max(0)):tr("pokelab.journal.legacy"),15,217,0xffa5d6cb,150);
    }
}
