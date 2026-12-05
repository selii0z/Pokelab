"""Desktop layout regression: no changes to application routing or privileges."""
from pathlib import Path
src=Path("src/main/java/io/github/selii0z/pokelab/client")
journal=(src/"JournalScreen.java").read_text()
ui=(src/"LabUi.java").read_text()
assert "apps[i]=addRenderableWidget(LabUi.application(" in journal
assert "i,app.color,b->send(app.button())" in journal
assert "b.active=desktop&&app.available(menu.mask())" in journal
assert "preferences.favoriteAt(i)" in journal
assert "UiStyle.frameAccent(menu.preferences().theme())" in journal
assert "renderDesktopLabels(g)" in journal and "pokelab.os.metric." in journal
assert "x=73+(i%3)*59,y=57+(i/3)*39" in journal
assert "57,37," in journal
assert "fitted(g,font,getMessage()" in ui
assert "LabSymbols.draw(g,glyph,cx-icon/2,y+2,icon,a)" in ui
assert "active?status:Component.translatable" in ui
assert "imageWidth=340;imageHeight=252" in journal
assert "LabUi.navigation(" in journal
assert "rail[app.ordinal()].active=b.active" in journal
assert "LabUi.housing(g,x,y,imageWidth,imageHeight,accent,34" in journal
assert "UiStyle.READY" in ui
print("PASS: desktop cards, theme, favorites, counters and application routing")
