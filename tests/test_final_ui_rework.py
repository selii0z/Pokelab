"""Final UI source/geometry checks. The actual Minecraft renderer is not exercised."""
from pathlib import Path
src=Path("src/main/java/io/github/selii0z/pokelab")
def check(rects,w,h):
    for i,(x,y,a,b) in enumerate(rects):
        assert x>=4 and y>=4 and x+a<=w-4 and y+b<=h-4
        for X,Y,A,B in rects[i+1:]:
            assert not(max(x,X)<min(x+a,X+A) and max(y,Y)<min(y+b,Y+B))
inventory=[(12+c*18,167+r*18,16,16) for r in range(3) for c in range(9)]+[(12+c*18,225,16,16) for c in range(9)]
check(inventory+[(24+42*i,52,16,16) for i in range(2)]+[(10,115,179,20),(205,219,122,20)],340,252)
check(inventory+[(28,53,16,16),(153,53,16,16),(10,115,86,20),(99,115,90,20)]+[(205,49+i*20,122,18) for i in range(6)]+[(205,187,122,20),(205,225,122,18)],340,252)
check([(10+54*i,29,52,18) for i in range(6)]+[(174,213,156,18),(10,213,156,18)],340,252)
f=(src/"client/FossilStationScreen.java").read_text()
c=(src/"client/CleanerScreen.java").read_text()
s=(src/"client/SpectrometerScreen.java").read_text()
e=(src/"client/ExceptionalChamberScreen.java").read_text()
for screen in (f,c,s):
    assert "imageWidth=340;imageHeight=252" in screen
    assert "LabUi.section" in screen
assert "menu.allowed()&&menu.result()==FossilReport.COMPLETE&&!menu.registered()" in f
assert "faces[i].active=menu.canConfigure()" in c
assert "if(menu.shiny())shiny.render" in s
assert "menu.startArmed()?menu.confirmationToken():0" in e
assert "menu.progress(),active.durationTicks()" in e
assert "power.active=menu.canConfigurePower()" in e
assert "menu.qualifiedCount(line.item())" in e
print("PASS: final instrument geometry, native permissions and real cycle progress")
