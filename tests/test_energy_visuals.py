"""Resource and source checks for charge panels and cable cosmetics."""
from pathlib import Path
import json,itertools,struct,zlib
root=Path("src/main/resources/assets/pokelab")
src=Path("src/main/java/io/github/selii0z/pokelab/energy")
for tier,n in enumerate(["energy_battery","energy_battery_mk2","energy_battery_mk3"]):
    variants=json.loads((root/"blockstates"/(n+".json")).read_text())["variants"]
    assert len(variants)==24
    geometry=None
    for band in range(6):
        name=n+(f"_charge_{band}" if band else "")
        for facing,rotation in {"north":0,"east":90,"south":180,"west":270}.items():
            v=variants[f"charge={band},facing={facing}"]
            assert v["model"]=="pokelab:block/"+name and v.get("y",0)==rotation
        m=json.loads((root/"models/block"/(name+".json")).read_text())
        e=m["elements"]
        shape=[(p["from"],p["to"]) for p in e]
        if geometry is None:geometry=shape
        assert shape==geometry
        assert m["textures"]["gauge"]=="pokelab:block/lab_charge_panel"
        i=tier*6+band;u=i%8*2;v=i//8*4
        assert e[5]["faces"]["north"]=={"texture":"#gauge","uv":[u+.0625,v+.0625,u+1.9375,v+3.9375]}
for n in ["energy_cable","advanced_energy_cable"]:
    state=json.loads((root/"blockstates"/(n+".json")).read_text())["multipart"]
    assert len(state)==7
    parts={}
    for part in ["core","down","up","north","south","west","east"]:
        m=json.loads((root/"models/block"/(n+"_"+part+".json")).read_text())
        assert m["textures"]["cable"]=="pokelab:block/lab_cable_materials"
        es=m["elements"];parts[part]=es
        assert len(es)==(1 if part=="core" else 3)
        for e in es:
            assert all(0<=a<b<=16 for a,b in zip(e["from"],e["to"]))
            assert len(e["faces"])==6 and all(f["texture"]=="#cable" for f in e["faces"].values())
    for mask in range(64):
        es=parts["core"]+sum([parts[d] for i,d in enumerate(["down","up","north","south","west","east"]) if mask&(1<<i)],[])
        for a,b in itertools.combinations(es,2):
            assert not all(max(x,y)<min(X,Y) for x,y,X,Y in zip(a["from"],b["from"],a["to"],b["to"]))
    item=json.loads((root/"models/item"/(n+".json")).read_text())
    assert item["elements"]==parts["core"]+parts["up"]+parts["down"]
for n,w,h in [("lab_charge_panel",128,64),("lab_cable_materials",64,32)]:
    raw=(root/"textures/block"/(n+".png")).read_bytes()
    assert raw[:8]==b"\x89PNG\r\n\x1a\n"
    pos=8;data=b""
    while pos<len(raw):
        length=struct.unpack_from(">I",raw,pos)[0];kind=raw[pos+4:pos+8];body=raw[pos+8:pos+8+length]
        assert zlib.crc32(kind+body)==struct.unpack_from(">I",raw,pos+8+length)[0]
        if kind==b"IHDR":assert struct.unpack(">IIBBBBB",body)==(w,h,8,2,0,0,0)
        if kind==b"IDAT":data+=body
        pos+=12+length
    pixels=zlib.decompress(data)
    assert len(pixels)==h*(w*3+1)
    assert len(set(pixels))>30
block=(src/"BatteryBlock.java").read_text()
assert 'IntegerProperty.create("charge",0,5)' in block
assert "setValue(CHARGE,0)" in block
entity=(src/"BatteryEntity.java").read_text()
assert "ChargeDisplay.band(machine.energy.getEnergyStored(),machine.tier.capacity)" in entity
assert "Math.floorMod(now+pos.asLong(),20)==0" in entity
assert "current.getValue(BatteryBlock.CHARGE)!=band" in entity and "Block.UPDATE_CLIENTS" in entity
print("PASS: 72 battery states, 18 charge models, 128 cable configurations and two original atlases")
