"""Check independent translucent layers, direction mapping and alpha; does not launch Minecraft."""
from pathlib import Path
import json,struct,zlib
from model_states import base_variants
root=Path("src/main/resources/assets/pokelab")
models=root/"models"
configs={
    "incubator_mk3":("part",{"5":"incubator_bottom","6":"incubator_top"},112),
    "embryo_analyzer":("section",{"lower":"analyzer_left","upper":"analyzer_right"},96),
    "dna_extractor":("section",{"lower":"dna_bottom","upper":"dna_top"},24)
}
rot={"north":0,"east":90,"south":180,"west":270}
for style in ["incubation","genetics"]:
    raw=(root/"textures/block"/f"lab_glass_{style}.png").read_bytes()
    assert raw[:8]==b"\x89PNG\r\n\x1a\n"
    pos=8;data=b""
    while pos<len(raw):
        n=struct.unpack_from(">I",raw,pos)[0];kind=raw[pos+4:pos+8];body=raw[pos+8:pos+8+n]
        assert zlib.crc32(kind+body)==struct.unpack_from(">I",raw,pos+8+n)[0]
        if kind==b"IHDR":assert struct.unpack(">IIBBBBB",body)==(32,32,8,6,0,0,0)
        if kind==b"IDAT":data+=body
        pos+=12+n
    pixels=zlib.decompress(data)
    assert len(pixels)==32*129 and all(pixels[y*129]==0 for y in range(32))
    alpha=[pixels[y*129+1+x*4+3] for y in range(32) for x in range(32)]
    assert min(alpha)<80 and max(alpha)>180 and max(alpha)<255
    assert len(set(alpha))>10
total=0
for name,(prop,layers,n) in configs.items():
    p=root/"blockstates"/(name+".json")
    state=json.loads(p.read_text())
    assert "variants" not in state
    base=base_variants(p)
    assert len(base)==n
    for key,v in base.items():
        fields=dict(t.split("=") for t in key.split(","))
        matches=[entry["apply"] for entry in state["multipart"] if all(fields.get(k)==val for k,val in entry["when"].items())]
        expected=layers.get(fields[prop])
        assert len(matches)==(2 if expected else 1),(name,key)
        assert matches[0]==v
        assert v.get("y",0)==rot[fields["facing"]]
        if not expected:continue
        glass=matches[1]
        assert glass["model"]=="pokelab:block/glass/"+expected
        assert glass.get("y",0)==v.get("y",0)
        m=json.loads((models/(glass["model"].split(":",1)[1]+".json")).read_text())
        solid=json.loads((models/(v["model"].split(":",1)[1]+".json")).read_text())
        assert m["render_type"]=="minecraft:translucent"
        assert solid.get("render_type","minecraft:solid")=="minecraft:solid"
        for e in m["elements"]:
            assert all(0<=a<b<=16 for a,b in zip(e["from"],e["to"]))
            assert sum(b-a<=.25 for a,b in zip(e["from"],e["to"]))==1
            assert set(f["texture"] for f in e["faces"].values())=={"#glass"}
            for a in solid["elements"]:
                assert not all(max(x,y)<min(X,Y) for x,y,X,Y in zip(a["from"],e["from"],a["to"],e["to"])),(name,key,e)
        total+=1
print(f"PASS: {total} glass-equipped states, 6 independent translucent models, 2 alpha textures")
