package io.github.selii0z.pokelab.chromatology;

import java.util.Optional;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import io.github.selii0z.pokelab.chromatology.ExceptionalCheckpoint.Saved;

/** NBT boundary for the experimental cycle, not yet attached to a block entity. */
public final class ExceptionalCheckpointNbt {
    private ExceptionalCheckpointNbt() {}

    public static CompoundTag write(Saved saved) {
        CompoundTag tag=new CompoundTag();
        tag.putInt("schema",saved.schema());
        tag.putString("recipe",saved.recipeId());
        tag.putInt("progress",saved.progress());
        tag.putString("digest",saved.digest());
        return tag;
    }

    /**
     * Missing or mistyped fields are invalid, not silently interpreted as zero.
     * Caller must distinguish absent cycle from invalid data and retain inventory.
     * Approval, dependencies, digest and actual stacks are checked by resume().
     */
    public static Optional<Saved> read(CompoundTag tag) {
        if(tag==null || !tag.contains("schema",Tag.TAG_INT)
                || !tag.contains("recipe",Tag.TAG_STRING)
                || !tag.contains("progress",Tag.TAG_INT)
                || !tag.contains("digest",Tag.TAG_STRING)) return Optional.empty();
        int schema=tag.getInt("schema"), progress=tag.getInt("progress");
        String recipe=tag.getString("recipe"), digest=tag.getString("digest");
        if(schema!=ExceptionalCheckpoint.SCHEMA || progress<0 || recipe.isBlank()
                || !digest.matches("[0-9a-f]{64}")) return Optional.empty();
        return Optional.of(new Saved(schema,recipe,progress,digest));
    }
}
