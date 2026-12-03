"""State/resource checks for the 2x2 prototype; not a runtime test."""
from pathlib import Path
import json,itertools
root=Path("src/main/resources/assets/pokelab")
java=Path("src/main/java/io/github/selii0z/pokelab")
rot={"north":0,"east":90,"south":180,"west":270}
for name in ["incubator_mk1","incubator_mk2","incubator_mk3","thermal_generator"]:
    inc=name.startswith("incubator")
    states=json.loads((root/"blockstates"/(name+".json")).read_text())["variants"]
    assert len(states)==(80 if inc else 40)
    for active,facing,occupied,part in itertools.product(["false","true"],rot,["false","true"] if inc else ["false"],range(5)):
        key=f"active={active},facing={facing}"+(f",occupied={occupied}" if inc else "")+f",part={part}"
        v=states[key]
        square=part>0 and name in ["incubator_mk3","thermal_generator"]
        model=name+(f"_square_{part}" if square else "")
        if not square or part==1:
            if occupied=="true":model+="_occupied"
            if active=="true":model+="_active"
        assert v["model"]=="pokelab:block/"+model
        assert v.get("y",0)==(rot[facing] if square else 0)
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
print("PASS: 280 state mappings, 12 new model variants and single-anchor source checks")
