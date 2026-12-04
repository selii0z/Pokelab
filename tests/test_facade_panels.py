"""Verify original facade sprites and active/idle model assignments."""
from pathlib import Path
import json,struct,zlib
root=Path("src/main/resources/assets/pokelab")
pairs={"thermal_synthesizer":0,"sediment_cleaner":1,"biomaterial_purifier":2,"fossil_research_station":1,"dna_extractor_lower":3,"thermal_generator":0,"thermal_generator_square_1":0,"chromatic_crystallizer":5,"chromatic_crystallizer_cube_1":5,"radar_mk3_cube_1":6,"radar_mk3_cube_2":6,"radar_mk3_cube_3":6,"radar_mk3_cube_4":6,"incubator_mk3_vertical_5":4,"incubator_mk3_vertical_5_occupied":4}
expected={n+s:(k,bool(s)) for n,k in pairs.items() for s in ["","_active"]}
expected.update({f"embryo_analyzer_lower_scan_{i}":(4,True) for i in range(4)})
expected.update({"embryo_analyzer_lower":(4,False),"lab_controller":(7,False),"research_terminal":(7,False)})
seen=set()
for p in (root/"models/block").glob("*.json"):
    m=json.loads(p.read_text())
    if "display" not in m.get("textures",{}):continue
    k,active=expected[p.stem]
    assert m["textures"]["display"]=="pokelab:block/lab_facade_"+("active" if active else "idle")
    faces=[(d,f) for e in m["elements"] for d,f in e["faces"].items() if f["texture"]=="#display"]
    u=k%4*4;v=k//4*8
    side="south" if p.stem.startswith(("radar_mk3_cube_3","radar_mk3_cube_4")) else "north"
    assert faces==[(side,{"texture":"#display","uv":[u+.0625,v+.25,u+3.9375,v+7.75]})]
    seen.add(p.stem)
assert seen==set(expected)
for active in [False,True]:
    p=root/"textures/block"/("lab_facade_"+("active" if active else "idle")+".png")
    raw=p.read_bytes()
    assert raw[:8]==b"\x89PNG\r\n\x1a\n"
    pos=8;data=b"";h=256 if active else 32
    while pos<len(raw):
        n=struct.unpack_from(">I",raw,pos)[0];kind=raw[pos+4:pos+8];body=raw[pos+8:pos+8+n]
        assert zlib.crc32(kind+body)==struct.unpack_from(">I",raw,pos+8+n)[0]
        if kind==b"IHDR":assert struct.unpack(">IIBBBBB",body)==(128,h,8,2,0,0,0)
        if kind==b"IDAT":data+=body
        pos+=12+n
    pixels=zlib.decompress(data);stride=385
    assert len(pixels)==h*stride and all(pixels[y*stride]==0 for y in range(h))
    if active:
        assert len({pixels[i*32*stride:(i+1)*32*stride] for i in range(8)})==8
        assert json.loads(Path(str(p)+".mcmeta").read_text())["animation"]==dict(frametime=4,width=128,height=32,interpolate=True,frames=list(range(8)))
    else:assert not Path(str(p)+".mcmeta").exists()
print("PASS: 37 facade models, 19 animated, eight discipline panels")
