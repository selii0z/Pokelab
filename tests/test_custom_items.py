"""Verify every standalone registered item uses a unique local 3D model."""
from pathlib import Path
import json,re,struct,zlib,itertools
root=Path("src/main/resources/assets/pokelab")
java=Path("src/main/java/io/github/selii0z/pokelab/LabContent.java").read_text()
names=re.findall(r'ITEMS\.registerSimpleItem\("([^"]+)"',java)
assert len(names)==18
seen=set()
for name in names:
    m=json.loads((root/"models/item"/(name+".json")).read_text())
    assert m["parent"]=="minecraft:block/block"
    assert m["textures"]["atlas"]=="pokelab:item/lab_materials"
    assert "gui" in m["display"] and "ground" in m["display"]
    es=m["elements"]
    assert len(es)>=4
    sig=json.dumps(es,sort_keys=True)
    assert sig not in seen,name
    seen.add(sig)
    for e in es:
        assert all(0<=a<b<=16 for a,b in zip(e["from"],e["to"]))
        assert set(e["faces"])=={"north","south","west","east","up","down"}
        for f in e["faces"].values():
            assert f["texture"]=="#atlas" or (name=="research_tablet" and f["texture"]=="#screen")
            u,v,U,V=f["uv"]
            assert 0<=u<U<=16 and 0<=v<V<=16
    for a,b in itertools.combinations(es,2):
        assert not all(max(x,y)<min(X,Y) for x,y,X,Y in zip(a["from"],b["from"],a["to"],b["to"]))
tablet=json.loads((root/"models/item/research_tablet.json").read_text())
assert tablet["textures"]["screen"]=="pokelab:item/tablet_os"
assert sum(f["texture"]=="#screen" for e in tablet["elements"] for f in e["faces"].values())==1
assert tablet["elements"][1]["faces"]["north"]=={"texture":"#screen","uv":[0,0,16,13.5]}
screen=(root/"textures/item/tablet_os.png").read_bytes()
assert screen[:8]==b"\x89PNG\r\n\x1a\n"
pos=8;data=b""
while pos<len(screen):
    n=struct.unpack_from(">I",screen,pos)[0];kind=screen[pos+4:pos+8];body=screen[pos+8:pos+8+n]
    assert zlib.crc32(kind+body)==struct.unpack_from(">I",screen,pos+8+n)[0]
    if kind==b"IHDR":assert struct.unpack(">IIBBBBB",body)==(128,128,8,2,0,0,0)
    if kind==b"IDAT":data+=body
    pos+=n+12
assert len(zlib.decompress(data))==128*385
raw=(root/"textures/item/lab_materials.png").read_bytes()
assert raw[:8]==b"\x89PNG\r\n\x1a\n"
pos=8;data=b""
while pos<len(raw):
    n=struct.unpack_from(">I",raw,pos)[0];kind=raw[pos+4:pos+8];body=raw[pos+8:pos+8+n]
    assert zlib.crc32(kind+body)==struct.unpack_from(">I",raw,pos+8+n)[0]
    if kind==b"IHDR":assert struct.unpack(">IIBBBBB",body)==(64,64,8,2,0,0,0)
    if kind==b"IDAT":data+=body
    pos+=12+n
assert len(zlib.decompress(data))==64*193
print("PASS: 18 distinct local 3D item models and custom material atlas")
