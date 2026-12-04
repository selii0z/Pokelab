"""Resource/state coverage and source wiring checks. Not an in-game test."""
from model_states import base_variants
from pathlib import Path
import json,itertools
root=Path("src/main/resources/assets/pokelab")
java=Path("src/main/java/io/github/selii0z/pokelab")
bs=base_variants(root/"blockstates/embryo_analyzer.json")
rot={"north":0,"east":90,"south":180,"west":270}
assert len(bs)==96
for active,facing,phase,section in itertools.product(["false","true"],rot,range(4),["compact","lower","upper"]):
    key=f"active={active},facing={facing},phase={phase},section={section}"
    v=bs[key]
    assert v.get("y",0)==rot[facing]
    expected="embryo_analyzer"+("" if section=="compact" else "_"+section)
    if active=="true" and section!="upper":expected+="_scan_"+str(phase)
    assert v["model"]=="pokelab:block/"+expected
    assert (root/"models/block"/(expected+".json")).is_file()
def model(name):
    return json.loads((root/"models/block"/("embryo_analyzer"+name+".json")).read_text())["elements"]
assert len({json.dumps(model("_lower_scan_"+str(i)),sort_keys=True) for i in range(4)})==4
# Each half has a full-block-width foundation. The seam is not an overhanging model.
for suffix in ["_lower","_upper"]:
    assert any(e["from"]==[0,0,0] and e["to"]==[16,2,16] for e in model(suffix))
wide=(java/"machine/WideMachineBlock.java").read_text()
assert "PairFootprint.adjacentInChunk(" in wide
assert "right.getOpposite():right" in wide
assert "first.getValue(FACING)==second.getValue(FACING)" in wide
block=(java/"embryo/AnalyzerBlock.java").read_text()
assert "upper(state)?null:new AnalyzerEntity" in block
assert "level.isClientSide||upper(state)?null:createTickerHelper" in block
assert "machinePosition(level,pos,state)" in block
assert "!upper(state)&&!state.is(replacement.getBlock())" in block
print("PASS: 96 analyzer blockstates, six wide model variants, one anchor source wiring")
