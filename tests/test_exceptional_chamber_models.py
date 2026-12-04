"""Exceptional chamber geometry, orientation, translucent layers and native resource checks."""
from pathlib import Path
import json
from model_states import base_variants
root=Path("src/main/resources/assets/pokelab")
p=root/"blockstates/exceptional_chamber.json"
raw=json.loads(p.read_text())
base=base_variants(p)
assert len(base)==116
rot={"north":0,"east":90,"south":180,"west":270}
def load(name):
    return json.loads((root/"models"/(name.split(":",1)[1]+".json")).read_text())
def valid(m):
    assert m["elements"]
    for e in m["elements"]:
        assert all(0<=a<b<=16 for a,b in zip(e["from"],e["to"]))
        assert set(e["faces"])=={"north","south","west","east","up","down"}
        assert all(f["texture"][1:] in m["textures"] for f in e["faces"].values())
        # Structural faces use Minecraft geometry-proportional UVs; decals retain their explicit full mapping.
        for f in e["faces"].values():
            if f["texture"] in ("#console","#fe"):
                u,v,U,V=f["uv"]
                assert 0<=u<U<=16 and 0<=v<V<=16
                if m["textures"][f["texture"][1:]].startswith("pokelab:block/exceptional_console") or f["texture"]=="#fe":
                    assert f["uv"]==[0,0,16,16]
            else:
                assert "uv" not in f
def overlap(a,b):
    return all(max(x,y)<min(X,Y) for x,y,X,Y in zip(a["from"],b["from"],a["to"],b["to"]))
def disjoint(elements):
    for i,a in enumerate(elements):
        for b in elements[i+1:]:
            assert not overlap(a,b),(a["from"],b["from"])
glass_parts=set()
for key,v in base.items():
    f=dict(x.split("=") for x in key.split(","))
    part=int(f["part"])
    assert v.get("y",0)==rot[f["facing"]]
    assert v["model"]=="pokelab:block/exceptional_chamber_"+("compact" if part==0 else f"part_{part}")+("_powered" if part==2 and f.get("powered")=="true" else "")
    solid=load(v["model"])
    if part==14:
        assert solid["elements"]==[] # dynamic renderer owns the crystal
    else:
        valid(solid)
    disjoint(solid["elements"])
    matches=[e["apply"] for e in raw["multipart"] if all(f.get(k)==val for k,val in e["when"].items())]
    assert len(matches) in (1,2) and matches[0]==v
    if len(matches)==2:
        glass_parts.add(part)
        m=load(matches[1]["model"])
        valid(m)
        disjoint(solid["elements"]+m["elements"])
        assert matches[1].get("y",0)==rot[f["facing"]]
        assert m["render_type"]=="minecraft:translucent"
        assert all(sum(b-a<=.25 for a,b in zip(e["from"],e["to"]))==1 for e in m["elements"])
        assert all(f["texture"]=="#window" for e in m["elements"] for f in e["faces"].values())
assert 14 not in glass_parts and len(glass_parts)==24
assert any(e["faces"]["north"]["texture"]=="#fe" for e in load("pokelab:block/exceptional_chamber_part_2")["elements"])
assert load("pokelab:block/exceptional_chamber_part_14")["elements"]==[]
print("PASS: 116 chamber orientation/power mappings, 27 cells and 24 translucent perimeter layers")
