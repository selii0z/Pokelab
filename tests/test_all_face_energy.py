"""Static checks for all-face energy registration, canonical multiblock targets and calmer radar."""
from pathlib import Path
src=Path("src/main/java/io/github/selii0z/pokelab")
ports=(src/"energy/MachineEnergyPorts.java").read_text()
registry=(src/"LabContent.java").read_text()
assert "event.registerBlock(Capabilities.EnergyStorage.BLOCK,MachineEnergyPorts::port,Registry.CONSUMERS)" in ports
for name in "SYNTHESIZER INCUBATOR INCUBATOR_2 INCUBATOR_3 RADAR RADAR_2 RADAR_3 ANTENNA RELAY FOSSIL_STATION CLEANER PURIFIER EXTRACTOR CRYSTALLIZER ANALYZER EXCEPTIONAL_CHAMBER".split():
    assert "LabContent."+name+".get()" in ports
for geometry in ("CubeMachineBlock","SquareMachineBlock","TallMachineBlock","ExceptionalChamberBlockBase"):
    assert "instanceof "+geometry in ports
assert "controller(level,pos)==owner" in ports
assert "MachineEnergyPorts.register(event)" in registry
assert "storage.inbound()" in (src/"energy/LiveEnergyPort.java").read_text()
net=(src/"energy/EnergyNetwork.java").read_text()
assert "served.add(identity)" in net and "MachineEnergyPorts.controller(level,port.pos)" in net
assert "seen.add(be.getBlockPos())" in (src/"energy/MonitorNetwork.java").read_text()
radar=(src/"client/RadarScreen.java").read_text()
assert "SWEEP_PERIOD=6000L" in radar and "drawSweep(g,cx,cy);" in radar
assert "g.blit(SWEEP" in radar and "rotationDegrees(angle)" in radar
assert "for(int i=18;" not in radar and "int pulse=" not in radar
assert radar.index("drawSweep(g,cx,cy);")<radar.index("if(menu.status()==2)for")
import struct,zlib,json
texture=Path("src/main/resources/assets/pokelab/textures/gui/radar_sweep.png")
png=texture.read_bytes()
assert png[:8]==b"\x89PNG\r\n\x1a\n"
pos=8;data=b""
while pos<len(png):
    n=struct.unpack_from(">I",png,pos)[0];kind=png[pos+4:pos+8];body=png[pos+8:pos+8+n]
    assert zlib.crc32(kind+body)==struct.unpack_from(">I",png,pos+8+n)[0]
    if kind==b"IHDR":assert struct.unpack(">IIBBBBB",body)==(128,128,8,6,0,0,0)
    if kind==b"IDAT":data+=body
    pos+=n+12
raw=zlib.decompress(data)
assert len(raw)==128*513
alpha=[raw[y*513+4+4*x] for y in range(128) for x in range(128)]
assert max(alpha)<=100 and len(set(alpha))>35
assert all(alpha[i]==0 for i in [0,127,16256,16383])
assert json.loads(Path(str(texture)+".mcmeta").read_text())["texture"]["blur"] is True
print("PASS: all-face consumer registration, shared tick budget, canonical controller routing, soft radar sweep")
