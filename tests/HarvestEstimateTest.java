import io.github.selii0z.pokelab.research.*;
public class HarvestEstimateTest {
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("Check "+n);}
 public static void main(String[] args){
  check(HarvestEstimate.probability(false)==.005&&HarvestEstimate.probability(true)==.02);
  check(HarvestEstimate.expected(false,200)==1&&HarvestEstimate.expected(true,50)==1);
  check(Math.abs(HarvestEstimate.atLeastOne(false,1)-.005)<1e-12);
  check(Math.abs(HarvestEstimate.atLeastOne(true,100)-(1-Math.pow(.98,100)))<1e-12);
  for(boolean deep:new boolean[]{false,true}){
    int q=HarvestEstimate.forConfidence(deep,.95);
    check(HarvestEstimate.atLeastOne(deep,q)>=.95);
    check(HarvestEstimate.atLeastOne(deep,q-1)<.95);
  }
  check(HarvestEstimate.forConfidence(false,.95)==598&&HarvestEstimate.forConfidence(true,.95)==149);
  check(HarvestEstimate.adjust(1,Integer.MIN_VALUE)==1&&HarvestEstimate.adjust(10000,Integer.MAX_VALUE)==10000);
  check(HarvestEstimate.energy(100)==400000&&HarvestEstimate.seconds(100)==800);
  check(ResourceEntry.values().length==12&&ResourceEntry.at(-1)==ResourceEntry.RAW_SEDIMENT);
  check(ResourceEntry.DNA_CONCENTRATE.linked()==WikiEntry.EXTRACTOR&&ResourceEntry.RAW_CHROMATIC_ESSENCE.linked()==null);
  check(ResourceEntry.at(999)==ResourceEntry.THERMAL_CATALYST);
  System.out.println("PASS: "+n+" checks (resource routes, harvest odds and energy)");
 }
}
