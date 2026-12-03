package io.github.selii0z.pokelab.chromatology;
import java.util.UUID;
/** Session-bound, monotonic server tick scan. No result if any observed identity field changes. */
public final class ChromaticScan {
    public record Specimen(UUID uuid,String species,String form,boolean shiny){}
    private Specimen sample;
    private long started;
    public boolean start(Specimen p,long now){
        if(sample!=null||p==null||p.uuid()==null||!p.shiny()||!ChromaticLog.validSpecies(p.species())||!ChromaticLog.validForm(p.form())||now<0)return false;
        sample=p;started=now;return true;
    }
    public boolean running(){return sample!=null;}
    public int progress(long now){return sample==null||now<started?0:(int)Math.min(ChromaticLog.TICKS,now-started);}
    public boolean valid(Specimen p,long now){return sample!=null&&sample.equals(p)&&now>=started;}
    public Specimen complete(Specimen p,long now){
        if(!valid(p,now)){cancel();return null;}
        if(progress(now)<ChromaticLog.TICKS)return null;
        Specimen result=sample;cancel();return result;
    }
    public void cancel(){sample=null;}
}
