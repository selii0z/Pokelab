package io.github.selii0z.pokelab.client;
/** Presentation only: does not decide whether a server action may run. */
public enum MachineIndicator {
    ACTIVE("active",0xff65dd91), WAIT("wait",0xffe6b15c), POWER("power",0xffe6b15c),
    LOCKED("locked",0xffed8383), OUTPUT("output",0xffe6b15c), READY("ready",0xff79d8bc),
    SIGNAL("signal",0xffe6b15c), OFF("off",0xffa4b2bb), DONE("done",0xff79d8bc);
    public final String key;public final int color;
    MachineIndicator(String key,int color){this.key=key;this.color=color;}
    public static MachineIndicator production(boolean allowed,int status,boolean output,boolean ready,int energy,int cost,boolean automatic,boolean signal){
        if(!allowed)return LOCKED;
        if(status==1)return ACTIVE;
        if(status==2)return POWER;
        if(output)return OUTPUT;
        if(!ready)return WAIT;
        if(automatic&&!signal)return SIGNAL;
        if(cost>0&&energy<cost)return POWER;
        return READY;
    }
}
