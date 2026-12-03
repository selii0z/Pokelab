package io.github.selii0z.pokelab.security;
import net.minecraft.server.level.ServerPlayer;
public interface SecuredMachine {
    MachineAccess security();
    boolean productionResearch(ServerPlayer player);
}
