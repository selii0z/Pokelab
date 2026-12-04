"""Validate original console PNGs and animated frames."""
from pathlib import Path
import json,struct,zlib
root=Path("src/main/resources/assets/pokelab/textures/block")
for mode,height in [("idle",16),("powered",128)]:
    path=root/f"exceptional_console_{mode}.png"
    raw=path.read_bytes()
    assert raw[:8]==b"\x89PNG\r\n\x1a\n"
    pos=8;data=b""
    while pos<len(raw):
        n=struct.unpack_from(">I",raw,pos)[0];kind=raw[pos+4:pos+8];body=raw[pos+8:pos+8+n]
        assert zlib.crc32(kind+body)==struct.unpack_from(">I",raw,pos+8+n)[0]
        if kind==b"IHDR":assert struct.unpack(">IIBBBBB",body)==(16,height,8,2,0,0,0)
        if kind==b"IDAT":data+=body
        pos+=12+n
    pixels=zlib.decompress(data)
    assert len(pixels)==height*49 and all(pixels[y*49]==0 for y in range(height))
    if mode=="powered":
        assert len({pixels[i*16*49:(i+1)*16*49] for i in range(8)})==8
        assert json.loads(Path(str(path)+".mcmeta").read_text())["animation"]==dict(frametime=4,width=16,height=16,interpolate=True,frames=list(range(8)))
print("PASS: original chamber console, 8 animation frames")
