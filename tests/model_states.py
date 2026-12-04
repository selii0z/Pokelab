"""Preserve base-state assertions when a machine has a separate visual glass layer."""
import json
def base_variants(path):
    state=json.loads(path.read_text())
    if "variants" in state:
        assert "multipart" not in state
        return state["variants"]
    result={}
    for part in state["multipart"]:
        apply=part["apply"]
        assert isinstance(apply,dict)
        if apply["model"].startswith("pokelab:block/glass/"):
            continue
        key=",".join(f"{k}={v}" for k,v in part["when"].items())
        assert key not in result,(path,key)
        result[key]=apply
    return result
