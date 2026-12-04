"""Verify precision metal and active-only interior textures; no game renderer."""
from pathlib import Path
import json,struct,zlib
root=Path("src/main/resources/assets/pokelab")
expected=set(["incubator_mk3_vertical_5"+occ+active for occ in ["","_occupied"] for active in ["","_active"]]+["incubator_mk3_vertical_6","dna_extractor_lower","dna_extractor_lower_active","dna_extractor_upper","cryostorage_lower","cryostorage_upper","embryo_analyzer_lower","embryo_analyzer_upper"]+[f"embryo_analyzer_lower_scan_{i}" for i in range(4)])
active={"incubator_mk3_vertical_5_active","incubator_mk3_vertical_5_occupied_active","dna_extractor_lower_active"}|{f"embryo_analyzer_lower_scan_{i}" for i in range(4)}
pairs=["thermal_synthesizer","sediment_cleaner","biomaterial_purifier","thermal_generator","fossil_research_station","thermal_generator_square_1"]
expected.update(n+s for n in pairs for s in ["","_active"])
expected.update(["thermal_generator_square_2","thermal_generator_square_3","thermal_generator_square_4","genetic_station","chromatic_spectrometer","research_terminal","lab_controller","scientific_bench"])
active.update(n+"_active" for n in pairs)
expected.update(n+(f"_charge_{i}" if i else "") for n in ["energy_battery","energy_battery_mk2","energy_battery_mk3"] for i in range(6))
def core_style(name):
    if name.startswith("dna_"):return "genetics"
    if name.startswith("thermal_"):return "engineering"
    if name.startswith("biomaterial_"):return "biochemistry"
    if name.startswith(("sediment_","fossil_")):return "paleontology"
    return "incubation"
seen=set();animated=set()
for p in (root/"models/block").glob("*.json"):
    m=json.loads(p.read_text())
    if "metal" in m.get("textures",{}):
        assert m["textures"]["metal"]=="pokelab:block/lab_precision_metal"
        assert any(f["texture"]=="#metal" for e in m["elements"] for f in e["faces"].values())
        seen.add(p.stem)
    if "core" in m.get("textures",{}):
        assert m["textures"]["core"]=="pokelab:block/lab_core_"+core_style(p.stem)
        assert any(f["texture"]=="#core" for e in m["elements"] for f in e["faces"].values())
        animated.add(p.stem)
assert seen==expected and animated==active
for n,w,h in [("lab_precision_metal",64,64),("lab_core_incubation",16,128),("lab_core_genetics",16,128),("lab_core_engineering",16,128),("lab_core_biochemistry",16,128),("lab_core_paleontology",16,128)]:
    p=root/"textures/block"/(n+".png")
    raw=p.read_bytes()
    assert raw[:8]==b"\x89PNG\r\n\x1a\n"
    pos=8;data=b""
    while pos<len(raw):
        size=struct.unpack_from(">I",raw,pos)[0];kind=raw[pos+4:pos+8];body=raw[pos+8:pos+8+size]
        assert zlib.crc32(kind+body)==struct.unpack_from(">I",raw,pos+8+size)[0]
        if kind==b"IHDR":assert struct.unpack(">IIBBBBB",body)==(w,h,8,2,0,0,0)
        if kind==b"IDAT":data+=body
        pos+=12+size
    pixels=zlib.decompress(data);stride=w*3+1
    assert len(pixels)==h*stride and all(pixels[y*stride]==0 for y in range(h))
    if n.startswith("lab_core_"):
        assert len({pixels[i*16*stride:(i+1)*16*stride] for i in range(8)})==8
        meta=json.loads(Path(str(p)+".mcmeta").read_text())["animation"]
        assert meta==dict(frametime=3,width=16,height=16,interpolate=True,frames=list(range(8)))
    else:
        assert len(set(pixels))>50
        # Plain panels have no baked screws, borders or high-contrast scratches.
        for y0 in (0,32):
            for channel in range(3):
                samples=[pixels[y*stride+1+x*3+channel] for y in range(y0,y0+32) for x in range(32)]
                assert max(samples)-min(samples)<=12
        # Vent quadrants retain their contrast.
        assert pixels[6*stride+1+40*3]<pixels[3*stride+1+40*3]-30
print("PASS: 54 precision-metal variants, 13 active-only core variants, 6 custom textures")
