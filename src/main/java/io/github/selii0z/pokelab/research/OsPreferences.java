package io.github.selii0z.pokelab.research;
/** Display-only preferences. Favorites never grant research or access. */
public record OsPreferences(int theme,int favorites) {
    public static final int TAB=12,OPEN=15,NEXT_THEME=16,RESET=17,FAVORITE_FIRST=84,FAVORITE_LAST=95,LIMIT=3;
    public static final int THEMES=4,APP_MASK=(1<<12)-1;
    public static final OsPreferences DEFAULT=new OsPreferences(0,0);
    public OsPreferences {
        theme=theme>=0&&theme<THEMES?theme:0;
        favorites&=APP_MASK;
        while(Integer.bitCount(favorites)>LIMIT)favorites&=~Integer.highestOneBit(favorites);
    }
    public boolean favorite(int app){return app>=0&&app<12&&(favorites&(1<<app))!=0;}
    public boolean canToggle(int app){return app>=0&&app<12&&(favorite(app)||Integer.bitCount(favorites)<LIMIT);}
    public OsPreferences toggle(int app){return canToggle(app)?new OsPreferences(theme,favorites^(1<<app)):this;}
    public OsPreferences nextTheme(){return new OsPreferences((theme+1)%THEMES,favorites);}
    public int favoriteAt(int index){
        if(index<0||index>=LIMIT)return -1;
        int n=0;for(int i=0;i<12;i++)if(favorite(i)&&n++==index)return i;return -1;
    }
}
