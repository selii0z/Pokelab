package io.github.selii0z.pokelab.research;
import java.util.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
public final class ResearchData extends SavedData {
    private static final Factory<ResearchData> FACTORY=new Factory<>(ResearchData::new, ResearchData::load);
    private final Map<UUID,ResearchProfile> profiles=new HashMap<>();
    private final Map<UUID,Set<String>> discoveries=new HashMap<>();
    private final Map<UUID,Map<String,Observation>> journal=new HashMap<>();
    private final Map<UUID,io.github.selii0z.pokelab.chromatology.ChromaticLog> chromatic=new HashMap<>();
    private final Map<UUID,Integer> chromaticMilestones=new HashMap<>(),essenceClaims=new HashMap<>();
    public int essenceClaims(UUID id){return essenceClaims.getOrDefault(id,0);}
    /** Independent from XP claims, so older milestones retain access to their material reward. */
    public boolean reserveEssence(UUID id,io.github.selii0z.pokelab.chromatology.ChromaticMilestone goal){
        int flags=essenceClaims(id);
        if(!read(id).unlocked().contains(Technology.CHROMATOLOGY)||!goal.eligible(chromatic(id).speciesCount(),flags))return false;
        essenceClaims.put(id,flags|goal.bit());setDirty();return true;
    }
    public int chromaticMilestones(UUID id){return chromaticMilestones.getOrDefault(id,0);}
    public boolean claimChromaticMilestone(UUID id,io.github.selii0z.pokelab.chromatology.ChromaticMilestone goal){
        var profile=read(id);int flags=chromaticMilestones(id);
        if(!profile.unlocked().contains(Technology.CHROMATOLOGY)||profile.xp()>=ResearchProfile.MAX||!goal.eligible(chromatic(id).speciesCount(),flags))return false;
        award(id,goal.reward);chromaticMilestones.put(id,flags|goal.bit());setDirty();return true;
    }
    public io.github.selii0z.pokelab.chromatology.ChromaticLog chromatic(UUID id){return chromatic.computeIfAbsent(id,k->new io.github.selii0z.pokelab.chromatology.ChromaticLog());}
    public io.github.selii0z.pokelab.chromatology.ChromaticLog.Result recordChromatic(UUID id,String species,String form){
        if(!read(id).unlocked().contains(Technology.CHROMATOLOGY))return io.github.selii0z.pokelab.chromatology.ChromaticLog.Result.INVALID;
        var result=chromatic(id).record(species,form);
        if(result==io.github.selii0z.pokelab.chromatology.ChromaticLog.Result.NEW_SPECIES)award(id,io.github.selii0z.pokelab.chromatology.ChromaticLog.REWARD);
        if(result==io.github.selii0z.pokelab.chromatology.ChromaticLog.Result.NEW_FORM)setDirty();
        return result;
    }
    private final Map<UUID,Set<String>> fossils=new HashMap<>();
    private final Map<UUID,Integer> fossilMilestones=new HashMap<>();
    public Set<String> fossilDiscoveries(UUID id){return Set.copyOf(fossils.getOrDefault(id,Set.of()));}
    public int fossilMilestones(UUID id){return fossilMilestones.getOrDefault(id,0);}
    public boolean claimFossilMilestone(UUID id,io.github.selii0z.pokelab.paleontology.FossilMilestone goal){
        var profile=read(id);int flags=fossilMilestones(id);
        if(!profile.unlocked().contains(Technology.PALEONTOLOGY)||profile.xp()>=ResearchProfile.MAX||!goal.eligible(fossils.getOrDefault(id,Set.of()).size(),flags))return false;
        award(id,goal.reward);fossilMilestones.put(id,flags|goal.bit());setDirty();return true;
    }
    public boolean hasFossil(UUID id,String fossil){return fossils.getOrDefault(id,Set.of()).contains(fossil);}
    public boolean recordFossil(UUID id,String fossil){
        var profile=read(id);
        if(!profile.unlocked().contains(Technology.PALEONTOLOGY))return false;
        if(!io.github.selii0z.pokelab.paleontology.FossilRules.record(fossils.computeIfAbsent(id,k->new HashSet<>()),fossil))return false;
        award(id,io.github.selii0z.pokelab.paleontology.FossilRules.REWARD);return true;
    }
    private final Map<UUID,Map<String,SpeciesStudy>> studies=new HashMap<>();
    public SpeciesStudy study(UUID id,String species){
        var study=studies.getOrDefault(id,Map.of()).get(species);return study==null?new SpeciesStudy():study;
    }
    public void recordSpecimen(UUID id,String species,UUID pokemon,boolean owned){
        if(!discoveries.getOrDefault(id,Set.of()).contains(species))return;
        if(studies.computeIfAbsent(id,k->new HashMap<>()).computeIfAbsent(species,k->new SpeciesStudy()).observe(pokemon,owned))setDirty();
    }
    public int studyPercent(UUID id,String species){return study(id,species).percent(habitats(id,species).size(),variants(id,species));}
    public int completedStudies(UUID id){
        int completed=0;
        var playerStudies=studies.getOrDefault(id,Map.of());var playerHabitats=habitats.getOrDefault(id,Map.of());
        for(var entry:playerStudies.entrySet()){
            var habitat=playerHabitats.get(entry.getKey());
            if(habitat!=null&&entry.getValue().coreComplete(habitat.size()))completed++;
        }
        return completed;
    }
    public boolean claimStudy(UUID id,String species,StudyGoal goal){
        if(!discoveries.getOrDefault(id,Set.of()).contains(species))return false;
        var p=read(id);if(!p.unlocked().contains(Technology.BIOLOGY))return false;
        var study=studies.computeIfAbsent(id,k->new HashMap<>()).computeIfAbsent(species,k->new SpeciesStudy());
        boolean ok=study.claim(goal,habitats(id,species).size(),variants(id,species),p);
        if(ok)setDirty();return ok;
    }
    private final Map<UUID,Map<String,VariantLog>> variants=new HashMap<>();
    public VariantLog variants(UUID id,String species){
        var log=variants.getOrDefault(id,Map.of()).get(species);return log==null?new VariantLog():log;
    }
    public void recordVariant(UUID id,String species,String form,boolean shiny){
        if(!discoveries.getOrDefault(id,Set.of()).contains(species))return;
        if(variants.computeIfAbsent(id,k->new HashMap<>()).computeIfAbsent(species,k->new VariantLog()).record(form,shiny))setDirty();
    }
    private final Map<UUID,Map<String,HabitatLog>> habitats=new HashMap<>();
    public List<String> habitats(UUID id,String species){
        var log=habitats.getOrDefault(id,Map.of()).get(species);return log==null?List.of():log.entries();
    }
    public void recordHabitat(UUID id,String species,String biome){
        if(!discoveries.getOrDefault(id,Set.of()).contains(species))return;
        if(habitats.computeIfAbsent(id,k->new HashMap<>()).computeIfAbsent(species,k->new HabitatLog()).record(biome))setDirty();
    }
    private final Map<UUID,MissionProgress> missions=new HashMap<>();
    private static long today(){return java.time.LocalDate.now(java.time.ZoneOffset.UTC).toEpochDay();}
    public MissionProgress missions(UUID id){
        var m=missions.computeIfAbsent(id,k->new MissionProgress());
        if(m.advance(today()))setDirty();return m;
    }
    public boolean claim(UUID id,Mission mission){
        var p=profiles.computeIfAbsent(id,k->new ResearchProfile());
        var m=missions(id);
        boolean ok=m.claim(mission,observedCount(id),today(),p);setDirty();return ok;
    }
    private static List<String> strings(CompoundTag t,String key,int limit){
        var list=t.getList(key,net.minecraft.nbt.Tag.TAG_STRING);List<String> result=new ArrayList<>();
        for(int i=0;i<Math.min(limit,list.size());i++)result.add(list.getString(i));
        return result;
    }
    private static net.minecraft.nbt.ListTag tags(Collection<String> values){
        var list=new net.minecraft.nbt.ListTag();values.stream().sorted().forEach(s->list.add(net.minecraft.nbt.StringTag.valueOf(s)));return list;
    }
    private final Map<UUID,List<String>> sortedDiscoveries=new HashMap<>();
    public List<String> observedSpecies(UUID id){
        if(!discoveries.containsKey(id))return List.of();
        return sortedDiscoveries.computeIfAbsent(id,k->discoveries.get(k).stream().sorted().toList());
    }
    public Observation observation(UUID id,String species){return journal.getOrDefault(id,Map.of()).getOrDefault(species,Observation.unknown());}
    public boolean observe(UUID id,String species,int level,long tick){
        if(!DiscoveryRules.valid(species)||level<1||level>100||tick<0)return false;
        boolean first=observe(id,species);
        missions(id).observe(species,today());
        var entries=journal.computeIfAbsent(id,k->new HashMap<>());
        entries.put(species,entries.getOrDefault(species,Observation.unknown()).record(level,tick));
        setDirty();return first;
    }
    public int observedCount(UUID id){return discoveries.getOrDefault(id,Set.of()).size();}
    public boolean observe(UUID id,String species){
        if(!DiscoveryRules.valid(species)||!DiscoveryRules.record(discoveries.computeIfAbsent(id,k->new HashSet<>()),species)) return false;
        sortedDiscoveries.remove(id);award(id,DiscoveryRules.REWARD); return true;
    }
    public static ResearchData get(MinecraftServer server){
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY,"pokelab_research");
    }
    public ResearchProfile read(UUID id){return profiles.getOrDefault(id,new ResearchProfile());}
    public void award(UUID id,long amount){profiles.computeIfAbsent(id,k->new ResearchProfile()).award(amount);setDirty();}
    public ResearchProfile.Result unlock(UUID id,Technology tech){
        ResearchProfile.Result result=profiles.computeIfAbsent(id,k->new ResearchProfile()).unlock(tech);
        if(result==ResearchProfile.Result.UNLOCKED)setDirty();return result;
    }
    public static ResearchData load(CompoundTag root,HolderLookup.Provider lookup){
        ResearchData data=new ResearchData();CompoundTag players=root.getCompound("players");
        for(String key:players.getAllKeys()){
            UUID id;try{id=UUID.fromString(key);}catch(IllegalArgumentException ex){continue;}
            CompoundTag entry=players.getCompound(key);EnumSet<Technology> known=EnumSet.noneOf(Technology.class);
            CompoundTag flags=entry.getCompound("unlocked");
            for(Technology t:Technology.values())if(flags.getBoolean(t.name()))known.add(t);
            data.profiles.put(id,ResearchProfile.restore(entry.getLong("xp"),entry.getLong("points"),known));
            var observed=entry.getList("observed",net.minecraft.nbt.Tag.TAG_STRING);
            Set<String> species=new HashSet<>();
            for(int i=0;i<observed.size();i++) species.add(observed.getString(i));
            data.discoveries.put(id,species);
            var history=entry.getCompound("journal");Map<String,Observation> records=new HashMap<>();
            for(String s:history.getAllKeys())if(species.contains(s)){
                var t=history.getCompound(s);var o=Observation.restore(t.getInt("count"),t.getInt("min"),t.getInt("max"),t.getLong("first"),t.getLong("last"));
                if(o.count()>0)records.put(s,o);
            }
            data.journal.put(id,records);
            Map<String,HabitatLog> logs=new HashMap<>();var locations=entry.getCompound("habitats");
            for(String s:locations.getAllKeys())if(species.contains(s)){
                HabitatLog log=new HabitatLog();for(String biome:strings(locations,s,HabitatLog.LIMIT))log.record(biome);if(!log.entries().isEmpty())logs.put(s,log);
            }
            data.habitats.put(id,logs);
            Map<String,VariantLog> forms=new HashMap<>();var allVariants=entry.getCompound("variants");
            for(String s:allVariants.getAllKeys())if(species.contains(s)){
                VariantLog log=new VariantLog();var saved=allVariants.getCompound(s);
                for(String form:saved.getAllKeys())log.merge(form,saved.getInt(form));
                if(!log.entries().isEmpty())forms.put(s,log);
            }
            data.variants.put(id,forms);
            Map<String,SpeciesStudy> progress=new HashMap<>();var allStudies=entry.getCompound("studies");
            for(String s:allStudies.getAllKeys())if(species.contains(s)){
                var t=allStudies.getCompound(s);List<UUID> ids=new ArrayList<>();
                for(String value:strings(t,"specimens",StudyGoal.SPECIMENS.target))try{ids.add(UUID.fromString(value));}catch(IllegalArgumentException ignored){}
                progress.put(s,SpeciesStudy.restore(ids,t.getBoolean("owned"),t.getInt("claimed")));
            }
            data.studies.put(id,progress);
            Set<String> fossils=new HashSet<>();for(String fossil:strings(entry,"fossils",4096))io.github.selii0z.pokelab.paleontology.FossilRules.record(fossils,fossil);data.fossils.put(id,fossils);
            data.fossilMilestones.put(id,io.github.selii0z.pokelab.paleontology.FossilMilestone.safeFlags(entry.getInt("fossilMilestones")));
            data.chromaticMilestones.put(id,io.github.selii0z.pokelab.chromatology.ChromaticMilestone.safeFlags(entry.getInt("chromaticMilestones")));
            data.essenceClaims.put(id,io.github.selii0z.pokelab.chromatology.ChromaticMilestone.safeFlags(entry.getInt("essenceClaims")));
            var chromaticTag=entry.getCompound("chromatic");
            var log=data.chromatic(id);
            for(String speciesId:chromaticTag.getAllKeys()){
                if(log.speciesCount()>=io.github.selii0z.pokelab.chromatology.ChromaticLog.MAX_SPECIES)break;
                for(String form:strings(chromaticTag,speciesId,io.github.selii0z.pokelab.chromatology.ChromaticLog.MAX_FORMS))log.record(speciesId,form);
            }
            if(entry.contains("missions")){
                var m=entry.getCompound("missions");
                data.missions.put(id,MissionProgress.restore(m.getLong("day"),m.getLong("week"),m.getInt("claimed"),strings(m,"daily",Mission.DAILY.target),strings(m,"weekly",Mission.WEEKLY.target)));
            }
        }return data;
    }
    @Override public CompoundTag save(CompoundTag root,HolderLookup.Provider lookup){
        CompoundTag players=new CompoundTag();
        profiles.forEach((id,profile)->{
            CompoundTag entry=new CompoundTag();entry.putLong("xp",profile.xp());entry.putLong("points",profile.points());
            CompoundTag flags=new CompoundTag();profile.unlocked().forEach(t->flags.putBoolean(t.name(),true));
            entry.put("unlocked",flags);
            var observed=new net.minecraft.nbt.ListTag();
            discoveries.getOrDefault(id,Set.of()).stream().sorted().forEach(s->observed.add(net.minecraft.nbt.StringTag.valueOf(s)));
            entry.put("observed",observed);
            CompoundTag history=new CompoundTag();
            journal.getOrDefault(id,Map.of()).forEach((species,o)->{
                if(o.count()==0)return;
                CompoundTag t=new CompoundTag();t.putInt("count",o.count());t.putInt("min",o.minimum());t.putInt("max",o.maximum());t.putLong("first",o.first());t.putLong("last",o.last());history.put(species,t);
            });
            entry.put("journal",history);
            CompoundTag locations=new CompoundTag();habitats.getOrDefault(id,Map.of()).forEach((species,log)->{if(!log.entries().isEmpty())locations.put(species,tags(log.entries()));});entry.put("habitats",locations);
            CompoundTag formTags=new CompoundTag();variants.getOrDefault(id,Map.of()).forEach((species,log)->{CompoundTag t=new CompoundTag();log.entries().forEach(t::putInt);formTags.put(species,t);});entry.put("variants",formTags);
            CompoundTag studyTags=new CompoundTag();studies.getOrDefault(id,Map.of()).forEach((species,study)->{
                CompoundTag t=new CompoundTag();t.put("specimens",tags(study.specimens().stream().map(UUID::toString).toList()));t.putBoolean("owned",study.owned());t.putInt("claimed",study.flags());studyTags.put(species,t);
            });entry.put("studies",studyTags);entry.put("fossils",tags(fossils.getOrDefault(id,Set.of())));entry.putInt("fossilMilestones",fossilMilestones(id));
            CompoundTag chromaticTag=new CompoundTag();
            var chromaticLog=chromatic.get(id);if(chromaticLog!=null)chromaticLog.entries().forEach((speciesId,forms)->chromaticTag.put(speciesId,tags(forms)));
            entry.put("chromatic",chromaticTag);entry.putInt("chromaticMilestones",chromaticMilestones(id));entry.putInt("essenceClaims",essenceClaims(id));
            MissionProgress m=missions.get(id);
            if(m!=null){CompoundTag t=new CompoundTag();t.putLong("day",m.day());t.putLong("week",m.week());t.putInt("claimed",m.flags());t.put("daily",tags(m.daily()));t.put("weekly",tags(m.weekly()));entry.put("missions",t);}
            players.put(id.toString(),entry);
        });root.putInt("schema",11);root.put("players",players);return root;
    }
}
