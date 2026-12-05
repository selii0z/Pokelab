"""Source and geometry checks for the redesigned research/production instruments."""
from pathlib import Path
src=Path("src/main/java/io/github/selii0z/pokelab")
def check(rects,w,h):
    for i,(x,y,a,b) in enumerate(rects):
        assert x>=4 and y>=4 and x+a<=w-4 and y+b<=h-4
        for X,Y,A,B in rects[i+1:]:
            assert not(max(x,X)<min(x+a,X+A) and max(y,Y)<min(y+b,Y+B))
for name,pkg in [("Purifier","biochemistry"),("Extractor","genetics"),("Crystallizer","chromatology")]:
    s=(src/"client"/(name+"Screen.java")).read_text()
    m=(src/pkg/(name+"Menu.java")).read_text()
    assert "imageWidth=340;imageHeight=252" in s
    assert "20+34*i,54" in m and "inventory,3,158,54" in m
    assert "12+c*18,167+r*18" in m and "12+c*18,225" in m
    assert "for(var slot:menu.slots)LabUi.socket" in s
    assert "MachineIndicator.production(menu.allowed()" in s
    assert "faces[i].active=configuration&&menu.canConfigure()" in s
    assert "if(!configuration)guide.draw(" in s
    fixed=[(20+i*34,54,16,16) for i in range(3)]+[(158,54,16,16),(10,115,86,20),(99,115,90,20),(201,26,64,18),(267,26,64,18)]+[(12+c*18,167+r*18,16,16) for r in range(3) for c in range(9)]+[(12+c*18,225,16,16) for c in range(9)]
    check(fixed+[(205,49+i*20,122,18) for i in range(6)]+[(205,187,122,20)]+([] if name=="Purifier" else [(205,225,122,18)]),340,252)
    count={"Purifier":1,"Extractor":2,"Crystallizer":3}[name]
    check(fixed+[(206,66+i*51,125,48) for i in range(count)],340,252)
g=(src/"client/GeneticScreen.java").read_text()
assert "imageWidth=340;imageHeight=252" in g
assert "b->send(menu.token())" in g and "confirm.active=locked&&menu.ready()" in g
assert "AnalysisDisplay.budget(" in g
check([(10+54*i,29,52,18) for i in range(6)]+[(10,84+22*i,106,18) for i in range(6)]+[(192,219,138,18),(10,219,106,18),(244,5,86,18)],340,252)
journal=(src/"client/JournalScreen.java").read_text()
assert "LabUi.bar(g,x+155,sy+13,82,4,menu.scans(i),mission.target" in journal
assert "LabUi.panel(g,x+168,y+73,162,128,color(menu.selected()))" in journal
print("PASS: science/production layout, permissions and genetic confirmation wiring")
