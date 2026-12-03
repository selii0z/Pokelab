import json, pathlib, struct, zlib
root = pathlib.Path("src/main/resources/assets/pokelab")
styles = dict(thermal_generator="engineering", thermal_synthesizer="engineering", sediment_cleaner="paleontology", biomaterial_purifier="biochemistry", dna_extractor="genetics", chromatic_crystallizer="chromatic", lab_controller="engineering", genetic_station="genetics", chromatic_spectrometer="chromatic")
static = {"lab_controller", "genetic_station", "chromatic_spectrometer"}
for style in set(styles.values()):
    data = (root / "textures/block" / f"scientific_{style}.png").read_bytes()
    assert data[:8] == b"\x89PNG\r\n\x1a\n"
    pos, compressed = 8, b""
    while pos < len(data):
        size = struct.unpack_from(">I", data, pos)[0]
        tag = data[pos+4:pos+8]
        body = data[pos+8:pos+8+size]
        crc = struct.unpack_from(">I", data, pos+8+size)[0]
        assert zlib.crc32(tag+body) == crc
        if tag == b"IHDR":
            assert struct.unpack(">IIBBBBB", body) == (64,64,8,2,0,0,0)
        if tag == b"IDAT":
            compressed += body
        pos += size+12
    raw = zlib.decompress(compressed)
    assert len(raw) == 64*(1+64*3)
    assert all(raw[i*193]==0 for i in range(64))
    assert len(set(raw)) > 30
    assert raw[0] == 0
for name,style in styles.items():
    state=json.loads((root/"blockstates"/f"{name}.json").read_text())
    models=[]
    for suffix in ("",) if name in static else ("","_active"):
        path=name+suffix
        assert any(v["model"]=="pokelab:block/"+path for v in state["variants"].values())
        m=json.loads((root/"models/block"/f"{path}.json").read_text())
        assert m["textures"]["atlas"]=="pokelab:block/scientific_"+style
        assert 5<=len(m["elements"])<=20
        for e in m["elements"]:
            assert all(0<=a<b<=16 for a,b in zip(e["from"],e["to"]))
            assert set(e["faces"])=={"north","south","east","west","up","down"}
            for face in e["faces"].values():
                assert face["texture"]=="#atlas"
                u,v,u2,v2=face["uv"]
                assert 0<=u<u2<=16 and 0<=v<v2<=16
        for i, first in enumerate(m["elements"]):
            for second in m["elements"][i+1:]:
                assert not all(max(a,c)<min(b,d) for a,b,c,d in zip(first["from"],first["to"],second["from"],second["to"])), path
        models.append(m)
    if len(models)==2:
        assert models[0]!=models[1]
        assert [(e["from"],e["to"]) for e in models[0]["elements"]]==[(e["from"],e["to"]) for e in models[1]["elements"]]
print("PASS: 5 PNG atlases and 15 scientific block models")
