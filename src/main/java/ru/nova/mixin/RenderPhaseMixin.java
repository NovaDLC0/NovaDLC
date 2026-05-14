package ru.night.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.RenderPhase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({RenderPhase.class})
public abstract class RenderPhaseMixin {
   @Inject(
      method = {"startDrawing"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void preventTargetStart(CallbackInfo ci) {
   }

   @Inject(
      method = {"endDrawing"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void preventTargetEnd(CallbackInfo ci) {
   }
}
