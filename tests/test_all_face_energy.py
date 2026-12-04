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
assert "Util.getMillis()" not in (src/"client/RadarScreen.java").read_text()
print("PASS: all-face consumer registration, shared tick budget, canonical controller routing, static radar")
