"""Resource-level checks for the RC4 instrument models, no Minecraft renderer."""
from model_states import base_variants
import itertools
import json
import pathlib
import struct
import zlib

root=pathlib.Path("src/main/resources/assets/pokelab")
models=root/"models/block"
families={
    "engineering": ["thermal_generator","thermal_synthesizer","lab_controller","research_terminal","scientific_bench","energy_battery","energy_battery_mk2","energy_battery_mk3"],
    "paleontology": ["sediment_cleaner","fossil_research_station"],
    "biochemistry": ["biomaterial_purifier"],
    "genetics": ["dna_extractor","genetic_station"],
    "chromatic": ["chromatic_crystallizer","chromatic_spectrometer"],
    "incubation": ["incubator_mk1","incubator_mk2","incubator_mk3","embryo_analyzer","cryostorage"],
    "ecology": ["radar_mk1","radar_mk2","radar_mk3","radio_antenna","radio_relay"]
}
assert sum(map(len,families.values()))==25
for style in families:
    raw=(root/"textures/block"/f"scientific_{style}.png").read_bytes()
    assert raw[:8]==b"\x89PNG\r\n\x1a\n"
    pos=8; compressed=b""
    while pos<len(raw):
        n=struct.unpack_from(">I",raw,pos)[0]; kind=raw[pos+4:pos+8]; data=raw[pos+8:pos+8+n]
        assert zlib.crc32(kind+data)==struct.unpack_from(">I",raw,pos+8+n)[0]
        if kind==b"IHDR": assert struct.unpack(">IIBBBBB",data)==(64,64,8,2,0,0,0)
        if kind==b"IDAT": compressed+=data
        pos+=12+n
    assert pos==len(raw)
    pixels=zlib.decompress(compressed)
    assert len(pixels)==64*193 and len(set(pixels))>30
    assert all(pixels[y*193]==0 for y in range(64))
seen=set()
for style,names in families.items():
    for name in names:
        variants=list(models.glob(name+".json"))+list(models.glob(name+"_*.json"))
        assert variants
        state={"variants":base_variants(root/"blockstates"/(name+".json"))}
        for entry in state.get("variants",{}).values():
            for value in (entry if isinstance(entry,list) else [entry]):
                assert (models/(value["model"].split("/")[-1]+".json")) in variants
        for file in variants:
            seen.add(file)
            m=json.loads(file.read_text())
            assert m["textures"]["atlas"]=="pokelab:block/scientific_"+style,file
            es=m["elements"]
            assert 5<=len(es)<=24,file
            for e in es:
                assert all(0<=a<b<=16 for a,b in zip(e["from"],e["to"])),file
                assert set(e["faces"])=={"north","south","west","east","up","down"},file
                for face in e["faces"].values():
                    assert face["texture"] in ("#atlas","#motion","#port","#metal","#core","#gauge","#display","#finish","#radar","#upper"),file
                    assert face["texture"][1:] in m["textures"],file
                    u,v,U,V=face["uv"]
                    assert 0<=u<U<=16 and 0<=v<V<=16,file
            for a,b in itertools.combinations(es,2):
                assert not all(max(x,y)<min(X,Y) for x,y,X,Y in zip(a["from"],b["from"],a["to"],b["to"])),file
assert len(seen)==120,len(seen)
def model(name):
    return json.loads((models/(name+".json")).read_text())
for tier in range(1,4):
    name=f"incubator_mk{tier}"
    assert len(model(name+"_occupied")["elements"])==len(model(name)["elements"])+3
    assert len(model(name+"_occupied_active")["elements"])==len(model(name+"_active")["elements"])+3
    assert model(name)!=model(name+"_active")
    name=f"radar_mk{tier}"
    assert model(name)!=model(name+"_active")
assert len({json.dumps(model(f"embryo_analyzer_scan_{i}")["elements"],sort_keys=True) for i in range(4)})==4
print("PASS: 25 instruments, 120 model variants and seven 64x64 atlases")
