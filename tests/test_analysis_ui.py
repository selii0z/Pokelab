"""Source checks for report graphics; does not launch Minecraft."""
from pathlib import Path
import json
root=Path("src/main/java/io/github/selii0z/pokelab/client")
analyzer=(root/"AnalyzerScreen.java").read_text()
assert "imageHeight=252" in analyzer
assert "if(menu.reportStatus()==1)for(int i=0;i<6;i++)" in analyzer
assert analyzer.index("if(status!=1){") < analyzer.index("preview.render(g,menu.text(0)")
assert 'Component.translatable("pokelab.analyzer.samples_status",scanned,occupied)' in analyzer
assert "AnalysisRules.total(ivs)" in analyzer and "AnalysisRules.perfect(ivs)" in analyzer
assert "menu.reportStatus()==1&&mx" in analyzer
for name in ["Analyzer","FossilStation","Spectrometer"]:
    assert "AnalysisDisplay.chamber(" in (root/(name+"Screen.java")).read_text()
    assert "AnalysisDisplay.scan(" in (root/(name+"Screen.java")).read_text()
assert "AnalysisDisplay.budget(" in (root/"GeneticScreen.java").read_text()
for lang in ["fr_fr","en_us"]:
    data=json.loads(Path(f"src/main/resources/assets/pokelab/lang/{lang}.json").read_text())
    for key in ["samples","scanning","report_empty","report_hint1","report_hint2","fossil_hint"]:
        assert data["pokelab.ui."+key]
print("PASS: analysis report visual source checks and translations")
