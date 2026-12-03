import io.github.selii0z.pokelab.chromatology.*;
import java.util.UUID;
import static io.github.selii0z.pokelab.chromatology.ChromaticLog.Result.*;
public class ChromaticTest {
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("Check "+n);}
 public static void main(String[] args){
  var log=new ChromaticLog();var scan=new ChromaticScan();var id=new UUID(1,2);
  var shiny=new ChromaticScan.Specimen(id,"cobblemon:pikachu","@standard",true);
  var normal=new ChromaticScan.Specimen(id,"cobblemon:pikachu","@standard",false);
  check(!scan.start(normal,100));check(scan.start(shiny,100));check(!scan.start(shiny,100));
  check(scan.complete(shiny,199)==null&&scan.running());check(scan.complete(normal,200)==null&&!scan.running());
  check(scan.start(shiny,200));check(scan.complete(shiny,300).equals(shiny));check(scan.complete(shiny,301)==null);
  check(log.record(shiny.species(),shiny.form())==NEW_SPECIES);
  check(log.record(shiny.species(),shiny.form())==KNOWN);
  check(log.record(shiny.species(),"regional")==NEW_FORM);check(log.speciesCount()==1&&log.formCount()==2);
  check(log.record("invalid","@standard")==INVALID);
  var copy=new ChromaticLog();log.entries().forEach((s,forms)->forms.forEach(f->copy.record(s,f)));
  check(copy.known(shiny.species(),shiny.form())&&copy.formCount()==2);
  for(int i=0;i<100;i++)log.record(shiny.species(),"test"+i);
  check(log.formCount()==ChromaticLog.MAX_FORMS);
  check(log.record(shiny.species(),"overflow")==INVALID);
  System.out.println("PASS: "+n+" checks (chromatic collection and scan)");
 }
}
