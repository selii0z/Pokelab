package io.github.selii0z.pokelab.energy;
/** Bounded, plain text labels; no formatting, bidi controls or multiline content. */
public final class LabNames {
    public static final int LIMIT=32;
    private LabNames(){}
    public static String validate(String raw){
        if(raw==null||raw.length()>128)return null;
        String s=raw.strip();
        if(s.length()>LIMIT)return null;
        if(s.codePoints().anyMatch(c->Character.isISOControl(c)||Character.getType(c)==Character.FORMAT||Character.getType(c)==Character.SURROGATE||Character.getType(c)==Character.LINE_SEPARATOR||Character.getType(c)==Character.PARAGRAPH_SEPARATOR||c==0xa7))return null;
        return s;
    }
    public static String restore(String raw){String s=validate(raw);return s==null?"":s;}
}
