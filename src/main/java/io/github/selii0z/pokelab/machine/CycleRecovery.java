package io.github.selii0z.pokelab.machine;
/** Validate saved work strictly: never restore an already completed or mismatched cycle. */
public final class CycleRecovery {
    private CycleRecovery(){}
    public static int restore(int schema,boolean running,int progress,int duration,boolean ready,boolean unchanged){
        return schema==1&&running&&duration>0&&progress>=0&&progress<duration&&ready&&unchanged?progress:-1;
    }
}
