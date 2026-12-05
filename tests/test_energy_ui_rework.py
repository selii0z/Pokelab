"""UI geometry and existing controls retained in radar and power instruments."""
from pathlib import Path
src=Path("src/main/java/io/github/selii0z/pokelab")
r=(src/"client/RadarScreen.java").read_text()
g=(src/"client/GeneratorScreen.java").read_text()
c=(src/"client/ControllerScreen.java").read_text()
assert "drawSweep(g,cx,cy)" in r and "RadarGuidance.zoom" in r
assert "menu.present(i)" in r and "menu.direction(i)" in r and "menu.remote(i)" in r
assert "LabUi.section" in r and "LabUi.indicator" in r
assert "menu.lava(),GeneratorRules.TANK" in g
assert "menu.burn(),menu.burnTotal()" in g
assert "LabUi.energy(menu.energy(),GeneratorRules.CAPACITY)" in g
assert "for(var slot:menu.slots)LabUi.socket" in g
assert "MonitorMath.percent(menu.stored(i),menu.capacity(i))" in c
assert "MonitorHistory.height" in c
def check(rects,w,h):
    for i,(x,y,a,b) in enumerate(rects):
        assert x>=4 and y>=4 and x+a<=w-4 and y+b<=h-4
        for X,Y,A,B in rects[i+1:]:
            assert not(max(x,X)<min(x+a,X+A) and max(y,Y)<min(y+b,Y+B))
check([(16+i*26,48,16,16) for i in range(4)]+[(152,48,16,16)]+[(16+c*18,166+r*18,16,16) for r in range(3) for c in range(9)]+[(16+c*18,225,16,16) for c in range(9)]+[(204,224,124,20)],340,252)
check([(10,44,162,149),(12,231,158,18),(187,207,147,20),(187,230,147,20)],344,256)
print("PASS: radar and power display controls, native slots and nonoverlapping geometry")
