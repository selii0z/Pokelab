"""Static resource and compiled JAR checks. Not a Minecraft integration test."""
import argparse
import hashlib
import json
import pathlib
import re
import struct
import tomllib
import zipfile

ROOT = pathlib.Path("src/main/resources")
JAVA = pathlib.Path("src/main/java/io/github/selii0z/pokelab")
ASSETS = "assets/pokelab/"
DATA = "data/pokelab/"
VERSION = "1.1.0-alpha.21"

def require(condition, message):
    if not condition:
        raise AssertionError(message)

def local_refs(value, field=None):
    if isinstance(value, dict):
        for key, child in value.items():
            yield from local_refs(child, key)
    elif isinstance(value, list):
        for child in value:
            yield from local_refs(child, field)
    elif isinstance(value, str) and value.startswith("pokelab:"):
        yield field, value.split(":", 1)[1]

def verify_sources():
    paths = {p.relative_to(ROOT).as_posix(): p for p in ROOT.rglob("*") if p.is_file()}
    parsed = {name: json.loads(p.read_text(encoding="utf-8"))
              for name, p in paths.items() if name.endswith((".json", ".mcmeta"))}
    registry = (JAVA / "LabContent.java").read_text(encoding="utf-8")
    blocks = set(re.findall(r'BLOCKS\.register(?:SimpleBlock)?\("([^"]+)"', registry))
    standalone = set(re.findall(r'ITEMS\.registerSimpleItem\("([^"]+)"', registry))
    items = blocks | standalone
    require(len(blocks) == 30 and len(items) == 48 and "exceptional_chamber" in blocks, "Unexpected experimental registry count")
    for block in sorted(blocks):
        require(ASSETS + "blockstates/" + block + ".json" in parsed, "Missing blockstate: " + block)
        require(DATA + "loot_table/blocks/" + block + ".json" in parsed, "Missing loot table: " + block)
    for item in sorted(items):
        require(ASSETS + "models/item/" + item + ".json" in parsed, "Missing item model: " + item)
    for locale in ("fr_fr", "en_us"):
        lang = parsed[ASSETS + "lang/" + locale + ".json"]
        for item in items:
            key = ("block" if item in blocks else "item") + ".pokelab." + item
            require(isinstance(lang.get(key), str) and lang[key].strip(), "Missing translation: " + locale + "/" + key)
    recipes = {name: data for name, data in parsed.items() if name.startswith(DATA+"recipe/")}
    require(len(recipes) == 34, "Unexpected experimental recipe count")
    for name, recipe in recipes.items():
        result = recipe.get("result", {})
        require(result.get("id") == "pokelab:" + pathlib.Path(name).stem, "Recipe result mismatch: " + name)
        require(isinstance(result.get("count", 1), int) and result.get("count", 1) > 0, "Invalid result count: " + name)
        for field, ref in local_refs(recipe):
            require(ref in items, "Unknown local recipe item: " + name + " -> " + ref)
        if recipe["type"] == "minecraft:crafting_shaped":
            pattern, keys = recipe["pattern"], recipe["key"]
            require(1 <= len(pattern) <= 3 and all(1 <= len(row) <= 3 and len(row) == len(pattern[0]) for row in pattern), "Invalid pattern: " + name)
            require(set("".join(pattern).replace(" ", "")) == set(keys), "Pattern/key mismatch: " + name)
    for name, data in parsed.items():
        if name.startswith(ASSETS+"blockstates/") or name.startswith(ASSETS+"models/"):
            for field, ref in local_refs(data):
                if field in ("model", "parent"):
                    require(ASSETS+"models/"+ref+".json" in parsed, "Missing local model: "+name+" -> "+ref)
            if name.startswith(ASSETS+"models/"):
                for texture in data.get("textures", {}).values():
                    if isinstance(texture, str) and texture.startswith("pokelab:"):
                        require(ASSETS+"textures/"+texture.split(":",1)[1]+".png" in paths, "Missing local texture: "+name+" -> "+texture)
    for name in paths:
        if name.endswith(".png.mcmeta"):
            require(name[:-7] in paths, "Animation without texture: "+name)
    meta = tomllib.loads(paths["META-INF/neoforge.mods.toml"].read_text(encoding="utf-8"))
    require(meta["mods"][0]["modId"] == "pokelab" and meta["mods"][0]["version"] == VERSION, "Mod metadata mismatch")
    deps = {d["modId"]:d for d in meta["dependencies"]["pokelab"]}
    require(set(deps) == {"minecraft", "neoforge", "cobblemon"}, "Unexpected mandatory dependencies")
    for name, expected in {"minecraft":"[1.21.1,1.21.2)", "neoforge":"[21.1.249,21.2)", "cobblemon":"[1.7.3,1.8)"}.items():
        require(deps[name]["type"] == "required" and deps[name]["versionRange"] == expected, "Dependency mismatch: "+name)
    print(f"PASS: {len(blocks)} blocks, {len(items)} items (including block items), {len(recipes)} recipes, {len(parsed)} JSON resources")
    return paths

def verify_jar(paths, jar_dir):
    jars = list(jar_dir.glob("*.jar"))
    require([p.name for p in jars] == [f"pokelab-{VERSION}.jar"], "Expected exactly one installable alpha JAR: "+str(jars))
    jar = jars[0]
    with zipfile.ZipFile(jar) as z:
        names = [entry.filename for entry in z.infolist() if not entry.is_dir()]
        require(len(names) == len(set(names)), "Duplicate ZIP entries")
        require(z.testzip() is None, "Corrupt JAR entry")
        for name, path in paths.items():
            require(name in names, "Missing packaged resource: "+name)
            require(z.read(name) == path.read_bytes(), "Packaged resource differs: "+name)
        for font, expected in {
            ASSETS+"font/barlow_medium.ttf":"d546e7a376da63b119bfbf67bc3e8bdee0172316",
            "META-INF/licenses/Barlow-OFL.txt":"2f22ba6ca4dbc12145ae40b14c3368f387cba0e2"
        }.items():
            require(font in names, "Missing generated typography resource: "+font)
            data=z.read(font)
            require(hashlib.sha1(b"blob "+str(len(data)).encode()+b"\x00"+data).hexdigest()==expected,"Font resource hash mismatch: "+font)
        classes = [n for n in names if n.endswith(".class")]
        require("io/github/selii0z/pokelab/Pokelab.class" in classes, "Missing mod entrypoint")
        require(all(n.startswith("io/github/selii0z/pokelab/") for n in classes), "Unexpected bundled third-party classes")
        for name in classes:
            magic, minor, major = struct.unpack(">IHH", z.read(name)[:8])
            require(magic == 0xCAFEBABE and major == 65, "Not a Java 21 class: "+name)
    digest = hashlib.sha256(jar.read_bytes()).hexdigest()
    (jar_dir / "SHA256SUMS.txt").write_text(f"{digest}  {jar.name}\n", encoding="utf-8")
    print(f"PASS: packaged {len(paths)} source resources, {len(classes)} Java 21 classes; SHA-256 {digest}")

if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--jar-dir", type=pathlib.Path)
    args = parser.parse_args()
    paths = verify_sources()
    if args.jar_dir:
        verify_jar(paths, args.jar_dir)
