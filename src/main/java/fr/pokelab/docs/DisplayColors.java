package fr.pokelab.docs;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
@EventBusSubscriber(modid=DatabaseMod.ID,value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
public final class DisplayColors {
 @SubscribeEvent public static void register(RegisterColorHandlersEvent.Block event){
 event.register((s,l,p,i)-> i==0?switch(s.getValue(DisplayBlock.BRIGHTNESS)){case 0->0x666666;case 1->0xB3B3B3;default->0xFFFFFF;}:0xFFFFFF,DatabaseMod.COMPACT.get(),DatabaseMod.WIDE.get());
 }
}
