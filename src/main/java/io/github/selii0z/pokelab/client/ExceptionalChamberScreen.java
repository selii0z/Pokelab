package io.github.selii0z.pokelab.client;
import io.github.selii0z.pokelab.chromatology.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
public final class ExceptionalChamberScreen extends AbstractContainerScreen<ExceptionalChamberMenu>{
    private final Button[] pages=new Button[2],recipes=new Button[3];
    private Button start,recover,dismiss,power;
    private static final String PREFIX="pokelab.exceptional.";
    private static final int VIOLET=0xffa77be6;
    public ExceptionalChamberScreen(ExceptionalChamberMenu menu,Inventory inv,Component title){
        super(menu,inv,title);imageWidth=348;imageHeight=252;inventoryLabelY=160;
    }
    private void send(int id){if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);}
    @Override protected void init(){
        super.init();
        for(int i=0;i<2;i++){
            final int page=i;
            pages[i]=addRenderableWidget(LabUi.button(UiStyle.CHROMATIC,Component.literal(Integer.toString(i+1)),b->send(10+page))
                .bounds(leftPos+118+i*25,topPos+27,23,18).tab().build());
        }
        for(int i=0;i<3;i++){
            final int selected=i;
            recipes[i]=addRenderableWidget(LabUi.button(UiStyle.CHROMATIC,Component.translatable(PREFIX+"recipe."+i),b->send(20+selected))
                .bounds(leftPos+180,topPos+26+i*20,160,18).tab().build());
        }
        start=addRenderableWidget(LabUi.button(UiStyle.CHROMATIC,Component.translatable(PREFIX+"disabled"),b->send(menu.startArmed()?menu.confirmationToken():0))
            .bounds(leftPos+180,topPos+220,160,22).build());
        start.active=false;
        power=addRenderableWidget(LabUi.button(UiStyle.CHROMATIC,Component.translatable(PREFIX+"power_on"),b->send(menu.powerEnabled()?13:12))
            .bounds(leftPos+256,topPos+3,84,16).build());
        LabUi.hint(power,PREFIX+"power_hint");
        for(Button page:pages)LabUi.hint(page,PREFIX+"quick_move_hint");
        LabUi.hint(start,PREFIX+"preview_only");
        recover=addRenderableWidget(LabUi.button(UiStyle.CHROMATIC,Component.translatable(PREFIX+"recover"),b->send(menu.confirmationToken()==0?30:menu.confirmationToken()))
            .bounds(leftPos+180,topPos+220,160,22).build());
        dismiss=addRenderableWidget(LabUi.button(UiStyle.CHROMATIC,Component.translatable(PREFIX+"dismiss"),b->send(31))
            .bounds(leftPos+180,topPos+220,50,22).build());
        recover.visible=false;dismiss.visible=false;
        LabUi.hint(recover,PREFIX+"recover_warning");
    }
    @Override public void render(GuiGraphics g,int mx,int my,float dt){
        for(int i=0;i<2;i++)if(pages[i]!=null)pages[i].active=menu.page()!=i;
        for(int i=0;i<3;i++)if(recipes[i]!=null)recipes[i].active=menu.selection()!=i;
        power.active=menu.canConfigurePower();
        power.setMessage(Component.translatable(PREFIX+(menu.powerEnabled()?"power_on":"power_off")));
        boolean recovery=menu.canRecover(),armed=menu.confirmationToken()!=0;
        boolean launching=menu.startArmed();
        start.visible=!recovery;start.active=menu.productionEnabled()&&!menu.locked()&&menu.getCarried().isEmpty();
        start.setX(leftPos+(launching?232:180));start.setWidth(launching?108:160);
        start.setMessage(Component.translatable(PREFIX+(launching?"confirm_start":menu.locked()?"cycle_locked":menu.productionEnabled()?"start":"decision."+menu.decision().name().toLowerCase(java.util.Locale.ROOT))));
        LabUi.hint(start,PREFIX+(launching?"start_warning":"decision."+menu.decision().name().toLowerCase(java.util.Locale.ROOT)));
        recover.visible=recovery;dismiss.visible=armed&&(recovery||launching);
        recover.setX(leftPos+(armed?232:180));
        recover.setWidth(armed?108:160);
        recover.setMessage(Component.translatable(PREFIX+(armed?"confirm_recovery":"recover")));
        super.render(g,mx,my,dt);renderTooltip(g,mx,my);ingredientTooltip(g,mx,my);
    }
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my){
        int x=leftPos,y=topPos;
        LabUi.housing(g,x,y,imageWidth,imageHeight,VIOLET,19);
        LabUi.panel(g,x+5,y+22,169,134,VIOLET);
        LabUi.panel(g,x+5,y+157,169,91,0xff526f7c);
        LabUi.panel(g,x+178,y+22,165,226,VIOLET);
        LabUi.surface(g,x+182,y+85,157,63,0xff63527b,0xff2e243e,UiStyle.BODY);
        for(int i=0;i<6;i++)g.fill(x+185,y+97+i*10,x+336,y+98+i*10,0xff433552);
        LabUi.surface(g,x+183,y+169,155,22,0xff63527b,0xff291f3a,UiStyle.BODY);
        for(int i=0;i<54;i++)LabUi.socket(g,x+8+i%9*18,y+52+i/9*18,0xff58426c);
        LabUi.surface(g,x+238,y+146,24,22,VIOLET,0xff322343,UiStyle.BODY);
        LabUi.socket(g,x+242,y+149,VIOLET);
        for(int row=0;row<3;row++)for(int col=0;col<9;col++)LabUi.socket(g,x+8+col*18,y+172+row*18,0xff526f7c);
        for(int col=0;col<9;col++)LabUi.socket(g,x+8+col*18,y+230,0xff526f7c);
        LabUi.bar(g,x+184,y+182,152,6,menu.energy(),ExceptionalChamberMenu.CAPACITY,VIOLET);
    }
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        LabUi.heading(g,font,title,8,7,244,UiStyle.TEXT);
        LabUi.text(g,font,Component.translatable(PREFIX+"ingredients"),8,32,108,UiStyle.TEXT);
        LabUi.text(g,font,playerInventoryTitle,8,160,160,UiStyle.TEXT);
        var summary=menu.preview();
        // Keep the storage count in the header, below the title and above the slots.
        LabUi.text(g,font,Component.translatable(PREFIX+"occupied",menu.occupiedInputs(),ExceptionalChamberMenu.INPUTS),8,42,108,UiStyle.MUTED);
        int y=88;
        for(var line:summary.lines()){
            int qualified=menu.qualifiedCount(line.item());
            int color=!line.registered()?0xffe6c46a:qualified>=line.required()?0xff79d8bc:qualified<line.present()?0xffe6c46a:0xfff09a94;
            String quantity=line.registered()?qualified+"/"+line.required():"?/"+line.required();
            int qx=336-LabTypography.width(font,quantity);
            LabUi.text(g,font,itemName(line.item()),184,y,Math.max(0,qx-188),UiStyle.TEXT);
            LabTypography.draw(g,font,quantity,qx,y,color,false);
            y+=10;
        }
        LabUi.text(g,font,Component.translatable(PREFIX+"output"),184,153,55,UiStyle.MUTED);
        LabUi.text(g,font,Component.translatable(PREFIX+(summary.registryComplete()?"ids_present":"ids_missing")),262,153,75,summary.registryComplete()?UiStyle.MUTED:0xffe6c46a);
        LabUi.fitted(g,font,LabUi.energy(menu.energy(),ExceptionalChamberMenu.CAPACITY),260,172,146,UiStyle.ENERGY,1f);
        LabUi.text(g,font,Component.translatable(PREFIX+"estimate",summary.minutes(),summary.energyPerTick()),184,193,152,UiStyle.MUTED);
        if(menu.confirmationToken()!=0)
            LabUi.text(g,font,Component.translatable(PREFIX+"confirm_time",(menu.confirmationTicks()+19)/20),184,205,152,0xffe6c46a);
        else if(menu.locked()&&menu.activeRecipeIndex()>=0){
            var active=ExceptionalRecipeGuide.PREVIEW.get(menu.activeRecipeIndex());
            int percent=(int)Math.min(100,(long)menu.progress()*100/active.durationTicks());
            LabUi.text(g,font,Component.translatable(PREFIX+"cycle_progress",menu.activeRecipeIndex()+1,percent,Component.translatable(PREFIX+"state."+menu.cycleState())),184,205,152,VIOLET);
            LabUi.bar(g,184,215,152,3,menu.progress(),active.durationTicks(),VIOLET);
        }else LabUi.text(g,font,Component.translatable(PREFIX+"estimate_cost",LabUi.amount(summary.energy())),184,205,152,VIOLET);
    }
    private Component itemName(String id){
        var key=net.minecraft.resources.ResourceLocation.tryParse(id);
        var items=net.minecraft.core.registries.BuiltInRegistries.ITEM;
        if(key!=null&&items.containsKey(key)&&items.get(key)!=net.minecraft.world.item.Items.AIR)
            return new net.minecraft.world.item.ItemStack(items.get(key)).getHoverName();
        return switch(id){
            case ExceptionalCrystallizationRules.CRYSTAL -> Component.translatable(PREFIX+"recipe.0");
            case ExceptionalCrystallizationRules.CORE -> Component.translatable(PREFIX+"recipe.1");
            case ExceptionalCrystallizationRules.SHARD -> Component.translatable(PREFIX+"raid_shard");
            default -> Component.literal(id.substring(id.indexOf(':')+1).replace('_',' '));
        };
    }
    @Override public boolean mouseClicked(double mx,double my,int button){
        int x=(int)(mx-leftPos),y=(int)(my-topPos);
        if(button==0&&x>=184&&x<=338&&y>=88&&y<148){
            var lines=menu.preview().lines();int i=(y-88)/10;
            if(i<lines.size()){
                var key=net.minecraft.resources.ResourceLocation.tryParse(lines.get(i).item());
                var registry=net.minecraft.core.registries.BuiltInRegistries.ITEM;
                if(key!=null&&registry.containsKey(key)&&RecipeLinks.open(new net.minecraft.world.item.ItemStack(registry.get(key))))return true;
            }
        }
        return super.mouseClicked(mx,my,button);
    }
    private void ingredientTooltip(GuiGraphics g,int mx,int my){
        int x=mx-leftPos,y=my-topPos;
        if(x<184||x>338||y<88||y>=148)return;
        var lines=menu.preview().lines();
        int i=(y-88)/10;
        if(i>=lines.size())return;
        var line=lines.get(i);
        int qualified=menu.qualifiedCount(line.item());
        Component info=Component.translatable(PREFIX+(line.registered()?"ingredient_qualified":"ingredient_unresolved"),itemName(line.item()),qualified,line.required(),line.present()-qualified);
        g.renderTooltip(font,info,mx,my);
    }
}
