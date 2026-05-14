package ru.night.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.night.Night;
import ru.night.module.impl.visuals.CustomWorld;

@Environment(EnvType.CLIENT)
@Mixin({ClientWorld.class})
public class ClientWorldMixin {
   @Inject(
      method = {"getSkyColor"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void getSkyColor(Vec3d cameraPos, float tickProgress, CallbackInfoReturnable<Integer> cir) {
      if (CustomWorld.useFog.get() && Night.get.manager.getModule(CustomWorld.class).enable) {
         cir.cancel();
         cir.setReturnValue(CustomWorld.fogColor.getRGB());
      }
   }
}
