package toni.immersivelanterns.mixin.client;

import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

//? if >=1.17 {
import java.util.List;
import java.util.Map;
//?} else {
/*import it.unimi.dsi.fastutil.objects.ObjectList;
*///?}

@Mixin(ModelPart.class)
public interface ModelPartAccessor {
    //? if >=1.17 {
    @Accessor("cubes")
    List<ModelPart.Cube> immersiveLanterns$cubes();

    @Accessor("children")
    Map<String, ModelPart> immersiveLanterns$children();
    //?} else {
    /*@Accessor("cubes")
    ObjectList<ModelPart.Cube> immersiveLanterns$cubes();

    @Accessor("children")
    ObjectList<ModelPart> immersiveLanterns$children();
    *///?}
}
