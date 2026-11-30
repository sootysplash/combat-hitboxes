package me.sootysplash.box.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;

//? if >=1.21.5 <1.21.11 {
/*import net.minecraft.client.renderer.entity.state.EntityRenderState;
import me.sootysplash.box.EntityRenderStateAccessor;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Unique;

@Mixin(EntityRenderState.class)
public class EntityRenderStateMixin implements EntityRenderStateAccessor {

    @Unique
    private Entity entityOverride_combat_hitboxes;

    public void setEntityOverride_combat_hitboxes(Entity ent) {
        entityOverride_combat_hitboxes = ent;
    }

    public Entity getEntityOverride_combat_hitboxes() {
        return entityOverride_combat_hitboxes;
    }

}

*///?} else {
@Mixin(Minecraft.class)
public class EntityRenderStateMixin {}
//?}