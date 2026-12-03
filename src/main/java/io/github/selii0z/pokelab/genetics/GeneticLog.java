package io.github.selii0z.pokelab.genetics;
final class GeneticLog {
    private static final org.slf4j.Logger LOG=com.mojang.logging.LogUtils.getLogger();
    private GeneticLog(){}
    static void failed(RuntimeException ex){LOG.error("Pokelab genetic mutation failed after reserving the resource and UUID budget; administrator review required",ex);}
}
