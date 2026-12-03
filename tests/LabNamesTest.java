import io.github.selii0z.pokelab.energy.LabNames;
public class LabNamesTest{
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("Check "+n);}
 public static void main(String[] args){
  check("ADN - extraction 1".equals(LabNames.validate("  ADN - extraction 1  ")));
  check("Équipe génétique".equals(LabNames.validate("Équipe génétique")));
  check("".equals(LabNames.validate("  ")));
  check(LabNames.validate("x".repeat(32))!=null);
  check(LabNames.validate("x".repeat(33))==null);
  check(LabNames.validate("abc\ndef")==null);
  check(LabNames.validate("abc\u00a7c")==null);
  check(LabNames.validate("abc\u202e")==null);
  check(LabNames.validate("abc\u2028def")==null);
  check(LabNames.validate(null)==null);
  check(LabNames.restore("x".repeat(33)).isEmpty());
  check(LabNames.restore("Groupe 4").equals("Groupe 4"));
  System.out.println("PASS: "+n+" checks (bounded plain text labels)");
 }
}
