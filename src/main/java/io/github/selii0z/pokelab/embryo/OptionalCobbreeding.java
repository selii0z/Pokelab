package io.github.selii0z.pokelab.embryo;
import com.cobblemon.mod.common.api.pokemon.PokemonProperties;
import net.minecraft.world.item.ItemStack;
/** Isolated optional dependency. CI verifies the signature against Cobbreeding 2.2.2 NeoForge. */
final class OptionalCobbreeding {
    private OptionalCobbreeding(){}
    static boolean encryptionEnabled(){return ludichat.cobbreeding.Cobbreeding.INSTANCE.getConfig().getEggEncryptionEnabled();}
    static PokemonProperties read(ItemStack copy){
        return ludichat.cobbreeding.EggUtilities.extractProperties(copy);
    }
}
