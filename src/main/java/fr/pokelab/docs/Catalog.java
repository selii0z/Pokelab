package fr.pokelab.docs;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
public final class Catalog {
 public record Doc(int id,String category,String title,int width,int height) {
 public Doc(int id,String category,String title){this(id,category,title,3840,2560);}
 public float ratio(){return (float)width/height;}
 public boolean personal(){return id>=31;}
 public ResourceLocation customTexture(){return ResourceLocation.fromNamespaceAndPath(DatabaseMod.ID,"personal/"+id);}
 public int thumbWidth(){return personal()?width:1800;}
 public int thumbHeight(){return personal()?height:1200;}
 public ResourceLocation texture(){if(personal())return customTexture();return ResourceLocation.fromNamespaceAndPath(DatabaseMod.ID,"textures/gui/posters/"+String.format(java.util.Locale.ROOT,"%02d",id)+".png");}
 public ResourceLocation hd(){if(personal())return customTexture();return ResourceLocation.fromNamespaceAndPath(DatabaseMod.ID,"textures/gui/hd/"+String.format(java.util.Locale.ROOT,"%02d",id)+".png");}
 public String label(){return String.format(java.util.Locale.ROOT,"%02d — %s",id,title);}
 }
 public static final List<Doc> DOCS=List.of(
 new Doc(1,"Général","Cycle de production et d’optimisation"),
 new Doc(2,"Général","Équipement : recettes essentielles"),
 new Doc(3,"Botanique","Serre botanique"),
 new Doc(4,"Botanique","Cultures : rendement unitaire"),
 new Doc(5,"Botanique","Baies : double fonction"),
 new Doc(6,"Pharmacie","Fabriquer les vitamines"),
 new Doc(7,"Pharmacie","Cadence unitaire"),
 new Doc(8,"Cuisine","Les mochis EV"),
 new Doc(9,"Cuisine","Poké Snacks"),
 new Doc(10,"Génétique","Cycle de reproduction"),
 new Doc(11,"Génétique","Probabilités des 6 IV"),
 new Doc(12,"Génétique","Groupes d’œufs"),
 new Doc(13,"Entraînement","Maîtriser les EV"),
 new Doc(14,"Entraînement","La matrice des natures"),
 new Doc(15,"Entraînement","Aromates : modifier la nature"),
 new Doc(16,"Combat","Objets tenus"),
 new Doc(17,"Entraînement","Objets Pouvoir"),
 new Doc(18,"Entraînement","Contrôle et correction"),
 new Doc(19,"Pharmacie","Restaurer les PV"),
 new Doc(20,"Pharmacie","Altérations de statut"),
 new Doc(21,"Pharmacie","PP et réanimation"),
 new Doc(22,"Capture","Les Balls classiques"),
 new Doc(23,"Capture","Les Balls situationnelles"),
 new Doc(24,"Combat","Fabriquer les objets Choix"),
 new Doc(25,"Combat","Recettes des objets Pouvoir"),
 new Doc(26,"Botanique","Les baies de combat"),
 new Doc(27,"Combat","Niveaux de statistiques"),
 new Doc(28,"Combat","Comprendre les dégâts"),
 new Doc(29,"Combat","Tableau des types"));
 public static final List<String> CATEGORIES=List.of("Tout","Général","Botanique","Génétique","Pharmacie","Cuisine","Entraînement","Capture","Combat","Personnalisé","Favoris");
 public static final int FIRST=31,LAST=38;
 private static final java.util.concurrent.ConcurrentSkipListMap<Integer,Doc> PERSONAL=new java.util.concurrent.ConcurrentSkipListMap<>();
 public static boolean validId(int id){return (id>=1&&id<=29)||(id>=FIRST&&id<=LAST);}
 public static Doc find(int id){return id>=1&&id<=29?DOCS.get(id-1):PERSONAL.get(id);}
 public static Doc byId(int id){Doc d=find(id);return d!=null?d:DOCS.getFirst();}
 public static float ratio(int id){return byId(id).ratio();}
 public static List<Doc> docs(){var list=new java.util.ArrayList<>(DOCS);list.addAll(PERSONAL.values());return List.copyOf(list);}
 public static void addPersonal(int id,String title,int w,int h){if(id>=FIRST&&id<=LAST)PERSONAL.put(id,new Doc(id,"Personnalisé",title,w,h));}
 public static void clearPersonal(){PERSONAL.clear();}
}
