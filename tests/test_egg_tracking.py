"""Batch analysis and passive storage monitoring regression checks."""
from pathlib import Path
src=Path("src/main/java/io/github/selii0z/pokelab")
a=(src/"embryo/AnalyzerMenu.java").read_text()
c=(src/"incubation/CryoMenu.java").read_text()
s=(src/"client/CryoScreen.java").read_text()
u=(src/"client/AnalyzerScreen.java").read_text()
assert "allowed?selection+1:0" in a
assert "allowed&&AnalysisRules.validSlot(selection)?EggTimer.remaining" in a
assert "EggReport report=allowed?analyzer.report(selection):null" in a
assert "AnalysisRules.SLOTS+1||id==AnalysisRules.SLOTS+2" in a
assert "IncubationMath.clock(menu.remainingScan())" in u
assert "menu.selectedTimer()" in u
assert "addDataSlot(timerLow[i]);addDataSlot(timerHigh[i]);" in c
assert "IncubationMath.clock(ticks)" in s
assert "nextOccupied" in s and "remaining(i)==0" in s
assert "EggTimer.advance" not in (src/"incubation/CryoEntity.java").read_text()
print("PASS: authorized batch report navigation, scan clock and passive per-egg tracking")
