package me.sootysplash.box.mixin;


import me.sootysplash.box.Main;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void onTailInit(CallbackInfo ci) {
        Main.LOGGER.info("CombatHitboxes | Sootysplash was here!");
    }
}
