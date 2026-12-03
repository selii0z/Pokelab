package io.github.selii0z.pokelab.client;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
@Mod(value="pokelab",dist=Dist.CLIENT)
public final class LabAudioSetup {
    public LabAudioSetup(ModContainer container){
        container.registerExtensionPoint(IConfigScreenFactory.class, (mc,parent)->new ConfigurationScreen(container,parent));
    }
}
