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
assert "pokelab.os.observed_short" in journal and "pokelab.os.fossils_short" in journal and "pokelab.os.shiny_short" in journal
assert "LabSymbols.draw(g,glyph,x+9,y+7,21,a)" in ui
assert "active?status:Component.translatable" in ui
assert "imageWidth=340;imageHeight=252" in journal
print("PASS: desktop cards, theme, favorites, counters and application routing")
