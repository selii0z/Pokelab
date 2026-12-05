"""Source-level checks of the RC5 icon set and recipe guide; not a renderer test."""
import json,re,pathlib
root=pathlib.Path("src/main/java/io/github/selii0z/pokelab/client")
glyphs=(root/"LabGlyph.java").read_text()
rows=re.findall(r'"([01]{8})"',glyphs)
assert len(rows)==96 and all("1" in "".join(rows[i:i+8]) for i in range(0,96,8))
inc=(root/"IncubatorScreen.java").read_text()
assert "for(var slot:menu.slots)LabUi.socket(g,x+slot.x,y+slot.y" in inc
for name,count in {"Synthesizer":1,"Purifier":1,"Extractor":2,"Crystallizer":3}.items():
    src=(root/(name+"Screen.java")).read_text()
    assert "private final ProductionGuide guide=ProductionGuide." in src
    assert "guide.click(x,y)" in src
    assert "faces[i].active=configuration&&menu.canConfigure()" in src
    assert "if(!configuration)guide.tooltip(" in src
    assert "if(!configuration)guide.draw(" in src
    assert "recipeTab.active=configuration" in src
assert (root/"ProductionGuide.java").read_text().count("ProductionGuide.recipe(")==7
for lang in ["fr_fr","en_us"]:
    strings=json.loads(pathlib.Path(f"src/main/resources/assets/pokelab/lang/{lang}.json").read_text())
    for key in ["process_tab","config_tab","recipe_book","purification","thermal_recipe","cycle_auto"]:
        assert strings["pokelab.ui."+key]
print("PASS: 12 pixel glyphs, seven recipe diagrams and menu-authoritative incubator slot rendering")
