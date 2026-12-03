package io.github.selii0z.pokelab.automation;
/** Zero allows all recipes; positive values select a fixed machine-specific recipe. */
public final class RecipeFilter {
    private RecipeFilter(){}
    public static int restore(int value,int recipes){return value>=0&&value<=recipes?value:0;}
    public static int next(int current,int recipes){return (restore(current,recipes)+1)%(recipes+1);}
    public static boolean allows(int filter,int recipe){return recipe>0&&(filter==0||filter==recipe);}
}
