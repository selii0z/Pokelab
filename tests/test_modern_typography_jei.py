"""Source-level checks of scoped typography and optional, read-only JEI registration."""
from pathlib import Path
import json
root=Path("src/main/java/io/github/selii0z/pokelab/client")
assets=Path("src/main/resources/assets/pokelab")
provider=json.loads((assets/"font/modern.json").read_text())["providers"]
assert provider[0]["type"]=="ttf" and provider[0]["oversample"]>=4
assert provider[0]["file"]=="pokelab:barlow_medium.ttf"
assert provider[1]=={"type":"reference","id":"minecraft:default"}
ui=(root/"LabUi.java").read_text()
assert "LabTypography.styled(name)" in ui and "renderScrollingString(" not in ui
assert "fitted(g,Minecraft.getInstance().font,getMessage()" in ui
for p in root.glob("*Screen.java"):
    assert "g.drawString(font," not in p.read_text(),p
    assert "g.drawCenteredString(font," not in p.read_text(),p
bridge=(root/"RecipeLinks.java").read_text()
assert "mezz.jei" not in bridge and "stack->false" in bridge
jei=(root/"PokelabJeiPlugin.java").read_text()
assert "@JeiPlugin" in jei and "onRuntimeUnavailable(){RecipeLinks.reset();}" in jei
assert "ExceptionalRecipeGuide.PREVIEW" in jei and "CleaningRules.choose(deep,roll)" in jei
assert "registerRecipeTransferHandlers" not in jei
assert "registerRecipeCatalysts" in jei and "RecipeIngredientRole.OUTPUT" in jei
assert "RecipeLinks.open(resource)" in (root/"JournalScreen.java").read_text()
assert "compileOnly('mezz.jei:" in Path("build.gradle").read_text()
print("PASS: local smooth typography, full-width fitted buttons and optional read-only JEI catalogue")
