"""Presentation-only regression checks for the three redesigned embryonic instruments."""
from pathlib import Path
src=Path("src/main/java/io/github/selii0z/pokelab")
inc=(src/"client/IncubatorScreen.java").read_text()
ana=(src/"client/AnalyzerScreen.java").read_text()
cryo=(src/"client/CryoScreen.java").read_text()
assert "imageWidth=340;imageHeight=252" in inc
assert "imageWidth=320;imageHeight=210" in cryo
assert "LabUi.metric" in inc and "LabUi.metric" in cryo
assert "LabUi.itemPreview" in inc and "LabUi.itemPreview" in cryo
assert "LabUi.section" in inc and "LabUi.section" in ana and "LabUi.section" in cryo
assert "menu.progress(),AnalysisRules.TICKS" in ana
assert "menu.energy(),AnalysisRules.CAPACITY" in ana
assert "menu.occupied(),EmbryoReport.STORAGE_SLOTS" in cryo
def check(rects,w,h):
    for i,(x,y,a,b) in enumerate(rects):
        assert x>=4 and y>=4 and x+a<=w-4 and y+b<=h-4
        for X,Y,A,B in rects[i+1:]:
            assert not(max(x,X)<min(x+a,X+A) and max(y,Y)<min(y+b,Y+B))
for n in (1,3,6):
    rects=[]
    for i in range(n):
        x=92 if n==1 else 27+i%3*62
        y=60 if n<=3 else 46+i//3*51
        rects.extend([(x,y,16,16),(x-19,y+19,54,15)])
    rects.append((219,179,16,16))
    rects.extend((17+c*18,171+r*18,16,16) for r in range(3) for c in range(9))
    rects.extend((17+c*18,229,16,16) for c in range(9))
    check(rects,340,252)
check([(8+c*18,43+r*18,16,16) for r in range(2) for c in range(9)]+[(8,84,162,16),(301,25,18,14),(322,25,18,14)]+[(8+c*18,133+r*18,16,16) for r in range(3) for c in range(9)]+[(8+c*18,191,16,16) for c in range(9)],352,252)
check([(12+c*18,45+r*18,16,16) for r in range(2) for c in range(9)]+[(12+c*18,126+r*18,16,16) for r in range(3) for c in range(9)]+[(12+c*18,184,16,16) for c in range(9)]+[(194,181,54,20),(254,181,54,20)],320,210)
print("PASS: redesigned embryonic instruments and nonoverlapping slot/button coordinates")
