package fr.pokelab.docs;
/** Normalized source centre, zoom relative to the minimum full-coverage crop. */
public record Crop(float x,float y,float zoom){
 public static final Crop NONE=new Crop(.5f,.5f,0f);
 public static final Crop CENTER=new Crop(.5f,.5f,1f);
 public static final float MAX_ZOOM=10f;
 public static float ratio(int span){return span==2?30f/20f:14f/25.5f;}
 public boolean valid(){return Float.isFinite(x)&&Float.isFinite(y)&&Float.isFinite(zoom)&&x>=0&&x<=1&&y>=0&&y<=1&&(zoom==0||(zoom>=1&&zoom<=MAX_ZOOM));}
 public boolean enabled(){return zoom>=1;}
 public float width(float ratio,float source){return Math.min(1f,ratio/source)/Math.max(1f,zoom);}
 public float height(float ratio,float source){return Math.min(1f,source/ratio)/Math.max(1f,zoom);}
 public Crop clamp(float ratio,float source){if(!Float.isFinite(x)||!Float.isFinite(y)||!Float.isFinite(zoom)||!enabled())return NONE;float w=width(ratio,source)/2,h=height(ratio,source)/2;return new Crop(Math.max(w,Math.min(1-w,x)),Math.max(h,Math.min(1-h,y)),zoom);}
 public float u0(float ratio,float source){return clamp(ratio,source).x()-width(ratio,source)/2;}
 public float v0(float ratio,float source){return clamp(ratio,source).y()-height(ratio,source)/2;}
}
