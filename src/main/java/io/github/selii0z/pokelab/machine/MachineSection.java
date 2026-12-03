package io.github.selii0z.pokelab.machine;
import net.minecraft.util.StringRepresentable;
/** COMPACT is deliberately the default for pre-existing worlds and single-block commands. */
public enum MachineSection implements StringRepresentable {
    COMPACT("compact"), LOWER("lower"), UPPER("upper");
    private final String id;
    MachineSection(String id){this.id=id;}
    @Override public String getSerializedName(){return id;}
}
