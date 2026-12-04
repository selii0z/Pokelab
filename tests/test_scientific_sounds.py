import json, pathlib, re
root=pathlib.Path("src/main/resources/assets/pokelab")
java=pathlib.Path("src/main/java/io/github/selii0z/pokelab")
events=json.loads((root/"sounds.json").read_text())
registered=set(re.findall(r'=event\("([^"]+)"\)',(java/"sound/LabSounds.java").read_text()))
assert set(events)==registered and len(events)==13
for locale in ("fr_fr","en_us"):
    lang=json.loads((root/"lang"/(locale+".json")).read_text())
    for key, definition in events.items():
        assert definition["subtitle"]=="subtitles.pokelab."+key
        assert lang[definition["subtitle"]].strip()
        assert len(definition["sounds"])==1
        assert definition["sounds"][0]["type"]=="event"
        assert definition["sounds"][0]["name"].startswith("minecraft:")
    for key in ("ambience","signals","interface"):
        assert lang["pokelab.config."+key].strip()
assert "160L" in (java/"sound/LabSounds.java").read_text()
assert "delegate.getVolume()*gain" in (java/"client/LabAudioClient.java").read_text()
print("PASS: 13 registered scientific sounds, bilingual subtitles and volume labels")
