package io.github.selii0z.pokelab.client;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import java.util.ArrayList;
import java.util.List;

/** Read-only recipe diagrams. Never inserted into a menu or sent to the server. */
final class ProductionGuide {
    record Ingredient(String id,int count){
        ItemStack stack(){var idKey=ResourceLocation.tryParse(id);return idKey==null?ItemStack.EMPTY:new ItemStack(BuiltInRegistries.ITEM.get(idKey),count);}
    }
    record Recipe(String label,int ticks,int cost,Ingredient[] inputs,Ingredient output){}
    static Ingredient ingredient(String id,int n){return new Ingredient(id,n);}
    static Recipe recipe(String label,int ticks,int cost,Ingredient output,Ingredient... inputs){return new Recipe(label,ticks,cost,inputs,output);}
    private record Icon(ItemStack stack,int x,int y){}
    private final Recipe[] recipes;
    private final List<Icon> hover=new ArrayList<>();
    ProductionGuide(Recipe... recipes){this.recipes=recipes;}
    void draw(GuiGraphics g,Font font,int x,int y,int accent){
        hover.clear();
        LabUi.text(g,font,Component.translatable("pokelab.ui.recipe_book"),x+8,y,116,UiStyle.TEXT);
        for(int i=0;i<recipes.length;i++){
            Recipe r=recipes[i];int sy=y+13+i*51;
            LabUi.surface(g,x+5,sy,125,48,0xff344653,0xff1b2c38,0xff14212c);
            g.fill(x+7,sy+4,x+8,sy+13,accent);
            LabUi.text(g,font,Component.translatable(r.label),x+10,sy+4,116,accent);
            for(int j=0;j<r.inputs.length;j++)drawIcon(g,font,r.inputs[j],x+10+j*22,sy+16);
            g.fill(x+78,sy+23,x+91,sy+24,accent);for(int j=0;j<4;j++){g.fill(x+88+j,sy+20+j,x+89+j,sy+21+j,accent);g.fill(x+88+j,sy+26-j,x+89+j,sy+27-j,accent);}
            drawIcon(g,font,r.output,x+104,sy+16);
            LabUi.text(g,font,Component.literal((r.ticks/20)+" s  ·  "+String.format(java.util.Locale.ROOT,"%,d",r.ticks*r.cost).replace(',', ' ')+" FE"),x+10,sy+35,116,UiStyle.MUTED);
        }
    }
    private void drawIcon(GuiGraphics g,Font font,Ingredient item,int x,int y){
        ItemStack stack=item.stack();if(stack.isEmpty())return;
        LabUi.socket(g,x,y,0xff314955);
        g.renderItem(stack,x,y);g.renderItemDecorations(font,stack,x,y);
        hover.add(new Icon(stack,x,y));
    }
    void tooltip(GuiGraphics g,Font font,int mx,int my){
        for(Icon icon:hover)if(mx>=icon.x&&mx<icon.x+16&&my>=icon.y&&my<icon.y+16){g.renderTooltip(font,icon.stack,mx,my);return;}
    }
}
