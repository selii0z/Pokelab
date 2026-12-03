import io.github.selii0z.pokelab.embryo.EggPrivacyRules;
import static io.github.selii0z.pokelab.embryo.EggPrivacyRules.State.*;
public class EggPrivacyTest {
 public static void main(String[] args){
  int checks=0;
  if(EggPrivacyRules.classify(false,true,true)!=NOT_EGG)throw new AssertionError();checks++;
  if(EggPrivacyRules.classify(true,true,false)!=PLAINTEXT)throw new AssertionError();checks++;
  if(EggPrivacyRules.classify(true,true,true)!=PLAINTEXT)throw new AssertionError();checks++;
  if(EggPrivacyRules.classify(true,false,true)!=ENCRYPTED_FIELD_ONLY)throw new AssertionError();checks++;
  if(EggPrivacyRules.classify(true,false,false)!=UNKNOWN)throw new AssertionError();checks++;
  System.out.println("PASS: "+checks+" checks (egg privacy classification)");
 }
}
