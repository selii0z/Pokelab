package io.github.selii0z.pokelab.embryo;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.logging.LogUtils;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import org.slf4j.Logger;
import java.util.Locale;

/** Cosmetic client filter and read-only server audit. Not a substitute for provider encryption. */
public final class EggPrivacy {
    private static final Logger LOG=LogUtils.getLogger();
    private static final ResourceLocation TIMER=ResourceLocation.fromNamespaceAndPath("cobbreeding","timer");
    private static final ResourceLocation PLAIN=ResourceLocation.fromNamespaceAndPath("cobbreeding","pokemon_properties");
    private static final ResourceLocation ENCRYPTED=ResourceLocation.fromNamespaceAndPath("cobbreeding","egg_info");
    private EggPrivacy(){}
    private static boolean present(ItemStack stack,ResourceLocation id){
        var type=BuiltInRegistries.DATA_COMPONENT_TYPE.get(id);
        return type!=null&&stack.has(type);
    }
    private static boolean isEgg(ItemStack stack){
        if(stack.isEmpty()||!"cobbreeding".equals(BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace()))return false;
        // Handle old eggs and stacks with invalid counts, too. Never match other mods' items.
        return present(stack,TIMER)||present(stack,PLAIN)||present(stack,ENCRYPTED);
    }
    public static void tooltip(ItemTooltipEvent event){
        ItemStack stack=event.getItemStack();
        if(!isEgg(stack)&&!io.github.selii0z.pokelab.incubation.EggTimer.isAtmEgg(stack))return;
        // Lowest event priority removes prior added genetic lore, even advanced tooltips.
        // Another client mod can still override this or inspect unencrypted components.
        var lines=event.getToolTip();
        lines.clear();
        lines.add(Component.translatable("pokelab.privacy.egg"));
        lines.add(Component.translatable("pokelab.privacy.scan"));
    }
    private static String configState(){
        if(!ModList.get().isLoaded("cobbreeding"))return "absent";
        try{return OptionalCobbreeding.encryptionEnabled()?"enabled":"disabled";}
        catch(RuntimeException|LinkageError ex){return "unknown";}
    }
    public static void serverStarted(ServerStartedEvent event){
        String state=configState();
        if(state.equals("disabled"))LOG.warn("PokéLab: Cobbreeding egg encryption is disabled. Clients may read genetics without the analyzer. Back up the world and enable eggEncryptionEnabled; do not delete the encryption key.");
        else if(state.equals("unknown"))LOG.warn("PokéLab: could not verify Cobbreeding egg encryption. Check config/cobbreeding/main.json.");
        else if(state.equals("enabled"))LOG.info("PokéLab: Cobbreeding reports egg encryption enabled. Existing eggs still require an audit.");
    }
    private static EggPrivacyRules.State inspect(ItemStack stack){
        return EggPrivacyRules.classify(isEgg(stack),present(stack,PLAIN),present(stack,ENCRYPTED));
    }
    public static LiteralArgumentBuilder<CommandSourceStack> command(){
        return Commands.literal("eggprivacy").requires(s->s.hasPermission(2))
            .then(Commands.literal("status").executes(c->{
                String state=configState();
                c.getSource().sendSuccess(()->Component.translatable("pokelab.privacy.config."+state),false);
                c.getSource().sendSuccess(()->Component.translatable("pokelab.privacy.audit_hint"),false);
                return 1;
            }))
            .then(Commands.literal("inspect").executes(c->{
                var player=c.getSource().getPlayerOrException();
                var result=inspect(player.getMainHandItem());
                player.sendSystemMessage(Component.translatable("pokelab.privacy.result."+result.name().toLowerCase(Locale.ROOT)));
                return result==EggPrivacyRules.State.NOT_EGG?0:1;
            }));
    }
}
