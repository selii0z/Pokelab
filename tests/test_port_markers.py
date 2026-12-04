"""Confirm the FE marker is present only on the six powered multiblock anchors."""
from pathlib import Path
import json,struct,zlib
root=Path("src/main/resources/assets/pokelab")
expected={}
for name in ["thermal_generator_square_1","dna_extractor_lower","chromatic_crystallizer_cube_1","radar_mk3_cube_1","incubator_mk3_square_1"]:
    expected[name]="idle"
    expected[name+"_active"]="active"
expected["incubator_mk3_square_1_occupied"]="idle"
expected["incubator_mk3_square_1_occupied_active"]="active"
expected["embryo_analyzer_lower"]="idle"
for i in range(4):expected[f"embryo_analyzer_lower_scan_{i}"]="active"
for occupied in ['', '_occupied']:
    for active in ['', '_active']:
        expected['incubator_mk3_vertical_5'+occupied+active]='active' if active else 'idle'
actual={}
for p in (root/"models/block").glob("*.json"):
    m=json.loads(p.read_text())
    if "port" in m.get("textures",{}):
        actual[p.stem]=m["textures"]["port"].split("fe_port_")[-1]
        assert sum(f.get("texture")=="#port" for e in m["elements"] for f in e["faces"].values())==1
assert actual==expected
for state in ["idle","active"]:
    raw=(root/"textures/block"/f"fe_port_{state}.png").read_bytes()
    assert raw[:8]==b"\x89PNG\r\n\x1a\n"
    height=128 if state=='active' else 16
    pos=8; data=b""
    while pos<len(raw):
        n=struct.unpack_from(">I",raw,pos)[0];kind=raw[pos+4:pos+8];body=raw[pos+8:pos+8+n]
        assert zlib.crc32(kind+body)==struct.unpack_from(">I",raw,pos+8+n)[0]
        if kind==b"IHDR":assert struct.unpack(">IIBBBBB",body)==(16,height,8,2,0,0,0)
        if kind==b"IDAT":data+=body
        pos+=12+n
    pixels=zlib.decompress(data)
    assert len(pixels)==height*49
    if state=="active":
        frames=[pixels[i*16*49:(i+1)*16*49] for i in range(8)]
        assert len(set(frames))>=6
        # The housing and FE bolt remain identical; only the green lamp pulses.
        for f in frames[1:]:
            for y in range(16):
                for x in range(16):
                    if 3<=x<=12 and 2<=y<=4:continue
                    i=y*49+1+3*x
                    assert f[i:i+3]==frames[0][i:i+3]
        meta=json.loads((root/"textures/block/fe_port_active.png.mcmeta").read_text())["animation"]
        assert meta==dict(frametime=4,width=16,height=16,interpolate=True,frames=list(range(8)))
print("PASS: 21 powered anchor variants and two FE marker textures")
