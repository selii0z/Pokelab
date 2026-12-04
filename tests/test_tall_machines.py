"""Static regression checks for the two-cell prototype. No Minecraft runtime."""
from model_states import base_variants
import json
from pathlib import Path
src=Path("src/main/java/io/github/selii0z/pokelab")
res=Path("src/main/resources")
tall=(src/"machine/TallMachineBlock.java").read_text()
assert "MachineSection.COMPACT" in tall
assert "isOutsideBuildHeight(pos)" in tall
assert "isEmptyBlock(pos)" in tall
assert "isUnobstructed(upperState,pos,CollisionContext.empty())" in tall
assert "level.removeBlock(other,false)" in tall
assert "partner.getValue(SECTION)==expected" in tall
assert "lower.getValue(SECTION)==MachineSection.LOWER" in tall
for name,java,entity,states in [
    ("cryostorage","incubation/CryoBlock.java","CryoEntity",12),
    ("dna_extractor","genetics/ExtractorBlock.java","ExtractorEntity",24),
]:
    code=(src/java).read_text()
    assert "extends io.github.selii0z.pokelab.machine.TallMachineBlock" in code
    assert "upper(state)?null:new "+entity in code
    assert "machinePosition(level,pos,state)" in code
    assert "!upper(state)" in code
    bs=base_variants(res/"assets/pokelab/blockstates"/(name+".json"))
    assert len(bs)==states
    for section in ["compact","lower","upper"]:
        matching=[v for k,v in bs.items() if "section="+section in k]
        assert len(matching)==states//3
        for v in matching:
            model=v["model"].split("/")[-1]
            assert (res/"assets/pokelab/models/block"/(model+".json")).exists()
    loot=json.loads((res/"data/pokelab/loot_table/blocks"/(name+".json")).read_text())
    assert loot["pools"][0]["rolls"]==1
    assert loot["pools"][0]["entries"][0]["name"]=="pokelab:"+name
    # Resource checks do not prove one item in-world; break/explosion tests are manual.
assert "level.isClientSide||upper(state)?null:createTickerHelper" in (src/"genetics/ExtractorBlock.java").read_text()
print("PASS: tall-machine state mapping, legacy defaults, single inventory ownership source checks")
