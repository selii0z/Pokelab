import io.github.selii0z.pokelab.research.*;
public class OsPreferencesTest{
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("Check "+n);}
 public static void main(String[] args){
  var p=OsPreferences.DEFAULT;
  check(p.theme()==0&&p.favorites()==0);check(p.favoriteAt(0)==-1);
  p=p.toggle(8).toggle(0).toggle(3);check(p.favoriteAt(0)==0&&p.favoriteAt(1)==3&&p.favoriteAt(2)==8);
  check(!p.canToggle(1)&&p.toggle(1).equals(p));check(p.canToggle(8));check(!p.favorite(-1)&&!p.favorite(12));
  p=p.toggle(8).toggle(11);check(p.favorite(11)&&!p.favorite(8));check(p.favoriteAt(3)==-1);
  var saved=p;for(int i=0;i<4;i++)p=p.nextTheme();check(p.equals(saved));
  check(new OsPreferences(99,-1).equals(new OsPreferences(0,7)));
  check(new OsPreferences(-1,1<<20).equals(OsPreferences.DEFAULT));
  check(p.toggle(-1).equals(p)&&p.toggle(12).equals(p));
  check(OsPreferences.FAVORITE_FIRST>JournalRules.UNLOCK_BASE+Technology.values().length-1);
  check(OsPreferences.FAVORITE_LAST<100);
  check(LabApplication.values().length==12);
  for(var app:LabApplication.values())check(OsPreferences.FAVORITE_FIRST+app.ordinal()<=OsPreferences.FAVORITE_LAST);
  System.out.println("PASS: "+n+" checks (OS themes, favorite limits and button ranges)");
 }
}
