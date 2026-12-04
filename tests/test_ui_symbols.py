"""Asset and source checks, not a Minecraft renderer test."""
from pathlib import Path
import struct,zlib
root=Path("src/main/resources/assets/pokelab")
java=Path("src/main/java/io/github/selii0z/pokelab/client")
raw=(root/"textures/gui/lab_symbols.png").read_bytes()
assert raw[:8]==b"\x89PNG\r\n\x1a\n"
pos=8;data=b""
while pos<len(raw):
    n=struct.unpack_from(">I",raw,pos)[0];kind=raw[pos+4:pos+8];body=raw[pos+8:pos+8+n]
    assert zlib.crc32(kind+body)==struct.unpack_from(">I",raw,pos+8+n)[0]
    if kind==b"IHDR":assert struct.unpack(">IIBBBBB",body)==(128,96,8,6,0,0,0)
    if kind==b"IDAT":data+=body
    pos+=12+n
pixels=zlib.decompress(data)
assert len(pixels)==96*513
assert all(pixels[y*513]==0 for y in range(96))
for i in range(12):
    x=i%4*32;y=i//4*32
    alpha=[pixels[(y+dy)*513+1+(x+dx)*4+3] for dy in range(32) for dx in range(32)]
    assert 0 in alpha and 255 in alpha and any(0<a<255 for a in alpha)
    assert 60<=sum(a>0 for a in alpha)<=800
    assert all(alpha[r*32+c]==0 for r in range(32) for c in range(32) if r in [0,31] or c in [0,31])
ui=(java/"LabUi.java").read_text()
assert "LabSymbols.draw(g,glyph" in ui and "boolean selected=!active;" in ui
assert "finally{g.setColor(1f,1f,1f,1f);}" in (java/"LabSymbols.java").read_text()
for name in ["Extractor","Crystallizer","Purifier","Synthesizer"]:
    assert (java/(name+"Screen.java")).read_text().count(".tab().build()")==2
print("PASS: 12 antialiased symbols, selected-tab wiring and color reset")
