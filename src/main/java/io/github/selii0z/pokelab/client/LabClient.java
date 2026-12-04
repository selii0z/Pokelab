package io.github.selii0z.pokelab.client;
import io.github.selii0z.pokelab.LabContent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid="pokelab",bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class LabClient {
    @SubscribeEvent public static void registerRenderers(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers event){
        event.registerBlockEntityRenderer(LabContent.EXCEPTIONAL_CHAMBER_ENTITY.get(),ExceptionalChamberRenderer::new);
    }
    @SubscribeEvent public static void registerScreens(RegisterMenuScreensEvent event){
        event.register(LabContent.SYNTHESIZER_MENU.get(),SynthesizerScreen::new);
        event.register(LabContent.GENERATOR_MENU.get(),GeneratorScreen::new);
        event.register(LabContent.INCUBATOR_MENU.get(),IncubatorScreen::new);
        event.register(LabContent.INCUBATOR_2_MENU.get(),IncubatorScreen::new);
        event.register(LabContent.INCUBATOR_3_MENU.get(),IncubatorScreen::new);
        event.register(LabContent.CRYO_MENU.get(),CryoScreen::new);
        event.register(LabContent.RADAR_MENU.get(),RadarScreen::new);
        event.register(LabContent.RADAR_2_MENU.get(),RadarScreen::new);
        event.register(LabContent.RADAR_3_MENU.get(),RadarScreen::new);
        event.register(LabContent.ANALYZER_MENU.get(),AnalyzerScreen::new);
        event.register(LabContent.JOURNAL_MENU.get(),JournalScreen::new);
        event.register(LabContent.FOSSIL_STATION_MENU.get(),FossilStationScreen::new);
        event.register(LabContent.CLEANER_MENU.get(),CleanerScreen::new);
        event.register(LabContent.PURIFIER_MENU.get(),PurifierScreen::new);
        event.register(LabContent.EXTRACTOR_MENU.get(),ExtractorScreen::new);
        event.register(LabContent.GENETIC_MENU.get(),GeneticScreen::new);
        event.register(LabContent.SPECTROMETER_MENU.get(),SpectrometerScreen::new);
        event.register(LabContent.CRYSTALLIZER_MENU.get(),CrystallizerScreen::new);
        event.register(LabContent.EXCEPTIONAL_CHAMBER_MENU.get(),ExceptionalChamberScreen::new);
        event.register(LabContent.CONTROLLER_MENU.get(),ControllerScreen::new);
        event.register(LabContent.COLLABORATOR_MENU.get(),CollaboratorScreen::new);
    }
}
