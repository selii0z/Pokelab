package io.github.selii0z.pokelab.embryo;
/** Presence classification only: never decrypt or print the payload. */
public final class EggPrivacyRules {
    private EggPrivacyRules(){}
    public enum State { NOT_EGG, PLAINTEXT, ENCRYPTED_FIELD_ONLY, UNKNOWN }
    public static State classify(boolean egg,boolean plain,boolean encrypted){
        if(!egg)return State.NOT_EGG;
        if(plain)return State.PLAINTEXT;
        return encrypted?State.ENCRYPTED_FIELD_ONLY:State.UNKNOWN;
    }
}
