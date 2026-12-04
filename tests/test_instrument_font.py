"""Font atlas integrity and isolated usage, not a game renderer test."""
from pathlib import Path
import json,struct,zlib
root=Path("src/main/resources/assets/pokelab")
src=Path("src/main/java/io/github/selii0z/pokelab/client")
providers=json.loads((root/"font/instrument.json").read_text())["providers"]
assert providers[0]=={"type":"space","advances":{" ":3}}
p=providers[1]
assert p["type"]=="bitmap" and p["file"]=="pokelab:font/instrument.png"
assert (p["height"],p["ascent"])==(10,8)
rows=p["chars"]
assert len(rows)==8 and all(len(row)==8 for row in rows)
chars="".join(rows)
assert len(set(chars))==64 and all(c in chars for c in "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789ÀÂÄÇÉÈÊËÎÏÔÖÙÛÜŒ")
assert providers[2]=={"type":"reference","id":"minecraft:default"}
raw=(root/"textures/font/instrument.png").read_bytes()
assert raw[:8]==b"\x89PNG\r\n\x1a\n"
pos=8;data=b"";palette=alpha=None
while pos<len(raw):
    n=struct.unpack_from(">I",raw,pos)[0];kind=raw[pos+4:pos+8];body=raw[pos+8:pos+8+n]
    assert zlib.crc32(kind+body)==struct.unpack_from(">I",raw,pos+8+n)[0]
    if kind==b"IHDR":assert struct.unpack(">IIBBBBB",body)==(128,192,8,3,0,0,0)
    if kind==b"PLTE":palette=body
    if kind==b"tRNS":alpha=body
    if kind==b"IDAT":data+=body
    pos+=12+n
assert pos==len(raw) and palette==bytes([255])*51
assert len(alpha)==17 and alpha[0]==0 and alpha[-1]==255
pixels=zlib.decompress(data)
assert len(pixels)==192*129 and all(pixels[y*129]==0 for y in range(192))
glyphs=[]
for i in range(64):
    x=i%8*16;y=i//8*24
    g=bytes(pixels[(y+r)*129+1+x+c] for r in range(24) for c in range(16))
    assert min(g)==0 and max(g)>=8 and any(0<v<16 for v in g),chars[i]
    assert max(g)<=16
    glyphs.append(g)
assert len(set(glyphs))==64
# Never replace Minecraft's own global fonts.
assert not Path("src/main/resources/assets/minecraft/font").exists()
typ=(src/"LabTypography.java").read_text()
assert 'fromNamespaceAndPath("pokelab","instrument")' in typ
assert "style.withFont(FONT)" in typ and typ.count("if(font.width(display)>max)")==2
assert "toUpperCase(Locale.ROOT)" in typ
screens=list(src.glob("*Screen.java"))
assert len(screens)==16 and any(p.name=="ExceptionalChamberScreen.java" for p in screens)
assert all("LabUi.heading(g,font,title," in p.read_text() for p in screens)
print("PASS: 64 original display glyphs, vanilla fallback, 16 screen headings and width guards")
