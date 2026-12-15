package fr.pokelab.docs;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
@EventBusSubscriber(modid=DatabaseMod.ID,value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
public final class DisplayRenderEvents {
 @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers e){e.registerBlockEntityRenderer(DatabaseMod.DISPLAY_CONFIG.get(),DisplayRenderer::new);}
}
