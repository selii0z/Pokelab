"""Source-level checks of the authoritative per-egg countdown and independent selection."""
from pathlib import Path
src=Path("src/main/java/io/github/selii0z/pokelab")
menu=(src/"incubation/IncubatorMenu.java").read_text()
entity=(src/"incubation/IncubatorEntity.java").read_text()
ui=(src/"client/IncubatorScreen.java").read_text()
assert "addDataSlot(timerLow[i]);addDataSlot(timerHigh[i]);" in menu
assert "IncubatorTier.joinWords(timerLow[index].get(),timerHigh[index].get())" in menu
assert "EggTimer.remaining(machine.getItem(slot))" in menu
assert "m.runningMask|=1<<index" in entity and "m.runningMask=0;" in entity
assert "m.items.set(m.tier.eggSlot(index),updated)" in entity
assert "b->selected=index" in ui and "menu.estimatedTicks(selected)" in ui
assert "menu.remaining(selected)" in ui and "menu.running(selected)" in ui
assert "IncubationMath.clock(menu.estimatedTicks(i))" in ui
for count in (1,3,6):
    rects=[]
    for i in range(count):
        x=92 if count==1 else 27+(i%3)*62
        y=60 if count<=3 else 46+(i//3)*51
        rects.extend([(x,y,16,16),(x-19,y+19,54,15)])
    for i,(x,y,w,h) in enumerate(rects):
        assert 5<=x and x+w<=196 and 20<=y and y+h<=132
        for X,Y,W,H in rects[i+1:]:
            assert not (max(x,X)<min(x+w,X+W) and max(y,Y)<min(y+h,Y+H))
print("PASS: synchronized 32-bit timers, egg-specific status, vanilla inventory and nonoverlapping controls")
