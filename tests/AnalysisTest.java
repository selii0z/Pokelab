import io.github.selii0z.pokelab.embryo.AnalysisRules;
public class AnalysisTest {
 public static void main(String[] args){
  int checks=0,p=0;for(int i=0;i<100;i++)p=AnalysisRules.advance(p,true,true);
  if(p!=100)throw new AssertionError();checks++;
  if(AnalysisRules.advance(50,true,false)!=50)throw new AssertionError();checks++;
  if(AnalysisRules.advance(50,false,true)!=0)throw new AssertionError();checks++;
  if(AnalysisRules.total(new int[]{31,31,31,31,31,31})!=186)throw new AssertionError();checks++;
  if(AnalysisRules.total(new int[]{31,31,31,31,31,-1})!=-1)throw new AssertionError();checks++;
  if(AnalysisRules.validIv(null)!=-1||AnalysisRules.validIv(32)!=-1)throw new AssertionError();checks++;
  if(!AnalysisRules.validSlot(17)||AnalysisRules.validSlot(18))throw new AssertionError();checks++;
  if(AnalysisRules.text("x".repeat(100)).length()!=48)throw new AssertionError();checks++;
  if(AnalysisRules.perfect(new int[]{31,31,0,31,20,1})!=3)throw new AssertionError();checks++;
  if(AnalysisRules.perfect(new int[]{31,31,31,31,31,-1})!=-1)throw new AssertionError();checks++;
  if(AnalysisRules.DATA_SIZE!=541)throw new AssertionError();checks++;
  System.out.println("PASS: "+checks+" checks (embryo batch analyzer)");
 }
}
