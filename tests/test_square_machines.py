"""State/resource checks for the 2x2 prototype; not a runtime test."""
from model_states import base_variants
from pathlib import Path
import json,itertools
root=Path("src/main/resources/assets/pokelab")
java=Path("src/main/java/io/github/selii0z/pokelab")
rot={"north":0,"east":90,"south":180,"west":270}
for name in ["incubator_mk1","incubator_mk2","incubator_mk3","thermal_generator"]:
    inc=name.startswith("incubator")
    states=base_variants(root/"blockstates"/(name+".json"))
    assert len(states)==(112 if inc else 56)
    for active,facing,occupied,part in itertools.product(["false","true"],rot,["false","true"] if inc else ["false"],range(7)):
        key=f"active={active},facing={facing}"+(f",occupied={occupied}" if inc else "")+f",part={part}"
        v=states[key]
        square=1<=part<=4 and name in ["incubator_mk3","thermal_generator"]
        vertical=part>=5 and name=="incubator_mk3"
        model=name+(f"_square_{part}" if square else f"_vertical_{part}" if vertical else "")
        if (not square and not vertical) or part in [1,5]:
            if occupied=="true":model+="_occupied"
            if active=="true":model+="_active"
        assert v["model"]=="pokelab:block/"+model
        assert v.get("y",0)==rot[facing]
        data=json.loads((root/"models/block"/(model+".json")).read_text())
        if square:assert any(e["from"]==[0,0,0] and e["to"]==[16,2,16] for e in data["elements"])
square=(java/"machine/SquareMachineBlock.java").read_text()
assert "SquareFootprint.fitsChunk(" in square and "level.mayInteract(player,pos)" in square
assert "s.getValue(PART)==part" in square and "s.getValue(FACING)==reference.getValue(FACING)" in square
assert "level.removeBlock(main,false)" in square
assert "setValue(PART,0)" in square
for name,entity in [("incubation/IncubatorBlock","IncubatorEntity"),("energy/GeneratorBlock","GeneratorEntity")]:
    code=(java/(name+".java")).read_text()
    assert "satellite(state)?null:new "+entity in code
    assert "level.isClientSide||satellite(state)?null:createTickerHelper" in code
    assert "machinePosition(level,pos,state)" in code
print("PASS: 392 state mappings, legacy square and new vertical variants and single-anchor source checks")
