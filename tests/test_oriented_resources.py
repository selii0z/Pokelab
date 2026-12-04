"""Resource coverage: each directional instrument maps north/east/south/west to its expected rotation."""
from model_states import base_variants
from pathlib import Path
import json
root=Path("src/main/resources/assets/pokelab")
names=["thermal_generator","thermal_synthesizer","sediment_cleaner","biomaterial_purifier","dna_extractor","chromatic_crystallizer","lab_controller","genetic_station","chromatic_spectrometer","research_terminal","scientific_bench","cryostorage","fossil_research_station","embryo_analyzer","incubator_mk1","incubator_mk2","incubator_mk3","radar_mk1","radar_mk2","radar_mk3","radio_antenna","radio_relay","energy_battery","energy_battery_mk2","energy_battery_mk3"]
rotation={"north":0,"east":90,"south":180,"west":270}
for name in names:
    variants=base_variants(root/"blockstates"/(name+".json"))
    groups={}
    for key,v in variants.items():
        fields=dict(x.split("=") for x in key.split(","))
        facing=fields.pop("facing")
        assert v.get("y",0)==rotation[facing],(name,key)
        groups.setdefault(tuple(sorted(fields.items())),set()).add(facing)
    assert all(f==set(rotation) for f in groups.values()),name
print("PASS: four directional resource mappings for 25 instruments")
