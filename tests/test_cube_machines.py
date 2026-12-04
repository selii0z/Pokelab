"""State mapping and source checks, not Minecraft runtime tests."""
from pathlib import Path
import json,itertools
root=Path("src/main/resources/assets/pokelab")
java=Path("src/main/java/io/github/selii0z/pokelab")
rot={"north":0,"east":90,"south":180,"west":270}
for name in ["radar_mk1","radar_mk2","radar_mk3","chromatic_crystallizer"]:
    states=json.loads((root/"blockstates"/(name+".json")).read_text())["variants"]
    assert len(states)==72
    for active,facing,part in itertools.product(["false","true"],rot,range(9)):
        v=states[f"active={active},facing={facing},part={part}"]
        cube=part>0 and name in ["radar_mk3","chromatic_crystallizer"]
        model=name+(f"_cube_{part}" if cube else "")
        if active=="true" and (not cube or part in ([1,2,3,4,5,6,7,8] if name=="radar_mk3" else [1,5])):model+="_active"
        assert v["model"]=="pokelab:block/"+model
        assert v.get("y",0)==rot[facing]
        data=json.loads((root/"models/block"/(model+".json")).read_text())
        if cube and part<=4:assert any(e["from"]==[0,0,0] and e["to"]==[16,2,16] for e in data["elements"])
    if name in ["radar_mk3","chromatic_crystallizer"]:
        for part in (range(1,9) if name=="radar_mk3" else [1,5]):
            a=json.loads((root/"models/block"/f"{name}_cube_{part}.json").read_text())
            b=json.loads((root/"models/block"/f"{name}_cube_{part}_active.json").read_text())
            assert a!=b
            assert [(e["from"],e["to"]) for e in a["elements"]]==[(e["from"],e["to"]) for e in b["elements"]]
cube=(java/"machine/CubeMachineBlock.java").read_text()
assert 'IntegerProperty.create("part",0,8)' in cube
assert "CubeFootprint.offset(" in cube and "SquareFootprint.fitsChunk(" in cube
assert "level.isOutsideBuildHeight(pos)" in cube and "level.mayInteract(player,pos)" in cube
assert "s.getValue(PART)==part" in cube and "s.getValue(FACING)==reference.getValue(FACING)" in cube
assert "level.removeBlock(main,false)" in cube and "setValue(PART,0)" in cube
assert "cell(pos,state,5)" in cube
assert "for(int p=2;p<=8;p++)" in cube.split("public final void updateShell",1)[1] and "matches(level,target,state,p)" in cube.split("public final void updateShell",1)[1]
for name,entity in [("chromatology/CrystallizerBlock","CrystallizerEntity"),("ecology/RadarBlock","RadarEntity")]:
    code=(java/(name+".java")).read_text()
    assert "satellite(state)?null:new "+entity in code
    assert "level.isClientSide||satellite(state)?null:createTickerHelper" in code
    assert "machinePosition(level,pos,state)" in code
    assert ("block.updateShell(level,pos,appearance" if name.startswith("ecology/") else "block.updateHead(level,pos,appearance") in (java/(name.rsplit("/",1)[0]+"/"+entity+".java")).read_text()
print("PASS: 288 state mappings, 26 new cube model variants, single-anchor source checks")
