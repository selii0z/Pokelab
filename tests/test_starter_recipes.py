import json, pathlib
root=pathlib.Path("src/main/resources/data/pokelab/recipe")
starter={"field_scanner","research_tablet","research_terminal","scientific_bench","scientific_circuit"}
def dependencies(name,chain=()):
    assert name not in chain, (name,chain)
    recipe=json.loads((root/(name+".json")).read_text())
    assert recipe["type"]=="minecraft:crafting_shaped"
    assert recipe["result"]["id"]=="pokelab:"+name
    assert recipe["result"]["count"]>0
    assert not recipe.get("neoforge:conditions")
    pattern=recipe["pattern"]
    assert 1<=len(pattern)<=3 and all(len(row)==len(pattern[0]) and 1<=len(row)<=3 for row in pattern)
    assert set("".join(pattern).replace(" ",""))==set(recipe["key"])
    for ingredient in recipe["key"].values():
        item=ingredient["item"]
        if item.startswith("pokelab:"):
            child=item.split(":",1)[1]
            assert child in starter, (name,child)
            dependencies(child,chain+(name,))
        else:
            assert item in {"minecraft:iron_ingot","minecraft:copper_ingot","minecraft:redstone","minecraft:glass","minecraft:oak_planks"}, item
for name in starter: dependencies(name)
print("PASS: 5 starter recipes, acyclic, vanilla material leaves")
