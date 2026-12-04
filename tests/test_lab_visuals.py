"""Source-level guard checks for ambient effects. No client renderer is launched."""
from pathlib import Path
src=Path("src/main/java/io/github/selii0z/pokelab")
helper=(src/"machine/LabVisuals.java").read_text()
assert helper.count("new DustParticleOptions(")==4
assert helper.count("!level.isClientSide||random.nextInt(5)!=0")==2
assert helper.count("level.addParticle(")==2
assert "pos.relative(facing)" in helper and "pos.above(height)" in helper
for path,guard,style in [
    ("incubation/IncubatorBlock.java","!satellite(state)&&state.getValue(ACTIVE)","INCUBATION"),
    ("embryo/AnalyzerBlock.java","!upper(state)&&state.getValue(ACTIVE)","INCUBATION"),
    ("genetics/ExtractorBlock.java","!upper(state)&&state.getValue(ACTIVE)","GENETICS"),
    ("chromatology/CrystallizerBlock.java","(state.getValue(PART)==0||state.getValue(PART)==5)&&state.getValue(ACTIVE)","CHROMATIC"),
    ("ecology/RadarBlock.java","(state.getValue(PART)==0||state.getValue(PART)==5)&&state.getValue(ACTIVE)","ECOLOGY"),
]:
    code=(src/path).read_text().split("public void animateTick",1)[1]
    assert "if("+guard+")LabVisuals." in code and "LabVisuals.Style."+style in code
    assert "level.addParticle(" not in code
ui=(src/"client/LabUi.java").read_text()
assert "if(state==MachineIndicator.ACTIVE)" in ui
scan=(src/"client/AnalysisDisplay.java").read_text()
assert "Math.floorMod(progress,80)" in scan
assert "if(py<=y||py>=y+h-1)continue;" in scan
print("PASS: active-state ambient effect guards and bounded scan graphics")
