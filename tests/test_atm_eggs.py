"""Static compatibility guard: ATM native egg timer, genetics and insertion share the bridge."""
from pathlib import Path
src=Path("src/main/java/io/github/selii0z/pokelab")
timer=(src/"incubation/EggTimer.java").read_text()
assert '"allthemons","pokemon_egg"' in timer
assert '"allthemons","egg_time"' in timer
assert '"allthemons","species"' in timer
assert "instanceof Integer ticks" in timer
assert "stack.set(timer,IncubationMath.remaining(current,amount))" in timer
assert "public static boolean accepts(ItemStack stack){return timerId(stack)!=null;}" in timer
for name in ["IncubatorMenu","IncubatorEntity","CryoMenu","CryoEntity"]:
    assert "EggTimer.accepts(stack)" in (src/"incubation"/(name+".java")).read_text()
report=(src/"embryo/EggReport.java").read_text()
assert "EggTimer.isAtmEgg(egg)" in report and 'atm(egg,"ivs")' in report
assert "STATS[i].getIdentifier().getPath()" in report
assert "EggTimer.isAtmEgg(stack)" in (src/"embryo/EggPrivacy.java").read_text()
print("PASS: native ATM egg adapter, slot validation, read-only report and cosmetic privacy")
