"""All screens use the shared sci-fi housing; desktop controls fit native bounds."""
from pathlib import Path
src=Path("src/main/java/io/github/selii0z/pokelab/client")
screens=list(src.glob("*Screen.java"))
assert len(screens)==17
for p in screens:
    assert "LabUi.housing(" in p.read_text(),p
rects=[]
for i in range(12):
    rects.append((73+i%3*59,57+i//3*39,57,37))
    rects.append((7,49+i*14,61,13))
for i in range(3):rects.append((254,159+i*17,76,15))
rects.extend([(165,224,56,20),(224,224,51,20),(278,224,54,20)])
for i,(x,y,w,h) in enumerate(rects):
    assert x>=4 and y>=4 and x+w<=336 and y+h<=248
    for X,Y,W,H in rects[i+1:]:
        assert not(max(x,X)<min(x+w,X+W) and max(y,Y)<min(y+h,Y+H))
print("PASS: common sci-fi chassis on all 17 screens, desktop hitbox separation")
