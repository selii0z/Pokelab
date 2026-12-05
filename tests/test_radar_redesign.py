"""New radar model, textures, active shell variants, and geometry checks."""
from pathlib import Path
import json,itertools,struct,zlib
root=Path("src/main/resources/assets/pokelab")
for n in range(1,9):
    idle,active=[json.loads((root/"models/block"/f"radar_mk3_cube_{n}{s}.json").read_text()) for s in ("","_active")]
    assert idle["elements"]==active["elements"]
    for state,m in (("idle",idle),("active",active)):
        assert m["textures"]["finish"]=="pokelab:block/radar_precision_"+state
        assert sum(f["texture"]=="#radar" for e in m["elements"] for f in e["faces"].values())==(1 if n<=4 else 0)
        if n>4:
            assert len(m["elements"])==23
            assert m["textures"]["upper"]=="pokelab:block/radar_receiver_detail"
            assert any(f["texture"]=="#upper" for e in m["elements"] for f in e["faces"].values())
        if n<=4:
            assert m["textures"]["radar"]=="pokelab:block/radar_console_"+state
            display=next(e for e in m["elements"] if any(f["texture"]=="#radar" for f in e["faces"].values()))
            assert (display["to"][0]-display["from"][0])/(display["to"][1]-display["from"][1])==2.25
        for e,f in itertools.combinations(m["elements"],2):
            assert not all(max(a,b)<min(A,B) for a,b,A,B in zip(e["from"],f["from"],e["to"],f["to"]))
for name,w,h in [("radar_precision_idle",64,64),("radar_precision_active",64,64),("radar_console_idle",32,16),("radar_console_active",32,192),("radar_receiver_detail",64,64)]:
    data=(root/"textures/block"/(name+".png")).read_bytes()
    assert data[:8]==b"\x89PNG\r\n\x1a\n"
    pos=8;raw=b""
    while pos<len(data):
        n=struct.unpack_from(">I",data,pos)[0];kind=data[pos+4:pos+8];body=data[pos+8:pos+8+n]
        assert zlib.crc32(kind+body)==struct.unpack_from(">I",data,pos+8+n)[0]
        if kind==b"IHDR":assert struct.unpack(">IIBBBBB",body)==(w,h,8,2,0,0,0)
        if kind==b"IDAT":raw+=body
        pos+=n+12
    pixels=zlib.decompress(raw)
    assert len(pixels)==h*(1+3*w)
    if name=="radar_console_active":assert len({pixels[i*16*97:(i+1)*16*97] for i in range(12)})>=10
print("PASS: redesigned eight-cell radar geometry, dedicated metal and console animation")
