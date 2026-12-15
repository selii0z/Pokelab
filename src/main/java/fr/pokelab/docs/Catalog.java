package fr.pokelab.docs;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
public final class Catalog {
 public record Doc(int id,String category,String title) {
 public ResourceLocation texture(){return ResourceLocation.fromNamespaceAndPath(DatabaseMod.ID,"textures/gui/posters/"+String.format(java.util.Locale.ROOT,"%02d",id)+".png");}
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
 new Doc(29,"Combat","Tableau des types"),
 new Doc(31,"Personnalisé","Image personnelle 01"),
 new Doc(32,"Personnalisé","Image personnelle 02"),
 new Doc(33,"Personnalisé","Image personnelle 03"),
 new Doc(34,"Personnalisé","Image personnelle 04"),
 new Doc(35,"Personnalisé","Image personnelle 05"),
 new Doc(36,"Personnalisé","Image personnelle 06"),
 new Doc(37,"Personnalisé","Image personnelle 07"),
 new Doc(38,"Personnalisé","Image personnelle 08"));
 public static boolean validId(int id){return (id>=1&&id<=29)||(id>=31&&id<=38);}
 public static Doc byId(int id){return DOCS.get(id<30?id-1:id-2);}
 public static int indexOf(int id){return id<30?id-1:id-2;}
 public static final int COUNT=37;
 public static final List<String> CATEGORIES=List.of("Tout","Général","Botanique","Génétique","Pharmacie","Cuisine","Entraînement","Capture","Combat","Personnalisé","Favoris");
}
